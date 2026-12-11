package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.util.MathUtil;
import ac.boar.anticheat.util.math.Vec3;
import ac.oomph.boarium.protocol.Definitions;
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
import org.cloudburstmc.protocol.bedrock.packet.ChangeDimensionPacket;
import org.cloudburstmc.protocol.bedrock.packet.CorrectPlayerMovePredictionPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAbilitiesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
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

    // ---- what the server says ----

    // The player flies up. Then the server sets FLYING off in the base layer, with MAY_FLY still on, and the client answers: the client takes FLYING from the highest layer
    // that sets it (LayeredAbilities, InheritFromVisitor 1047e76ec), so it stops flying. A cheat hovers on, which is flagged.
    @Test
    void flagsAHoverAfterALayerSetsFlyingOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 4; i++) {
                this.send(this.at(mover.feet, Vec3.ZERO));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // The player flies up. Then the server takes MAY_FLY away in a layer that does not set FLYING, and the client answers. The client keeps the last FLYING when no layer
    // sets it (InheritFromVisitor 1047e76ec), so it flies on and hovers, which is not flagged.
    @Test
    void keepsFlyingWhenTheServerTakesMayFlyWithoutSettingFlying() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        this.abilities(base(Set.of(Ability.MAY_FLY), Set.of()));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // ---- honest flight ----

    // The player takes off, hovers, stops with the double jump in the air and falls back to the floor. None of it is flagged or corrected.
    @Test
    void fliesAndStopsWithTheDoubleJump() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        List<String> flags = this.flagsWhile(() -> {
            Mover mover = this.takeOff();
            PlayerAuthInputPacket stop = mover.fall();
            stop.getInputData().addAll(List.of(PlayerAuthInputData.STOP_FLYING, PlayerAuthInputData.JUMP_DOWN));
            this.send(stop);
            for (int i = 0; i < 16; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(List.of(false, true), onLoop(this.session, () -> List.of(this.player.abilities.isFlying(), Math.abs(this.player.stateVector.position.y - 1) < 1.0E-4)));
        this.assertNothingFailed();
    }

    // The player flies up into a stone ceiling at Y 5, which stops its head. Not flagged.
    @Test
    void fliesIntoACeiling() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, 4, 0));
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        List<String> flags = this.flagsWhile(() -> {
            Mover mover = new Mover(this.standing());
            mover.ceiling = 5 - 1.8F;
            this.takeOff(mover);
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // In survival a flight that lands stops (LocalPlayer::aiStep 1037b74fc), and the player walks on. Not flagged.
    @Test
    void stopsAFlightThatLandsInSurvival() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        List<String> flags = this.flagsWhile(() -> {
            while (mover.feet.y > 1) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.SNEAK_DOWN));
            }
            for (int i = 0; i < 4; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // In creative with MAY_FLY a flight that lands goes on, and the player hovers on the floor with the client's lift-off. Not flagged.
    @Test
    void keepsACreativeFlightThatLands() throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        mover.creative = true;
        this.takeOff(mover);
        List<String> flags = this.flagsWhile(() -> {
            while (mover.feet.y > 1) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.SNEAK_DOWN));
            }
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(false, false));
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(true, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // The server sets a fly speed of 0.1, and the player sprint-flies east with it. Not flagged.
    @Test
    void sprintFliesWithTheServersFlySpeed() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.FLY_SPEED), Set.of(Ability.MAY_FLY), 0.1F, 1.0F));
        Mover mover = new Mover(this.standing());
        mover.flySpeed = 0.1F;
        this.takeOff(mover);
        List<String> flags = this.flagsWhile(() -> {
            PlayerAuthInputPacket sprint = mover.fly(true, true);
            sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            this.send(sprint);
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(true, true));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server stops the flight while the player flies. The client flies on until it has the packet, then falls. Not flagged.
    @Test
    void fallsOnceTheClientHasTheStopOfTheServer() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        UpdateAbilitiesPacket stop = new UpdateAbilitiesPacket();
        stop.setUniqueEntityId(FakeSpectrumServer.UNIQUE_ID);
        stop.setPlayerPermission(PlayerPermission.MEMBER);
        stop.setCommandPermission(CommandPermission.ANY);
        stop.setAbilityLayers(List.of(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of())));
        this.server.send(stop);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(UpdateAbilitiesPacket.class);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(mover.fly(false, false));
            }
            for (NetworkStackLatencyPacket answer : latency) {
                this.answer(answer);
            }
            for (int i = 0; i < 8; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player flies with the flight it started itself, and the server sends it to the Nether. LocalPlayer::changeDimension does not change the abilities, so the
    // client flies on in the new dimension, and so does Boar.
    @Test
    void keepsTheFlightAtAChangeOfDimension() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        this.takeOff();
        ChangeDimensionPacket change = new ChangeDimensionPacket();
        change.setDimension(1);
        change.setPosition(this.startGame.getPlayerPosition());
        this.server.send(change);
        this.server.send(new Flush());
        this.answerLatencyAfter(ChangeDimensionPacket.class);
        awaitOnLoop(this.session, () -> this.player.pendingDimensionSwitches == 0);
        assertEquals(true, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // ---- cheats ----

    // A jump, then a flight start without MAY_FLY. Boar keeps it from the server, and the hover after it is flagged.
    @Test
    void refusesAFlightStartWithoutMayFly() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            PlayerAuthInputPacket start = mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN);
            start.getInputData().add(PlayerAuthInputData.START_FLYING);
            sent.add(this.send(start));
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        assertTrue(!sent.getFirst().getInputData().contains(PlayerAuthInputData.START_FLYING));
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // With mitigations off the same start reaches the server and is reported, and Boar sends no correction.
    @Test
    void reportsAFlightStartWithoutMayFlyWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            PlayerAuthInputPacket start = mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN);
            start.getInputData().add(PlayerAuthInputData.START_FLYING);
            sent.add(this.send(start));
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        assertTrue(sent.getFirst().getInputData().contains(PlayerAuthInputData.START_FLYING));
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server's fly speed is the default 0.05, and the player flies east as fast as with 0.1. Flagged.
    @Test
    void flagsAFlightFasterThanTheFlySpeed() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        mover.flySpeed = 0.1F;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // The player flies east through a stone wall, as with no clip, without the server's NO_CLIP. Flagged.
    @Test
    void flagsAFlightThroughAWall() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 1; y < 6; y++) {
            this.put(this.feet.add(1, y, 0));
        }
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 20; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // A flight start that claims a move of 3 blocks east and up, with that velocity, and a stop in the next tick that carries the velocity on. Flagged.
    @Test
    void flagsTheVelocityOfAFlightStartCarriedPastItsStop() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        List<String> flags = this.flagsWhile(() -> {
            mover.velocity = new Vec3(3, 3, 0);
            mover.feet = mover.feet.add(mover.velocity);
            PlayerAuthInputPacket start = mover.input(PlayerAuthInputData.START_FLYING, PlayerAuthInputData.JUMP_DOWN);
            this.send(start);
            PlayerAuthInputPacket stop = mover.fall();
            stop.getInputData().addAll(List.of(PlayerAuthInputData.STOP_FLYING, PlayerAuthInputData.JUMP_DOWN));
            this.send(stop);
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // In an input Boar does not predict, the first after a dimension change, the client claims a move of 3 blocks east with that velocity, and carries the
    // velocity into the next input, which Boar predicts. Boar takes the claimed velocity only up to half a block, so the next input is flagged.
    @Test
    void flagsAVelocityClaimedInAnExemptInputAndCarriedOn() throws Exception {
        this.stand(GameType.SURVIVAL);
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.sinceLoadingScreen = 0);
            Vec3 exempt = new Vec3(this.feet.getX() + 3.5F, 1, this.feet.getZ() + 0.5F);
            this.send(this.at(exempt, new Vec3(3, -0.0784F, 0)));
            onLoop(this.session, () -> this.player.sinceLoadingScreen = 10);
            this.send(this.at(exempt.add(3, 0, 0), new Vec3(3 * 0.546F, -0.0784F, 0)));
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // ---- mitigations off ----

    // With mitigations off a player who may not fly claims a velocity of 1 block east on the floor, and moves by it each tick. Boar takes the claimed velocity only up to its own, so the moves are flagged, and Boar's velocity stays its own.
    @Test
    void flagsAClaimedVelocityCarriedOnWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = this.standing();
            this.send(this.at(feet, new Vec3(1, -0.0784F, 0)));
            for (int i = 0; i < 6; i++) {
                feet = feet.add(1, 0, 0);
                this.send(this.at(feet, new Vec3(1, -0.0784F, 0)));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.x) < 0.5F);
        this.assertNothingFailed();
    }

    // With mitigations off a player standing on the floor claims a fall of 12 in an input Boar checks, where the position passes. Boar takes the claimed velocity only within the acceptance threshold of its own, so the next tick does not fall 12.
    @Test
    void capsAFallClaimedInACheckedInputWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        this.send(this.at(this.standing(), new Vec3(0, -12, 0)));
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) > -1);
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

    // The server puts stone here, and the client answers.
    private void put(Vector3i position) throws Exception {
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(0);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        this.server.send(update);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateBlockPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), 0) == this.stoneRuntimeId);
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

    // From the floor: a jump, then the second press of the jump key in the air starts the flight (FlyTriggerSystem::doIntentTick 1051a67d4), then 3 ticks up and 4 of hover.
    private Mover takeOff() throws Exception {
        return this.takeOff(new Mover(this.standing()));
    }

    private Mover takeOff(Mover mover) throws Exception {
        this.send(mover.jump());
        PlayerAuthInputPacket start = mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN);
        start.getInputData().add(PlayerAuthInputData.START_FLYING);
        this.send(start);
        for (int i = 0; i < 3; i++) {
            this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
        }
        for (int i = 0; i < 4; i++) {
            this.send(mover.fly(false, false));
        }
        return mover;
    }

    // The client's own movement of the player, in floats, as the client's systems do it. Each tick returns the input the client sends for it.
    private final class Mover {
        private Vec3 feet;
        private Vec3 velocity = new Vec3(0, -0.0784F, 0);
        private boolean onGround = true;
        private float flySpeed = 0.05F, verticalFlySpeed = 1.0F;
        private boolean creative;
        // The highest the feet go under the ceiling
        private float ceiling = Float.MAX_VALUE;

        private Mover(Vec3 feet) {
            this.feet = feet;
        }

        // A jump from the floor with no key held: the jump power as the Y velocity (MobJumpSystem), and a tick on the ground.
        private PlayerAuthInputPacket jump() {
            this.velocity = new Vec3(this.velocity.x, Math.max(0.42F, this.velocity.y), this.velocity.z);
            this.move();
            this.velocity = new Vec3(this.velocity.x * 0.546F, (this.velocity.y - 0.08F) * 0.98F, this.velocity.z * 0.546F);
            return this.input(PlayerAuthInputData.START_JUMPING, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN);
        }

        // A tick in the air, or on the floor, without flight and with no key held.
        private PlayerAuthInputPacket fall() {
            float friction = this.onGround ? 0.546F : 0.91F;
            this.move();
            this.velocity = new Vec3(this.velocity.x * friction, (this.velocity.y - 0.08F) * 0.98F, this.velocity.z * friction);
            return this.input();
        }

        // A tick of flight, facing east, with forward held or not, sprinting or not, and these keys.
        private PlayerAuthInputPacket fly(boolean forward, boolean sprint, PlayerAuthInputData... keys) {
            Set<PlayerAuthInputData> held = Set.of(keys);
            boolean up = held.contains(PlayerAuthInputData.WANT_UP), down = held.contains(PlayerAuthInputData.WANT_DOWN);
            // VerticalFlySpeedControlSystem::doFlySpeedControlSystem (105ab9608)
            float override = 1;
            float y = this.velocity.y;
            if (!forward) {
                override = this.creative ? 0.375F : 0.75F;
                if (this.creative && !up && !down) {
                    y *= 0.375F;
                }
            }
            if (up && down) {
                y = 0;
            } else {
                y += this.verticalFlySpeed * ((up ? 0.15F : 0) + (down ? -0.22F : 0));
            }
            // FlyingPlayerStuckOnGroundWorkaroundSystem::tickAutoLiftoff (105b5a978)
            if (this.onGround && y == 0) {
                y = Float.MIN_VALUE;
            }
            this.velocity = new Vec3(this.velocity.x, y, this.velocity.z);
            // MobMovementSpeed::tickPlayerFlyingSpeed (105b87178) and DefaultMoveSystems::horizontalMovement (105144790)
            float friction = this.onGround ? 0.6F : 1;
            if (forward) {
                this.velocity = this.velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F), this.flySpeed * (sprint ? 2 : 1), -90));
            }
            this.move();
            // MobMovementDrag::tickApplyPlayerFlyingVerticalDrag, then MobMovementFriction::tickNormalFriction<PlayerFlyingTravelComponent>
            float horizontal = friction * override * 0.91F;
            this.velocity = new Vec3(this.velocity.x * horizontal, this.velocity.y * 0.6F, this.velocity.z * horizontal);
            List<PlayerAuthInputData> data = new ArrayList<>(held);
            if (forward) {
                data.add(PlayerAuthInputData.UP);
            }
            if (sprint) {
                data.add(PlayerAuthInputData.SPRINTING);
                data.add(PlayerAuthInputData.SPRINT_DOWN);
            }
            PlayerAuthInputPacket input = this.input(data.toArray(PlayerAuthInputData[]::new));
            if (forward) {
                input.setMotion(Vector2f.from(0, 1));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
            }
            return input;
        }

        // The move of the velocity, stopped by the floor top at Y 1 and by the ceiling. A move that stays at the height keeps the player on the ground.
        private void move() {
            float dy = this.velocity.y;
            Vec3 moved = this.feet.add(this.velocity);
            boolean collided = false;
            if (moved.y < 1) {
                moved = new Vec3(moved.x, 1, moved.z);
                collided = true;
            } else if (moved.y > this.ceiling) {
                moved = new Vec3(moved.x, this.ceiling, moved.z);
                collided = true;
            }
            if (collided) {
                this.velocity = new Vec3(this.velocity.x, 0, this.velocity.z);
            }
            this.onGround = collided ? dy < 0 : this.onGround && Math.abs(dy) <= 1.0E-5F;
            this.feet = moved;
        }

        private PlayerAuthInputPacket input(PlayerAuthInputData... data) {
            PlayerAuthInputPacket input = BoarFlightTest.this.at(this.feet, this.velocity);
            input.getInputData().addAll(List.of(data));
            return input;
        }
    }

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
