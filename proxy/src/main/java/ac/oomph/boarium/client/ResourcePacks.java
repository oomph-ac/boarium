package ac.oomph.boarium.client;

import java.io.IOException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * The resource packs players get when they log in, which is the only time the game takes them, as gophertunnel's listener sends a ListenConfig's ResourcePacks.
 */
public final class ResourcePacks {
    public static final ResourcePacks NONE = new ResourcePacks(List.of(), false);
    // gophertunnel's DefaultResourcePackChunkSendDelay, as newer clients can fail a download whose chunks come too fast.
    private static final Duration CHUNK_DELAY = Duration.ofMillis(200);

    final List<ResourcePack> packs;
    final boolean required;
    final Duration chunkDelay;

    ResourcePacks(List<ResourcePack> packs, boolean required) {
        this(packs, required, CHUNK_DELAY);
    }

    // chunkDelay is how long the login waits after each chunk it sends before it reads what the client sent next.
    ResourcePacks(List<ResourcePack> packs, boolean required, Duration chunkDelay) {
        this.packs = List.copyOf(packs);
        this.required = required;
        this.chunkDelay = chunkDelay;
    }

    /**
     * Reads every pack in {@code folder}, each .zip or .mcpack file and each folder in it, in the order of their names, as Spectrum's example reads its resource_packs folder.
     * A folder that does not exist holds no packs.
     *
     * @param required    whether players must take the packs to join
     * @param contentKeys the key of each encrypted pack, by its UUID
     * @throws IllegalArgumentException if a file in the folder is not a pack, a pack cannot be read, two packs have one UUID, or a key names no pack
     */
    public static ResourcePacks load(Path folder, boolean required, Map<UUID, String> contentKeys) {
        List<Path> paths;
        if (Files.notExists(folder)) {
            paths = List.of();
        } else {
            try (Stream<Path> list = Files.list(folder)) {
                paths = list.sorted().toList();
            } catch (IOException e) {
                throw new IllegalArgumentException("cannot read the resource pack folder " + folder + ": " + e, e);
            }
        }
        List<ResourcePack> packs = new ArrayList<>();
        Map<UUID, Path> files = new HashMap<>();
        for (Path path : paths) {
            String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
            if (!Files.isDirectory(path) && !name.endsWith(".zip") && !name.endsWith(".mcpack")) {
                throw new IllegalArgumentException("resource pack " + path + " is not a .zip or .mcpack file or a folder; move it out of " + folder);
            }
            ResourcePack pack;
            try {
                pack = ResourcePack.read(path);
            } catch (IOException e) {
                // A FileSystemException's message alone is often just the path.
                throw new IllegalArgumentException("cannot read the resource pack " + path + ": " + (e instanceof FileSystemException ? e.toString() : e.getMessage()), e);
            }
            Path other = files.putIfAbsent(pack.uuid(), path);
            if (other != null) {
                throw new IllegalArgumentException("resource packs " + other + " and " + path + " both have the UUID " + pack.uuid() + "; keep one of them");
            }
            String key = contentKeys.get(pack.uuid());
            packs.add(key == null ? pack : pack.withContentKey(key));
        }
        Set<UUID> unknown = new HashSet<>(contentKeys.keySet());
        unknown.removeAll(files.keySet());
        if (!unknown.isEmpty()) {
            throw new IllegalArgumentException("resource_packs.content_keys has keys for packs that are not in " + folder + ": " + String.join(", ", unknown.stream().map(UUID::toString).sorted().toList()));
        }
        return new ResourcePacks(packs, required);
    }

    public int size() {
        return this.packs.size();
    }

    // Null unless text is a UUID in its usual form; UUID.fromString alone also takes shorter forms such as 1-2-3-4-5.
    public static UUID uuid(String text) {
        try {
            return text.length() == 36 ? UUID.fromString(text) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
