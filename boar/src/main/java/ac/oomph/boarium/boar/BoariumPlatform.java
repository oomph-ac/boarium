package ac.oomph.boarium.boar;

import ac.boar.anticheat.BoarLogger;
import ac.boar.anticheat.BoarPlatform;
import ac.boar.anticheat.content.ContentProvider;
import ac.boar.anticheat.player.BoarPlayerManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * What Boar needs from boarium to start.
 *
 * @param dataFolder where Boar keeps its config
 */
record BoariumPlatform(Path dataFolder, BoarPlayerManager<?> playerManager) implements BoarPlatform {
    private static final Logger LOG = LoggerFactory.getLogger("Boar");

    @Override
    public BoarLogger logger() {
        return new BoarLogger() {
            @Override
            public void info(String message) {
                LOG.info(message);
            }

            @Override
            public void warn(String message) {
                LOG.warn(message);
            }

            @Override
            public void error(String message) {
                LOG.error(message);
            }

            @Override
            public void error(String message, Throwable t) {
                LOG.error(message, t);
            }
        };
    }

    @Override
    public ContentProvider<?> contentProvider() {
        return BedrockContentProvider.INSTANCE;
    }
}
