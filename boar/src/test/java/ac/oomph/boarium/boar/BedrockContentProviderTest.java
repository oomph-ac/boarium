package ac.oomph.boarium.boar;

import ac.boar.anticheat.content.GameContent;
import ac.oomph.boarium.boar.blocks.BedrockBlockTable;
import ac.oomph.boarium.boar.blocks.BedrockPalette;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BedrockContentProviderTest {
    private static final int PROTOCOL = BedrockBlockTable.get().protocol();

    private static GameContent.BreakMode breakMode(StartGamePacket startGame) {
        GameContent content = BedrockContentProvider.INSTANCE.gameContent(new BedrockContentProvider.GameStart(PROTOCOL, startGame));
        BedrockPalette.release(content.blocks());
        return content.breakMode();
    }

    // The client picks how it sends its block breaking by the StartGame's flag, and Boar keeps the flag as the server sent it.
    @Test
    void keepsTheBreakModeOfTheStartGame() {
        StartGamePacket server = new StartGamePacket();
        server.setServerAuthoritativeBlockBreaking(true);
        assertEquals(GameContent.BreakMode.SERVER_AUTHORITATIVE, breakMode(server));
        assertTrue(server.isServerAuthoritativeBlockBreaking());

        StartGamePacket legacy = new StartGamePacket();
        assertEquals(GameContent.BreakMode.LEGACY, breakMode(legacy));
        assertFalse(legacy.isServerAuthoritativeBlockBreaking());
    }

    // Content made without a StartGame, as Boar's own player manager makes it, has no break mode.
    @Test
    void contentWithoutAStartGameHasAnUnknownBreakMode() {
        GameContent content = new GameContent(BedrockPalette.mappingInfo(new StartGamePacket()));
        BedrockPalette.release(content.blocks());
        assertEquals(GameContent.BreakMode.UNKNOWN, content.breakMode());
    }
}
