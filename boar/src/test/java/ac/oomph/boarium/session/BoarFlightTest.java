package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.server.packet.Flush;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.CorrectPlayerMovePredictionPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAbilitiesPacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Flight. The player stands on a stone floor 3 chunks east of the spawn, with its feet at Y 1, and the server lets it fly or not.
class BoarFlightTest extends BoarSessionBase {
    private static final float EYES = 1.62001F;

    private Session session;
    private BoarPlayer player;
    private Vector3i feet;
    private long tick = 1;
    private final List<BedrockPacket> toClient = new ArrayList<>();

    // ---- a player who may fly but does not ----

    // The player may fly and walks on the floor, so Boar predicts it as any other player. A walk of 3 blocks in one tick is flagged and corrected.
    @Test
    void flagsAFastWalkOfAPlayerWhoMayFly() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        List<String> flags = this.flagsWhile(() -> this.send(this.at(new Vec3(this.feet.getX() + 3.5F, this.feet.getY(), this.feet.getZ() + 0.5F), Vec3.ZERO)));
        assertEquals(1, flags.size(), flags.toString());
        assertTrue(this.toClient().stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // ---- the stand ----

    // Spawns the player in this game mode on a stone floor, and stands it there for enough inputs that Boar checks its movement.
    private void stand(GameType gameType) throws Exception {
        this.session = this.spawn();
        this.player = this.inSurvival(this.session);
        this.readItemsOnTheClient();
        if (gameType != GameType.SURVIVAL) {
            SetPlayerGameTypePacket mode = new SetPlayerGameTypePacket();
            mode.setGamemode(gameType.ordinal());
            this.server.send(mode);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetPlayerGameTypePacket.class);
            awaitOnLoop(this.session, () -> this.player.actorGameType.gameType == gameType);
        }
        Vector3i floor = Vector3i.from(((this.startGame.getPlayerPosition().getFloorX() >> 4) + 3) * 16 + 5, 0, this.startGame.getPlayerPosition().getFloorZ());
        onLoop(this.session, () -> {
            this.player.setPos(new Vec3(floor.getX() + 0.5F, 1, floor.getZ() + 0.5F));
            return null;
        });
        this.sendChunk(floor.getX() >> 4, floor.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk(floor.getX() >> 4, floor.getZ() >> 4) != null);
        this.feet = floor.add(0, 1, 0);
        for (int i = 0; i < 12; i++) {
            this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
        }
        this.toClient.clear();
    }

    private Vec3 standing() {
        return new Vec3(this.feet.getX() + 0.5F, this.feet.getY(), this.feet.getZ() + 0.5F);
    }

    // ---- the server ----

    // The server sends the player's abilities with these layers, and the client answers.
    private void abilities(AbilityLayer... layers) throws Exception {
        UpdateAbilitiesPacket abilities = new UpdateAbilitiesPacket();
        abilities.setUniqueEntityId(FakeSpectrumServer.UNIQUE_ID);
        abilities.setPlayerPermission(PlayerPermission.MEMBER);
        abilities.setCommandPermission(CommandPermission.ANY);
        abilities.setAbilityLayers(List.of(layers));
        this.server.send(abilities);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateAbilitiesPacket.class);
    }

    // A base layer that sets these abilities and has these values, with the default speeds.
    private static AbilityLayer base(Set<Ability> set, Set<Ability> values) {
        return layer(AbilityLayer.Type.BASE, set, values, 0.05F, 1.0F);
    }

    private static AbilityLayer layer(AbilityLayer.Type type, Set<Ability> set, Set<Ability> values, float flySpeed, float verticalFlySpeed) {
        AbilityLayer layer = new AbilityLayer();
        layer.setLayerType(type);
        layer.getAbilitiesSet().addAll(set);
        layer.getAbilityValues().addAll(values);
        layer.setFlySpeed(flySpeed);
        layer.setWalkSpeed(0.1F);
        layer.setVerticalFlySpeed(verticalFlySpeed);
        return layer;
    }

    // ---- the client ----

    // The next input of a player facing east with its feet here and this delta, and no key held.
    private PlayerAuthInputPacket at(Vec3 feet, Vec3 delta) {
        PlayerAuthInputPacket input = authInput();
        input.setRotation(Vector3f.from(0, -90, -90));
        input.setPosition(Vector3f.from(feet.x, feet.y + EYES, feet.z));
        input.setDelta(delta.toVector3f());
        input.setMotion(Vector2f.ZERO);
        input.setTick(this.tick++);
        return input;
    }

    // Answers the latency the client has and sends this input 50 ms after the last, as a client ticks. Returns it as the server gets it.
    private PlayerAuthInputPacket send(PlayerAuthInputPacket input) throws Exception {
        this.answerKeeping();
        Thread.sleep(50);
        this.client.session.get().sendPacket(input);
        while (true) {
            BedrockPacket packet = this.server.received.poll(10, TimeUnit.SECONDS);
            assertTrue(packet != null, "the server got no input " + input.getTick());
            if (packet instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick()) {
                return sent;
            }
        }
    }

    // Answers each latency the client got, and keeps the other packets in toClient.
    private void answerKeeping() throws Exception {
        for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            } else {
                this.toClient.add(packet);
            }
        }
    }

    // The packets the client got since the stand, waiting half a second for the last.
    private List<BedrockPacket> toClient() throws Exception {
        Thread.sleep(500);
        this.answerKeeping();
        return this.toClient;
    }

    // The movement flags of the player while this runs
    private List<String> flagsWhile(Callable<?> run) throws Exception {
        return this.violationsWhile(this.player, run).stream().filter(flag -> flag.contains(" o: ")).toList();
    }
}
