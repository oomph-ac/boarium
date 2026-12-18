package ac.oomph.boarium.client;

import org.cloudburstmc.protocol.bedrock.data.ResourcePackType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourcePackTest {
    static final UUID PACK = UUID.fromString("5f1a3c2e-8d4b-4a6f-9e2d-1c3b5a7d9f00");
    static final UUID OTHER = UUID.fromString("0b6e9a14-2f3c-4d5e-8a7b-6c9d0e1f2a3b");

    @TempDir
    Path folder;

    static String manifest(UUID uuid, String version, String... moduleTypes) {
        List<String> modules = new ArrayList<>();
        for (String type : moduleTypes) {
            modules.add("{\"type\": \"" + type + "\", \"uuid\": \"" + UUID.randomUUID() + "\", \"version\": [1, 0, 0]}");
        }
        return "{\"format_version\": 2, \"header\": {\"name\": \"test\", \"uuid\": \"" + uuid + "\", \"version\": " + version + "}, \"modules\": [" + String.join(", ", modules) + "]}";
    }

    // A zip of the entries in order, each name to its text.
    static byte[] zip(Map<String, String> entries) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    private ResourcePack only() {
        ResourcePacks packs = ResourcePacks.load(this.folder, false, Map.of());
        assertEquals(1, packs.size());
        return packs.packs.getFirst();
    }

    // The pack whose manifest.json holds text, in a zip at the top of the folder.
    private ResourcePack withManifest(String text) throws IOException {
        Files.write(this.folder.resolve("pack.zip"), zip(Map.of("manifest.json", text)));
        return this.only();
    }

    private String error(String manifest) throws IOException {
        Files.write(this.folder.resolve("pack.zip"), zip(Map.of("manifest.json", manifest)));
        return assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of())).getMessage();
    }

    // Old Windows zip tools write names in the system's code page without the UTF-8 flag; gophertunnel reads such a pack.
    @Test
    void readsAZipWhoseNamesAreNotUtf8() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.ISO_8859_1)) {
            zip.putNextEntry(new ZipEntry("manifest.json"));
            zip.write(manifest(PACK, "[1, 0, 0]", "resources").getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.putNextEntry(new ZipEntry("textures/caf\u00e9.png"));
            zip.closeEntry();
        }
        Files.write(this.folder.resolve("pack.zip"), bytes.toByteArray());

        assertEquals(PACK, this.only().uuid());
    }

    @Test
    void readsAZipAsItIs() throws Exception {
        byte[] file = zip(Map.of("manifest.json", manifest(PACK, "[1, 2, 3]", "resources"), "textures/a.png", "png"));
        Files.write(this.folder.resolve("pack.zip"), file);

        ResourcePack pack = this.only();
        assertEquals(PACK, pack.uuid());
        assertEquals("1.2.3", pack.version());
        assertEquals(ResourcePackType.RESOURCES, pack.type());
        assertArrayEquals(file, pack.content());
        assertArrayEquals(MessageDigest.getInstance("SHA-256").digest(file), pack.sha256());
        assertEquals("", pack.contentKey());
        assertFalse(pack.encrypted());
    }

    @Test
    void readsAnMcpackAndAFolderInNameOrder() throws Exception {
        Files.write(this.folder.resolve("b.MCPACK"), zip(Map.of("manifest.json", manifest(OTHER, "[2, 0, 0]", "resources"))));
        Path pack = Files.createDirectories(this.folder.resolve("a").resolve("textures"));
        Files.writeString(pack.resolveSibling("manifest.json"), manifest(PACK, "[1, 0, 0]", "resources"));
        Files.writeString(pack.resolve("a.png"), "png");

        List<ResourcePack> packs = ResourcePacks.load(this.folder, false, Map.of()).packs;
        assertEquals(List.of(PACK, OTHER), packs.stream().map(ResourcePack::uuid).toList());
        ResourcePack zipped = packs.getFirst();
        // The folder is zipped as gophertunnel zips one: each folder before what it holds, folders with a trailing slash.
        Map<String, String> entries = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipped.content()))) {
            for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                entries.put(entry.getName(), new String(zip.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        assertEquals(List.of("manifest.json", "textures/", "textures/a.png"), List.copyOf(entries.keySet()));
        assertEquals("png", entries.get("textures/a.png"));
        assertArrayEquals(MessageDigest.getInstance("SHA-256").digest(zipped.content()), zipped.sha256());
    }

    @Test
    void findsTheManifestDeeperInTheZip() throws Exception {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("My Pack/textures/a.png", "png");
        entries.put("My Pack/manifest.json", manifest(PACK, "[1, 0, 0]", "resources"));
        entries.put("My Pack/sub/manifest.json", manifest(OTHER, "[1, 0, 0]", "resources"));
        Files.write(this.folder.resolve("pack.zip"), zip(entries));

        assertEquals(PACK, this.only().uuid());
    }

    @Test
    void readsAManifestWithCommentsTrailingCommasAndTabs() throws Exception {
        ResourcePack pack = this.withManifest("""
                \uFEFF{
                \t// the header
                \t"Header": {
                \t\t"uuid": "%s", /* a comment, with a comma */
                \t\t"version": [1, 2, 3,],
                \t\t"description": "a // is not a comment in here, nor # this",
                \t},
                \t# a hash comment
                \t"modules": [{"type": "data"},],
                }
                text after the manifest
                """.formatted(PACK));

        assertEquals(PACK, pack.uuid());
        assertEquals("1.2.3", pack.version());
        assertEquals(ResourcePackType.DATA_ADD_ON, pack.type());
    }

    // gophertunnel's Version.UnmarshalJSON and parseVersion.
    @Test
    void readsVersionsAsGophertunnel() throws Exception {
        Map<String, String> versions = new LinkedHashMap<>();
        versions.put("\"1.2.3\"", "1.2.3");
        versions.put("\" 1.2.3 \"", "1.2.3");
        versions.put("\"1\"", "1.0.0");
        versions.put("\"1.2\"", "1.2.0");
        versions.put("\"1.2.3-beta.1+build.5\"", "1.2.3");
        versions.put("\"01.02.03\"", "1.2.3");
        versions.put("\"123456.0.0\"", "123456.0.0");
        versions.put("[1]", "1.0.0");
        versions.put("[1, 2, 3, 4]", "1.2.3");
        versions.put("[1, null, 3]", "1.0.3");
        versions.put("null", "0.0.0");
        for (Map.Entry<String, String> version : versions.entrySet()) {
            assertEquals(version.getValue(), this.withManifest(manifest(PACK, version.getKey(), "resources")).version(), version.getKey());
        }
        assertEquals("0.0.0", this.withManifest("{\"header\": {\"uuid\": \"" + PACK + "\"}}").version());
        for (String bad : new String[]{"\"1.2.3.4\"", "\"one\"", "\"1.2.\"", "\"1.2.3-\"", "[1.5, 0, 0]", "[\"1\", 0, 0]", "{}", "true"}) {
            assertTrue(this.error(manifest(PACK, bad, "resources")).contains("header version"), bad);
        }
    }

    // gophertunnel's resourcePackQueue.NextPack.
    @Test
    void picksThePackTypeAsGophertunnel() throws Exception {
        assertEquals(ResourcePackType.RESOURCES, this.withManifest(manifest(PACK, "[1, 0, 0]", "resources")).type());
        assertEquals(ResourcePackType.ADDON, this.withManifest(manifest(PACK, "[1, 0, 0]", "resources", "data")).type());
        assertEquals(ResourcePackType.ADDON, this.withManifest(manifest(PACK, "[1, 0, 0]", "client_data", "resources")).type());
        assertEquals(ResourcePackType.DATA_ADD_ON, this.withManifest(manifest(PACK, "[1, 0, 0]", "data")).type());
        assertEquals(ResourcePackType.DATA_ADD_ON, this.withManifest(manifest(PACK, "[1, 0, 0]", "client_data")).type());
        assertEquals(ResourcePackType.SKINS, this.withManifest(manifest(PACK, "[1, 0, 0]", "skin_pack")).type());
        assertEquals(ResourcePackType.SKINS, this.withManifest(manifest(PACK, "[1, 0, 0]")).type());
        Files.write(this.folder.resolve("pack.zip"), zip(Map.of("manifest.json", manifest(PACK, "[1, 0, 0]", "resources"), "world/level.dat", "")));
        assertEquals(ResourcePackType.WORLD_TEMPLATE, this.only().type());
    }

    @Test
    void givesAnEncryptedPackItsKey() throws Exception {
        Files.write(this.folder.resolve("pack.zip"), zip(Map.of("manifest.json", manifest(PACK, "[1, 0, 0]", "resources"))));

        ResourcePack pack = ResourcePacks.load(this.folder, true, Map.of(PACK, "0123456789abcdef0123456789abcdef")).packs.getFirst();
        assertEquals("0123456789abcdef0123456789abcdef", pack.contentKey());
        assertTrue(pack.encrypted());
        assertTrue(ResourcePacks.load(this.folder, true, Map.of()).required);

        String error = assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of(PACK, "key", OTHER, "key"))).getMessage();
        assertEquals("resource_packs.content_keys has keys for packs that are not in " + this.folder + ": " + OTHER, error);
    }

    @Test
    void turnsAwayTwoPacksWithOneUuid() throws Exception {
        Files.write(this.folder.resolve("a.zip"), zip(Map.of("manifest.json", manifest(PACK, "[1, 0, 0]", "resources"))));
        Files.write(this.folder.resolve("b.mcpack"), zip(Map.of("manifest.json", manifest(PACK, "[2, 0, 0]", "resources"))));

        String error = assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of())).getMessage();
        assertEquals("resource packs " + this.folder.resolve("a.zip") + " and " + this.folder.resolve("b.mcpack") + " both have the UUID " + PACK + "; keep one of them", error);
    }

    @Test
    void turnsAwayWhatIsNotAPack() throws Exception {
        Files.writeString(this.folder.resolve("readme.txt"), "packs go here");
        assertEquals("resource pack " + this.folder.resolve("readme.txt") + " is not a .zip or .mcpack file or a folder; move it out of " + this.folder,
                assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of())).getMessage());
        Files.delete(this.folder.resolve("readme.txt"));

        Path broken = Files.writeString(this.folder.resolve("broken.zip"), "not a zip");
        assertTrue(assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of())).getMessage().startsWith("cannot read the resource pack " + broken + ": not a zip file: "));
        Files.write(broken, zip(Map.of("pack/textures/a.png", "png")));
        assertEquals("cannot read the resource pack " + broken + ": it has no manifest.json", assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of())).getMessage());
        Files.delete(broken);

        Files.createDirectory(this.folder.resolve("empty"));
        assertEquals("cannot read the resource pack " + this.folder.resolve("empty") + ": it has no manifest.json", assertThrows(IllegalArgumentException.class, () -> ResourcePacks.load(this.folder, false, Map.of())).getMessage());
    }

    @Test
    void turnsAwayABadManifest() throws Exception {
        Path pack = this.folder.resolve("pack.zip");
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: expected , or } on line 2", this.error("{\"header\": {}\n\"modules\": []}"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: the text ends too soon on line 1", this.error("{\"header\": {"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: header has no uuid", this.error("{\"header\": {\"version\": [1, 0, 0]}}"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: header has no uuid", this.error("{}"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: header uuid \"1-2-3-4-5\" is not a UUID, such as 0fba4063-dba1-4281-9b89-ff9390653530", this.error(manifest(UUID.randomUUID(), "[1, 0, 0]").replaceFirst("\"uuid\": \"[^\"]+\"", "\"uuid\": \"1-2-3-4-5\"")));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: header must be an object, got [1]", this.error("{\"header\": [1]}"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: the manifest must be an object, got [1]", this.error("[1]"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: modules must be a list, got {}", this.error("{\"header\": {\"uuid\": \"" + PACK + "\"}, \"modules\": {}}"));
        assertEquals("cannot read the resource pack " + pack + ": manifest.json: a module's type must be text, got 5", this.error("{\"header\": {\"uuid\": \"" + PACK + "\"}, \"modules\": [{\"type\": 5}]}"));
    }

    // Go's JSON reader matches keys in any case, and the last of a key's spellings wins.
    @Test
    void matchesManifestKeysInAnyCase() throws Exception {
        ResourcePack pack = this.withManifest("{\"HEADER\": {\"UUID\": \"" + OTHER + "\", \"Version\": \"3.0.0\", \"uuid\": \"" + PACK + "\"}, \"Modules\": [{\"Type\": \"resources\"}]}");
        assertEquals(PACK, pack.uuid());
        assertEquals("3.0.0", pack.version());
        assertEquals(ResourcePackType.RESOURCES, pack.type());
    }

    @Test
    void takesNoPacksFromAMissingFolder() {
        Path missing = this.folder.resolve("resource_packs");
        assertEquals(0, ResourcePacks.load(missing, false, Map.of()).size());
        assertFalse(Files.exists(missing));
    }

    @Test
    void splitsAPackIntoChunks() throws Exception {
        ResourcePack pack = this.withManifest(manifest(PACK, "[1, 0, 0]", "resources"));
        int size = pack.content().length;
        assertEquals(1, pack.chunkCount(size));
        assertEquals(2, pack.chunkCount(size - 1));
        assertEquals(1, pack.chunkCount(size + 1));
    }

    @Test
    void turnsAwayAManifestNestedTooDeep() throws Exception {
        assertTrue(this.error("[".repeat(5000)).endsWith("nested deeper than 1000 on line 1"), "error");
    }

    // A link to a folder inside a folder pack is a folder entry with nothing under it, as gophertunnel writes it.
    @Test
    void readsAFolderPackWithALinkToAFolder(@TempDir Path elsewhere) throws Exception {
        Path pack = Files.createDirectories(this.folder.resolve("pack"));
        Files.writeString(pack.resolve("manifest.json"), manifest(PACK, "[1, 0, 0]", "resources"));
        Files.writeString(elsewhere.resolve("a.png"), "png");
        Files.createSymbolicLink(pack.resolve("linked"), elsewhere);

        List<String> names = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(this.only().content()))) {
            for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                names.add(entry.getName());
            }
        }
        assertEquals(List.of("linked/", "manifest.json"), names);
    }

    // A folder pack is zipped the same on every start and in every time zone, so its hash does not change.
    @Test
    void zipsAFolderPackTheSameInEveryTimeZone() throws Exception {
        Path pack = Files.createDirectories(this.folder.resolve("pack"));
        Files.writeString(pack.resolve("manifest.json"), manifest(PACK, "[1, 0, 0]", "resources"));
        TimeZone zone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            byte[] utc = ResourcePack.read(pack).content();
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
            assertArrayEquals(utc, ResourcePack.read(pack).content());
        } finally {
            TimeZone.setDefault(zone);
        }
    }
}
