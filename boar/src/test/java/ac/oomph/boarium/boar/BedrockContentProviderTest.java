package ac.oomph.boarium.boar;

import ac.boar.anticheat.content.GameContent;
import ac.oomph.boarium.boar.blocks.BedrockBlockTable;
import ac.oomph.boarium.boar.blocks.BedrockPalette;
import ac.oomph.boarium.protocol.Definitions;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BedrockContentProviderTest {
    private static final int PROTOCOL = BedrockBlockTable.get().protocol();

    private static GameContent.BreakMode breakMode(StartGamePacket startGame) {
        GameContent content = BedrockContentProvider.INSTANCE.gameContent(new BedrockContentProvider.GameStart(PROTOCOL, startGame, Definitions.items(List.of())));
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
}
