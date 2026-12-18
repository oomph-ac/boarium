package ac.oomph.boarium.client;

import org.cloudburstmc.protocol.bedrock.data.ResourcePackType;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * A resource pack, read as gophertunnel's resource.ReadPath reads one: a zip file, or a folder that is zipped in memory, with its manifest.json found by name anywhere inside.
 *
 * @param version    the manifest's header version, as 1.2.3
 * @param content    the zip file's bytes, which players download
 * @param contentKey the key the pack is encrypted with; empty when it is not
 */
record ResourcePack(UUID uuid, String version, ResourcePackType type, byte[] content, byte[] sha256, String contentKey) {
    // A fixed time for each entry of a zipped folder pack, so its hash is the same on every start. Not 1980-01-01 00:00, which Java takes as a time before 1980 and also writes in the server's time zone.
    private static final LocalDateTime ZIP_TIME = LocalDateTime.of(1980, 1, 1, 0, 0, 2);
    // Vanilla's version grammar, from gophertunnel's semVersion: missing minor and patch parts are zero, and pre-release and build suffixes follow a full a.b.c.
    private static final Pattern SEM_VERSION = Pattern.compile(
            "(0|[1-9]\\d{0,4})(?:\\.(0|[1-9]\\d{0,4})(?:\\.(0|[1-9]\\d{0,4})(?:-(?:(?:(?:0[0-9]*[A-Za-z-])|[1-9A-Za-z-])[0-9A-Za-z-]*|0)(?:\\.(?:(?:(?:0[0-9]*[A-Za-z-])|[1-9A-Za-z-])[0-9A-Za-z-]*|0))*)?(?:\\+[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?)?)?");

    /**
     * @throws IOException if the pack cannot be read, is not a zip file, or its manifest.json is missing or bad; the message says which
     */
    static ResourcePack read(Path path) throws IOException {
        byte[] content;
        byte[] manifest;
        boolean worldTemplate;
        if (Files.isDirectory(path)) {
            List<Path> files = new ArrayList<>();
            walk(path, files);
            content = zip(path, files);
            List<Path> regularFiles = files.stream().filter(file -> !Files.isDirectory(file)).toList();
            Path manifestFile = regularFiles.stream().filter(file -> file.getFileName().toString().equals("manifest.json")).findFirst().orElse(null);
            manifest = manifestFile == null ? null : Files.readAllBytes(manifestFile);
            worldTemplate = regularFiles.stream().anyMatch(file -> file.getFileName().toString().equals("level.dat"));
        } else {
            content = Files.readAllBytes(path);
            ZipFile opened;
            try {
                opened = new ZipFile(path.toFile(), StandardCharsets.ISO_8859_1);
            } catch (ZipException e) {
                throw new IOException("not a zip file: " + e.getMessage(), e);
            }
            try (ZipFile zip = opened) {
                List<? extends ZipEntry> entries = zip.stream().filter(entry -> !entry.isDirectory()).toList();
                ZipEntry manifestEntry = entries.stream().filter(entry -> baseName(entry.getName()).equals("manifest.json")).findFirst().orElse(null);
                if (manifestEntry == null) {
                    manifest = null;
                } else {
                    try (InputStream in = zip.getInputStream(manifestEntry)) {
                        manifest = in.readAllBytes();
                    }
                }
                worldTemplate = entries.stream().anyMatch(entry -> baseName(entry.getName()).equals("level.dat"));
            }
        }
        if (manifest == null) {
            throw new IOException("it has no manifest.json");
        }
        try {
            return fromManifest(LenientJson.parse(new String(manifest, StandardCharsets.UTF_8)), worldTemplate, content);
        } catch (IllegalArgumentException e) {
            throw new IOException("manifest.json: " + e.getMessage(), e);
        }
    }

    ResourcePack withContentKey(String key) {
        return new ResourcePack(this.uuid, this.version, this.type, this.content, this.sha256, key);
    }

    boolean encrypted() {
        return !this.contentKey.isEmpty();
    }

    int chunkCount(int chunkSize) {
        return (this.content.length + chunkSize - 1) / chunkSize;
    }

    // The files and folders under folder, each folder before what it holds and each name in order, as Go's filepath.Walk goes.
    private static void walk(Path folder, List<Path> files) throws IOException {
        List<Path> children;
        try (Stream<Path> list = Files.list(folder)) {
            children = list.sorted(Comparator.comparing(child -> child.getFileName().toString())).toList();
        }
        for (Path child : children) {
            files.add(child);
            if (Files.isDirectory(child, LinkOption.NOFOLLOW_LINKS)) {
                walk(child, files);
            }
        }
    }

    private static byte[] zip(Path folder, List<Path> files) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (Path file : files) {
                String name = folder.relativize(file).toString().replace('\\', '/');
                // A link to a folder is a folder entry with nothing under it, as in Go, since the walk does not follow links.
                ZipEntry entry = new ZipEntry(Files.isDirectory(file) ? name + "/" : name);
                entry.setTimeLocal(ZIP_TIME);
                zip.putNextEntry(entry);
                if (!entry.isDirectory()) {
                    zip.write(Files.readAllBytes(file));
                }
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    private static String baseName(String name) {
        return name.substring(name.lastIndexOf('/') + 1);
    }

    // As gophertunnel decodes its Manifest with Go's JSON reader: keys match in any case, a null is as if the key were missing, and a value of the wrong type, in the keys read here, is an error.
    private static ResourcePack fromManifest(Object root, boolean worldTemplate, byte[] content) {
        Map<?, ?> manifest = object(root, "the manifest");
        Map<?, ?> header = object(field(manifest, "header"), "header");
        Object uuidValue = field(header, "uuid");
        if (uuidValue == null) {
            throw new IllegalArgumentException("header has no uuid");
        }
        UUID uuid = uuidValue instanceof String text ? ResourcePacks.uuid(text) : null;
        if (uuid == null) {
            throw new IllegalArgumentException("header uuid " + describe(uuidValue) + " is not a UUID, such as 0fba4063-dba1-4281-9b89-ff9390653530");
        }
        boolean textures = false;
        boolean behaviours = false;
        Object modules = field(manifest, "modules");
        if (modules != null && !(modules instanceof List<?>)) {
            throw new IllegalArgumentException("modules must be a list, got " + describe(modules));
        }
        for (Object module : modules == null ? List.of() : (List<?>) modules) {
            Object type = field(object(module, "a module"), "type");
            if (type != null && !(type instanceof String)) {
                throw new IllegalArgumentException("a module's type must be text, got " + describe(type));
            }
            textures |= "resources".equals(type);
            behaviours |= "data".equals(type) || "client_data".equals(type);
        }
        // gophertunnel's resourcePackQueue.NextPack, where a client_data module, which holds scripts, also counts as behaviours.
        ResourcePackType type;
        if (worldTemplate) {
            type = ResourcePackType.WORLD_TEMPLATE;
        } else if (behaviours) {
            type = textures ? ResourcePackType.ADDON : ResourcePackType.DATA_ADD_ON;
        } else {
            type = textures ? ResourcePackType.RESOURCES : ResourcePackType.SKINS;
        }
        return new ResourcePack(uuid, version(field(header, "version")), type, content, sha256(content), "");
    }

    // A missing or null object reads as an empty one.
    private static Map<?, ?> object(Object value, String what) {
        if (value != null && !(value instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(what + " must be an object, got " + describe(value));
        }
        return value == null ? Map.of() : (Map<?, ?>) value;
    }

    // The value of the last key that is name in any case, as Go's JSON reader sets a field once for each key that matches it.
    private static Object field(Map<?, ?> object, String name) {
        Object value = null;
        for (Map.Entry<?, ?> entry : object.entrySet()) {
            if (name.equalsIgnoreCase((String) entry.getKey())) {
                value = entry.getValue();
            }
        }
        return value;
    }

    // gophertunnel's Version.UnmarshalJSON: [1, 2, 3], where missing parts are 0 and extra ones are dropped, or "1.2.3" as parseVersion reads it. A missing version is 0.0.0.
    private static String version(Object value) {
        int[] parts = new int[3];
        if (value instanceof List<?> list) {
            for (int i = 0; i < Math.min(3, list.size()); i++) {
                if (list.get(i) == null) {
                    continue;
                }
                if (!(list.get(i) instanceof BigDecimal number)) {
                    throw new IllegalArgumentException("header version " + describe(value) + " must hold whole numbers");
                }
                try {
                    parts[i] = number.intValueExact();
                } catch (ArithmeticException e) {
                    throw new IllegalArgumentException("header version " + describe(value) + " must hold whole numbers");
                }
            }
        } else if (value instanceof String text) {
            if (!parseVersion(text.strip(), parts)) {
                throw new IllegalArgumentException("header version " + describe(value) + " is not a version, such as 1.0.0");
            }
        } else if (value != null) {
            throw new IllegalArgumentException("header version must be a list, such as [1, 0, 0], or text, such as \"1.0.0\", got " + describe(value));
        }
        return parts[0] + "." + parts[1] + "." + parts[2];
    }

    // gophertunnel's parseVersion: vanilla's grammar, or else three numbers of any length with leading zeros, as older gophertunnel took.
    private static boolean parseVersion(String text, int[] parts) {
        Matcher match = SEM_VERSION.matcher(text);
        if (match.matches()) {
            for (int i = 0; i < 3; i++) {
                parts[i] = match.group(i + 1) == null ? 0 : Integer.parseInt(match.group(i + 1));
            }
            return true;
        }
        String[] numbers = text.split("\\.", -1);
        if (numbers.length != 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!numbers[i].matches("[0-9]+")) {
                return false;
            }
            try {
                parts[i] = Integer.parseInt(numbers[i]);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    private static String describe(Object value) {
        return value instanceof String text ? "\"" + text + "\"" : String.valueOf(value);
    }

    private static byte[] sha256(byte[] content) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(content);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("every JVM has SHA-256", e);
        }
    }
}
