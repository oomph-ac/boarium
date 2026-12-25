package ac.oomph.boarium.session;

import ac.boar.anticheat.Boar;
import ac.boar.anticheat.compensated.world.base.CompensatedWorld;
import ac.boar.anticheat.data.effect.Effect;
import ac.boar.anticheat.data.inventory.UnknownItem;
import ac.boar.anticheat.entity.component.ActorHeadInWaterFlagComponent;
import ac.boar.anticheat.entity.component.OnGroundFlagComponent;
import ac.boar.anticheat.entity.component.WasInWaterFlagComponent;
import ac.boar.anticheat.player.BoarPlayer;
import ac.boar.anticheat.prediction.vehicle.FollowerHistory;
import ac.boar.anticheat.prediction.vehicle.HorseJumpPhysics;
import ac.boar.anticheat.prediction.vehicle.PositionPassenger;
import ac.boar.anticheat.prediction.vehicle.PositionSet;
import ac.boar.anticheat.util.MathUtil;
import ac.boar.anticheat.util.geyser.BoarChunk;
import ac.boar.anticheat.util.math.Box;
import ac.boar.anticheat.util.math.Vec3;
import ac.boar.anticheat.util.reach.PositionInterpolator;
import ac.oomph.boarium.boar.TestBoar;
import ac.oomph.boarium.client.ClientLogin;
import ac.oomph.boarium.protocol.Definitions;
import ac.oomph.boarium.server.packet.Flush;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.GenericMath;
import org.cloudburstmc.math.TrigMath;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.cloudburstmc.protocol.bedrock.data.attribute.AttributeModifierData;
import org.cloudburstmc.protocol.bedrock.data.attribute.AttributeOperation;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.HeightMapDataType;
import org.cloudburstmc.protocol.bedrock.data.InputMode;
import org.cloudburstmc.protocol.bedrock.data.MovementEffectType;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.ServerboundLoadingScreenPacketType;
import org.cloudburstmc.protocol.bedrock.data.SubChunkData;
import org.cloudburstmc.protocol.bedrock.data.SubChunkRequestResult;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChangeDimensionPacket;
import org.cloudburstmc.protocol.bedrock.packet.CorrectPlayerMovePredictionPacket;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.InteractPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovementEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerActionPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundLoadingScreenPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetHealthPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SubChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAbilitiesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Flight. The player stands on a stone floor 3 chunks east of the spawn, with its feet at Y 1, and the server lets it fly or not.
class BoarFlightTest extends BoarSessionBase {
    private static final float EYES = 1.62001F;
    // The velocity after one push of a geyser from rest
    private static final Vec3 PUSHED = new Vec3(0, 0.2F, 0);
    private static final long PIG_RUNTIME_ID = 30;
    private static final long DOLPHIN_RUNTIME_ID = 40;
    private static final SimpleItemDefinition TRIDENT = new SimpleItemDefinition("minecraft:trident", 1556, false);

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

    // The player flies up. Then the server sets FLYING off in the base layer, with MAY_FLY still on, and the client answers: the client takes FLYING from the highest layer that sets it (LayeredAbilities, InheritFromVisitor 1047e76ec), so it stops flying. A cheat hovers on, which is flagged.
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

    // The player flies up. Then the server takes MAY_FLY away in a layer that does not set FLYING, and the client answers. The client keeps the last FLYING when no layer sets it (InheritFromVisitor 1047e76ec), so it flies on and hovers, which is not flagged.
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

    // The player flies up. Then the server sends a base layer with FLYING and MAY_FLY on and a commands layer, above it, with FLYING off. The client takes the highest layer (InheritFromVisitor 1047e76ec), so it stops flying, and a hover is flagged.
    @Test
    void flagsAHoverWhenAHigherLayerSetsFlyingOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        this.abilities(layer(AbilityLayer.Type.COMMANDS, Set.of(Ability.FLYING), Set.of(), 0.05F, 1.0F),
                base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                this.send(this.at(mover.feet, Vec3.ZERO));
            }
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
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
            this.send(mover.toggle(false, false, PlayerAuthInputData.JUMP_DOWN));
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

    // The player flies with the flight it started itself, and the server sends it to the Nether, 3 blocks over a stone floor. LocalPlayer::changeDimension does not change the abilities, so after the loading screen the client hovers and flies east. Not flagged.
    @Test
    void fliesOnAfterAChangeOfDimension() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        Vec3 target = this.standing().add(2, 3, 0);
        ChangeDimensionPacket change = new ChangeDimensionPacket();
        change.setDimension(1);
        change.setPosition(target.toVector3f());
        change.setLoadingScreenId(77);
        this.server.send(change);
        this.server.send(new Flush());
        this.answerLatencyAfter(ChangeDimensionPacket.class);
        awaitOnLoop(this.session, () -> this.player.pendingDimensionSwitches == 0);
        Vector3i at = target.toVector3i();
        for (int x = (at.getX() >> 4) - 1; x <= (at.getX() >> 4) + 1; x++) {
            for (int z = (at.getZ() >> 4) - 1; z <= (at.getZ() >> 4) + 1; z++) {
                LevelChunkPacket chunk = new LevelChunkPacket();
                chunk.setChunkX(x);
                chunk.setChunkZ(z);
                chunk.setDimension(1);
                chunk.setSubChunksLength(1);
                chunk.setData(stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
                this.server.send(chunk);
            }
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(LevelChunkPacket.class);
        mover.feet = target;
        mover.velocity = new Vec3(0, 0, 0);
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(this.at(target, Vec3.ZERO));
        }
        ServerboundLoadingScreenPacket end = new ServerboundLoadingScreenPacket();
        end.setType(ServerboundLoadingScreenPacketType.END_LOADING_SCREEN);
        end.setLoadingScreenId(77);
        this.client.session.get().sendPacket(end);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(false, false));
            }
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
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

    // The player flies east against blocks whose top is half a block over its feet, and steps up as on the ground (AutoStepFilterSystem 1050b49a0). In a level flight or on the way up it flies on, and in a flight that goes down it lands on them, which stops the flight in survival. The input that stops the flight still moves as a flight. Not flagged.
    @ParameterizedTest
    @ValueSource(strings = {"level", "up", "down", "stop"})
    void stepsUpInAFlight(String how) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = 1; x < 5; x++) {
            this.put(this.feet.add(x, 0, 0));
        }
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
        int edge = this.feet.getX() + 1;
        Vec3 start = new Vec3(edge - 0.34F, 1.5F, this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> x + 0.3F > edge ? 2 : 1;
        boolean flies = how.equals("level") || how.equals("up");
        List<String> flags = this.flagsWhile(() -> {
            this.send(switch (how) {
                case "up" -> mover.fly(true, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMP_DOWN);
                case "down" -> mover.fly(true, false, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.SNEAK_DOWN);
                case "stop" -> mover.toggle(false, true);
                default -> mover.fly(true, false);
            });
            assertEquals(2, mover.feet.y);
            for (int i = 0; i < 10; i++) {
                this.send(mover.step(flies, flies, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(flies, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // As above, but the top of the block is 0.6 over the feet, more than the client steps up. Flagged.
    @Test
    void flagsAStepOfMoreThanTheClientsHeightInAFlight() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(1, 0, 0));
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
        int edge = this.feet.getX() + 1;
        Vec3 start = new Vec3(edge - 0.34F, 1.4F, this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> x + 0.3F > edge ? 2 : 1;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.fly(true, false));
            return null;
        });
        assertEquals(2, mover.feet.y);
        assertFalse(flags.isEmpty());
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

    // In an input Boar does not predict the client claims a move of 3 blocks east with that velocity, and carries the velocity into the next input, which Boar predicts. Boar takes the claimed velocity only up to half a block, so the next input is flagged.
    @Test
    void flagsAVelocityClaimedInAnExemptInputAndCarriedOn() throws Exception {
        this.stand(GameType.SURVIVAL);
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            Vec3 exempt = new Vec3(this.feet.getX() + 3.5F, 1, this.feet.getZ() + 0.5F);
            this.send(this.at(exempt, new Vec3(3, -0.0784F, 0)));
            this.send(this.at(exempt.add(3, 0, 0), new Vec3(3 * 0.546F, -0.0784F, 0)));
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // ---- the tick of a toggle ----

    // A jump, then a flight start in the air with forward held: the vertical control of the start tick runs, but its travel is the air's (FlyTriggerSystem::doIntentTick 1051a67d4, doTravelTypeSensingSystem 105201618). Then a flight east. Not flagged.
    @Test
    void takesOffWithForwardInTheClientsOrder() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.jump());
            this.send(mover.toggle(true, true, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN));
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player walks east, jumps, and starts a flight in the air with no move key: the start tick's travel is the air's, and its friction takes the override of the vertical control (FrictionModifierOverrideComponent 0.75, MobMovementFriction::tickNormalFriction<Air> 105b738f4). Then it hovers. Not flagged.
    @Test
    void startsAFlightInTheAirWithMomentumAndNoMoveKey() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            this.send(mover.step(false, false, true, false, true));
            this.send(mover.step(false, false, true, false, false));
            this.send(mover.toggle(true, false));
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player jumps with an elytra, glides, and starts a flight going up in the input that stops the glide: that tick's travel is the air's, with the friction override of no move key. Then it flies east. Not flagged.
    @Test
    void startsAFlightFromAGlide() throws Exception {
        this.stand(GameType.SURVIVAL);
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.builder().definition(ELYTRA).count(1).build(), ItemData.AIR, ItemData.AIR));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        for (int i = 0; i < 5; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        for (int i = 0; i < 3; i++) {
            this.send(mover.glide());
        }
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.toggle(true, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN, PlayerAuthInputData.STOP_GLIDING));
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player glides, and the server changes its elytra. The client stops the glide by itself when it is gone or broken. A client that glides on then is corrected, but not when Boar does not know the item.
    @ParameterizedTest(name = "{0}, stops {1}")
    @CsvSource({"gone, true", "gone, false", "broken, true", "broken, false", "nearly broken, false", "unknown, false"})
    void glidesOnlyWithAnElytraThatIsNotBroken(String elytra, boolean stops) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
            for (int i = 0; i < 3; i++) {
                this.send(mover.glide());
            }
            this.wear(ItemData.AIR, elytra.equals("gone") ? ItemData.AIR : ItemData.builder().definition(ELYTRA).count(1).tag(NbtMap.builder().putInt("Damage", elytra.equals("broken") ? 431 : 430).build()).build(), ItemData.AIR, ItemData.AIR);
            if (elytra.equals("unknown")) {
                onLoop(this.session, () -> {
                    this.player.compensatedInventory.armorContainer.set(1, UnknownItem.of(1));
                    return null;
                });
            }
            for (int i = 0; i < 3; i++) {
                this.send(!stops ? mover.glide() : i == 0 ? mover.step(false, false, false, false, false, PlayerAuthInputData.STOP_GLIDING) : mover.fall());
            }
            return null;
        });
        assertEquals(stops || elytra.equals("nearly broken") || elytra.equals("unknown"), flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // The server gives a falling player the GLIDING flag. With an elytra on it glides, though its client names no START_GLIDING. Without one the client stops the glide in its next input, before the move (measured on a real client).
    @ParameterizedTest(name = "elytra {0}")
    @ValueSource(booleans = {true, false})
    void glidesWhenTheServerSaysSoOnlyWithAnElytra(boolean elytra) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (elytra) {
            this.elytra();
        }
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.GLIDING);
            for (int i = 0; i < 6; i++) {
                this.send(elytra ? mover.glide() : i == 0 ? mover.step(false, false, false, false, false, PlayerAuthInputData.STOP_GLIDING) : mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player flies east, then stops with forward held: the stop tick's travel is still the flight's, without the vertical control. Then it falls east. Not flagged.
    @Test
    void stopsWithForwardInTheClientsOrder() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(true, false));
            }
            this.send(mover.toggle(false, true, PlayerAuthInputData.JUMP_DOWN));
            for (int i = 0; i < 12; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The flight starts on the floor with the jump key: the start tick's travel is the ground's, so the jump (which reads the movement's flight, JumpInputSystemImpl::doJumpInputSystem 104a9f658) lifts the player after the vertical control. Then 3 ticks up and 4 of hover. Not flagged.
    @Test
    void startsAFlightOnTheFloorWithAJump() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            PlayerAuthInputPacket start = mover.step(true, false, false, false, true, PlayerAuthInputData.WANT_UP);
            start.getInputData().add(PlayerAuthInputData.START_FLYING);
            this.send(start);
            for (int i = 0; i < 3; i++) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            }
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // In creative the player flies up, then stops with no key held: the stop tick has no vertical control, so neither the 0.375 on Y nor the friction override. Then it falls. Not flagged.
    @Test
    void stopsACreativeFlightInTheClientsOrder() throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        mover.creative = true;
        this.takeOff(mover);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            }
            this.send(mover.toggle(false, false, PlayerAuthInputData.JUMP_DOWN));
            for (int i = 0; i < 16; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A start and a stop in one input of a player who may fly: the client takes the start (FlyTriggerSystem::doActionTick 1051a6934), and flies on. Not flagged.
    @Test
    void takesTheStartOfAnInputThatAlsoStops() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.jump());
            PlayerAuthInputPacket both = mover.toggle(true, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN);
            both.getInputData().add(PlayerAuthInputData.STOP_FLYING);
            this.send(both);
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(true, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // ---- rides ----

    // The flying player gets a static seat: LocalPlayer::startRiding (1037c1f20) stops the flight of any ride.
    @Test
    void stopsTheFlightOnAStaticSeat() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        this.seat(mover.feet);
        runLinks(this.session, this.player);
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // The server links the flying player to a boat it has just removed, so the client rides nothing and flies on.
    @Test
    void keepsTheFlightOnALinkToAVehicleTheClientDoesNotHave() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(mover.feet.toVector3f());
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
        runLinks(this.session, this.player);
        assertEquals(true, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // The server links the flying player to a boat it has just removed, and then sends the boat again. The client rides it once it has it (LocalPlayer::startRiding 1037c1f20), which stops the flight.
    @Test
    void stopsTheFlightWhenTheVehicleOfALinkArrives() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(mover.feet.toVector3f());
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
        this.server.send(remove);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
        AddEntityPacket again = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        again.setPosition(mover.feet.toVector3f());
        this.server.send(again);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
        assertEquals(true, onLoop(this.session, () -> this.player.abilities.isFlying()));
        runLinks(this.session, this.player);
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // A flight that starts in water with sneak and both vertical keys held: they cancel out, and then the water pulls the player down.
    @Test
    void sinksInTheTickThatStartsAFlightInWater() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y <= 2; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        for (int i = 0; i < 4; i++) {
            this.send(this.at(this.standing(), Vec3.ZERO));
        }
        PlayerAuthInputPacket input = this.at(this.standing(), Vec3.ZERO);
        input.getInputData().addAll(Set.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.START_FLYING));
        this.send(input);
        assertEquals(-0.04F, onLoop(this.session, () -> this.player.beforeCollision.y), 1.0E-6F);
    }

    // A player who may fly sits in a boat and sends a flight start. The client starts no flight while it rides, so Boar keeps the start from the server.
    @Test
    void refusesAFlightStartInABoat() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        this.mountABoat(Vector3f.from(this.standing().x, 1, this.standing().z));
        PlayerAuthInputPacket start = this.at(this.standing(), Vec3.ZERO);
        start.getInputData().addAll(Set.of(PlayerAuthInputData.START_FLYING, PlayerAuthInputData.JUMP_DOWN));
        PlayerAuthInputPacket sent = this.send(start);
        assertTrue(!sent.getInputData().contains(PlayerAuthInputData.START_FLYING));
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // As above, on a static seat.
    @Test
    void refusesAFlightStartOnAStaticSeat() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        this.seat(this.standing());
        PlayerAuthInputPacket start = this.at(this.standing(), Vec3.ZERO);
        start.getInputData().addAll(Set.of(PlayerAuthInputData.START_FLYING, PlayerAuthInputData.JUMP_DOWN));
        PlayerAuthInputPacket sent = this.send(start);
        assertTrue(!sent.getInputData().contains(PlayerAuthInputData.START_FLYING));
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // With mitigations off a flight start on a static seat reaches the server, but Boar takes no flight. The server takes the seat away and puts the player 3 blocks up, where it hovers: that is reported, and Boar sends no correction.
    @Test
    void reportsAHoverAfterAFlightStartOnAStaticSeatWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        this.seat(this.standing());
        PlayerAuthInputPacket start = this.at(this.standing(), Vec3.ZERO);
        start.getInputData().addAll(Set.of(PlayerAuthInputData.START_FLYING, PlayerAuthInputData.JUMP_DOWN));
        PlayerAuthInputPacket sent = this.send(start);
        Vec3 up = this.standing().add(0, 3, 0);
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(-SEAT_RUNTIME_ID);
        this.server.send(remove);
        this.teleport(up);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(this.at(up, Vec3.ZERO));
            }
            return null;
        });
        assertTrue(sent.getInputData().contains(PlayerAuthInputData.START_FLYING));
        assertTrue(!flags.isEmpty(), flags.toString());
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // ---- jumps ----

    // The player jumps on the spot and lands. Honey right under the feet, or under the carpet the player stands on, keeps 0.6 of the jump and of the Jump Boost (MobJumpFromGroundSystemImpl::mobJumpFromGround 104af3bd0). Not flagged.
    @ParameterizedTest(name = "on {0} with {1} on it, its top at Y {3}, Jump Boost {2}")
    @CsvSource({"honey_block,air,0,1", "honey_block,air,2,1", "honey_block,air,0,7", "honey_block,air,2,7", "honey_block,short_grass,2,1", "honey_block,white_carpet,0,1", "honey_block,white_carpet,2,1", "stone,white_carpet,2,1", "stone,honey_block,2,1"})
    void jumpsWithWhatHoneyKeepsOfTheJump(String under, String above, int boost, int floorY) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, floorY - 2, 0), this.table().defaultIndex("minecraft:" + under));
        if (!above.equals("air")) {
            this.put(this.feet.add(0, floorY - 1, 0), this.table().defaultIndex("minecraft:" + above));
        }
        if (boost > 0) {
            this.effect(8, boost - 1);
            awaitOnLoop(this.session, () -> this.player.getJumpBoostPower() > 0);
        }
        float top = switch (above) {
            case "white_carpet" -> 0.0625F;
            case "honey_block" -> 1;
            default -> 0;
        };
        Mover mover = new Mover(this.standing().add(0, floorY - 1 + top, 0));
        mover.floor = x -> floorY + top;
        mover.jumpPower = (under + above).contains("honey_block") ? (0.42F + 0.1F * boost) * 0.6F : 0.42F + 0.1F * boost;
        onLoop(this.session, () -> {
            this.player.setPos(mover.feet);
            return null;
        });
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.at(mover.feet, mover.velocity));
            }
            this.send(mover.jump());
            for (int i = 0; i < 18; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(floorY + top, mover.feet.y);
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A cheat stands on honey, claims its feet 0.00005 over it, which Boar accepts, and jumps as high as off stone. Flagged.
    @Test
    void flagsAFullJumpFromJustOverHoney() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:honey_block"));
        Mover mover = new Mover(this.standing().add(0, 5.0E-5F, 0));
        assertEquals(List.of(), this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.at(mover.feet, mover.velocity));
            }
            return null;
        }));
        assertFalse(this.flagsWhile(() -> this.send(mover.jump())).isEmpty());
        this.assertNothingFailed();
    }

    // ---- riptide ----

    // The player launches east from the ground with a Riptide I trident next to pigs, or toward them, so that the second input starts within reach of them. The client hits every pig that touches the box grown by 1 before it moves (SpinAttackSystem::_tickPostDamageNearbyMobs 104c912cc): each hit multiplies the velocity by -0.2, a knockback of that input included, and the spin ends. Not flagged, and the server gets the stop.
    @ParameterizedTest(name = "{0} pigs {1} away, {2}")
    @CsvSource({"1,1.5,predicted", "2,1.5,predicted", "1,3,predicted", "2,3,predicted", "1,3,launched in an exempt input", "1,3,knocked"})
    void takesTheHitsOfARiptideSpin(int pigs, float distance, String how) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int i = 0; i < pigs; i++) {
            this.entity(PIG_RUNTIME_ID + i, "minecraft:pig", this.standing().add(distance, 0, 0));
        }
        float kept = pigs == 1 ? -0.2F : 0.2F * 0.2F;
        Mover mover = new Mover(this.standing());
        List<PlayerAuthInputPacket> sent = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            this.arm(1);
            boolean exempt = how.startsWith("launched");
            onLoop(this.session, () -> this.player.lostStateInput = exempt);
            mover.velocity = mover.velocity.add(1.5F, 0.08F, 0);
            boolean atLaunch = distance == 1.5F;
            if (atLaunch) {
                mover.velocity = mover.velocity.multiply(kept);
            }
            sent.add(this.send(atLaunch ? spin(mover.fall(), PlayerAuthInputData.START_SPIN_ATTACK, PlayerAuthInputData.STOP_SPIN_ATTACK) : spin(mover.fall(), PlayerAuthInputData.START_SPIN_ATTACK)));
            if (!atLaunch) {
                if (how.equals("knocked")) {
                    this.knock(Vector3f.from(1, -2, 0));
                    mover.velocity = new Vec3(1, -2, 0);
                }
                mover.velocity = mover.velocity.multiply(kept);
                sent.add(this.send(spin(mover.fall(), PlayerAuthInputData.STOP_SPIN_ATTACK)));
            }
            for (int i = 0; i < 12; i++) {
                sent.add(this.send(mover.fall()));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(1, sent.stream().filter(input -> input.getInputData().contains(PlayerAuthInputData.STOP_SPIN_ATTACK)).count());
        assertEquals(false, onLoop(this.session, this::spins));
        this.assertNothingFailed();
    }

    // The player launches east along the ground with a Riptide I trident, and the client ends the spin in this input with this many hits, on some of the entities next to the player or none. Not flagged, whichever keys it holds: a hit multiplies the velocity by -0.2 before the keys and the jump add to it.
    @ParameterizedTest(name = "{2} hits on {1} {0} in input {3}, {4}")
    @CsvSource({"pig,1,1,4,sprint jump", "pig,1,1,6,back", "pig,1,0,6,back", "pig,3,2,4,sprint", "pig,3,1,4,none", "pig,6,6,4,sprint", "arrow,1,0,6,back", "boat,1,0,6,back"})
    void takesTheHitsTheClientHad(String entity, int count, int hits, int end, String keys) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean sprint = keys.startsWith("sprint");
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.arm(1);
            mover.velocity = mover.velocity.add(1.5F, 0.08F, 0);
            for (int i = 1; i <= end + 6; i++) {
                if (i == end) {
                    for (int id = 0; id < count; id++) {
                        this.entity(PIG_RUNTIME_ID + id, "minecraft:" + entity, mover.feet.add(0, 0, 0.6F));
                    }
                    for (int hit = 0; hit < hits; hit++) {
                        mover.velocity = mover.velocity.multiply(-0.2F);
                    }
                }
                PlayerAuthInputPacket input;
                if (keys.equals("back")) {
                    mover.velocity = mover.velocity.add(mover.onGround ? -0.098F : -0.0196F, 0, 0);
                    input = mover.fall();
                    input.setMotion(Vector2f.from(0, -1));
                    input.setRawMoveVector(Vector2f.from(0, -1));
                    input.setAnalogMoveVector(Vector2f.from(0, -1));
                    input.getInputData().add(PlayerAuthInputData.DOWN);
                } else {
                    input = mover.step(false, false, sprint, sprint, i == end && keys.endsWith("jump"));
                }
                if (i == 1) {
                    spin(input, PlayerAuthInputData.START_SPIN_ATTACK);
                    if (sprint) {
                        input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                    }
                }
                if (i == end) {
                    spin(input, PlayerAuthInputData.STOP_SPIN_ATTACK);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player launches up, and up again in its 12th input, which Boar predicts or not. The second launch starts the 20 inputs of a spin again, so a pig in the 25th input is a hit. Not flagged.
    @ParameterizedTest(name = "second launch in an exempt input: {0}")
    @ValueSource(booleans = {false, true})
    void countsTheTicksOfASecondLaunch(boolean exempt) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 1; i <= 28; i++) {
                boolean launch = i == 1 || i == 12, hit = i == 25;
                if (launch) {
                    this.arm(1);
                    mover.velocity = mover.velocity.add(0, i == 1 ? 1.58F : 1.5F, 0);
                }
                if (hit) {
                    this.entity(PIG_RUNTIME_ID, "minecraft:pig", mover.feet.add(0, 0, 0.6F));
                    mover.velocity = mover.velocity.multiply(-0.2F);
                }
                PlayerAuthInputPacket input = mover.fall();
                if (launch) {
                    spin(input, PlayerAuthInputData.START_SPIN_ATTACK);
                    input.setRotation(Vector3f.from(-90, -90, -90));
                }
                if (hit) {
                    spin(input, PlayerAuthInputData.STOP_SPIN_ATTACK);
                }
                boolean unpredicted = exempt && i == 12;
                onLoop(this.session, () -> this.player.lostStateInput = unpredicted);
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player launches with a Riptide I trident into a wall, along the ground, or up. The client ends the spin at the start of the input after the wall, of the 6th input on the ground, or of the 20th, and the server gets the stop. Without the stop Boar's spin ends in the same input, and a stop in the next two inputs reaches the server once. A pig out of reach is in the world.
    @ParameterizedTest(name = "{0}, with the stop {1}")
    @CsvSource({"wall,true", "wall,false", "ground,true", "ground,false", "air,true", "air,false"})
    void endsARiptideSpinInTheInputTheClientDoes(String where, boolean stops) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.entity(PIG_RUNTIME_ID, "minecraft:pig", this.standing().add(0, 0, 6));
        if (where.equals("wall")) {
            this.put(this.feet.add(2, 0, 0));
            this.put(this.feet.add(2, 1, 0));
        }
        int inputs = switch (where) {
            case "wall" -> 1;
            case "ground" -> 5;
            default -> 19;
        };
        Mover mover = new Mover(this.standing());
        List<Boolean> spinning = new ArrayList<>();
        List<Boolean> stopped = new ArrayList<>();
        List<Boolean> late = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            this.arm(1);
            for (int i = 0; i <= inputs; i++) {
                PlayerAuthInputPacket input;
                if (i > 0) {
                    input = mover.fall();
                } else if (where.equals("air")) {
                    mover.velocity = mover.velocity.add(0, 1.58F, 0);
                    input = mover.fall();
                    input.setRotation(Vector3f.from(-90, -90, -90));
                } else if (where.equals("ground")) {
                    mover.velocity = mover.velocity.add(1.5F, 0.08F, 0);
                    input = mover.fall();
                } else {
                    // The launch ends with the box at the wall 1.5 blocks from the player's centre.
                    float rise = mover.velocity.y + 0.08F;
                    mover.feet = mover.feet.add(1.2F, rise, 0);
                    mover.velocity = new Vec3(0, (rise - 0.08F) * 0.98F, 0);
                    mover.onGround = false;
                    input = mover.input(PlayerAuthInputData.HORIZONTAL_COLLISION);
                }
                if (i == 0) {
                    spin(input, PlayerAuthInputData.START_SPIN_ATTACK);
                }
                if (i == inputs && stops) {
                    spin(input, PlayerAuthInputData.STOP_SPIN_ATTACK);
                }
                stopped.add(this.send(input).getInputData().contains(PlayerAuthInputData.STOP_SPIN_ATTACK));
                spinning.add(onLoop(this.session, this::spins));
            }
            if (!stops) {
                for (int i = 0; i < 2; i++) {
                    late.add(this.send(spin(mover.fall(), PlayerAuthInputData.STOP_SPIN_ATTACK)).getInputData().contains(PlayerAuthInputData.STOP_SPIN_ATTACK));
                }
            }
            return null;
        });
        assertEquals(stops ? List.of() : List.of(true, false), late);
        List<Boolean> expectedSpinning = new ArrayList<>(Collections.nCopies(inputs, true));
        expectedSpinning.add(false);
        List<Boolean> expectedStopped = new ArrayList<>(Collections.nCopies(inputs, false));
        expectedStopped.add(stops);
        assertEquals(List.of(), flags);
        assertEquals(expectedSpinning, spinning);
        assertEquals(expectedStopped, stopped);
        this.assertNothingFailed();
    }

    // The player launches east with a Riptide I trident next to an entity that is no mob, and claims a hit on it. Flagged.
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"tnt", "falling_block", "ender_crystal"})
    void flagsARiptideHitOnAnEntityThatIsNoMob(String entity) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.entity(PIG_RUNTIME_ID, "minecraft:" + entity, this.standing().add(1.2F, 0, 0));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.arm(1);
            mover.velocity = mover.velocity.add(1.5F, 0.08F, 0).multiply(-0.2F);
            this.send(spin(mover.fall(), PlayerAuthInputData.START_SPIN_ATTACK, PlayerAuthInputData.STOP_SPIN_ATTACK));
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // Next to a pig a jumping player with no riptide trident claims the stop of a spin, and a rise turned into a fall of 0.2 of it. It claims no start, or a start the server gets, as mitigations are off, and answers with the spin's flag. Flagged.
    @ParameterizedTest(name = "with a start: {0}")
    @ValueSource(booleans = {false, true})
    void takesNoHitWithoutARiptideSpin(boolean starts) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(starts);
        this.entity(PIG_RUNTIME_ID, "minecraft:pig", this.standing().add(1.5F, 0, 0));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            if (starts) {
                this.send(spin(mover.fall(), PlayerAuthInputData.START_SPIN_ATTACK));
                SetEntityDataPacket data = new SetEntityDataPacket();
                data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                for (EntityFlag flag : List.of(EntityFlag.DAMAGE_NEARBY_MOBS, EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION)) {
                    data.getMetadata().setFlag(flag, true);
                }
                this.server.send(data);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityDataPacket.class);
                awaitOnLoop(this.session, this::spins);
            }
            this.send(mover.jump());
            mover.velocity = mover.velocity.multiply(-0.2F);
            this.send(spin(mover.fall(), PlayerAuthInputData.STOP_SPIN_ATTACK));
            return null;
        });
        assertTrue(!flags.isEmpty());
        this.assertNothingFailed();
    }

    // A start with no riptide trident does not reach the server, and neither does the stop after it.
    @Test
    void refusesARiptideStartWithNoTrident() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        Set<PlayerAuthInputData> start = this.send(spin(mover.fall(), PlayerAuthInputData.START_SPIN_ATTACK)).getInputData();
        Set<PlayerAuthInputData> stop = this.send(spin(mover.fall(), PlayerAuthInputData.STOP_SPIN_ATTACK)).getInputData();
        assertEquals(false, start.contains(PlayerAuthInputData.START_SPIN_ATTACK));
        assertEquals(false, stop.contains(PlayerAuthInputData.STOP_SPIN_ATTACK));
        this.assertNothingFailed();
    }

    private static PlayerAuthInputPacket spin(PlayerAuthInputPacket input, PlayerAuthInputData... data) {
        input.getInputData().addAll(List.of(data));
        return input;
    }

    private boolean spins() {
        return this.player.actorDataFlag.has(EntityFlag.DAMAGE_NEARBY_MOBS);
    }

    // Boar has seen the player release a trident of this Riptide level, so the next input can launch it.
    private void arm(int level) throws Exception {
        onLoop(this.session, () -> {
            this.player.riptideItem = ItemData.builder().definition(TRIDENT).count(1)
                    .tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, List.of(NbtMap.builder().putShort("id", (short) 30).putShort("lvl", (short) level).build())).build()).build();
            this.player.dirtyRiptide = true;
            return null;
        });
    }

    // The server puts this entity with its feet here, and the client answers.
    private void entity(long runtimeId, String identifier, Vec3 feet) throws Exception {
        AddEntityPacket entity = this.addEntity(runtimeId, -runtimeId, identifier);
        entity.setPosition(feet.toVector3f());
        this.server.send(entity);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(runtimeId) != null);
    }

    // The server knocks the player with this velocity, and the client answers.
    private void knock(Vector3f velocity) throws Exception {
        this.server.send(motion(velocity));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityMotionPacket.class);
        awaitOnLoop(this.session, () -> this.player.certainVelocity != null);
    }

    private static SetEntityMotionPacket motion(Vector3f velocity) {
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(velocity);
        return motion;
    }

    // ---- knock-back ----

    // The client moves with a knock-back this many inputs before it answers the batch it came in, as it does when its round of packets ends right behind it (NetworkSystem::runEvents 1052238c0). Boar applies the batch's last knock-back on that input, and none again with the answer. A latency packet of the server itself in the batch changes nothing. Not flagged.
    @ParameterizedTest(name = "{0} inputs early, {1} in the batch, mitigations {2}, a latency packet of the server {3}")
    @CsvSource({"1,1,on,false", "4,1,on,false", "1,2,on,false", "1,1,off,false", "1,1,on,true"})
    void takesAKnockBackBeforeItsAnswer(int early, int knocks, String mitigations, boolean serverLatency) throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(mitigations.equals("off"));
            return null;
        });
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            for (int i = 1; i <= knocks; i++) {
                this.server.send(motion(Vector3f.from(0.3F * i, 0.4F, 0)));
            }
            if (serverLatency) {
                NetworkStackLatencyPacket own = new NetworkStackLatencyPacket();
                own.setTimestamp(7_000_000);
                own.setFromServer(true);
                this.server.send(own);
            }
            this.server.send(new SetTimePacket());
            this.server.send(new Flush());
            List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetTimePacket.class);
            int before = latency.size() - (serverLatency ? 2 : 1);
            for (NetworkStackLatencyPacket earlier : latency.subList(0, before)) {
                this.answer(earlier);
            }
            mover.velocity = new Vec3(0.3F * knocks, 0.4F, 0);
            for (int i = 0; i < early; i++) {
                this.sendHolding(mover.fall());
            }
            for (NetworkStackLatencyPacket held : latency.subList(before, latency.size())) {
                this.answer(held);
            }
            for (int i = 0; i < 15; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(1, mover.feet.y);
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The same in a glide, with a velocity 0.0003 off Boar's, which Boar allows a glide (UncertainRunner.extraOffset). Not flagged.
    @Test
    void takesAKnockBackInAGlideBeforeItsAnswer() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
            this.server.send(motion(Vector3f.from(1, 0.4F, 0)));
            this.server.send(new Flush());
            List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityMotionPacket.class);
            for (NetworkStackLatencyPacket earlier : latency.subList(0, latency.size() - 1)) {
                this.answer(earlier);
            }
            mover.velocity = new Vec3(1, 0.4F, 0);
            PlayerAuthInputPacket input = mover.glide();
            mover.velocity = mover.velocity.add(3.0E-4F, 0, 0);
            input.setDelta(mover.velocity.toVector3f());
            this.sendHolding(input);
            this.answer(latency.getLast());
            for (int i = 0; i < 5; i++) {
                this.send(mover.glide());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Two batches with a knock-back wait for their answers, 0.3 and then 0.6. A move with neither of them, or with the second, which the client cannot have before the first, is flagged. Each answer still brings its own.
    @ParameterizedTest(name = "{0}")
    @ValueSource(floats = {0.45F, 0.6F})
    void flagsAVelocityThatIsNotTheOldestKnockBack(float claimed) throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Mover mover = new Mover(this.standing());
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        List<List<NetworkStackLatencyPacket>> latency = new ArrayList<>();
        for (float x : new float[]{0.3F, 0.6F}) {
            this.server.send(motion(Vector3f.from(x, 0.4F, 0)));
            this.server.send(new Flush());
            latency.add(this.latencyAfter(SetEntityMotionPacket.class));
        }
        // The batches from before the knock-backs
        while (latency.getFirst().size() > 1) {
            this.answer(latency.getFirst().removeFirst());
        }
        mover.velocity = new Vec3(claimed, 0.4F, 0);
        List<String> flags = this.flagsWhile(() -> {
            this.sendHolding(mover.fall());
            return null;
        });
        assertEquals(1, flags.size(), flags.toString());

        for (int batch = 0; batch < 2; batch++) {
            for (NetworkStackLatencyPacket packet : latency.get(batch)) {
                this.answer(packet);
            }
            float x = batch == 0 ? 0.3F : 0.6F;
            awaitOnLoop(this.session, () -> this.player.certainVelocity != null && this.player.certainVelocity.getVelocity().x == x);
        }
        this.assertNothingFailed();
    }

    // ---- climbs ----

    // The player climbs a vine, by walking into the wall behind it or with the jump held, and the server knocks it 0.4 up. The wall sets the velocity to 0.2 after the move, so the knock-back moves the player for one tick (MobMovementClimb::tickAutoClimbingMob 105b3bc3c). The jump sets it to 0.2 before the move, so the knock-back is lost, also with water in the vine or lava beside it (MobJumpSystem::doMobJumpSystem 104af4e4c). Not flagged.
    @ParameterizedTest(name = "jump {0}, {1}")
    @CsvSource({"false,air,0.4", "true,air,0.2", "true,water,0.2", "true,lava,0.2"})
    void takesAKnockBackOnAVine(boolean jump, String medium, float knocked) throws Exception {
        assertEquals(List.of(), this.climbsAVine(jump, medium, 0.4F, knocked));
        this.assertNothingFailed();
    }

    // The player climbs a vine by walking into the wall behind it, and goes on up when the server knocks it 0.4 down. Flagged.
    @Test
    void flagsAClimbThatIgnoresAKnockBack() throws Exception {
        assertFalse(this.climbsAVine(false, "air", -0.4F, 0.2F).isEmpty());
        this.assertNothingFailed();
    }

    // The player climbs a vine, plain, flooded or beside lava, 0.2 in each input, but 0 in the first when it walks into the wall. Before the 6th input the server knocks it by knock, and that input moves it by knocked. Returns the flags.
    private List<String> climbsAVine(boolean jump, String medium, float knock, float knocked) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, 2, 0));
        for (int y = 3; y < 8; y++) {
            this.put(this.feet.add(1, y, 0));
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
            if (medium.equals("water")) {
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"), 1);
            }
        }
        for (int y = 3; medium.equals("lava") && y < 11; y++) {
            this.put(this.feet.add(0, y, 1), this.table().defaultIndex("minecraft:lava"));
        }
        Vec3 start = this.standing().add(0.2F, 3, medium.equals("lava") ? 0.3F : 0);
        this.teleport(start);
        return this.flagsWhile(() -> {
            Vec3 feet = start;
            for (int i = 0; i < 8; i++) {
                if (i == 5) {
                    this.knock(Vector3f.from(0, knock, 0));
                }
                feet = feet.add(0, i == 5 ? knocked : jump || i > 0 ? 0.2F : 0, 0);
                this.send(this.climb(feet, jump));
            }
            return null;
        });
    }

    // The player holds the jump in the input that takes a teleport into a vine, and then lets go. The client runs the jump in that input but not the move, so the climb's 0.2 moves the player in the next one. Not flagged.
    @Test
    void climbsAfterATeleportIntoAVineWithTheJumpHeld() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 3; y < 6; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
        }
        Vec3 start = this.standing().add(0, 3, 0);
        this.teleport(start, PlayerAuthInputData.JUMPING);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float rise = 0.2F;
            for (int i = 0; i < 4; i++) {
                feet = feet.add(0, rise, 0);
                rise = (rise - 0.08F) * 0.98F;
                this.send(this.at(feet, new Vec3(0, rise, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player flies up with the jump held, also in the input that takes a teleport into a vine. A flying player does not climb, so it flies on from rest. Not flagged.
    @Test
    void fliesOnAfterATeleportIntoAVineWithTheJumpHeld() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 3; y < 6; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
        }
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        mover.feet = this.standing().add(0, 3, 0);
        mover.velocity = Vec3.ZERO;
        this.teleport(mover.feet, PlayerAuthInputData.JUMPING, PlayerAuthInputData.WANT_UP);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player sinks in powder snow in leather boots, and the server knocks it 0.4 down. It can climb there, so the fall is limited to 0.2 a tick (DefaultMoveSystems::doDefaultMoveSystems 105144964), which the snow makes 1.5 times as much. Not flagged.
    @Test
    void limitsTheFallInPowderSnowInLeatherBoots() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearLeatherBoots();
        for (int y = 0; y < 6; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:powder_snow"));
        }
        Vec3 start = this.standing().add(0, 4.9F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            float fall = -0.08F * 0.98F;
            Vec3 feet = start;
            for (int i = 0; i < 5; i++) {
                if (i == 1) {
                    this.knock(Vector3f.from(0, -0.4F, 0));
                }
                feet = feet.add(0, i == 0 ? 0 : (i == 1 ? -0.2F : fall) * 1.5F, 0);
                this.send(this.at(feet, new Vec3(0, fall, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player climbs a vine over powder snow in leather boots with the jump and the sneak held. The sneak through powder snow sets the velocity to -0.15 before the jump sets it to 0.2, so the player rises.
    @Test
    void climbsAVineOverPowderSnowWhileSneaking() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearLeatherBoots();
        this.put(this.feet.add(0, 2, 0), this.table().defaultIndex("minecraft:powder_snow"));
        for (int y = 3; y < 6; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
        }
        Vec3 start = this.standing().add(0, 3, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 1; i <= 4; i++) {
                PlayerAuthInputPacket input = this.at(start.add(0, i * 0.2F, 0), new Vec3(0, (0.2F - 0.08F) * 0.98F, 0));
                input.getInputData().addAll(List.of(PlayerAuthInputData.JUMPING, PlayerAuthInputData.SNEAKING));
                if (i == 1) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player holds the jump in the middle of a scaffolding column. It rises 0.15 in each input, and with the sneak held too it sinks 0.15 (ScaffoldingActionSystemImpl::doScaffoldingActionSystem 104bf508c). Boar flags only a rise with the sneak held.
    @ParameterizedTest(name = "sneak {0}, moves {1}")
    @CsvSource({"false,0.15,false", "true,-0.15,false", "true,0.15,true"})
    void movesInScaffoldingWithTheJumpHeld(boolean sneak, float move, boolean flagged) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:scaffolding"));
        }
        Vec3 start = this.standing().add(0, 3.3F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            for (int i = 0; i < 5; i++) {
                feet = feet.add(0, move, 0);
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, move < 0 ? move * 0.98F : (move - 0.08F) * 0.98F, 0));
                input.getInputData().add(PlayerAuthInputData.JUMPING);
                if (sneak) {
                    input.getInputData().add(PlayerAuthInputData.SNEAKING);
                    input.getInputData().add(PlayerAuthInputData.WANT_DOWN);
                    if (i == 0) {
                        input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                    }
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(flagged, !flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // The player holds the jump or the sneak in a column of scaffolding, and a teleport puts it in the air beside it. The keys of the input that takes the teleport still work in the scaffolding, and that input has no move, so they move the player in the next one. From then on the player is out of the scaffolding, whether it holds the key or not. Not flagged.
    @ParameterizedTest(name = "{0}, in the teleport''s input {1}, after it {2}")
    @CsvSource({"JUMPING,true,true", "JUMPING,true,false", "JUMPING,false,true", "SNEAKING,true,true", "SNEAKING,true,false", "SNEAKING,false,true"})
    void isOutOfTheScaffoldingAfterATeleport(PlayerAuthInputData key, boolean held, boolean after) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:scaffolding"));
        }
        Vec3 inside = this.standing().add(0, 3.3F, 0);
        this.teleport(inside);
        this.send(this.at(inside, new Vec3(0, -0.0784F, 0)));
        Vec3 start = this.standing().add(2, 3, 0);
        this.teleport(start, held ? new PlayerAuthInputData[]{key} : new PlayerAuthInputData[0]);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = !held ? 0 : key == PlayerAuthInputData.JUMPING ? 0.15F : -0.15F;
            for (int i = 0; i < 6; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = (velocity - 0.08F) * 0.98F;
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, velocity, 0));
                if (after) {
                    input.getInputData().add(key);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A flying player holds the sneak in a column of scaffolding. It goes down at 0.15, as without a flight, and not at the speed of the flight. Not flagged.
    @Test
    void fliesDownThroughScaffoldingWithTheSneakHeld() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:scaffolding"));
        }
        Vec3 start = this.standing().add(0, 6.3F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 1; i < 12; i++) {
                PlayerAuthInputPacket input = this.at(start.add(0, -0.15F * i, 0), new Vec3(0, -0.15F * 0.6F, 0));
                input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.WANT_DOWN));
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player stands on a pile of scaffolding, or of powder snow in leather boots, and holds the key of its input mode to go down: 0.15 in each input until its feet are in the last block (ScaffoldingActionSystemImpl::doScaffoldingActionSystem 104bf508c). In scaffolding it has no gravity then. Powder snow makes each move 1.5 times as much. Not flagged.
    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource({"minecraft:scaffolding,MOUSE", "minecraft:scaffolding,TOUCH", "minecraft:scaffolding,GAMEPAD", "minecraft:powder_snow,MOUSE", "minecraft:powder_snow,TOUCH", "minecraft:powder_snow,GAMEPAD"})
    void goesDownWithTheKeyOfItsInputMode(String block, InputMode mode) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearLeatherBoots();
        for (int y = 0; y < 3; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(block));
        }
        Set<PlayerAuthInputData> keys = switch (mode) {
            case TOUCH -> Set.of(PlayerAuthInputData.DESCEND_BLOCK);
            case GAMEPAD -> Set.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.SNEAK_TOGGLE_DOWN, PlayerAuthInputData.WANT_DOWN);
            default -> Set.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.WANT_DOWN);
        };
        boolean snow = block.equals("minecraft:powder_snow");
        float floor = this.feet.getY(), top = floor + 3;
        this.teleport(this.standing().add(0, 3, 0));
        List<String> flags = this.flagsWhile(() -> {
            float y = top, velocity = 0;
            for (int i = 0; i < 26; i++) {
                boolean held = i > 1, down = held && y >= floor + 1;
                velocity = down ? -0.15F : velocity;
                float to = y + velocity * (snow && y < top ? 1.5F : 1);
                boolean stopped = !held || to < floor;
                to = !held ? top : Math.max(to, floor);
                velocity = stopped || snow && y < top ? 0 : velocity;
                velocity = (down && !snow ? velocity : velocity - 0.08F) * 0.98F;
                y = to;
                PlayerAuthInputPacket input = this.at(new Vec3(this.standing().x, y, this.standing().z), new Vec3(0, velocity, 0));
                input.setInputMode(mode);
                if (held) {
                    input.getInputData().addAll(keys);
                }
                if (i == 2 && mode != InputMode.TOUCH) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            assertEquals(floor, y, 1.0E-5F);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player holds the jump in a column of scaffolding until it is over the top, lands on it and goes down again with the sneak held. The steps of 0.15 add up to a height just under a block's top, where its feet are still in the block below. Not flagged.
    @ParameterizedTest(name = "{1} blocks from Y {0}")
    @CsvSource({"1,9", "255,3", "300,3"})
    void goesUpAndDownAColumnOfScaffolding(int bottom, int height) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < height; y++) {
            this.put(Vector3i.from(this.feet.getX(), bottom + y, this.feet.getZ()), this.table().defaultIndex("minecraft:scaffolding"));
        }
        this.put(Vector3i.from(this.feet.getX(), bottom - 1, this.feet.getZ()), this.stoneRuntimeId);
        int top = bottom + height;
        // The player falls to the floor, since at Y 1 a teleport to the floor leaves the box one float step in it.
        Vec3 floor = new Vec3(this.standing().x, bottom, this.standing().z);
        this.teleport(floor.add(0, 0.05F, 0));
        this.send(this.at(floor.add(0, 0.05F, 0), new Vec3(0, -0.0784F, 0)));
        this.send(this.at(floor, new Vec3(0, -0.0784F, 0)));
        List<String> flags = this.flagsWhile(() -> {
            float y = bottom, velocity = 0;
            boolean up = true, landed = false;
            for (int i = 0; i < height * 20; i++) {
                boolean in = Math.floor(y) < top, over = Math.floor(y - 1) >= bottom;
                boolean rises = up && in, sinks = landed && over;
                velocity = rises ? 0.15F : sinks ? -0.15F : velocity;
                // A scaffolding holds the box from 1e-6 under its top (ScaffoldingBlock::getCollisionShape 109d46560).
                int blockTop = Math.round(y);
                float under = !sinks && blockTop <= top && y >= blockTop - 1.0E-6F ? blockTop : bottom, to = Math.max(y + velocity, under);
                velocity = to == under ? 0 : velocity;
                velocity = (sinks ? velocity : velocity - 0.08F) * 0.98F;
                PlayerAuthInputPacket input = this.at(new Vec3(floor.x, to, floor.z), new Vec3(0, velocity, 0));
                if (up) {
                    input.getInputData().add(PlayerAuthInputData.JUMPING);
                } else if (landed) {
                    input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.WANT_DOWN));
                }
                this.send(input);
                up &= to < top;
                landed |= !up && to == top;
                y = to;
            }
            assertEquals(bottom, y, 1);
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player goes down through the top of two scaffoldings and lets go of the sneak in an exempt input. It lands on the lower one in the fourth exempt input, and walks east from it in the first input Boar predicts. Not flagged.
    @Test
    void landsOnScaffoldingAfterItLetsGoOfTheSneakInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        int scaffolding = this.table().defaultIndex("minecraft:scaffolding");
        for (int x = 0; x < 4; x++) {
            this.put(this.feet.add(x, 0, 0), scaffolding);
        }
        this.put(this.feet.add(0, 1, 0), scaffolding);
        Vec3 top = this.standing().add(0, 2, 0);
        this.teleport(top);
        Mover mover = new Mover(top.add(0, -0.3F, 0));
        mover.velocity = new Vec3(0, -0.15F * 0.98F, 0);
        mover.onGround = false;
        mover.floor = x -> 2;
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(top, new Vec3(0, -0.0784F, 0)));
            for (int i = 1; i <= 2; i++) {
                PlayerAuthInputPacket input = this.at(top.add(0, -0.15F * i, 0), mover.velocity);
                input.getInputData().add(PlayerAuthInputData.SNEAKING);
                if (i == 1) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            for (int i = 0; i < 14; i++) {
                boolean exempt = i < 4;
                onLoop(this.session, () -> this.player.lostStateInput = exempt);
                PlayerAuthInputPacket input = mover.step(false, false, i > 3, false, false);
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.STOP_SNEAKING);
                }
                this.send(input);
                assertEquals(i > 2, mover.onGround);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player jumps on a scaffolding and lands on it in exempt inputs, where Boar takes the feet from the claimed eyes, a float step under the top at Y 255. It jumps again in inputs that Boar predicts. Not flagged.
    @Test
    void jumpsOffScaffoldingItLandedOnInExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(Vector3i.from(this.feet.getX(), 254, this.feet.getZ()), this.table().defaultIndex("minecraft:scaffolding"));
        Vec3 top = new Vec3(this.standing().x, 255, this.standing().z);
        this.teleport(top.add(0, 0.05F, 0));
        this.send(this.at(top.add(0, 0.05F, 0), new Vec3(0, -0.0784F, 0)));
        this.send(this.at(top, new Vec3(0, -0.0784F, 0)));
        List<String> flags = this.flagsWhile(() -> {
            for (int jump = 0; jump < 2; jump++) {
                boolean exempt = jump == 0;
                float y = 255, velocity = 0.42F;
                for (int i = 0; i == 0 || y > 255; i++) {
                    float to = Math.max(y + velocity, 255);
                    velocity = ((to == 255 ? 0 : velocity) - 0.08F) * 0.98F;
                    PlayerAuthInputPacket input = this.at(new Vec3(top.x, to, top.z), new Vec3(0, velocity, 0));
                    if (i == 0) {
                        input.getInputData().addAll(List.of(PlayerAuthInputData.START_JUMPING, PlayerAuthInputData.JUMPING));
                    }
                    onLoop(this.session, () -> this.player.lostStateInput = exempt);
                    this.send(input);
                    y = to;
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player sneaks on scaffolding and stays on it: with air under it, and by touch or with a gamepad without the key that goes down. Not flagged.
    @ParameterizedTest(name = "{0}, with air under it: {1}")
    @CsvSource({"MOUSE,true", "TOUCH,false", "GAMEPAD,false"})
    void sneaksOnScaffoldingThatHoldsIt(InputMode mode, boolean overAir) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = overAir ? 2 : 0; y < 3; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:scaffolding"));
        }
        Vec3 top = this.standing().add(0, 3, 0);
        this.teleport(top);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                PlayerAuthInputPacket input = this.at(top, new Vec3(0, -0.0784F, 0));
                input.setInputMode(mode);
                input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.WANT_DOWN));
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player sneaks in powder snow without leather boots. The key does nothing there, so only gravity takes it down. Not flagged.
    @Test
    void sinksInPowderSnowWithoutLeatherBootsWhileSneaking() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 3; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:powder_snow"));
        }
        Vec3 start = this.standing().add(0, 2.5F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                PlayerAuthInputPacket input = this.at(start.add(0, i * -0.0784F * 1.5F, 0), new Vec3(0, -0.0784F, 0));
                input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.WANT_DOWN));
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player holds the jump key, or the button for up on a touch screen, in powder snow in leather boots: it goes up at 0.15, which the snow makes 1.5 times as much, and not at the 0.2 of a climb (MobJumpSystem::doMobJumpSystem 104af4e4c). Not flagged.
    @ParameterizedTest
    @EnumSource(value = PlayerAuthInputData.class, names = {"JUMPING", "ASCEND_BLOCK"})
    void goesUpInPowderSnowInLeatherBoots(PlayerAuthInputData key) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearLeatherBoots();
        for (int y = 0; y < 4; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:powder_snow"));
        }
        Vec3 start = this.standing().add(0, 1.3F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            for (int i = 0; i < 10; i++) {
                feet = feet.add(0, 0.15F * 1.5F, 0);
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, -0.0784F, 0));
                input.getInputData().add(key);
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player jumps with a sprint while it stands in a vine. The jump is a climb, so it rises 0.2 and gets no 0.2 push of a sprint jump.
    @Test
    void sprintJumpsInAVineAtItsFoot() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, 2, 0));
        this.put(this.feet.add(0, 3, 0), this.table().defaultIndex("minecraft:vine"));
        Vec3 start = this.standing().add(0, 3, 0);
        this.teleport(start);
        for (int i = 0; i < 3; i++) {
            this.send(this.at(start, new Vec3(0, -0.0784F, 0)));
        }
        List<String> flags = this.flagsWhile(() -> {
            float walk = MathUtil.getInputVector(new Vec3(0, 0, 0.98F), 0.1F * 1.3F, -90).x;
            PlayerAuthInputPacket input = this.at(start.add(walk, 0.2F, 0), new Vec3(walk * 0.6F * 0.91F, (0.2F - 0.08F) * 0.98F, 0));
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
            input.getInputData().addAll(List.of(PlayerAuthInputData.UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.START_JUMPING, PlayerAuthInputData.START_SPRINTING, PlayerAuthInputData.SPRINTING, PlayerAuthInputData.SPRINT_DOWN));
            this.send(input);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player lands on a floor at this Y and climbs a vine there, with the jump held or by walking into the wall behind it. It sends its eyes as the float Y + 1.62001, and that minus 1.62001 is one float step under Y 1 and Y 2, in the block below the vine, and one over Y 7. With unpredicted, Boar does not predict one input between the landing and the climb. Not flagged.
    @ParameterizedTest(name = "at Y {0}, jump {1}, mitigations off {2}, unpredicted {3}")
    @CsvSource({"1,false,false,false", "1,true,false,false", "1,true,true,false", "2,false,false,false", "2,true,false,false", "7,false,false,false", "7,true,false,false", "1,false,false,true", "2,true,false,true", "2,true,true,true"})
    void climbsAVineFromAFloor(int floor, boolean jump, boolean mitigationsOff, boolean unpredicted) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(mitigationsOff);
        int up = floor - this.feet.getY();
        this.put(this.feet.add(0, up - 1, 0));
        Vec3 landed = this.standing().add(0.2F, up, 0);
        Vec3 start = landed.add(0, 0.5F, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> floor;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                this.send(mover.fall());
            }
            for (int y = up; y < up + 3; y++) {
                this.put(this.feet.add(1, y, 0));
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
            }
            if (unpredicted) {
                onLoop(this.session, () -> this.player.lostStateInput = true);
                this.send(this.at(landed, new Vec3(0, -0.0784F, 0)));
                assertEquals((float) floor, onLoop(this.session, () -> this.player.stateVector.position.y));
            }
            Vec3 feet = landed;
            for (int i = 0; i < 6; i++) {
                feet = feet.add(0, jump || i > 0 ? 0.2F : 0, 0);
                this.send(this.climb(feet, jump));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // An input of a client that climbs a vine to these feet, with the jump held or by walking into the wall behind it
    private PlayerAuthInputPacket climb(Vec3 feet, boolean jump) {
        PlayerAuthInputPacket input = this.at(feet, new Vec3(0, jump ? (0.2F - 0.08F) * 0.98F : 0.2F, 0));
        if (jump) {
            input.getInputData().add(PlayerAuthInputData.JUMPING);
        } else {
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
            input.getInputData().addAll(List.of(PlayerAuthInputData.UP, PlayerAuthInputData.HORIZONTAL_COLLISION));
        }
        return input;
    }

    // ---- swimming ----

    // The player swims level in water, then looks 45 degrees up. The look moves the velocity 0.06 of the way to it, but only with a liquid block at the eyes. The water in kelp or seagrass is in the second block layer and does not count, so the client sets the velocity to 0 there (SwimControlSystemImpl::doSwimControl 104c7c5dc). Not flagged.
    @ParameterizedTest(name = "in {0}")
    @CsvSource({"minecraft:water,true", "minecraft:kelp,false", "minecraft:seagrass,false"})
    void swimsUpOnlyWithALiquidBlockAtTheEyes(String block, boolean rises) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 6; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(block));
            if (!rises) {
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"), 1);
            }
        }
        Vec3 start = this.standing().add(0, 2.2F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            this.swimLevel(start);
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 8; i++) {
                velocity = rises ? velocity + 0.06F * (MathUtil.getRotationVector(-45, -90).y - velocity) : 0;
                feet = feet.add(0, velocity, 0);
                velocity *= 0.8F;
                this.send(this.swim(feet, velocity, -45));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player swims up to the surface and holds its height there once its eyes are over the water. Then it gets stone over its head and looks 60 degrees up. The client stops the swim of a player that looks that far up over the water, but not where it has no room to stand (SwimTriggerSystem::doTick 104c7ca00), so it still holds its height. Not flagged.
    @Test
    void holdsItsHeightAtTheSurface() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 2; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        int surface = this.feet.getY() + 2;
        Vec3 start = this.standing().add(0, 1.2F, 0);
        List<String> flags = this.flagsWhile(() -> {
            this.swimLevel(this.standing());
            this.teleport(start);
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 16; i++) {
                float pitch = i < 12 ? -30 : -60;
                if (i == 12) {
                    this.put(this.feet.add(0, 3, 0));
                }
                velocity = feet.y + 0.4F < surface ? velocity + 0.06F * (MathUtil.getRotationVector(pitch, -90).y - velocity) : 0;
                feet = feet.add(0, velocity, 0);
                velocity *= 0.8F;
                this.send(this.swim(feet, velocity, pitch));
            }
            assertTrue(feet.y + 0.4F >= surface, "feet " + feet);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player crawls for 3 inputs in a vine and stands up with the jump held. While the swim amount goes back to 0 the jump does nothing, in or out of water (MobJumpSystem::doMobJumpSystem 104af4e4c), and then it climbs the vine. Not flagged.
    @Test
    void climbsOnlyOnceTheSwimAmountIsBackAtZero() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 4; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
        }
        Vec3 start = this.standing();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 4; i++) {
                PlayerAuthInputPacket input = this.at(start, new Vec3(0, -0.0784F, 0));
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_CRAWLING);
                } else if (i == 3) {
                    input.getInputData().add(PlayerAuthInputData.STOP_CRAWLING);
                }
                this.send(input);
            }
            // The swim amount grew by 0.1F in 3 of the inputs, and it falls by 0.1F in each input from here on.
            Vec3 feet = start;
            for (float swimAmount = 0.1F + 0.1F + 0.1F - 0.1F; feet.y < start.y + 0.7F; swimAmount -= 0.1F) {
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, -0.0784F, 0));
                input.getInputData().add(PlayerAuthInputData.JUMPING);
                if (swimAmount <= 0) {
                    feet = feet.add(0, 0.2F, 0);
                    input = this.climb(feet, true);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player crawls for 3 inputs on the floor, stands up and presses jump. The jump, also one asked with only START_JUMPING, does nothing while the swim amount goes back to 0, and the next jump is a normal one (MobJumpSystem::doMobJumpSystem 104af4e4c). Not flagged.
    @ParameterizedTest(name = "only START_JUMPING: {0}")
    @ValueSource(booleans = {false, true})
    void jumpsOnlyOnceTheSwimAmountIsBackAtZero(boolean startOnly) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        mover.floor = x -> this.feet.getY();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                PlayerAuthInputPacket input = mover.fall();
                switch (i) {
                    case 0 -> input.getInputData().add(PlayerAuthInputData.START_CRAWLING);
                    case 3 -> input.getInputData().add(PlayerAuthInputData.STOP_CRAWLING);
                    case 4 -> input.getInputData().addAll(startOnly ? List.of(PlayerAuthInputData.START_JUMPING) : List.of(PlayerAuthInputData.JUMPING, PlayerAuthInputData.START_JUMPING));
                }
                this.send(input);
            }
            assertEquals((float) this.feet.getY(), onLoop(this.session, () -> this.player.stateVector.position.y));
            this.send(mover.jump());
            assertTrue(onLoop(this.session, () -> this.player.stateVector.position.y) > this.feet.getY() + 0.4F);
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player rises in scaffolding with the jump held and starts to crawl there. The swim amount grows from the next input on, and then only the speed the player has takes it up, not the jump (MobJumpSystem::doMobJumpSystem 104af4e4c). Not flagged.
    @Test
    void doesNotRiseInScaffoldingOnceItCrawls() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:scaffolding"));
        }
        Vec3 start = this.standing().add(0, 3.3F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 7; i++) {
                velocity = i < 5 ? 0.15F : velocity;
                feet = feet.add(0, velocity, 0);
                velocity = (velocity - 0.08F) * 0.98F;
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, velocity, 0));
                input.getInputData().add(PlayerAuthInputData.JUMPING);
                if (i == 4) {
                    input.getInputData().add(PlayerAuthInputData.START_CRAWLING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player starts to swim and looks 45 degrees up at once. Its eyes go down from 1.62 over the feet to 0.4, half of the rest in each tick, and the look pulls it from the tick after they leave the kelp for the water below it (VanillaOffsetSystemUtil::_clientTick, SwimControlSystemImpl::doSwimControl 104c7c5dc). Not flagged.
    @Test
    void swimsUpOnceItsEyesAreInTheWater() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 2; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        this.put(this.feet.add(0, 2, 0), this.table().defaultIndex("minecraft:kelp"));
        this.put(this.feet.add(0, 2, 0), this.table().defaultIndex("minecraft:water"), 1);
        int kelp = this.feet.getY() + 2;
        Vec3 start = this.standing().add(0, 1.2F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            this.startSwimming(start);
            Vec3 feet = start;
            float velocity = 0, lowered = (1.62001F - 0.4F) * 0.5F, eyes = 1.62001F;
            int pulled = 0;
            for (int i = 0; i < 6; i++) {
                boolean inWater = feet.y + eyes < kelp;
                pulled += inWater ? 1 : 0;
                velocity = inWater ? velocity + 0.06F * (MathUtil.getRotationVector(-45, -90).y - velocity) : 0;
                feet = feet.add(0, velocity, 0);
                velocity *= 0.8F;
                this.send(this.swim(feet, velocity, -45));
                eyes = 1.62001F - lowered;
                lowered += (1.62001F - 0.4F - lowered) * 0.5F;
            }
            assertTrue(pulled > 0 && pulled < 6, "pulled " + pulled);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player starts to swim here, and the server makes its box 0.6 high.
    private void startSwimming(Vec3 feet) throws Exception {
        PlayerAuthInputPacket input = this.swim(feet, 0, 0);
        input.getInputData().add(PlayerAuthInputData.START_SWIMMING);
        this.send(input);
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        data.getMetadata().put(EntityDataTypes.HEIGHT, 0.6F);
        this.server.send(data);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(this.session, () -> this.player.aabbShape.boundingBox.maxY - this.player.aabbShape.boundingBox.minY < 0.7F);
    }

    // The player starts to swim here and swims level until its eyes are at the swimming height.
    private void swimLevel(Vec3 feet) throws Exception {
        this.startSwimming(feet);
        for (int i = 0; i < 13; i++) {
            this.send(this.swim(feet, 0, 0));
        }
    }

    // An input of a client that swims to these feet, with this look
    private PlayerAuthInputPacket swim(Vec3 feet, float velocity, float pitch) {
        PlayerAuthInputPacket input = this.at(feet, new Vec3(0, velocity, 0));
        input.setRotation(Vector3f.from(pitch, -90, -90));
        return input;
    }

    // ---- next to a dolphin ----

    // The player swims east with a dolphin beside it, in boots with this level of Depth Strider or without. The client finds the dolphin in this tick of the swim, and again 60 ticks later. The dolphin is gone in the tick after that, and the boost 60 ticks after the client last found it. Not flagged and not corrected.
    @ParameterizedTest(name = "Depth Strider {0}, found in tick {1}")
    @CsvSource({"0, 0", "0, 37", "1, 20", "3, 37"})
    void swimsFasterNextToADolphin(int depthStrider, int found) throws Exception {
        Swimmer swimmer = this.swimInALane(depthStrider);
        this.entity(DOLPHIN_RUNTIME_ID, "minecraft:dolphin", swimmer.feet.add(0, 0, 3));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i <= found + 60; i++) {
                this.moveEntity(DOLPHIN_RUNTIME_ID, swimmer.feet.add(0, 0, 3));
                this.send(swimmer.swim(i >= found));
            }
            this.removeDolphin();
            for (int i = 0; i < 70; i++) {
                this.send(swimmer.swim(i < 59));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The dolphin leaves with 3 blocks a tick. The client goes a third of the way each tick to where the dolphin was 100 ms ago, and finds it in the last tick it has it within 5 blocks. Not flagged and not corrected in the 60 ticks after it.
    @Test
    void swimsFasterNextToADolphinThatLeft() throws Exception {
        Swimmer swimmer = this.swimInALane(0);
        this.entity(DOLPHIN_RUNTIME_ID, "minecraft:dolphin", swimmer.feet.add(0, 0, 3));
        float[] places = {3, 3, 3, 3, 3, 6, 9, 12, 15};
        float shown = 3;
        List<Boolean> near = new ArrayList<>();
        for (int i = 0; i < places.length; i++) {
            shown += (places[Math.max(i - 2, 0)] - shown) / 3;
            near.add(shown < 5 + 0.3F);
        }
        int found = near.lastIndexOf(true);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < found + 70; i++) {
                if (i < places.length) {
                    this.moveEntity(DOLPHIN_RUNTIME_ID, swimmer.feet.add(0, 0, places[i]));
                    this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                }
                this.send(swimmer.swim(i >= found && i < found + 60));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server gives the swimming player a dolphin boost of 20 ticks, with no dolphin near it. Not flagged and not corrected.
    @Test
    void swimsFasterWithADolphinBoostOfTheServer() throws Exception {
        Swimmer swimmer = this.swimInALane(0);
        List<String> flags = this.flagsWhile(() -> {
            this.send(swimmer.swim(false));
            MovementEffectPacket boost = new MovementEffectPacket();
            boost.setEntityRuntimeId(FakeSpectrumServer.RUNTIME_ID);
            boost.setEffectType(MovementEffectType.DOLPHIN_BOOST);
            boost.setDuration(20);
            this.server.send(boost);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovementEffectPacket.class);
            for (int i = 0; i < 30; i++) {
                this.send(swimmer.swim(i < 20));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player claims the boost with no dolphin near it, 61 ticks after the dolphin left, or beside the dolphin without a swim. Corrected.
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"no dolphin", "a dolphin 8 blocks away", "61 ticks later", "no swim"})
    void correctsADolphinBoostTheClientCannotHave(String why) throws Exception {
        Swimmer swimmer = this.swimInALane(0);
        if (!why.equals("no dolphin")) {
            this.entity(DOLPHIN_RUNTIME_ID, "minecraft:dolphin", swimmer.feet.add(0, 0, why.startsWith("a dolphin") ? 8 : 3));
        }
        this.send(swimmer.swim(false));
        if (why.equals("61 ticks later")) {
            this.removeDolphin();
            for (int i = 0; i < 59; i++) {
                this.send(swimmer.swim(true));
            }
        } else if (why.equals("no swim")) {
            this.send(swimmer.swim(false, PlayerAuthInputData.STOP_SWIMMING));
            for (int i = 0; i < 3; i++) {
                this.send(swimmer.swim(false));
            }
        }
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        for (int i = 0; i < 3; i++) {
            this.send(swimmer.swim(true));
        }
        assertTrue(this.toClient().stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player swims east into lava. In the first tick that its box touches the lava it stops its swim, and moves on as in lava (measured on a real client). Not flagged and not corrected.
    @Test
    void stopsItsSwimInLava() throws Exception {
        Swimmer swimmer = this.swimInALane(0);
        swimmer.lava = GenericMath.floor(swimmer.feet.x) + 3;
        for (int x = 0; x < 6; x++) {
            for (int y = -1; y <= 2; y++) {
                this.put(Vector3f.from(swimmer.lava + x, swimmer.feet.y + y, swimmer.feet.z).toInt(), this.table().defaultIndex("minecraft:lava"));
            }
        }
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 40; i++) {
                this.send(swimmer.swim(false));
            }
            return null;
        });
        assertTrue(swimmer.feet.x > swimmer.lava);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player sinks in lava with its head in the water over it, and holds forward and the sprint. The client sends START_SWIMMING again and again, since its head is in water, moves as in lava also in that input, and stops the swim in the next one (measured on a real client). Not flagged and not corrected.
    @Test
    void startsNoSwimOutOfLava() throws Exception {
        Swimmer swimmer = this.swimInALane(0);
        for (int x = -1; x < 5; x++) {
            for (int y = 0; y < 2; y++) {
                for (int z = -1; z < 2; z++) {
                    this.put(this.feet.add(x, y, z), this.table().defaultIndex("minecraft:lava"));
                }
            }
        }
        this.size(0.6F, 1.8F);
        swimmer.feet = this.standing().add(0, 1.2F, 0);
        swimmer.lava = swimmer.feet.x - 1;
        swimmer.swims = false;
        this.teleport(swimmer.feet, PlayerAuthInputData.STOP_SWIMMING);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 4; i++) {
                this.send(swimmer.swim(false));
                this.send(swimmer.swim(false, PlayerAuthInputData.START_SWIMMING));
                this.send(swimmer.swim(false, PlayerAuthInputData.STOP_SPRINTING, PlayerAuthInputData.STOP_SWIMMING));
                swimmer.sprints = false;
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player swims east, in boots with this level of Depth Strider or without, and then swims on to its side or lets go of all keys. When its swim ends its client still sprints for that tick, and stops the sprint in the next one (SprintTriggerSystem::doIntentTick 104c98224 sees the swim of the tick before). Not flagged and not corrected, and the server hears of the stop when the client tells it.
    @ParameterizedTest(name = "Depth Strider {0}, to the side: {1}")
    @CsvSource({"0, false", "3, false", "0, true", "3, true"})
    void sprintsInTheTickThatEndsItsSwim(int depthStrider, boolean toTheSide) throws Exception {
        Swimmer swimmer = this.swimInALane(depthStrider);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(swimmer.swim(false));
            }
            for (int i = 0; toTheSide && i < 5; i++) {
                this.send(swimmer.driftEast(true));
            }
            assertFalse(this.send(swimmer.driftEast(toTheSide, PlayerAuthInputData.STOP_SWIMMING)).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
            swimmer.sprints = false;
            assertTrue(this.send(swimmer.driftEast(toTheSide, PlayerAuthInputData.STOP_SPRINTING)).getInputData().contains(PlayerAuthInputData.STOP_SPRINTING));
            for (int i = 0; i < 5; i++) {
                this.send(swimmer.driftEast(toTheSide));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server stops the sprint of the swimming player, which lets go of all keys then. So its client ends the swim without a sprint in that tick, and the water slows it by 0.8 (MobMovementDrag::tickApplyWaterDrag 105b65d64 reads the sprint flag). Not flagged and not corrected.
    @Test
    void endsItsSwimWithoutTheSprintThatTheServerStopped() throws Exception {
        Swimmer swimmer = this.swimInALane(0);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(swimmer.swim(false));
            }
            this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.SWIMMING);
            swimmer.sprints = false;
            this.send(swimmer.driftEast(false, PlayerAuthInputData.STOP_SWIMMING));
            for (int i = 0; i < 5; i++) {
                this.send(swimmer.driftEast(false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player starts to swim with its eyes this far over the upper edge of the water, and holds its left key, which pushes it east. With the room to sneak the client starts a swim only with its eyes in water (measured on a real client), and without a swim it does not sprint to its side. So with dry eyes the start does not reach the server, and the speed of a sprint gets a correction.
    @ParameterizedTest(name = "eyes {1} over water {0} deep")
    @CsvSource({"1, 0.62001, false", "2, -0.37999, true", "5, 0.0919, false", "5, -0.0246, true"})
    void startsToSwimOnlyWithItsEyesInWater(int depth, float eyes, boolean swims) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < depth; y++) {
                this.put(this.feet.add(x, y, 0), this.table().defaultIndex("minecraft:water"));
            }
        }
        Swimmer swimmer = new Swimmer(this.standing().add(0, depth + eyes - EYES, 0), 0);
        this.teleport(swimmer.feet);
        List<String> flags = this.flagsWhile(() -> {
            assertEquals(swims, this.send(swimmer.swim(false, PlayerAuthInputData.START_SWIMMING)).getInputData().contains(PlayerAuthInputData.START_SWIMMING));
            assertEquals(swims, onLoop(this.session, () -> this.player.actorDataFlag.has(EntityFlag.SWIMMING)));
            for (int i = 0; i < 12; i++) {
                this.send(swimmer.driftEast(true));
            }
            return null;
        });
        assertEquals(swims, flags.isEmpty(), flags.toString());
        assertEquals(swims, this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server teleports the player from under water to water 1 deep, where its first input holds the start of a swim.
    @Test
    void startsNoSwimInTheShallowWaterOfATeleport() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet, this.table().defaultIndex("minecraft:water"));
        for (int y = 0; y < 3; y++) {
            this.put(this.feet.add(4, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        Vec3 deep = this.standing().add(4, 0, 0);
        this.teleport(deep);
        this.send(this.at(deep, new Vec3(0, -0.005F, 0)));
        this.send(this.at(deep, new Vec3(0, -0.005F, 0)));
        this.teleport(this.standing(), PlayerAuthInputData.START_SWIMMING);
        assertFalse(onLoop(this.session, () -> this.player.actorDataFlag.has(EntityFlag.SWIMMING)));
        this.assertNothingFailed();
    }

    // A player that crawls in water starts to swim, in its crawl or in the input that ends it. The client crawls only without the room to sneak, which it has under the upper half of a slab. Without that room its eyes are low, and it also swims in water that does not reach them.
    @ParameterizedTest(name = "{0}, under {1}, stands up: {2}")
    @CsvSource({"water, the sky, false, false", "water, the sky, true, false", "water, an upper slab, false, false", "no water, a stone, false, false", "water, a stone, false, true", "the last of the water, a stone, false, true"})
    void startsToSwimInACrawlOnlyWithoutTheRoomToSneak(String floor, String ceiling, boolean standsUp, boolean swims) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (!floor.equals("no water")) {
            this.put(this.feet, this.water(floor.equals("water") ? 0 : 7));
        }
        if (ceiling.equals("a stone")) {
            this.size(0.6F, 0.6F);
            this.put(this.feet.add(0, 1, 0));
        } else if (ceiling.equals("an upper slab")) {
            int slab = this.table().defaultIndex("minecraft:oak_slab");
            this.put(this.feet.add(0, 1, 0), this.table().index("minecraft:oak_slab", this.table().states(slab).toBuilder().putString("minecraft:vertical_half", "top").build()));
        }
        for (int i = 0; i < 8; i++) {
            PlayerAuthInputPacket input = this.at(this.standing(), new Vec3(0, -0.005F, 0));
            if (i == 0) {
                input.getInputData().add(PlayerAuthInputData.START_CRAWLING);
            }
            this.send(input);
        }
        PlayerAuthInputPacket start = this.at(this.standing(), new Vec3(0, -0.005F, 0));
        start.getInputData().add(PlayerAuthInputData.START_SWIMMING);
        if (standsUp) {
            start.getInputData().add(PlayerAuthInputData.STOP_CRAWLING);
        }
        assertEquals(swims, this.send(start).getInputData().contains(PlayerAuthInputData.START_SWIMMING));
        assertEquals(swims, onLoop(this.session, () -> this.player.actorDataFlag.has(EntityFlag.SWIMMING)));
        this.assertNothingFailed();
    }

    // The player stands in water one block deep with a trapdoor in its feet, where it has no room to crawl
    @Test
    void startsNoSwimWithoutTheRoomToCrawl() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet, this.table().defaultIndex("minecraft:trapdoor"));
        this.put(this.feet, this.table().defaultIndex("minecraft:water"), 1);
        this.teleport(this.standing());
        PlayerAuthInputPacket start = this.at(this.standing(), new Vec3(0, -0.005F, 0));
        start.getInputData().add(PlayerAuthInputData.START_SWIMMING);
        assertFalse(this.send(start).getInputData().contains(PlayerAuthInputData.START_SWIMMING));
        assertFalse(onLoop(this.session, () -> this.player.actorDataFlag.has(EntityFlag.SWIMMING)));
        this.assertNothingFailed();
    }

    // A rider with its eyes over the water starts no swim, also under a ceiling
    @Test
    void startsNoSwimOnAVehicleUnderACeiling() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet, this.table().defaultIndex("minecraft:water"));
        this.put(this.feet.add(0, 1, 0));
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + 0.23F, 0));
        this.server.send(seat);
        this.mountAPig(this.standing());
        this.send(this.at(this.standing(), Vec3.ZERO));
        assertTrue(onLoop(this.session, this.player::isPassenger));
        PlayerAuthInputPacket start = this.at(this.standing(), Vec3.ZERO);
        start.getInputData().add(PlayerAuthInputData.START_SWIMMING);
        assertFalse(this.send(start).getInputData().contains(PlayerAuthInputData.START_SWIMMING));
        assertFalse(onLoop(this.session, () -> this.player.actorDataFlag.has(EntityFlag.SWIMMING)));
        this.assertNothingFailed();
    }

    // A player that crawls through a tunnel into water of this level starts to swim in the input after the one that reached the water, and is no longer slowed as in a crawl. The step is measured on a real client.
    @ParameterizedTest
    @ValueSource(ints = {0, 4, 7})
    void swimsOutOfACrawlThroughATunnel(int level) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.size(0.6F, 0.6F);
        for (int x = 0; x < 6; x++) {
            this.put(this.feet.add(x, 1, 0));
            if (x >= 2) {
                this.put(this.feet.add(x, 0, 0), this.water(level));
            }
        }
        this.assertDrives(() -> {
            Mover mover = new Mover(this.standing());
            PlayerAuthInputPacket crawl = mover.fall();
            crawl.getInputData().add(PlayerAuthInputData.START_CRAWLING);
            this.send(crawl);
            mover.slowdown = 0.3F;
            while (mover.feet.x + 0.3F <= this.feet.getX() + 2) {
                this.send(mover.step(false, false, true, false, false));
            }
            PlayerAuthInputPacket swim = mover.input();
            swim.setPosition(swim.getPosition().add(0.0549F, 0, 0));
            swim.setMotion(Vector2f.from(0, 1));
            swim.setRawMoveVector(Vector2f.from(0, 1));
            swim.setAnalogMoveVector(Vector2f.from(0, 1));
            swim.getInputData().addAll(Set.of(PlayerAuthInputData.UP, PlayerAuthInputData.START_SWIMMING, PlayerAuthInputData.STOP_CRAWLING));
            assertTrue(this.send(swim).getInputData().contains(PlayerAuthInputData.START_SWIMMING));
            return null;
        });
    }

    // The player in a lane of still water to the east, in boots with this level of Depth Strider or without for 0, where it sprints and starts to swim
    private Swimmer swimInALane(int depthStrider) throws Exception {
        this.stand(GameType.SURVIVAL);
        int chunkX = this.feet.getX() >> 4;
        for (int x = chunkX; x < chunkX + 5; x++) {
            this.sendChunk(x, this.feet.getZ() >> 4, stoneFloor(this.table().defaultIndex("minecraft:water"), this.stoneRuntimeId));
        }
        NbtMap enchantment = NbtMap.builder().putShort("id", (short) 7).putShort("lvl", (short) depthStrider).build();
        this.wear(ItemData.AIR, ItemData.AIR, ItemData.AIR, ItemData.builder().definition(LEATHER_BOOTS).count(1).tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, depthStrider > 0 ? List.of(enchantment) : List.of()).build()).build());
        Vec3 start = this.standing().add(0, 6, 0);
        this.teleport(start);
        this.swimLevel(start);
        this.toClient.clear();
        return new Swimmer(start, depthStrider);
    }

    private void moveEntity(long runtimeId, Vec3 feet) throws Exception {
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(runtimeId);
        move.setPosition(feet.toVector3f());
        move.setRotation(Vector3f.ZERO);
        this.server.send(move);
        this.server.send(new Flush());
    }

    private void removeDolphin() throws Exception {
        RemoveEntityPacket remove = new RemoveEntityPacket();
        remove.setUniqueEntityId(-DOLPHIN_RUNTIME_ID);
        this.server.send(remove);
        this.server.send(new Flush());
        this.answerLatencyAfter(RemoveEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(DOLPHIN_RUNTIME_ID) == null);
    }

    // A client that swims east with the sprint, over the ground
    private final class Swimmer {
        private Vec3 feet;
        private final int depthStrider;
        private float velocity, fall;
        private boolean sprints, swims = true;
        // Lava is from this X on
        private float lava = Float.MAX_VALUE;

        private Swimmer(Vec3 feet, int depthStrider) {
            this.feet = feet;
            this.depthStrider = depthStrider;
        }

        // A tick with forward held, with the boost of a dolphin or without (WaterTravelSystem::doTickWaterTravelSystem 105abc918, MobMovementDrag::tickApplyWaterDrag 105b65d64)
        private PlayerAuthInputPacket swim(boolean boost, PlayerAuthInputData... keys) {
            float level = this.depthStrider * 0.5F;
            float push = boost ? 0.02F * 2 * (this.depthStrider / 3F * 0.3F + 0.7F) : 0.02F + (0.13F - 0.02F) * level / 3;
            boolean inLava = this.feet.x + 0.2F >= this.lava, stops = inLava && this.swims;
            this.velocity += 0.98F * push;
            this.feet = this.feet.add(this.velocity, this.fall, 0);
            this.swims &= !inLava && !List.of(keys).contains(PlayerAuthInputData.STOP_SWIMMING);
            this.fall = inLava ? this.fall * 0.5F - 0.02F : this.swims ? 0 : this.fall * 0.8F - 0.005F;
            this.velocity *= inLava ? 0.5F : boost ? 0.9F : 0.9F + (0.54600006F - 0.9F) * (level / 3);
            PlayerAuthInputPacket input = BoarFlightTest.this.at(this.feet, new Vec3(this.velocity, this.fall, 0));
            input.getInputData().addAll(List.of(PlayerAuthInputData.UP, PlayerAuthInputData.SPRINTING, PlayerAuthInputData.SPRINT_DOWN));
            input.getInputData().addAll(List.of(keys));
            if (!this.sprints) {
                this.sprints = true;
                input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            }
            if (stops) {
                this.sprints = false;
                input.getInputData().addAll(List.of(PlayerAuthInputData.STOP_SPRINTING, PlayerAuthInputData.STOP_SWIMMING));
            }
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
            return input;
        }

        // A tick in which it looks south and holds its left key, which pushes it east, or no key
        private PlayerAuthInputPacket driftEast(boolean toTheSide, PlayerAuthInputData... keys) {
            float level = this.depthStrider * 0.5F;
            this.velocity += toTheSide ? 0.98F * (0.02F + ((this.sprints ? 0.13F : 0.1F) - 0.02F) * level / 3) : 0;
            this.feet = this.feet.add(this.velocity, this.fall, 0);
            this.swims &= !List.of(keys).contains(PlayerAuthInputData.STOP_SWIMMING);
            this.fall = this.swims ? 0 : this.fall * 0.8F - 0.005F;
            float drag = this.sprints ? 0.9F : 0.8F;
            this.velocity *= drag + (0.54600006F - drag) * (level / 3);
            PlayerAuthInputPacket input = BoarFlightTest.this.at(this.feet, new Vec3(this.velocity, this.fall, 0));
            input.setRotation(Vector3f.ZERO);
            input.getInputData().addAll(List.of(keys));
            if (toTheSide) {
                input.getInputData().add(PlayerAuthInputData.LEFT);
                input.setMotion(Vector2f.from(1, 0));
                input.setRawMoveVector(Vector2f.from(1, 0));
                input.setAnalogMoveVector(Vector2f.from(1, 0));
            }
            return input;
        }
    }

    // ---- in a block ----

    // Sand lands on the head of a still player whose middle is this far from the sand's, with stone or more sand on these sides of it. The client leaves the sand at 0.1 a tick, away from the middle of all the sand it is in, or the other way where stone is. With stone on both sides it stays.
    @ParameterizedTest(name = "{0} {1} from the middle, beside it {2}: {3} {4}")
    @CsvSource({"0.21, 0, nothing, 1, 0", "-0.21, 0, nothing, -1, 0", "0, 0.21, nothing, 0, 1", "0.11, -0.11, nothing, 1, -1", "0, 0, nothing, 1, 1", "0.15, 0, stone east, -1, 0", "0.15, 0, stone east west, 0, 0", "0, 0, stone south, 1, -1", "0.31, 0, sand east, -1, 0"})
    void movesOutOfTheSandOnItsHead(float x, float z, String beside, float outX, float outZ) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.under(x, z, beside);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 15; i++) {
                this.send(this.pushed(mover, mover.fall(), outX, outZ));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(outX == 0 && outZ == 0, this.inSand(mover));
        this.assertNothingFailed();
    }

    // The player walks east through the sand at its head, from this far off the sand's middle. The client pushes it back until it is past the middle, and then on.
    @ParameterizedTest(name = "{0} {1} from the middle, sprint: {2}")
    @CsvSource({"-0.21, 0, false", "-0.21, 0.1, false", "0.05, -0.15, false", "-0.21, 0.1, true"})
    void walksThroughTheSandOnItsHead(float x, float z, boolean sprint) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.under(x, z, "nothing");
        Vec3 middle = this.standing();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 15; i++) {
                PlayerAuthInputPacket input = mover.step(false, false, true, sprint, false);
                if (sprint && i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                }
                this.send(this.pushed(mover, input, mover.feet.x - middle.x, mover.feet.z - middle.z));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertFalse(this.inSand(mover));
        this.assertNothingFailed();
    }

    // At Y 1, where this floor is, a teleport to the floor leaves the box one float step in it. The client then counts the floor as a block the player is in, with blocks on all sides, and does not push.
    @Test
    void staysInTheSandAfterATeleportToTheFloor() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.under(0.21F, 0, "nothing");
        Vec3 feet = this.standing().add(0.21F, 0, 0);
        this.teleport(feet);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(this.at(feet, new Vec3(0, -0.0784F, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player leaves the sand to a side the client does not push it to, or through the stone, or stays in it.
    @ParameterizedTest(name = "{0} {1} from the middle, beside it {2}: {3} {4}")
    @CsvSource({"0.21, 0, nothing, -1, 0", "0.21, 0, nothing, 0, 1", "0.21, 0, nothing, 0, 0", "0.15, 0, stone east, 1, 0", "0.15, 0, stone east west, 0, 1", "0.31, 0, sand east, 1, 0"})
    void flagsAnotherWayOutOfTheSand(float x, float z, String beside, float outX, float outZ) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.under(x, z, beside);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(this.pushed(mover, mover.fall(), outX, outZ));
            }
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // A trapdoor closes on a still player. The client lets the player stay in it.
    @Test
    void staysInATrapdoorThatClosesOnIt() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.under(0.21F, 0, "nothing");
        this.put(this.feet.add(0, 1, 0), this.table().defaultIndex("minecraft:trapdoor"));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Without HAS_COLLISION the client does not push, so a player that leaves the sand at 0.1 a tick is flagged.
    @Test
    void flagsThePushOfAPlayerWithoutCollision() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.under(0.21F, 0, "nothing");
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(this.pushed(mover, mover.fall(), 1, 0));
            }
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // Without the flag for the push, the client's move takes the player all the way out of the sand and gives it no speed.
    @Test
    void movesOutAtOnceWithoutTheFlagForAPush() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.under(0.21F, 0, "nothing");
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
        List<String> flags = this.flagsWhile(() -> {
            // A move uses the push flag of the move before it, so the player stays in the sand on this input.
            this.send(mover.fall());
            mover.feet = new Vec3(this.standing().x + 0.8F, mover.feet.y, mover.feet.z);
            for (int i = 0; i < 4; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player stands in a boat it does not ride. The client pushes a player out of blocks only, so the player stays.
    @Test
    void staysInABoatItDoesNotRide() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        // A move uses the push flag of the move before it. Without this first input, the client leaves the boat in one tick.
        this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(Vector3f.from(this.standing().x, 1.5F, this.standing().z));
        boat.getMetadata().setFlag(EntityFlag.COLLIDABLE, true);
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server gives the player these actor flags and no other, and the client answers.
    private void actorFlags(EntityFlag... flags) throws Exception {
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        // A flag of the first word and one of the second, so that the packet holds both
        data.getMetadata().setFlag(EntityFlag.ON_FIRE, false);
        data.getMetadata().setFlag(EntityFlag.CRAWLING, false);
        for (EntityFlag flag : flags) {
            data.getMetadata().setFlag(flag, true);
        }
        this.server.send(data);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
        awaitOnLoop(this.session, () -> this.player.actorDataFlag.cloneFlags().equals(Set.of(flags)));
    }

    // The player stands this far from the middle of the block, with the flags a server gives each player, sand at its head, and stone or more sand on these sides of the sand.
    private Mover under(float x, float z, String beside) throws Exception {
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        // The player falls to the floor, since at Y 1 a teleport to the floor leaves the box one float step in it.
        Mover mover = new Mover(this.standing().add(x, 0.5F, z));
        mover.onGround = false;
        mover.velocity = new Vec3(0, 0, 0);
        this.teleport(mover.feet);
        assertEquals(List.of(), this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(mover.fall());
            }
            return null;
        }));
        int sand = this.table().defaultIndex("minecraft:sand"), block = beside.contains("sand") ? sand : this.stoneRuntimeId;
        if (beside.contains("east")) {
            this.put(this.feet.add(1, 1, 0), block);
        }
        if (beside.contains("west")) {
            this.put(this.feet.add(-1, 1, 0), block);
        }
        if (beside.contains("south")) {
            this.put(this.feet.add(0, 1, 1), block);
        }
        this.put(this.feet.add(0, 1, 0), sand);
        return mover;
    }

    // This tick of the mover, with the speed the client gives a player in the sand: up to 0.1 this way, on each axis where it is slower than that
    private PlayerAuthInputPacket pushed(Mover mover, PlayerAuthInputPacket input, float outX, float outZ) {
        return this.inSand(mover) ? this.pushedOut(mover, input, outX, outZ) : input;
    }

    private PlayerAuthInputPacket pushedOut(Mover mover, PlayerAuthInputPacket input, float outX, float outZ) {
        float length = (float) Math.sqrt(outX * outX + outZ * outZ);
        if (length > 0) {
            mover.velocity = new Vec3(this.pushed(mover.velocity.x, outX / length * 0.1F), mover.velocity.y, this.pushed(mover.velocity.z, outZ / length * 0.1F));
            input.setDelta(mover.velocity.toVector3f());
        }
        return input;
    }

    private float pushed(float speed, float push) {
        return Math.abs(speed) >= Math.abs(push) ? speed : Math.max(-Math.abs(push), Math.min(speed + push, Math.abs(push)));
    }

    private boolean inSand(Mover mover) {
        Vec3 middle = this.standing();
        return Math.abs(mover.feet.x - middle.x) < 0.8F && Math.abs(mover.feet.z - middle.z) < 0.8F;
    }

    // ---- inputs Boar does not predict ----

    // In an input Boar does not predict the player jumps with Jump Boost II, 0.62 up, and in the next input, which Boar predicts, it goes on up. Not flagged.
    @Test
    void takesAJumpWithJumpBoostInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.effect(8, 1);
        awaitOnLoop(this.session, () -> this.player.getJumpBoostPower() > 0);
        Mover mover = new Mover(this.standing());
        mover.jumpPower = 0.62F;
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.jump());
            for (int i = 0; i < 4; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // With a vertical fly speed of 8, the player hovers, then in an exempt input flies up 0.72, and on up in the inputs Boar predicts. Not flagged.
    @Test
    void takesAFastFlightUpInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.VERTICAL_FLY_SPEED), Set.of(Ability.MAY_FLY), 0.05F, 8.0F));
        Mover mover = new Mover(this.standing());
        mover.verticalFlySpeed = 8.0F;
        this.takeOff(mover);
        for (int i = 0; i < 12; i++) {
            this.send(mover.fly(false, false));
        }
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.fly(false, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING));
            for (int i = 0; i < 3; i++) {
                this.send(mover.fly(false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // In an exempt input the player launches east with a Riptide III trident (SpinAttackSystem::_tickSpinAttackAction, 3 blocks), and Boar takes the claimed velocity.
    @Test
    void takesARiptideLaunchInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 launch = new Vec3(2.9F, 0.05F, 0);
        this.arm(3);
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket spin = this.at(this.standing().add(launch), launch);
        spin.getInputData().add(PlayerAuthInputData.START_SPIN_ATTACK);
        this.send(spin);
        assertEquals(launch.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The player jumps on a slime block, and lands on it in an exempt input, where it bounces back up. Boar takes the bounce the client claims.
    @Test
    void takesABounceOffASlimeBlockInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        while (mover.feet.y + mover.velocity.y > 1) {
            this.send(mover.fall());
        }
        Vec3 bounce = new Vec3(0, -mover.velocity.y * 0.9F, 0);
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket land = this.at(this.standing(), bounce);
        land.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(land);
        assertEquals(bounce.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The player flies, and lands in an input Boar does not predict: the claim moves down with a vertical collision, so the client's landing stops the flight.
    @Test
    void stopsAFlightThatLandsInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket land = this.at(this.standing(), Vec3.ZERO);
        land.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(land);
        assertTrue(mover.feet.y > 1);
        assertEquals(false, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // The player flies level right on the top of a block, so the client does not count it as on the ground. After an input Boar does not predict the flight goes on. Not flagged.
    @ParameterizedTest
    @EnumSource(value = GameType.class, names = {"SURVIVAL", "CREATIVE"})
    void fliesOnRightOverABlockAfterAnExemptInput(GameType type) throws Exception {
        this.stand(type);
        for (int x = 0; x < 5; x++) {
            this.put(this.feet.add(x, 0, 0));
        }
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
        Vec3 start = this.standing().add(0, 1, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.creative = type == GameType.CREATIVE;
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> 2;
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.fly(true, false));
            for (int i = 0; i < 10; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(true, onLoop(this.session, () -> this.player.abilities.isFlying()));
        this.assertNothingFailed();
    }

    // A creative player flies down onto the floor in an input Boar does not predict, and goes on along the floor with Sneak held. Not flagged.
    @Test
    void fliesOnAlongTheFloorAfterItCameDownInAnExemptInput() throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
        Vec3 start = this.standing().add(0, 0.2F, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.creative = true;
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            for (int i = 0; i < 11; i++) {
                PlayerAuthInputPacket input = mover.fly(i > 0, false, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.SNEAK_DOWN);
                assertTrue(mover.onGround);
                input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // Four exempt inputs in a row each claim 0.49 up over the last. The run's first input reaches 0.5 over the velocity before it, and each later one only the last bound after the gravity and the drag, so the lift does not hold over the run: Boar's velocity after the fourth is under 0.25.
    @Test
    void boundsTheLiftOfARunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 feet = this.standing();
        float claim = 0;
        for (int i = 0; i < 4; i++) {
            claim = i == 0 ? 0.49F : (claim - 0.08F) * 0.98F + 0.49F;
            feet = feet.add(0, claim, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(feet, new Vec3(0, claim, 0)));
        }
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) < 0.25F);
        this.assertNothingFailed();
    }

    // The player jumps from the floor, and once it falls at 0.3 or more, claims a jump in the air in an exempt input. A jump needs a block under the box at the input's start, so Boar's velocity stays at most the fall plus 0.5.
    @Test
    void boundsAJumpClaimedInTheAirInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        while (mover.velocity.y > -0.3F) {
            this.send(mover.fall());
        }
        assertTrue(mover.feet.y > 1.2F);
        float fall = mover.velocity.y;
        onLoop(this.session, () -> this.player.lostStateInput = true);
        this.send(this.at(mover.feet.add(0, 0.42F, 0), new Vec3(0, 0.42F, 0)));
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) <= fall + 0.5F + 1.0E-5F);
        this.assertNothingFailed();
    }

    // The server knocks the player on the floor 2 blocks a tick east, and four exempt inputs in a row each claim 2 east. The run's first input reaches 0.5 over the knockback, and each later one the speed Boar took in the last with a walk's push after the ground's friction, or a walk's reach, so Boar's speed after the fourth is at most 0.5.
    @Test
    void boundsTheSpeedOfARunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(2, 0, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityMotionPacket.class);
        Vec3 feet = this.standing();
        for (int i = 0; i < 4; i++) {
            feet = feet.add(2, 0, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(feet, new Vec3(2, -0.0784F, 0)));
        }
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength()) <= 0.5F + 1.0E-5F);
        this.assertNothingFailed();
    }

    // The player walks east, and from an exempt input on, jumps each time it lands, through the inputs Boar does not check after it, and on. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void jumpsFromAnExemptInputOn(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        Mover mover = new Mover(this.standing());
        for (int i = 0; i < 3; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            for (int i = 0; i < 16; i++) {
                this.send(mover.step(false, false, true, false, mover.onGround));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player walks east onto a row of bottom slabs, from rest or walking already, and steps up in an exempt input, with a jump there or not, and with Boar's ground state before it the floor's or none. The step up keeps the player on the ground, and a jump there does not, as on the client. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}, walking {1}, jump at the step {2}, no ground before {3}")
    @CsvSource({"false,false,false,false", "true,false,false,false", "false,true,false,false", "true,true,false,false", "false,false,true,false", "true,false,true,false", "false,true,false,true", "true,true,false,true", "false,true,true,true"})
    void stepsUpOntoASlabInAnExemptInput(boolean off, boolean walking, boolean jump, boolean noGround) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        int slab = this.table().defaultIndex("minecraft:oak_slab");
        int first = walking ? 2 : 1;
        for (int x = first; x <= first + 5; x++) {
            this.put(this.feet.add(x, 0, 0), slab);
        }
        Mover mover = new Mover(this.standing());
        float face = this.feet.getX() + first;
        mover.floor = x -> x + 0.3F > face ? 1.5F : 1;
        if (walking) {
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
        }
        int step = walking ? 0 : 1;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                if (i == step) {
                    onLoop(this.session, () -> {
                        this.player.lostStateInput = true;
                        if (noGround) {
                            this.player.entityContext.removeComponent(OnGroundFlagComponent.TYPE);
                        }
                        return null;
                    });
                }
                this.send(mover.step(false, false, true, false, jump && i == step));
                if (i == step) {
                    assertTrue(jump ? mover.feet.y > 1 && !mover.onGround : mover.feet.y == 1.5F && mover.onGround);
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player walks east from rest onto a row of bottom slabs, and steps up in an exempt input or in one Boar predicts. Not flagged.
    @ParameterizedTest(name = "exempt {0}")
    @ValueSource(booleans = {false, true})
    void stepsUpOntoASlab(boolean exempt) throws Exception {
        this.stand(GameType.SURVIVAL);
        int slab = this.table().defaultIndex("minecraft:oak_slab");
        for (int x = 1; x < 8; x++) {
            this.put(this.feet.add(x, 0, 0), slab);
        }
        Mover mover = new Mover(this.standing());
        float face = this.feet.getX() + 1;
        mover.floor = x -> x + 0.3F > face ? 1.5F : 1;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 16; i++) {
                if (exempt && i == 1) {
                    onLoop(this.session, () -> this.player.lostStateInput = true);
                }
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(1.5F, mover.feet.y);
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player goes to the Nether 0.05 west of a row of stone slabs, and walks east from the end of the loading screen, so it steps up in the input after the screen. Not flagged, and not corrected.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void stepsUpOntoASlabInTheInputAfterALoadingScreen(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        Mover mover = new Mover(this.standing());
        int face = this.feet.getX() + 2;
        this.changeDimension(mover, new Vec3(face - 0.3F - 0.05F, 1, this.standing().z));
        int slab = this.table().defaultIndex("minecraft:oak_slab");
        for (int x = face; x < face + 6; x++) {
            for (int z = this.feet.getZ() - 1; z <= this.feet.getZ() + 1; z++) {
                this.put(Vector3i.from(x, 1, z), slab);
            }
        }
        mover.onGround = true;
        mover.floor = x -> x + 0.3F > face ? 1.5F : 1;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.step(false, false, true, false, false));
            assertEquals(1.5F, mover.feet.y);
            for (int i = 0; i < 19; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player goes to the Nether, and claims to be 3 blocks east in the first input after the loading screen. Boar flags it, and holds the player where it was.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void flagsAJumpAwayInTheInputAfterALoadingScreen(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        Mover mover = new Mover(this.standing());
        this.changeDimension(mover, this.standing());
        List<String> flags = this.flagsWhile(() -> this.send(this.at(mover.feet.add(3, 0, 0), new Vec3(0, -0.0784F, 0))));
        assertEquals(1, flags.size(), flags.toString());
        assertEquals(!off, this.toClient().stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(off ? mover.feet.x + 3 : mover.feet.x, onLoop(this.session, () -> this.player.stateVector.position.x));
        this.assertNothingFailed();
    }

    // The server throws the player up and east during the loading screen. The client stands still, and moves by that velocity in the first input after the screen. Not flagged, and not corrected.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void fliesOffAfterALoadingScreenThatItWasKnockedIn(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        Mover mover = new Mover(this.standing());
        this.enterDimension(mover, this.standing(), 3);
        this.knock(Vector3f.from(0.3F, 0.4F, 0));
        mover.velocity = new Vec3(0.3F, 0.4F, 0);
        this.send(mover.input());
        this.send(mover.input());
        this.endLoadingScreen();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 20; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The client ends a loading screen some inputs before its first movement tick (measured on a real client), and stands on until then, 3 blocks over the floor. The server may throw it up and east meanwhile, and the client may name that velocity before its answer. Not flagged, and not corrected.
    @ParameterizedTest(name = "{0} inputs, knock-back: {1}")
    @CsvSource({"17, no", "17, answered", "17, answered late"})
    void standsOnAfterALoadingScreen(int inputs, String knockBack) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.changeDimension(mover, this.standing().add(0, 3, 0));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < inputs; i++) {
                if (i == 10 && !knockBack.equals("no")) {
                    Vector3f velocity = Vector3f.from(0.3F, 0.4F, 0);
                    mover.velocity = new Vec3(velocity);
                    if (knockBack.equals("answered")) {
                        this.knock(velocity);
                    } else {
                        this.server.send(motion(velocity));
                        this.server.send(new Flush());
                        List<NetworkStackLatencyPacket> latency = this.latencyAfter(SetEntityMotionPacket.class);
                        for (NetworkStackLatencyPacket earlier : latency.subList(0, latency.size() - 1)) {
                            this.answer(earlier);
                        }
                        this.sendHolding(mover.input());
                        this.answer(latency.getLast());
                    }
                }
                this.send(mover.input());
            }
            for (int i = 0; i < 20; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server teleports the player into deep water on a loading screen or a few inputs after its end. The client has no movement tick yet, so the water gives it no velocity. Its first tick is a whole one: it swims up with the jump key, or sinks, and a current moves it to the south (measured on a real client for the teleport on the screen). Not flagged, and not corrected.
    @ParameterizedTest(name = "on the screen: {0}, jump key: {1}, current: {2}")
    @CsvSource({"true, true, false", "true, false, false", "true, false, true", "false, true, false", "false, false, false", "false, false, true"})
    void standsOnAfterATeleportIntoWaterAtALoadingScreen(boolean onTheScreen, boolean jumps, boolean current) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.enterDimension(mover, this.standing().add(0, 1, 0), 3);
        for (int y = 0; y < 5; y++) {
            this.put(this.feet.add(3, y, 0), this.water(current ? 1 : 0));
            if (current) {
                this.put(this.feet.add(3, y, -1), this.water(0));
                this.put(this.feet.add(3, y, 1), this.water(2));
            }
        }
        if (!onTheScreen) {
            this.endLoadingScreen();
            this.send(mover.input());
        }
        mover.feet = mover.feet.add(3, 0, 0);
        List<String> flags = this.flagsWhile(() -> {
            this.teleport(mover.feet);
            if (onTheScreen) {
                this.endLoadingScreen();
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.input());
            }
            float velocity = 0, south = 0;
            PlayerAuthInputData[] keys = jumps ? new PlayerAuthInputData[]{PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN} : new PlayerAuthInputData[0];
            for (int i = 0; i < 5; i++) {
                velocity += jumps ? 0.04F : 0;
                south += current ? 0.014F : 0;
                mover.feet = mover.feet.add(0, velocity, south);
                velocity = velocity * 0.8F - 0.005F;
                south *= 0.8F;
                PlayerAuthInputPacket input = mover.input(keys);
                input.setDelta(Vector3f.from(0, velocity, south));
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server teleports the player into deep water as soon as its loading screen ends, and the client is done with the change of dimension by then. So it has the tick of the teleport at once: it still stands, but takes the jump key, and swims up from the next one (measured on a real client). Not flagged, and not corrected.
    @Test
    void takesTheJumpKeyInATeleportRightAfterALoadingScreen() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.enterDimension(mover, this.standing().add(0, 1, 0), 3);
        for (int y = 0; y < 5; y++) {
            this.put(this.feet.add(3, y, 0), this.water(0));
        }
        this.endLoadingScreen();
        this.dimensionChangeDone();
        this.send(mover.input());
        mover.feet = mover.feet.add(3, 0, 0);
        PlayerAuthInputData[] keys = {PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN};
        List<String> flags = this.flagsWhile(() -> {
            float velocity = 0.04F;
            this.teleport(mover.feet, new Vec3(0, velocity, 0), keys);
            for (int i = 0; i < 5; i++) {
                velocity += 0.04F;
                mover.feet = mover.feet.add(0, velocity, 0);
                velocity = velocity * 0.8F - 0.005F;
                PlayerAuthInputPacket input = mover.input(keys);
                input.setDelta(Vector3f.from(0, velocity, 0));
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server teleports the player into the air in the inputs after a loading screen, and the client names the new place in one input before it answers. It stands there for four more inputs and falls then. Not flagged, and not corrected.
    @Test
    void standsOnAfterATeleportAnsweredAnInputLate() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.changeDimension(mover, this.standing().add(0, 1, 0));
        this.send(mover.input());
        mover.feet = mover.feet.add(0, 2, 0);
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(mover.feet.up(EYES).toVector3f());
        teleport.setRotation(Vector3f.from(0, -90, -90));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        List<NetworkStackLatencyPacket> latency = this.latencyAfter(MovePlayerPacket.class);
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.input(PlayerAuthInputData.HANDLE_TELEPORT));
            for (NetworkStackLatencyPacket packet : latency) {
                this.answer(packet);
            }
            for (int i = 0; i < 4; i++) {
                this.send(mover.input());
            }
            for (int i = 0; i < 12; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The client of a joining player says that it is initialized 5 to 7 inputs before its first movement tick (measured on a real client), and falls half a block then. Not flagged, and not corrected.
    @Test
    void standsOnAfterTheLoadingScreenOfAJoin() throws Exception {
        this.join(GameType.SURVIVAL, 1);
        Mover mover = new Mover(this.standing().add(0, 0.5F, 0));
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        onLoop(this.session, () -> {
            this.player.setPos(mover.feet.clone());
            return null;
        });
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 7; i++) {
                this.send(mover.input());
            }
            for (int i = 0; i < 20; i++) {
                this.send(mover.step(false, false, i > 8, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(1, mover.feet.y);
        this.assertNothingFailed();
    }

    // The player hovers where a loading screen put it, 3 blocks over the floor, for longer than any client takes to its first movement tick. Flagged.
    @Test
    void flagsAPlayerThatHoversOnAfterALoadingScreen() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        this.changeDimension(mover, this.standing().add(0, 3, 0));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 110; i++) {
                this.send(mover.input());
            }
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // The player goes to the Nether onto a raised row of stone, 0.05 from its east edge, and walks east from the end of the loading screen, so it walks off the edge in the input after the screen: the client moves Y first, so it stays on the ground there. Not flagged, and not corrected.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void walksOffAnEdgeInTheInputAfterALoadingScreen(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        Mover mover = new Mover(this.standing());
        int edge = this.feet.getX() + 2;
        this.changeDimension(mover, new Vec3(edge + 0.3F - 0.05F, 2, this.standing().z));
        for (int x = edge - 4; x < edge; x++) {
            for (int z = this.feet.getZ() - 1; z <= this.feet.getZ() + 1; z++) {
                this.put(Vector3i.from(x, 1, z), this.stoneRuntimeId);
            }
        }
        mover.onGround = true;
        mover.floor = x -> x - 0.3F < edge ? 2 : 1;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.step(false, false, true, false, false));
            assertTrue(mover.feet.x - 0.3F > edge && mover.feet.y == 2 && mover.onGround);
            for (int i = 0; i < 19; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(1.0F, mover.feet.y);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player stands by a pit a block deep, and an exempt input claims the box over the pit, half a block down, after a move of 1 east, or of 1 east after a knockback of 1 east. Nothing is under the box there, and at the last input's X and Z the box would be inside the floor, so the player is in the air.
    @ParameterizedTest(name = "knocked {0}")
    @ValueSource(booleans = {false, true})
    void isInTheAirOverAPitBesideTheLastInputInAnExemptInput(boolean knocked) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = 1; x < 4; x++) {
            for (int z = -1; z <= 1; z++) {
                this.put(this.feet.add(x, -1, z), this.airRuntimeId);
            }
        }
        Vec3 start = this.standing();
        if (knocked) {
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            motion.setMotion(Vector3f.from(1, 0, 0));
            this.server.send(motion);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
        }
        onLoop(this.session, () -> this.player.lostStateInput = true);
        this.send(this.at(start.add(1, -0.5F, 0), new Vec3(0, -0.5F, 0)));
        assertEquals(false, onLoop(this.session, () -> this.player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        this.assertNothingFailed();
    }

    // The player stands on a stone pillar, and an exempt input claims a place 5 blocks east of it at the height of its top, in the air. A move that far is past the input's bound, so the block under the last input's place does not count, and the player is in the air.
    @Test
    void isInTheAirFarFromTheLastInputInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet);
        Vec3 top = this.standing().add(0, 1, 0);
        this.teleport(top);
        for (int i = 0; i < 4; i++) {
            this.send(this.at(top, new Vec3(0, -0.0784F, 0)));
        }
        onLoop(this.session, () -> this.player.lostStateInput = true);
        this.send(this.at(top.add(5, 0, 0), new Vec3(0, -0.0784F, 0)));
        assertEquals(false, onLoop(this.session, () -> this.player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        this.assertNothingFailed();
    }

    // The player walks east on a raised floor onto a row of beds, and steps up in an exempt input. A bed is as high as a step, and the feet taken from the eye height come out a float step over it there, so the step keeps the ground. Not flagged.
    @Test
    void stepsUpOntoABedInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        int bed = this.table().defaultIndex("minecraft:bed");
        for (int x = -1; x < 6; x++) {
            this.put(this.feet.add(x, 0, 0));
            if (x >= 1) {
                this.put(this.feet.add(x, 1, 0), bed);
            }
        }
        Vec3 raised = this.standing().add(0, 1, 0);
        this.teleport(raised);
        Mover mover = new Mover(raised);
        float face = this.feet.getX() + 1;
        mover.floor = x -> x + 0.3F > face ? 2.5625F : 2;
        for (int i = 0; i < 4; i++) {
            this.send(mover.fall());
        }
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 12; i++) {
                if (i == 1) {
                    onLoop(this.session, () -> this.player.lostStateInput = true);
                }
                this.send(mover.step(false, false, true, false, false));
                if (i == 1) {
                    assertEquals(2.5625F, mover.feet.y);
                    assertTrue(onLoop(this.session, () -> this.player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server adds a boat after a change of dimension, and the player stands on it from the first input after the loading screen. The boat is under the box, so the player is on the ground.
    @Test
    void standsOnABoatAfterALoadingScreen() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        Vec3 centre = this.standing();
        this.changeDimension(mover, centre.add(0, 2, 0));
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        // The boat's box is 0.375 blocks below its position, so it rests on the floor.
        boat.setPosition(Vector3f.from(centre.x, 1.375F, centre.z));
        boat.getMetadata().setFlag(EntityFlag.COLLIDABLE, true);
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getEntity(BOAT_RUNTIME_ID) != null);
        float top = onLoop(this.session, () -> {
            float highest = -1;
            for (Box box : this.player.compensatedWorld.getEntityCollisions(new Box(centre.x - 2, 0, centre.z - 2, centre.x + 2, 4, centre.z + 2))) {
                highest = Math.max(highest, box.maxY);
            }
            return highest;
        });
        assertTrue(top > 1.5F);
        this.send(this.at(new Vec3(centre.x, top, centre.z), new Vec3(0, -0.0784F, 0)));
        assertTrue(onLoop(this.session, () -> this.player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        this.assertNothingFailed();
    }

    // The player stands with Jump Boost II on a block, its box over the edge by less than 1e-4, and jumps 0.62 up in an exempt input. Boar had the player on the ground at the input's start, so it takes the jump. Not flagged.
    @Test
    void jumpsWithJumpBoostFromTheEdgeOfABlockInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.effect(8, 1);
        awaitOnLoop(this.session, () -> this.player.getJumpBoostPower() > 0);
        for (int x = 1; x < 4; x++) {
            for (int z = -1; z <= 1; z++) {
                this.put(this.feet.add(x, -1, z), this.airRuntimeId);
            }
        }
        Vec3 edge = new Vec3(this.feet.getX() + 1 + 0.3F - 5.0E-5F, 1, this.standing().z);
        this.teleport(edge);
        for (int i = 0; i < 6; i++) {
            this.send(this.at(edge, new Vec3(0, -0.0784F, 0)));
        }
        assertTrue(onLoop(this.session, () -> this.player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        Mover mover = new Mover(edge);
        mover.jumpPower = 0.62F;
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.jump());
            for (int i = 0; i < 4; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player jumps on a slime block, and lands on it in an input that Boar does not predict, where it bounces back up. Boar takes the bounce the client claims.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void takesABounceInAnExemptInput(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        Mover mover = new Mover(this.standing());
        this.send(mover.jump());
        while (mover.feet.y + mover.velocity.y > 1) {
            this.send(mover.fall());
        }
        onLoop(this.session, () -> this.player.lostStateInput = true);
        Vec3 bounce = new Vec3(0, -mover.velocity.y * 0.9F, 0);
        PlayerAuthInputPacket land = this.at(this.standing(), bounce);
        land.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(land);
        assertEquals(bounce.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // A flying player hovers, goes to the Nether, and flies up and east sprinting from the end of the loading screen. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void fliesThroughTheInputsAfterALoadingScreen(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        for (int i = 0; i < 4; i++) {
            this.send(mover.fly(false, false));
        }
        this.changeDimension(mover, mover.feet);
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            PlayerAuthInputPacket sprint = mover.fly(true, true, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN);
            sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            this.send(sprint);
            for (int i = 0; i < 11; i++) {
                this.send(mover.fly(true, true, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player stands on a slime block, and claims a fall of 12 there in an exempt input. The client falls at most 0.5 faster than Boar's velocity before the input, so Boar takes no faster fall, and does not bounce the next inputs up from it.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void boundsAFallClaimedOnASlimeBlockInAnExemptInput(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        Vec3 feet = this.standing();
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket fall = this.at(feet, new Vec3(0, -12, 0));
        fall.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(fall);
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) >= -0.0784F - 0.5F - 1.0E-5F);
        this.assertNothingFailed();
    }

    // The player falls 10 blocks onto a slime block, and lands in an input that Boar does not predict, and bounces back up. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void bouncesOffASlimeBlockThroughAnExemptInput(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        Vec3 top = this.standing().add(0, 10, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        while (mover.feet.y + mover.velocity.y > 1) {
            this.send(mover.fall());
        }
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            // The slime block turns the fall back up (SlimeBlock::updateEntityMovementAfterFallOn), then the gravity and the drag.
            mover.feet = new Vec3(mover.feet.x, 1, mover.feet.z);
            mover.velocity = new Vec3(0, (-mover.velocity.y - 0.08F) * 0.98F, 0);
            PlayerAuthInputPacket land = mover.input(PlayerAuthInputData.VERTICAL_COLLISION);
            this.send(land);
            for (int i = 0; i < 10; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertTrue(mover.feet.y > 4);
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A teleport puts the player into a column of a block that slows it, and it holds forward there. The input that takes the teleport has no move, but the block's slowdown counts from it on (EntityInsideSystem::tickSetEntityInside 10514b458), so the first move after it is slowed already. Not flagged.
    @ParameterizedTest(name = "{0}")
    @CsvSource({"minecraft:web,0.25,0.05", "minecraft:sweet_berry_bush,0.8,0.75", "minecraft:powder_snow,0.9,1.5"})
    void isSlowedByTheBlockATeleportPutsItIn(String block, float sideways, float down) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = 2; x <= 4; x++) {
            for (int y = 0; y < 8; y++) {
                this.put(this.feet.add(x, y, 0), this.table().defaultIndex(block));
            }
        }
        Vec3 start = this.standing().add(3, 4, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                mover.feet = mover.feet.add(0.98F * 0.02F * sideways, i == 0 ? 0 : -0.0784F * down, 0);
                this.send(holdingForward(mover));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A teleport takes the player out of a cobweb, and it holds forward. The web still slows its first move. Not flagged.
    @Test
    void isSlowedOnceMoreAfterATeleportOutOfAWeb() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(3, 0, 0), this.table().defaultIndex("minecraft:web"));
        this.teleport(this.standing().add(3, 0, 0));
        Mover mover = new Mover(this.standing());
        this.teleport(mover.feet);
        List<String> flags = this.flagsWhile(() -> {
            mover.feet = mover.feet.add(0.98F * 0.02F * 0.25F, 0, 0);
            this.send(holdingForward(mover));
            mover.velocity = new Vec3(0, -0.0784F, 0);
            mover.onGround = false;
            for (int i = 0; i < 5; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A teleport puts the player into an open trapdoor that stands at the east side of its block, and it walks out to the east. Not flagged.
    @Test
    void walksOutOfTheTrapdoorATeleportPutsItIn() throws Exception {
        this.stand(GameType.SURVIVAL);
        NbtMap states = this.table().states(this.table().defaultIndex("minecraft:trapdoor"));
        this.put(this.feet.add(3, 0, 0), this.table().index("minecraft:trapdoor", states.toBuilder().putBoolean("open_bit", true).putInt("direction", 1).build()));
        Mover mover = new Mover(this.standing().add(3.2F, 0, 0));
        this.teleport(mover.feet);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The input of a player at the mover's feet that holds forward
    private static PlayerAuthInputPacket holdingForward(Mover mover) {
        PlayerAuthInputPacket input = mover.input(PlayerAuthInputData.UP);
        input.setMotion(Vector2f.from(0, 1));
        input.setRawMoveVector(Vector2f.from(0, 1));
        input.setAnalogMoveVector(Vector2f.from(0, 1));
        return input;
    }

    // The player falls past a cobweb that stands beside its column, moves into it or out of it in an exempt input, and falls on. The slowdown of the next move is the one of the block it is in then. Not flagged.
    @ParameterizedTest(name = "into the web: {0}")
    @ValueSource(booleans = {false, true})
    void fallsIntoOrOutOfAWebInAnExemptInput(boolean into) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(2, y, 0), this.table().defaultIndex("minecraft:web"));
        }
        // 0.02 beside the web, or as much inside it
        Vec3 start = this.standing().add(into ? 1.18F : 1.22F, 5, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 8; i++) {
                boolean web = i > 0 && (into ? i > 4 : i <= 4);
                boolean exempt = i == 4;
                onLoop(this.session, () -> this.player.lostStateInput = exempt);
                mover.feet = mover.feet.add(i == 4 ? into ? 0.04F : -0.04F : 0, mover.velocity.y * (web ? 0.05F : 1), 0);
                mover.velocity = new Vec3(0, ((web ? 0 : mover.velocity.y) - 0.08F) * 0.98F, 0);
                this.send(mover.input());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A teleport puts the player into a bubble column that pushes up, 0.06 for each of its blocks in the box, already in the input that takes the teleport (EntityInsideSystem::tickInsideBubbleColumnBlock 105154ab0). Not flagged.
    @Test
    void isPushedByTheBubbleColumnATeleportPutsItIn() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 10; y++) {
            this.put(this.feet.add(2, y, 0), this.table().defaultIndex("minecraft:bubble_column"));
            this.put(this.feet.add(2, y, 0), this.table().defaultIndex("minecraft:water"), 1);
        }
        Vec3 start = this.standing().add(2, 1.5F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 8; i++) {
                if (i > 0) {
                    feet = feet.add(0, velocity, 0);
                    velocity = velocity * 0.8F - 0.005F;
                }
                for (int y = (int) Math.floor(feet.y + 0.001F); y <= (int) Math.floor(feet.y + 1.8F - 0.001F); y++) {
                    velocity = Math.min(0.7F, velocity + 0.06F);
                }
                if (i > 0) {
                    this.send(this.at(feet, new Vec3(0, velocity, 0)));
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player flies and hovers, and the server puts a bubble column around it. The column does not push a player that flies (EntityInsideSystemImpl::EntityInside 1051884b8), so it goes on hovering and then flies out. Boar may not predict the first inputs in the column. Not flagged.
    @ParameterizedTest(name = "drags down {0}, {1} inputs not predicted")
    @CsvSource({"false, 0", "true, 0", "false, 2", "true, 2"})
    void hoversInABubbleColumn(boolean drag, int exempt) throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.INSTABUILD), Set.of(Ability.MAY_FLY, Ability.INSTABUILD)));
        Mover mover = new Mover(this.standing());
        mover.creative = true;
        this.takeOff(mover);
        int column = this.table().index("minecraft:bubble_column", this.table().states(this.table().defaultIndex("minecraft:bubble_column")).toBuilder().putBoolean("drag_down", drag).build());
        for (int y = 0; y < 5; y++) {
            this.put(this.feet.add(0, y, 0), column);
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"), 1);
        }
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                boolean skipped = i < exempt;
                onLoop(this.session, () -> this.player.lostStateInput |= skipped);
                this.send(mover.fly(false, false));
            }
            for (int i = 0; i < 8; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player walks through water with its side in the block of a row of honey, and sinks. The client leaves honey out in water (EntityInsideSystemImpl::EntityInside 1051884b8), so only the water slows it. With lava around its head it is in lava alone for the client (InWaterSensingSystem::doInWaterSensing 104a53828), and the honey slows it. Not flagged.
    @ParameterizedTest(name = "lava around the head {0}")
    @ValueSource(booleans = {false, true})
    void isSlowedByHoneyOnlyOutOfWater(boolean lava) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = 1; x < 9; x++) {
            for (int z = -2; z < 3; z++) {
                for (int y = 0; y < 5; y++) {
                    this.put(this.feet.add(x, y, z), this.table().defaultIndex(z == -1 && y == 2 ? "minecraft:honey_block" : lava && y == 3 ? "minecraft:lava" : "minecraft:water"));
                }
            }
        }
        Vec3 start = this.standing().add(4, 2, -0.25F);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start, velocity = Vec3.ZERO;
            for (int i = 0; i < 8; i++) {
                Vec3 move = velocity.add(0.02F * 0.98F, 0, 0);
                feet = feet.add(move.x, move.y, 0);
                velocity = lava ? new Vec3(move.x * 0.5F * 0.40000001F, move.y * 0.5F - 0.02F, 0) : new Vec3(move.x * 0.8F, move.y * 0.8F - 0.005F, 0);
                PlayerAuthInputPacket input = this.at(feet, velocity);
                input.setMotion(Vector2f.from(0, 1));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
                input.getInputData().add(PlayerAuthInputData.UP);
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A spectator flies through a wall of honey, which does not slow it (EntityInsideSystem::tickSpectatorSkipEntityInside 10514b31c). Not flagged.
    @Test
    void fliesThroughHoneyAsASpectator() throws Exception {
        this.stand(GameType.SPECTATOR);
        Vec3 start = this.standing().add(0, 1, 0);
        this.teleport(start);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.NO_CLIP), Set.of(Ability.MAY_FLY, Ability.FLYING)), layer(AbilityLayer.Type.SPECTATOR, Set.of(Ability.FLYING, Ability.NO_CLIP), Set.of(Ability.FLYING, Ability.NO_CLIP), 0.05F, 1.0F));
        for (int y = 0; y < 4; y++) {
            this.put(this.feet.add(3, y, 0), this.table().defaultIndex("minecraft:honey_block"));
        }
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 16; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(mover.feet.x > this.feet.getX() + 4, mover.feet.toString());
        this.assertNothingFailed();
    }

    // The player walks along the edge of a row of honey or slime, its centre over a row of lower blocks, or of scaffolding or powder snow, which have no shape for the client here, or over the honey while it stands on the edge of a row of carpets. The client stands on the highest shape under the whole box, 0.2 below the feet, and of equal ones on the one nearest to it (BlockPosTrackerSystemImpl::_tickBlockPosTrackerComponent 1050d57c8), so it is slowed. Not flagged.
    @ParameterizedTest(name = "{0} next to {1}")
    @CsvSource({"honey_block, oak_slab", "slime, oak_slab", "honey_block, grass_path", "honey_block, white_carpet", "honey_block, scaffolding", "honey_block, powder_snow"})
    void walksAlongTheEdgeOfHoney(String slows, String other) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearLeatherBoots();
        boolean carpet = other.equals("white_carpet");
        for (int x = 0; x < 9; x++) {
            this.put(this.feet.add(x, -1, -1), this.table().defaultIndex("minecraft:" + slows));
            this.put(this.feet.add(x, carpet ? 0 : -1, 0), this.table().defaultIndex("minecraft:" + other));
        }
        Mover mover = new Mover(new Vec3(this.feet.getX() + 1.5F, carpet ? 1.0625F : 1, this.feet.getZ() + (carpet ? -0.05F : 0.15F)));
        mover.floor = x -> carpet ? 1.0625F : 1;
        mover.slip = carpet ? 0.8F : 0.6F;
        this.teleport(mover.feet);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.fall());
            for (int i = 0; i < 12; i++) {
                this.send(this.walkOnHoney(mover, true));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player walks on honey while the client lacks the chunk on this side. It is not slowed when that is the chunk to the east or south, which counts as the highest block (BlockSource::getTallestCollisionShape 109740560). Not flagged.
    @ParameterizedTest(name = "missing chunk: {0}, {1}")
    @CsvSource({"1, 0", "0, 1", "1, 1", "-1, 0", "0, -1"})
    void walksOnHoneyNextToAMissingChunk(int missingX, int missingZ) throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if ((x != 0 || z != 0) && (x != missingX || z != missingZ)) {
                    this.sendChunk((this.feet.getX() >> 4) + x, (this.feet.getZ() >> 4) + z, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
                }
            }
        }
        boolean slowed = missingX < 0 || missingZ < 0;
        for (int x = 0; x < 8; x++) {
            this.put(this.feet.add(x, -1, 0), this.table().defaultIndex("minecraft:honey_block"));
        }
        Mover mover = new Mover(this.standing().add(1, 0, 0));
        mover.slip = 0.8F;
        this.teleport(mover.feet);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.fall());
            for (int i = 0; i < 12; i++) {
                this.send(this.walkOnHoney(mover, slowed));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A step on the ground with forward held, on a block that slows the player as honey does (HoneyBlock::onStandOn 109cdd3e8) or not
    private PlayerAuthInputPacket walkOnHoney(Mover mover, boolean slows) {
        PlayerAuthInputPacket input = mover.step(false, false, true, false, false);
        float kept = slows ? 0.4F + 0.2F * Math.abs(mover.velocity.y) : 1;
        mover.velocity = mover.velocity.multiply(kept, 1, kept);
        input.setDelta(Vector3f.from(mover.velocity.x, mover.velocity.y, mover.velocity.z));
        return input;
    }

    // The server freezes the player (NO_AI) in a bubble column that pushes up and lets it go after 5 inputs. The client zeroes the velocity in each frozen tick, and the column pushes after that, so the first free move goes up by the last push. Not flagged.
    @Test
    void risesInABubbleColumnRightAfterAFreeze() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 10; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:bubble_column"));
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"), 1);
        }
        Vec3 start = this.standing().add(0, 1.5F, 0);
        List<String> flags = this.flagsWhile(() -> {
            this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.NO_AI);
            this.teleport(start);
            // Three blocks of the column are in the box.
            Vec3 pushed = new Vec3(0, 0.06F + 0.06F + 0.06F, 0);
            for (int i = 0; i < 5; i++) {
                this.send(this.at(start, pushed));
            }
            this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
            Vec3 feet = start;
            float velocity = pushed.y;
            for (int i = 0; i < 6; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = velocity * 0.8F - 0.005F;
                for (int y = (int) Math.floor(feet.y + 0.001F); y <= (int) Math.floor(feet.y + 1.8F - 0.001F); y++) {
                    velocity = Math.min(0.7F, velocity + 0.06F);
                }
                this.send(this.at(feet, new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player drives a boat, and the server puts it out of the boat into a cobweb. The client's input that takes the teleport reaches Boar before the client's answer to it. Then the player holds forward: the web slows its first move already. Not flagged.
    @Test
    void isSlowedByTheWebAServerPutsItInFromABoat() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(3, y, 0), this.table().defaultIndex("minecraft:web"));
        }
        Vector3f boatAt = Vector3f.from(this.standing().x, this.feet.getY() + 0.375F, this.standing().z);
        this.mountABoat(boatAt);
        for (int i = 0; i < 3; i++) {
            this.send(this.drive(boatAt));
        }
        Mover mover = new Mover(this.standing().add(3, 4, 0));
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(Vector3f.from(mover.feet.x, mover.feet.y + EYES, mover.feet.z));
        teleport.setRotation(Vector3f.from(0, -90, -90));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 1);
        PlayerAuthInputPacket handle = this.at(mover.feet, Vec3.ZERO);
        handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
        this.client.session.get().sendPacket(handle);
        awaitOnLoop(this.session, () -> this.player.getMovementTrace().dump("").contains("left it before the dismount teleport arrived, held"));
        this.answerLatencyAfter(MovePlayerPacket.class);
        awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 0);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                mover.feet = mover.feet.add(0.98F * 0.02F * 0.25F, i == 0 ? 0 : -0.0784F * 0.05F, 0);
                this.send(holdingForward(mover));
                if (i == 0) {
                    assertTrue(onLoop(this.session, () -> this.player.getMovementTrace().dump("")).contains("ran that tick, now moving normally"));
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player sits in a boat or on a seat, in a block that slows it. The block goes away during the ride, or stays. Then the server ends the ride and teleports the player onto a free floor, where it holds forward: its first step still has the block's slowdown. Not flagged.
    @ParameterizedTest(name = "a ride of a {0} in {1}, which goes away {2}")
    @CsvSource({"boat, web, false, 0.25", "boat, web, true, 0.25", "seat, web, true, 0.25", "boat, sweet_berry_bush, true, 0.8", "boat, powder_snow, true, 0.9"})
    void isSlowedOnceAfterARideInABlock(String ride, String block, boolean goesAway, float slowdown) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet, this.table().defaultIndex("minecraft:" + block));
        Mover mover = new Mover(this.standing().add(5, 0, 0));
        List<String> flags = this.flagsWhile(() -> {
            Vector3f boatAt = Vector3f.from(this.standing().x, this.feet.getY() + 0.375F, this.standing().z);
            if (ride.equals("boat")) {
                this.mountABoat(boatAt);
            } else {
                this.seat(this.standing());
            }
            for (int i = 0; i < 4; i++) {
                if (goesAway && i == 2) {
                    this.put(this.feet, this.table().defaultIndex("minecraft:air"));
                }
                this.send(ride.equals("boat") ? this.drive(boatAt) : this.at(this.standing(), Vec3.ZERO));
            }
            this.server.send(link(ride.equals("boat") ? BOAT_UNIQUE_ID : -SEAT_RUNTIME_ID, EntityLinkData.Type.REMOVE));
            this.teleport(mover.feet);
            this.walkSlowedOnce(mover, slowdown);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // After a teleport onto a floor the player holds forward, and its first step has this slowdown.
    private void walkSlowedOnce(Mover mover, float slowdown) throws Exception {
        mover.feet = mover.feet.add(0.98F * 0.02F * slowdown, 0, 0);
        this.send(holdingForward(mover));
        mover.velocity = new Vec3(0, -0.0784F, 0);
        mover.onGround = false;
        for (int i = 0; i < 5; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
    }

    // The server moves the player's pig through a sweet berry bush. Some blocks behind the bush it ends the ride and teleports the player, which holds forward: its first step still has the bush's slowdown. Not flagged.
    @Test
    void isSlowedOnceAfterARideThroughABush() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(3, 0, 0), this.table().defaultIndex("minecraft:sweet_berry_bush"));
        Mover mover = new Mover(this.standing().add(0, 0, 8));
        List<String> flags = this.flagsWhile(() -> {
            this.entity(PIG_RUNTIME_ID, "minecraft:pig", this.standing());
            this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(this.session, () -> hasLink(this.player));
            for (int i = 1; i <= 16; i++) {
                this.moveEntity(PIG_RUNTIME_ID, this.standing().add(Math.min(i * 0.5F, 6), 0, 0));
                this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                this.send(this.at(this.standing(), Vec3.ZERO));
            }
            assertTrue(onLoop(this.session, () -> this.player.stateVector.position.x) > this.standing().x + 5);
            this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.REMOVE));
            this.teleport(mover.feet);
            this.walkSlowedOnce(mover, 0.8F);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player falls 30 blocks into a cobweb, and the input after it enters the web is exempt. The web stops the fall within the tick, so Boar takes the slow fall the client claims. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void fallsIntoACobwebInAnExemptInput(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        int web = this.table().defaultIndex("minecraft:web");
        for (int y = 4; y <= 6; y++) {
            this.put(this.feet.add(0, y, 0), web);
        }
        Vec3 top = this.standing().add(0, 30, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        float webTop = this.feet.getY() + 7;
        while (mover.feet.y >= webTop) {
            this.send(mover.fall());
        }
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            for (int i = 0; i < 10; i++) {
                // The web moves the player by its velocity times 0.05 down, and zeroes the velocity, then the gravity and the drag.
                mover.feet = mover.feet.add(0, mover.velocity.y * 0.05F, 0);
                mover.velocity = new Vec3(0, (0 - 0.08F) * 0.98F, 0);
                this.send(mover.input());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // With Levitation X the player rises through 12 exempt inputs, as under a permission that exempts it, and on through the inputs Boar checks. The bound follows the levitation, so the rise is not cut, and not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void levitatesThroughALongRunOfExemptInputs(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.effect(24, 9);
        awaitOnLoop(this.session, () -> this.player.hasEffect(Effect.LEVITATION));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 16; i++) {
                final boolean exempt = i < 12;
                onLoop(this.session, () -> this.player.lostStateInput = exempt);
                // LevitationSystem: the velocity moves a fifth of the way to 0.05 for each level, then the drag
                mover.feet = mover.feet.add(0, mover.velocity.y, 0);
                mover.velocity = new Vec3(0, (mover.velocity.y + (0.5F - mover.velocity.y) * 0.2F) * 0.98F, 0);
                this.send(this.at(mover.feet, mover.velocity));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player rises in a column of water, lava, a ladder or a bubble column at the steady velocity there, through 12 exempt inputs. The bound follows the medium, so Boar takes the velocity the client claims.
    @ParameterizedTest(name = "{0} at {1}")
    @CsvSource({"minecraft:water,0.15", "minecraft:lava,0.039", "minecraft:ladder,0.1176", "minecraft:bubble_column,0.3"})
    void risesInAMediumThroughALongRunOfExemptInputs(String block, float rise) throws Exception {
        this.stand(GameType.SURVIVAL);
        int id = this.table().defaultIndex(block);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), id);
        }
        Vec3 feet = this.standing();
        Vec3 velocity = new Vec3(0, rise, 0);
        for (int i = 0; i < 12; i++) {
            feet = feet.add(velocity);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, velocity);
            // A climb takes a collision with a wall, or a jump.
            if (block.equals("minecraft:ladder")) {
                input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
            }
            this.send(input);
        }
        assertEquals(velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The player glides east, and the server knocks it 1.5 east, or a firework boosts it, and it glides on through 6 exempt inputs. The bound follows the glide's drag and the firework's push, so Boar takes the speed the client claims.
    @ParameterizedTest(name = "firework {0}")
    @ValueSource(booleans = {false, true})
    void glidesThroughALongRunOfExemptInputs(boolean firework) throws Exception {
        this.stand(GameType.SURVIVAL);
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.builder().definition(ELYTRA).count(1).build(), ItemData.AIR, ItemData.AIR));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        if (firework) {
            onLoop(this.session, () -> this.player.movementEffects.glideBoostTicks = 30);
            mover.firework = true;
        } else {
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            motion.setMotion(Vector3f.from(1.5F, 0, 0));
            this.server.send(motion);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            mover.velocity = new Vec3(1.5F, 0, 0);
        }
        for (int i = 0; i < 6; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.glide());
        }
        assertTrue(mover.velocity.x > 1);
        assertEquals(mover.velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // With Speed II the player sprint-jumps east on blue ice through 40 exempt inputs. Each jump adds 0.2 to the speed the ice keeps, past a walk's reach of 0.5, and the bound adds the push of each tick, so Boar takes the speed the client claims.
    @Test
    void sprintJumpsOnBlueIceThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.speedII();
        int ice = this.table().defaultIndex("minecraft:blue_ice");
        for (int x = -1; x <= 2; x++) {
            this.put(this.feet.add(x, -1, 0), ice);
        }
        Vec3 standing = this.standing();
        Mover mover = new Mover(standing);
        mover.slip = 0.989F;
        mover.speed = 0.14F;
        float fastest = 0;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            // The ice is only under the start, so the player runs on the spot.
            mover.feet = new Vec3(standing.x, mover.feet.y, standing.z);
            PlayerAuthInputPacket input = mover.step(false, false, true, true, mover.onGround);
            if (i == 0) {
                input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            }
            this.send(input);
            fastest = Math.max(fastest, mover.velocity.horizontalLength());
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertTrue(fastest > 0.5F, "fastest " + fastest);
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The player glides, and through 60 exempt inputs claims a dive and a climb of 16 in turn, and 16 east. Each input's bound starts from the velocity Boar took in the last, so the glide's lift and its speed from a fall do not feed each other, and the velocity stays within a glide's.
    @Test
    void boundsAGlideClaimingDivesAndClimbsThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        float highest = 0, fastest = 0;
        for (int i = 0; i < 60; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(mover.feet, new Vec3(16, i % 2 == 0 ? -16 : 16, 0)));
            Vec3 velocity = onLoop(this.session, () -> this.player.stateVector.velocity.clone());
            highest = Math.max(highest, velocity.y);
            fastest = Math.max(fastest, velocity.horizontalLength());
        }
        assertTrue(highest < 0.5F, "highest " + highest);
        assertTrue(fastest < 1, "fastest " + fastest);
        this.assertNothingFailed();
    }

    // The player stands on a slime block, and 5 exempt inputs each claim a fall of 3, then the next claims a bounce of 3. It has not dropped, so Boar takes no fall past the gravity, and no bounce, only a jump's lift and the 1e-4 it allows every claim.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void boundsABounceOnASlimeBlockByTheDropBeforeIt(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        Vec3 feet = this.standing();
        for (int i = 0; i < 6; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, new Vec3(0, i < 5 ? -3 : 3, 0));
            input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
            this.send(input);
        }
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) <= 0.42F + 1.1E-4F);
        this.assertNothingFailed();
    }

    // The player glides 60 up, and through 100 exempt inputs dives at a pitch of 30, or dives for 80 and then pulls up at a pitch of -40, as the client's glide moves it. The lift is charged to the horizontal speed no more than the client's glide charges it, so Boar takes each velocity the client claims.
    @ParameterizedTest(name = "pull up {0}")
    @ValueSource(booleans = {false, true})
    void divesAndPullsUpThroughALongRunOfExemptInputs(boolean pullUp) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 60, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        float highest = Float.NEGATIVE_INFINITY;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            // The player glides on the spot, so that it stays in the column it stands over.
            mover.feet = new Vec3(top.x, mover.feet.y, top.z);
            this.send(mover.glide(pullUp && i >= 80 ? -40 : 30, 0.08F));
            highest = Math.max(highest, mover.velocity.y);
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertEquals(List.of(), taken);
        assertTrue(pullUp ? highest > 0.3F : mover.velocity.horizontalLength() > 1, "highest " + highest + ", velocity " + mover.velocity);
        this.assertNothingFailed();
    }

    // The server gives the player an air drag modifier of 5, and through 10 exempt inputs the player dives with an elytra at a pitch of 80, or drifts on in a flight after a knock-back of 3 east. A glide does not read the modifier, and a flight with no key held keeps more of its speed than the modifier leaves in the air. So Boar takes each velocity the client claims.
    @ParameterizedTest(name = "in a glide: {0}")
    @ValueSource(booleans = {true, false})
    void keepsTheSpeedThatAnotherAirDragDoesNotTake(boolean glides) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        this.dragModifiers(1, 5, false);
        Vec3 top = this.standing().add(0, 60, 0);
        Mover mover;
        if (glides) {
            this.teleport(top);
            mover = new Mover(top);
            mover.airDragModifier = 5;
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
            for (int i = 0; i < 10; i++) {
                this.send(mover.glide(80, 0.08F));
            }
        } else {
            mover = new Mover(this.standing());
            mover.airDragModifier = 5;
            this.takeOff(mover);
            this.knock(Vector3f.from(3, 0, 0));
            mover.velocity = new Vec3(3, 0, 0);
        }
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(glides ? mover.glide(80, 0.08F) : mover.fly(false, false));
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // With a friction modifier of 10 and an air drag modifier of 0.5, a creative player starts a flight on the floor, and after a knock-back of 3 east flies on along the floor through exempt inputs. A flight along the floor takes the air drag modifier where a walk takes the friction modifier. So Boar takes each velocity the client claims. A level flight leaves the floor, so Boar counts the player as off the ground.
    @Test
    void keepsTheSpeedOfAFlightAlongTheFloor() throws Exception {
        this.stand(GameType.CREATIVE);
        this.dragModifiers(10, 0.5F, false);
        Mover mover = new Mover(this.standing());
        mover.creative = true;
        mover.frictionModifier = 10;
        mover.airDragModifier = 0.5F;
        this.send(mover.toggle(true, false));
        this.knock(Vector3f.from(3, 0, 0));
        mover.velocity = new Vec3(3, 0, 0);
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.fly(true, false));
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertEquals(List.of(), taken);
        assertEquals(false, onLoop(this.session, () -> this.player.entityContext.hasComponent(OnGroundFlagComponent.TYPE)));
        this.assertNothingFailed();
    }

    // A creative player flies east, or backward to the west at a negative fly speed, with 6 exempt inputs in the middle. In one case it stops the flight in the fourth of them and falls. Boar takes each velocity the client claims, and does not flag it after them.
    @ParameterizedTest(name = "fly speed {0}, sprint {1}, stops the flight {2}")
    @CsvSource({"0.05,true,false", "0.1,false,false", "0.1,true,false", "-0.05,true,false", "0.1,false,true"})
    void keepsTheSpeedOfAFlight(float flySpeed, boolean sprint, boolean stops) throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.FLY_SPEED), Set.of(Ability.MAY_FLY), flySpeed, 1));
        Mover mover = new Mover(this.standing());
        mover.creative = true;
        mover.flySpeed = flySpeed;
        this.send(mover.toggle(true, true));
        for (int i = 0; i < 3; i++) {
            this.send(mover.fly(true, false, PlayerAuthInputData.WANT_UP));
        }
        List<String> taken = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 24; i++) {
                PlayerAuthInputPacket input = !stops || i < 11 ? mover.fly(true, sprint) : i == 11 ? mover.toggle(false, true) : mover.step(false, false, true, sprint, false);
                if (sprint && i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                }
                if (i >= 8 && i < 14) {
                    onLoop(this.session, () -> this.player.lostStateInput = true);
                }
                this.send(input);
                String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
                if (!velocity.equals(mover.velocity.toString())) {
                    taken.add(i + ": " + velocity + " for " + mover.velocity);
                }
            }
            return null;
        });
        assertEquals(List.of(), taken);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A creative player starts to fly forward from rest at a high fly speed in an exempt input, or flies on level right over blocks through 4 exempt inputs. Boar takes each velocity the client claims.
    @ParameterizedTest(name = "fly speed {0}, {1} inputs before")
    @CsvSource({"1,0", "0.1,6"})
    void takesTheSpeedOfAFlightInExemptInputs(float flySpeed, int before) throws Exception {
        this.stand(GameType.CREATIVE);
        for (int x = 0; x < 16; x++) {
            this.put(this.feet.add(x, 0, 0));
        }
        this.abilities(layer(AbilityLayer.Type.BASE, Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.FLY_SPEED), Set.of(Ability.MAY_FLY, Ability.FLYING), flySpeed, 1));
        Vec3 start = this.standing().add(0, 1, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.creative = true;
        mover.flySpeed = flySpeed;
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> 2;
        for (int i = 0; i < before; i++) {
            this.send(mover.fly(true, false));
        }
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.fly(true, false));
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The server knocks a gliding player 1.5 east, and through 60 exempt inputs each input claims 16 up and 16 east. The lift costs the glide horizontal speed, and the gravity of the pitch that gives it, so the climb Boar takes dies out with the speed.
    @Test
    void boundsAGlideClimbingFromAKnockThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(1.5F, 0, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityMotionPacket.class);
        float highest = 0;
        for (int i = 0; i < 60; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(mover.feet, new Vec3(16, 16, 0)));
            highest = Math.max(highest, onLoop(this.session, () -> this.player.stateVector.velocity.y));
        }
        assertTrue(highest < 2.5F, "highest " + highest);
        this.assertNothingFailed();
    }

    // The player starts a glide 30 up at rest, and through 40 exempt inputs each input claims 16 up and 16 east. The glide has no walk, and gains speed only from a fall, so Boar's horizontal speed decays under a walk's reach of 0.5.
    @Test
    void boundsTheSpeedOfAGlideClaimingClimbsThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 high = this.standing().add(0, 30, 0);
        this.teleport(high);
        for (int i = 0; i < 40; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(high, new Vec3(16, 16, 0));
            if (i == 0) {
                input.getInputData().add(PlayerAuthInputData.START_GLIDING);
            }
            this.send(input);
        }
        float speed = onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength());
        assertTrue(speed < 0.5F, "speed " + speed);
        this.assertNothingFailed();
    }

    // The player rises from rest in a column of bubble columns that push up, or sinks from rest in one that drags down, each with water in its second layer as a server sends it, through 10 exempt inputs, with the water's drag and gravity and a push of 0.06 or a drag of 0.03 for each column in the box after the move. The bound counts the columns in the box, so Boar takes each velocity the client claims.
    @ParameterizedTest(name = "drag {0}")
    @ValueSource(booleans = {false, true})
    void movesInABubbleColumnThroughALongRunOfExemptInputs(boolean drag) throws Exception {
        this.stand(GameType.SURVIVAL);
        int id = this.table().defaultIndex("minecraft:bubble_column");
        if (drag) {
            id = this.table().index("minecraft:bubble_column", this.table().states(id).toBuilder().putBoolean("drag_down", true).build());
        }
        for (int y = 0; y < 10; y++) {
            this.put(this.feet.add(0, y, 0), id);
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"), 1);
        }
        Vec3 feet = this.standing().add(0, drag ? 6 : 0.5F, 0);
        float v = 0;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            feet = feet.add(0, v, 0);
            v = v * 0.8F - 0.005F;
            for (int y = (int) Math.floor(feet.y + 0.001F); y <= (int) Math.floor(feet.y + 1.8F - 0.001F); y++) {
                v = drag ? Math.max(-0.3F, v - 0.03F) : Math.min(0.7F, v + 0.06F);
            }
            Vec3 velocity = new Vec3(0, v, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(feet, velocity));
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The player in deep water swims against a wall, and in an exempt input hops out at it with the y velocity of 0.3 a liquid gives at a wall, then rises on. Boar takes each velocity the client claims.
    @Test
    void hopsOutOfDeepWaterInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        int water = this.table().defaultIndex("minecraft:water");
        for (int y = 0; y < 4; y++) {
            this.put(this.feet.add(0, y, 0), water);
        }
        this.put(this.feet.add(1, 3, 0), this.stoneRuntimeId);
        Vec3 feet = this.standing().add(0, 2.4F, 0);
        List<String> taken = new ArrayList<>();
        float[] ys = {0, 0.3F, (0.3F - 0.08F) * 0.98F};
        for (int i = 0; i < ys.length; i++) {
            Vec3 velocity = new Vec3(0, ys[i], 0);
            feet = feet.add(0, i == 0 ? 0 : ys[i - 1], 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, velocity);
            input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
            this.send(input);
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The player swims straight up in a column of water through 25 exempt inputs: the swim control moves the velocity 0.06 of the way to 1, with no gravity, and the water keeps 0.8 of it, so it rises to about 0.19. Boar takes each velocity the client claims.
    @Test
    void swimsUpThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        int water = this.table().defaultIndex("minecraft:water");
        for (int y = 0; y < 10; y++) {
            this.put(this.feet.add(0, y, 0), water);
        }
        Vec3 feet = this.standing().add(0, 0.5F, 0);
        float v = 0;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            feet = feet.add(0, v, 0);
            v = (v + (1 - v) * 0.06F) * 0.8F;
            Vec3 velocity = new Vec3(0, v, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(feet, velocity));
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertTrue(v > 0.19F, "velocity " + v);
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The player climbs a column of powder snow in leather boots, or climbs as a wall climber in the open, against a wall, through 5 exempt inputs that each claim the climb's 0.2 up. The climb sets 0.2 for either, so Boar takes it.
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"minecraft:powder_snow", "wall climber"})
    void climbsThroughALongRunOfExemptInputs(String climb) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (climb.equals("minecraft:powder_snow")) {
            this.wearLeatherBoots();
            for (int y = 0; y < 6; y++) {
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex(climb));
            }
        } else {
            SetEntityDataPacket data = new SetEntityDataPacket();
            data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            data.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
            data.getMetadata().setFlag(EntityFlag.WALL_CLIMBING, true);
            this.server.send(data);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityDataPacket.class);
            awaitOnLoop(this.session, () -> this.player.actorDataFlag.has(EntityFlag.WALL_CLIMBING));
        }
        Vec3 feet = this.standing().add(0, 0.5F, 0);
        Vec3 velocity = new Vec3(0, 0.2F, 0);
        for (int i = 0; i < 5; i++) {
            feet = feet.add(velocity);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, velocity);
            input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
            this.send(input);
        }
        assertEquals(velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The player stands on blue ice, and 30 exempt inputs each claim 16 east and a jump, but the player does not rise, and no block is over its head. Without a jump there is no sprint jump's 0.2, so Boar's speed stays at a walk's reach of 0.5.
    @Test
    void boundsTheSpeedOfJumpsClaimedOnIceThatDoNotRise() throws Exception {
        this.stand(GameType.SURVIVAL);
        int ice = this.table().defaultIndex("minecraft:blue_ice");
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                this.put(this.feet.add(x, -1, z), ice);
            }
        }
        Vec3 feet = this.standing();
        for (int i = 0; i < 30; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, new Vec3(16, -0.0784F, 0));
            input.getInputData().addAll(List.of(PlayerAuthInputData.VERTICAL_COLLISION, PlayerAuthInputData.START_JUMPING));
            this.send(input);
        }
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength()) <= 0.5F + 1.0E-5F);
        this.assertNothingFailed();
    }

    // With Speed II the player sprint-jumps east on blue ice under a ceiling 2 blocks over the ice through 40 exempt inputs. Each jump rises 0.2 to the ceiling, and adds 0.2 to the speed the ice keeps, so Boar takes the speed the client claims.
    @Test
    void sprintJumpsOnBlueIceUnderACeilingThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.speedII();
        int ice = this.table().defaultIndex("minecraft:blue_ice");
        for (int x = -1; x <= 2; x++) {
            this.put(this.feet.add(x, -1, 0), ice);
            this.put(this.feet.add(x, 2, 0), this.stoneRuntimeId);
        }
        Vec3 standing = this.standing();
        Mover mover = new Mover(standing);
        mover.slip = 0.989F;
        mover.speed = 0.14F;
        mover.ceiling = standing.y + 0.2F;
        float fastest = 0;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            mover.feet = new Vec3(standing.x, mover.feet.y, standing.z);
            PlayerAuthInputPacket input = mover.step(false, false, true, true, mover.onGround);
            if (i == 0) {
                input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            }
            this.send(input);
            fastest = Math.max(fastest, mover.velocity.horizontalLength());
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertTrue(fastest > 0.5F, "fastest " + fastest);
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The player climbs a ladder against its wall, or swims against a wall in deep water, through exempt inputs that claim the wall, and then claims the climb's 0.2, or the hop's 0.3, in an input without it, as at the top of a wall that ends. The client climbs and hops from the last move's collision, so Boar takes each velocity the client claims.
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"minecraft:ladder", "minecraft:water"})
    void climbsOrHopsAsTheWallEndsThroughALongRunOfExemptInputs(String block) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean ladder = block.equals("minecraft:ladder");
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(block));
        }
        Vec3 feet = this.standing().add(0, ladder ? 0.5F : 2.4F, 0);
        float[] ys = ladder ? new float[] {0.2F, 0.2F, 0.2F, 0.2F} : new float[] {0, 0, 0.3F};
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < ys.length; i++) {
            Vec3 velocity = new Vec3(0, ys[i], 0);
            feet = feet.add(velocity);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, velocity);
            if (i < ys.length - 1) {
                input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
            }
            this.send(input);
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The player climbs a tower of scaffolding with the jump held through 4 exempt inputs: the jump sets 0.15 in scaffolding before the move, then the gravity and the drag. Boar takes each velocity the client claims.
    @Test
    void climbsScaffoldingThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        int id = this.table().defaultIndex("minecraft:scaffolding");
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), id);
        }
        Vec3 feet = this.standing().add(0, 2.3F, 0);
        Vec3 velocity = new Vec3(0, (0.15F - 0.08F) * 0.98F, 0);
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            feet = feet.add(0, i == 0 ? 0 : 0.15F, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, velocity);
            input.getInputData().add(PlayerAuthInputData.JUMPING);
            this.send(input);
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // A gliding player knocked 1 east and 0.6 down lands on a slime block in an exempt run, and bounces 0.5 up keeping 0.98 east. The bounce is no glide lift, so it costs no horizontal speed, and Boar takes the velocity the client claims.
    @Test
    void bouncesAGlideOffASlimeBlockInAnExemptRun() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        int slime = this.table().defaultIndex("minecraft:slime");
        for (int x = -1; x <= 3; x++) {
            this.put(this.feet.add(x, -1, 0), slime);
        }
        Vec3 top = this.standing().add(0, 6, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        this.send(mover.fall());
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(1.0F, -0.6F, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityMotionPacket.class);
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket glide = this.at(this.standing().add(0.5F, 0.65F, 0), new Vec3(0.99F, -0.61F, 0));
        glide.getInputData().add(PlayerAuthInputData.START_GLIDING);
        this.send(glide);
        Vec3 bounce = new Vec3(0.98F, 0.5F, 0);
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket input = this.at(this.standing().add(1.49F, 0, 0), bounce);
        input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(input);
        assertEquals(bounce.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The player glides 8 up and dives at a pitch of 30 through exempt inputs until it lands. The landing stops the fall and keeps the glide's horizontal speed, which is no lift, so Boar takes the velocity the client claims.
    @Test
    void landsAGlideInAnExemptRun() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 8, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 40 && !mover.onGround; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            mover.feet = new Vec3(top.x, mover.feet.y, top.z);
            PlayerAuthInputPacket input = mover.glide(30, 0.08F);
            if (mover.onGround) {
                input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
            }
            this.send(input);
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertTrue(mover.onGround && mover.velocity.horizontalLength() > 0.3F, "velocity " + mover.velocity);
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // On blue ice, 30 exempt inputs each claim 16 east and a jump that does not rise: with the head inside a block 1 over the ice, or sneaking 1.5 high under a top slab without a sprint. Neither is a sprint jump that met a ceiling, so Boar's speed stays at a walk's reach of 0.5.
    @ParameterizedTest(name = "height {0}")
    @ValueSource(floats = {1.8F, 1.5F})
    void boundsTheSpeedOfJumpsClaimedOnIceUnderACeiling(float height) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (height != 1.8F) {
            SetEntityDataPacket data = new SetEntityDataPacket();
            data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            data.getMetadata().put(EntityDataTypes.HEIGHT, height);
            this.server.send(data);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityDataPacket.class);
            awaitOnLoop(this.session, () -> this.player.dimensions.height() == height);
        }
        int ice = this.table().defaultIndex("minecraft:blue_ice");
        int slab = this.table().defaultIndex("minecraft:oak_slab");
        int ceiling = height == 1.8F ? this.stoneRuntimeId : this.table().index("minecraft:oak_slab", this.table().states(slab).toBuilder().putString("minecraft:vertical_half", "top").build());
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                this.put(this.feet.add(x, -1, z), ice);
                this.put(this.feet.add(x, 1, z), ceiling);
            }
        }
        Vec3 feet = this.standing();
        for (int i = 0; i < 30; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, new Vec3(16, -0.0784F, 0));
            input.getInputData().addAll(List.of(PlayerAuthInputData.VERTICAL_COLLISION, PlayerAuthInputData.START_JUMPING));
            this.send(input);
        }
        float speed = onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength());
        assertTrue(speed <= 0.5F + 1.0E-5F, "speed " + speed);
        this.assertNothingFailed();
    }

    // In the top layer of a 2 by 2 field of bubble columns 4 high, with air over it, 10 exempt inputs hold the box where it is and claim 16 up. The client rises by its velocity before the columns push it, so with no rise the push starts from 0 each tick, and Boar's velocity stays near one push of the 4 columns.
    @Test
    void boundsAVelocityClaimedInTheTopOfABubbleColumn() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.bubbleField();
        Vec3 corner = new Vec3(this.feet.getX() + 2, this.feet.getY() + 3.1F, this.feet.getZ() + 1);
        for (int i = 0; i < 10; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(corner, new Vec3(0, 16, 0)));
        }
        float y = onLoop(this.session, () -> this.player.stateVector.velocity.y);
        assertTrue(y <= 0.5F, "y " + y);
        this.assertNothingFailed();
    }

    // The player rises from rest through the top of a bubble column 4 high, with water in its second layer and air over it, and on into the air, through 12 exempt inputs: the water's drag and gravity, or the air's, then a push of 0.06 for each column in the box under water, and 0.1 for the top one. Boar takes each velocity the client claims.
    @Test
    void risesOutOfTheTopOfABubbleColumnThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        int column = this.table().defaultIndex("minecraft:bubble_column");
        int water = this.table().defaultIndex("minecraft:water");
        for (int y = 0; y < 4; y++) {
            this.put(this.feet.add(0, y, 0), column);
            this.put(this.feet.add(0, y, 0), water, 1);
        }
        float bottom = this.standing().y;
        Vec3 feet = this.standing().add(0, 0.5F, 0);
        float v = 0, highest = feet.y;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            feet = feet.add(0, v, 0);
            highest = Math.max(highest, feet.y);
            boolean inWater = feet.y + 0.001F < bottom + 4;
            v = inWater ? v * 0.8F - 0.005F : (v - 0.08F) * 0.98F;
            for (int y = (int) Math.floor(feet.y + 0.001F); y <= (int) Math.floor(feet.y + 1.8F - 0.001F); y++) {
                if (y >= bottom && y < bottom + 4) {
                    v = y == bottom + 3 ? Math.min(1.8F, v + 0.1F) : Math.min(0.7F, v + 0.06F);
                }
            }
            Vec3 velocity = new Vec3(0, v, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(feet, velocity));
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertTrue(highest > bottom + 4, "highest " + highest);
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The server knocks a gliding player 1.5 east 40 up, and through 120 exempt inputs each input claims 16 east, a dive in turn with a landing in the air, with no block under it. A landing counts only on a block, so the glide pays for each rise from the dive in horizontal speed, and Boar's speed decays.
    @Test
    void boundsTheSpeedOfAGlideClaimingLandingsInTheAir() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        SetEntityMotionPacket motion = new SetEntityMotionPacket();
        motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        motion.setMotion(Vector3f.from(1.5F, 0, 0));
        this.server.send(motion);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityMotionPacket.class);
        for (int i = 0; i < 120; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            boolean landing = i % 2 == 1;
            PlayerAuthInputPacket input = this.at(mover.feet, new Vec3(16, landing ? 0 : -1, 0));
            if (landing) {
                input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
            }
            this.send(input);
        }
        float speed = onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength());
        assertTrue(speed < 1, "speed " + speed);
        this.assertNothingFailed();
    }

    // The server puts a 2 by 2 field of bubble columns 4 high one block east of the player, with water in their second layer, and the client answers.
    private void bubbleField() throws Exception {
        int column = this.table().defaultIndex("minecraft:bubble_column");
        int water = this.table().defaultIndex("minecraft:water");
        for (int x = 1; x <= 2; x++) {
            for (int z = 0; z <= 1; z++) {
                for (int y = 0; y < 4; y++) {
                    this.put(this.feet.add(x, y, z), column);
                    this.put(this.feet.add(x, y, z), water, 1);
                }
            }
        }
    }

    // The player stands, jumps and starts a glide near the top of the jump, all in exempt inputs, then glides on through inputs Boar checks. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void startsAGlideFromAJumpInAnExemptRun(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.elytra();
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.jump());
            for (int i = 0; i < 5; i++) {
                onLoop(this.session, () -> this.player.lostStateInput = true);
                this.send(mover.fall());
            }
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
            for (int i = 0; i < 3; i++) {
                onLoop(this.session, () -> this.player.lostStateInput = true);
                this.send(mover.glide());
            }
            for (int i = 0; i < 4; i++) {
                this.send(mover.glide());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // In a glide the server sends one flag that is off and in another flag word than GLIDING. The client then keeps its flags of the word the server did not send, so the player glides on, and Boar predicts each velocity.
    @Test
    void glidesOnThroughFlagsOfAnotherWord() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.glide(30, 0.08F, PlayerAuthInputData.START_GLIDING));
            for (int i = 0; i < 20; i++) {
                if (i == 5) {
                    SetEntityDataPacket data = new SetEntityDataPacket();
                    data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                    data.getMetadata().setFlag(EntityFlag.CRAWLING, false);
                    this.server.send(data);
                    this.server.send(new Flush());
                    this.answerLatencyAfter(SetEntityDataPacket.class);
                }
                this.send(mover.glide(30, 0.08F));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server sends the player's two flag words one at a time, or only the second, and Boar corrects a wrong move. The flags Boar sends with the correction hold the words the server sent, and no other, since that would switch off the client's flags in it.
    @ParameterizedTest(name = "first word sent {0}")
    @ValueSource(booleans = {true, false})
    void correctsWithBothFlagWordsOfTheServer(boolean first) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (EntityFlag flag : first ? List.of(EntityFlag.HAS_GRAVITY, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE) : List.of(EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE)) {
            SetEntityDataPacket data = new SetEntityDataPacket();
            data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            data.getMetadata().setFlag(flag, true);
            this.server.send(data);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityDataPacket.class);
        }
        this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
        this.send(this.at(this.standing().add(0, 2, 0), Vec3.ZERO));
        List<BedrockPacket> toClient = this.toClient();
        assertTrue(toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        List<Map<EntityFlag, Boolean>> sent = flagsSent(toClient);
        assertEquals(1, sent.size());
        assertEquals(first ? true : null, sent.getFirst().get(EntityFlag.HAS_GRAVITY));
        assertEquals(true, sent.getFirst().get(EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE));
        this.assertNothingFailed();
    }

    // The player starts a crawl or a glide of its own after the server sent all its flags without it, and Boar corrects a wrong move. The flags Boar sends with the correction keep it, unless the server ended it in a packet that the client has not answered.
    @ParameterizedTest(name = "{0}, ended by the server: {1}")
    @CsvSource({"CRAWLING, false", "GLIDING, false", "CRAWLING, true", "GLIDING, true"})
    void correctsWithTheCrawlOrTheGlideOfThePlayer(EntityFlag flag, boolean ended) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(flag == EntityFlag.GLIDING ? mover.glide(PlayerAuthInputData.START_GLIDING) : mover.step(false, false, false, false, false, PlayerAuthInputData.START_CRAWLING));
        List<NetworkStackLatencyPacket> latency = new ArrayList<>();
        if (ended) {
            SetEntityDataPacket data = new SetEntityDataPacket();
            data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            data.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
            data.getMetadata().setFlag(EntityFlag.CRAWLING, false);
            this.server.send(data);
            this.server.send(new Flush());
            latency = this.latencyAfter(SetEntityDataPacket.class);
        }
        this.send(this.at(mover.feet.add(0, 2, 0), Vec3.ZERO));
        List<BedrockPacket> toClient = this.toClient();
        assertTrue(toClient.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertEquals(List.of(!ended), flagsSent(toClient).stream().map(flags -> flags.getOrDefault(flag, false)).toList());
        for (NetworkStackLatencyPacket packet : latency) {
            this.answer(packet);
        }
        awaitOnLoop(this.session, () -> this.player.actorDataFlag.has(flag) != ended);
        this.assertNothingFailed();
    }

    private static List<Map<EntityFlag, Boolean>> flagsSent(List<BedrockPacket> packets) {
        return packets.stream().filter(SetEntityDataPacket.class::isInstance).<Map<EntityFlag, Boolean>>map(packet -> ((SetEntityDataPacket) packet).getMetadata().getFlags()).toList();
    }

    // With Slow Falling the player starts a glide, the server knocks it 1.5 east and 0.6 up, and it glides on at pitch 0 through inputs Boar checks. doGlideMoveSystem (1051ce3fc) takes Slow Falling's gravity of 0.01 while the glide rises too, so Boar predicts each velocity. Not flagged.
    @Test
    void glidesUpWithSlowFalling() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        this.effect(27, 0);
        awaitOnLoop(this.session, () -> this.player.hasEffect(Effect.SLOW_FALLING));
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.glide(0, 0.01F, PlayerAuthInputData.START_GLIDING));
            SetEntityMotionPacket motion = new SetEntityMotionPacket();
            motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            motion.setMotion(Vector3f.from(1.5F, 0.6F, 0));
            this.server.send(motion);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            mover.velocity = new Vec3(1.5F, 0.6F, 0);
            for (int i = 0; i < 20; i++) {
                this.send(mover.glide(0, 0.01F));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A player with Levitation dies in the air, and its client sends no input until the server's RespawnPacket puts it back into the world. With the health still at 0 then, the client takes away its effects and ends its glide, and the player falls. With the health up before the RespawnPacket it keeps the effects, and rises. Not flagged.
    @ParameterizedTest(name = "the health comes before the RespawnPacket: {0}")
    @ValueSource(booleans = {false, true})
    void respawnsWithTheEffectsTheClientKeeps(boolean healthFirst) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 10, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            if (!healthFirst) {
                this.send(mover.glide(0, 0.08F, PlayerAuthInputData.START_GLIDING));
                for (int i = 0; i < 4; i++) {
                    this.send(mover.glide(0, 0.08F));
                }
            }
            this.effect(24, 0);
            this.attributes(new AttributeData("minecraft:health", 0, 20, 0, 20));
            awaitOnLoop(this.session, this.player::isDead);
            UpdateAttributesPacket health = new UpdateAttributesPacket();
            health.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            health.setAttributes(List.of(new AttributeData("minecraft:health", 0, 20, 20, 20)));
            if (healthFirst) {
                this.server.send(health);
            }
            this.server.send(respawn(top));
            this.server.send(new Flush());
            this.answerLatencyAfter(RespawnPacket.class);
            awaitOnLoop(this.session, () -> !this.player.isDead());
            Vec3 feet = top;
            float velocity = 0;
            for (int i = 0; i < 8; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = (healthFirst ? velocity + (0.05F - velocity) * 0.2F : velocity - 0.08F) * 0.98F;
                this.send(this.at(feet, new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server sends a walking or jumping player a RespawnPacket for a place on the floor or 10 blocks up, alone or with a MovePlayerPacket of the mode RESPAWN behind it as Geyser does. The client is there at once and walks on from rest, on the ground or in the air as before unless the MovePlayerPacket says otherwise. The distances are a real client's, but for the jump, which nobody measured. Not flagged.
    @ParameterizedTest(name = "{0} blocks up, with a MovePlayerPacket: {1}, in a jump: {2}")
    @CsvSource({"0, false, false, 0.1372 0.3493 0.6023 0.8777", "10, false, false, 0.1372 0.3493 0.4847 0.6276", "0, true, false, 0.0196 0.0570 0.2283 0.4590", "10, true, false, 0.0196 0.0570 0.1107 0.1791", "10, false, true, 0.0196 0.0570 0.1107 0.1791"})
    void walksOnFromWhereARespawnPacketPutsIt(int up, boolean move, boolean jump, String distances) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.14F, 0, Float.MAX_VALUE, 0.14F, List.of()));
        Mover mover = new Mover(this.standing());
        mover.speed = 0.14F;
        Vec3 place = this.standing().add(0, up, 0);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(mover.step(false, false, true, false, jump && i == 0));
            }
            RespawnPacket respawn = respawn(place);
            this.server.send(respawn);
            if (move) {
                MovePlayerPacket same = new MovePlayerPacket();
                same.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                same.setMode(MovePlayerPacket.Mode.RESPAWN);
                same.setPosition(respawn.getPosition());
                same.setRotation(Vector3f.ZERO);
                this.server.send(same);
                mover.onGround = false;
            }
            this.server.send(new Flush());
            if (move) {
                this.answerLatencyAfter(MovePlayerPacket.class);
            } else {
                this.answerLatencyAfter(RespawnPacket.class);
            }
            awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 0);
            mover.feet = place;
            mover.velocity = Vec3.ZERO;
            for (String distance : distances.split(" ")) {
                this.send(mover.step(false, false, true, false, false));
                assertEquals(Float.parseFloat(distance), mover.feet.x - place.x, 1.0E-4F);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server puts the player into the world at these feet.
    private static RespawnPacket respawn(Vec3 feet) {
        RespawnPacket respawn = new RespawnPacket();
        respawn.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        respawn.setState(RespawnPacket.State.SERVER_READY);
        respawn.setPosition(Vector3f.from(feet.x, feet.y + EYES, feet.z));
        return respawn;
    }

    // The player starves to death. Its client starts over with full food, so it can sprint. Not flagged.
    @Test
    void sprintsAfterItStarved() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.attributes(new AttributeData("minecraft:player.hunger", 0, 20, 0, 20), new AttributeData("minecraft:health", 0, 20, 0, 20));
            this.server.send(respawn(mover.feet));
            this.attributes(new AttributeData("minecraft:health", 0, 20, 20, 20));
            for (int i = 0; i < 8; i++) {
                PlayerAuthInputPacket input = mover.step(false, false, true, true, false);
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player dies while it swims, and the server puts it back into the same water. Its client no longer swims, so it sinks. Not flagged.
    @Test
    void sinksAfterItDiedInASwim() throws Exception {
        Vec3 start = this.swimInALane(0).feet;
        List<String> flags = this.flagsWhile(() -> {
            this.attributes(new AttributeData("minecraft:health", 0, 20, 0, 20));
            this.server.send(respawn(start));
            this.attributes(new AttributeData("minecraft:health", 0, 20, 20, 20));
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 10; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = velocity * 0.8F - 0.005F;
                this.send(this.at(feet, new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A dead player's client sends no input. A player that sends some all the same may only claim to stand still, also after a knock-back.
    @Test
    void doesNotMoveWhileDead() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 top = this.standing().add(0, 10, 0);
        this.teleport(top);
        List<String> flags = this.flagsWhile(() -> {
            this.attributes(new AttributeData("minecraft:health", 0, 20, 0, 20));
            for (int i = 0; i < 6; i++) {
                if (i == 3) {
                    this.knock(Vector3f.from(0.4F, 0.4F, 0));
                }
                this.send(this.at(top, Vec3.ZERO));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertFalse(this.flagsWhile(() -> {
            this.send(this.at(top.add(0.3F, 0, 0), Vec3.ZERO));
            return null;
        }).isEmpty());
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

    // With mitigations off a player on the floor claims a velocity of 2 blocks east in one of the player's first 10 inputs, which Boar does not check, and moves by it in the next input. Boar takes the claimed velocity only within what the client can reach this tick, so the move is flagged.
    @Test
    void boundsAVelocityClaimedInAnUncheckedInputWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        Vec3 feet = this.standing();
        onLoop(this.session, () -> this.player.tick = 3);
        this.send(this.at(feet, new Vec3(2, -0.0784F, 0)));
        onLoop(this.session, () -> this.player.tick = 10);
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.x) < 1);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(feet.add(2, 0, 0), new Vec3(2 * 0.546F, -0.0784F, 0)));
            return null;
        });
        assertTrue(!flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // With mitigations off, four of the player's first 10 inputs, which Boar does not check, each claim 0.49 up over Boar's own velocity. The bound starts from the velocity before the run, so the lift does not add up: Boar's velocity stays at most that plus 0.5.
    @Test
    void boundsTheLiftOfARunOfUncheckedInputsWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(true);
        Vec3 feet = this.standing();
        onLoop(this.session, () -> this.player.tick = 3);
        for (int i = 0; i < 4; i++) {
            float y = onLoop(this.session, () -> this.player.stateVector.velocity.y);
            float claim = i == 0 ? 0.41F : (y - 0.08F) * 0.98F + 0.49F;
            feet = feet.add(0, Math.max(claim, 0), 0);
            this.send(this.at(feet, new Vec3(0, claim, 0)));
        }
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) <= 0.5F);
        this.assertNothingFailed();
    }

    // With mitigations off a flying player sprints east at about 0.9 blocks a tick into a change of dimension, and the first input after the loading screen claims 3 blocks east. The teleport of the change leaves the client at rest, so Boar takes at most 0.5 of the claim.
    @Test
    void boundsASpeedClaimedAfterAFastFlightIntoALoadingScreenWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(true);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        PlayerAuthInputPacket sprint = mover.fly(true, true);
        sprint.getInputData().add(PlayerAuthInputData.START_SPRINTING);
        this.send(sprint);
        for (int i = 0; i < 20; i++) {
            this.send(mover.fly(true, true));
        }
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength()) > 0.8F);
        this.changeDimension(mover, mover.feet);
        this.send(this.at(mover.feet.add(3, 0, 0), new Vec3(3, 0, 0)));
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.horizontalLength()) <= 0.5F + 1.0E-5F);
        this.assertNothingFailed();
    }

    // With Levitation X the player goes to the Nether, and rises toward 0.5 blocks a tick from the end of the loading screen. Not flagged.
    @ParameterizedTest(name = "mitigations off {0}")
    @ValueSource(booleans = {false, true})
    void levitatesThroughTheInputsAfterALoadingScreen(boolean off) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(off);
        this.effect(24, 9);
        awaitOnLoop(this.session, () -> this.player.hasEffect(Effect.LEVITATION));
        Mover mover = new Mover(this.standing());
        this.changeDimension(mover, mover.feet);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 12; i++) {
                // LevitationSystem: the velocity moves a fifth of the way to 0.05 for each level, then the drag
                mover.feet = mover.feet.add(0, mover.velocity.y, 0);
                mover.velocity = new Vec3(0, (mover.velocity.y + (0.5F - mover.velocity.y) * 0.2F) * 0.98F, 0);
                this.send(this.at(mover.feet, mover.velocity));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // With mitigations off the player stands on a slime block, the server teleports it where it stands, and the input that takes the teleport claims a fall of 12. Boar takes no fall faster than its own by more than the acceptance threshold, so it does not bounce the next inputs up from it.
    @Test
    void boundsAFallClaimedInTheInputThatTakesATeleportWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(true);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        Vec3 feet = this.standing();
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(Vector3f.from(feet.x, feet.y + EYES, feet.z));
        teleport.setRotation(Vector3f.from(0, -90, -90));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        this.answerLatencyAfter(MovePlayerPacket.class);
        awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 0);
        PlayerAuthInputPacket handle = this.at(feet, new Vec3(0, -12, 0));
        handle.getInputData().addAll(List.of(PlayerAuthInputData.HANDLE_TELEPORT, PlayerAuthInputData.VERTICAL_COLLISION));
        this.send(handle);
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) > -1);
        this.assertNothingFailed();
    }

    // With mitigations off the player goes to the Nether onto a slime block, and stays in the loading screen for 40 inputs, then the first input after it claims a bounce of 5 up. The client does not move in the screen, so the run starts at rest after it, and Boar takes at most a bounce from a fall of 0.5.
    @Test
    void boundsABounceAfterALongLoadingScreenWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(true);
        Mover mover = new Mover(this.standing());
        Vec3 target = this.standing();
        this.changeDimension(mover, target, 40);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        this.send(this.at(target, new Vec3(0, 5, 0)));
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) <= 0.5F + 1.0E-5F);
        this.assertNothingFailed();
    }

    // With mitigations off the player glides, and while the client holds back the answer to a teleport it claims a dive and a climb of 16 in turn, and 16 east, through 40 inputs Boar does not check. Each input's bound starts from the velocity Boar took in the last, so the velocity stays within a glide's.
    @Test
    void boundsAGlideClaimingDivesAndClimbsWhileATeleportWaitsWithMitigationsOff() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.mitigationsOff(true);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 12; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(PlayerAuthInputData.START_GLIDING));
        Vec3 target = top.add(0, 20, 0);
        MovePlayerPacket teleport = new MovePlayerPacket();
        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        teleport.setPosition(Vector3f.from(target.x, target.y + EYES, target.z));
        teleport.setRotation(Vector3f.from(0, -90, -90));
        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        this.server.send(teleport);
        this.server.send(new Flush());
        float highest = 0;
        for (int i = 0; i < 40; i++) {
            this.sendHolding(this.at(mover.feet, new Vec3(16, i % 2 == 0 ? -16 : 16, 0)));
            highest = Math.max(highest, onLoop(this.session, () -> this.player.stateVector.velocity.y));
        }
        assertTrue(onLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports()) > 0);
        assertTrue(highest < 0.5F, "highest " + highest);
        this.assertNothingFailed();
    }

    // ---- blocks ----

    // The player stands on scaffolding, or on powder snow in leather boots, with the block's top at 301, 256 or 255. ScaffoldingBlock::getCollisionShape holds the box from 1e-6 under the block's top, and PowderSnowBlock::getCollisionShape from FLT_EPSILON under it, which at 301 round to the top itself, and the feet height Boar takes from the claimed eye height is a float step under the top at 256 and 255, within the float error of that height. So the player stands on the block. Not flagged.
    @ParameterizedTest(name = "{0} at {1}")
    @CsvSource({"minecraft:scaffolding,300", "minecraft:powder_snow,300", "minecraft:scaffolding,255", "minecraft:powder_snow,254"})
    void standsOnABlockHighInTheWorld(String block, int y) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (block.equals("minecraft:powder_snow")) {
            this.wearLeatherBoots();
        }
        this.put(Vector3i.from(this.feet.getX(), y, this.feet.getZ()), this.table().defaultIndex(block));
        Vec3 top = new Vec3(this.standing().x, y + 1, this.standing().z);
        this.teleport(top);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(this.at(top, new Vec3(0, -0.0784F, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player falls onto a pile of powder snow two blocks high. After a fall of more than 2.5 blocks it stands for one input 0.1 under the top and then sinks, in leather boots to the top of the next block of snow (PowderSnowBlock::getCollisionShape 109d2e484). After a shorter fall it goes right in, or stands on the top in leather boots. Not flagged.
    @ParameterizedTest(name = "{0} blocks, leather boots: {1}")
    @CsvSource({"3.4,false", "3.4,true", "2.4,false", "2.4,true"})
    void fallsOntoPowderSnow(float height, boolean leatherBoots) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (leatherBoots) {
            this.wearLeatherBoots();
        }
        for (int y = 0; y < 2; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:powder_snow"));
        }
        float floor = this.feet.getY(), top = floor + 2;
        this.teleport(this.standing().add(0, 2 + height, 0));
        List<Float> stops = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            float y = top + height, velocity = 0, fallen = 0;
            boolean slowed = false;
            for (int i = 0; i < 24; i++) {
                float move = slowed ? velocity * 1.5F : velocity;
                float under = y >= top && fallen > 2.5F ? top - 0.1F : !leatherBoots ? floor : y >= top ? top : y >= top - 1 ? top - 1 : floor;
                boolean stopped = y + move <= under;
                float to = stopped ? under : y + move;
                fallen = stopped ? 0 : fallen + y - to;
                y = to;
                velocity = ((stopped || slowed ? 0 : velocity) - 0.08F) * 0.98F;
                slowed = y < top;
                if (slowed) {
                    fallen = 0;
                }
                if (stopped) {
                    stops.add(y - floor);
                }
                this.send(this.at(new Vec3(this.standing().x, y, this.standing().z), new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(height > 2.5F ? 1.9F : leatherBoots ? 2 : 0, stops.getFirst(), 1.0E-5F);
        this.assertNothingFailed();
    }

    // The player has fallen 4 blocks and moves down by 0.3. Air and a spin without a hit leave the fall distance. A hit, water, a climb and the start of a flight end it before the move, lava halves it, also with water beside it, and a slow glide sets it to 1. A flight, scaffolding and Slow Falling end it after the move.
    @ParameterizedTest(name = "{0}")
    @CsvSource({"air,4,true", "spin,4,true", "spin with two hits,0,true", "minecraft:water,0,true", "minecraft:lava,2,true", "lava beside water,2,true", "glide,1,true", "flight,0,false", "start of a flight,0,true", "stop of a flight,0,false", "minecraft:vine,0,true", "minecraft:scaffolding,0,false", "Slow Falling,0,false"})
    void endsAFall(String place, float before, boolean movesAfter) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 feet = this.standing().add(0, 10.5F, place.equals("lava beside water") ? 0.5F : 0);
        for (int y = 9; y < 13; y++) {
            if (place.startsWith("minecraft:")) {
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex(place));
            } else if (place.equals("lava beside water")) {
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:lava"));
                this.put(this.feet.add(0, y, 1), this.table().defaultIndex("minecraft:water"));
            }
        }
        switch (place) {
            case "glide" -> this.elytra();
            case "Slow Falling" -> this.effect(27, 0);
            case "start of a flight" -> this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
            case "flight", "stop of a flight" -> this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
            case "spin with two hits" -> {
                this.entity(PIG_RUNTIME_ID, "minecraft:pig", feet.add(1, 0, 0));
                this.entity(PIG_RUNTIME_ID + 1, "minecraft:pig", feet.add(-1, 0, 0));
            }
        }
        this.teleport(feet);
        if (place.startsWith("spin")) {
            this.arm(1);
        }
        onLoop(this.session, () -> {
            this.player.fallDistance.fallDistance = 4;
            this.player.stateVector.velocity = new Vec3(0, -0.3F, 0);
            this.player.actorDataFlag.set(EntityFlag.GLIDING, place.equals("glide"));
            return null;
        });
        PlayerAuthInputPacket input = this.at(feet.add(0, -0.3F, 0), new Vec3(0, -0.3724F, 0));
        if (place.startsWith("spin")) {
            spin(input, PlayerAuthInputData.START_SPIN_ATTACK);
        }
        if (place.equals("spin with two hits")) {
            input.getInputData().add(PlayerAuthInputData.STOP_SPIN_ATTACK);
        }
        if (place.endsWith("of a flight")) {
            input.getInputData().add(place.startsWith("start") ? PlayerAuthInputData.START_FLYING : PlayerAuthInputData.STOP_FLYING);
        }
        this.send(input);
        float move = onLoop(this.session, () -> this.player.afterCollision.y);
        assertTrue(move < 0, "moved " + move);
        assertEquals(movesAfter ? before - move : before, onLoop(this.session, () -> this.player.fallDistance.fallDistance), 1.0E-6F);
        this.assertNothingFailed();
    }

    @ParameterizedTest
    @ValueSource(strings = {"teleport", "seat"})
    void endsAFallOnATeleportOrASeat(String how) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
        onLoop(this.session, () -> this.player.fallDistance.fallDistance = 4);
        if (how.equals("teleport")) {
            this.teleport(this.standing().add(0, 3, 0));
        } else {
            this.seat(this.standing());
            this.send(this.at(this.standing(), Vec3.ZERO));
        }
        assertEquals(0, onLoop(this.session, () -> this.player.fallDistance.fallDistance), 1.0E-6F);
        this.assertNothingFailed();
    }

    // The player stands on the corner of a block of powder snow at its head, with no snow at its feet. The snow slows it there too, for the next move.
    @Test
    void isSlowedByPowderSnowAtItsHead() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, 1, 0), this.table().defaultIndex("minecraft:powder_snow"));
        Vec3 corner = new Vec3(this.feet.getX(), this.feet.getY(), this.feet.getZ());
        this.teleport(corner);
        this.send(this.at(corner, new Vec3(0, -0.0784F, 0)));
        awaitOnLoop(this.session, () -> this.player.blockMovementSlowdownMultiplier.stuckSpeedMultiplier.y == 1.5F);
        this.assertNothingFailed();
    }

    // The player flies through a cobweb at full speed. Only a player with instant build, as in creative, is not slowed, so Boar flags any other (BlockMovementSlowdownMultiplierSystem::immunePlayer 1050c8964).
    @ParameterizedTest(name = "instabuild: {0}")
    @ValueSource(booleans = {true, false})
    void fliesThroughACobweb(boolean instabuild) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING, Ability.INSTABUILD), instabuild ? Set.of(Ability.MAY_FLY, Ability.INSTABUILD) : Set.of(Ability.MAY_FLY)));
        Mover mover = this.takeOff();
        for (int y = 0; y < 3; y++) {
            this.put(Vector3i.from(this.feet.getX() + 2, (int) mover.feet.y + y, this.feet.getZ()), this.table().defaultIndex("minecraft:web"));
        }
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 14; i++) {
                this.send(mover.fly(true, false));
            }
            return null;
        });
        assertEquals(instabuild, flags.isEmpty(), flags.toString());
        this.assertNothingFailed();
    }

    // ---- the sneak slowdown ----

    // The player walks east in leggings of Swift Sneak III, sneaks in inputs 1 to 4, lets go of the key for input 5 only, sneaks in inputs 6 to 8, and stands up. The client takes the multiplier of the tick before, which has the enchantment only once the flag is on (SneakingSystem 104c6e5a4). Not flagged.
    @Test
    void sneaksInSwiftSneakLeggings() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearSwiftSneak(3);
        float[] slowdowns = {1, 0.3F, 0.3F, 0.75F, 0.75F, 0.75F, 0.75F, 0.3F, 0.75F, 0.75F, 1, 1};
        this.assertWalks(slowdowns, Map.of(1, PlayerAuthInputData.START_SNEAKING, 5, PlayerAuthInputData.STOP_SNEAKING, 6, PlayerAuthInputData.START_SNEAKING, 9, PlayerAuthInputData.STOP_SNEAKING), Set.of(1, 2, 3, 4, 6, 7, 8));
    }

    // The player walks east in leggings of Swift Sneak III and crawls from input 1 to 5, without a sneak. The flag slows it from the next input on, and the enchantment counts one input later. Not flagged.
    @Test
    void crawlsInSwiftSneakLeggings() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearSwiftSneak(3);
        this.assertWalks(new float[] {1, 1, 0.3F, 0.75F, 0.75F, 0.75F, 1, 1}, Map.of(1, PlayerAuthInputData.START_CRAWLING, 5, PlayerAuthInputData.STOP_CRAWLING), Set.of());
    }

    // The player changes leggings of Swift Sneak I for a pair of level III, at once or with a pair without the enchantment between them. The client keeps the first level until the player wears a pair without it. Not flagged.
    @ParameterizedTest(name = "a pair without it between them: {0}")
    @ValueSource(booleans = {false, true})
    void keepsTheFirstSwiftSneakLevel(boolean between) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearSwiftSneak(1);
        if (between) {
            this.wearSwiftSneak(0);
        }
        this.wearSwiftSneak(3);
        float level = between ? 0.75F : 0.45F;
        this.assertWalks(new float[] {0.3F, 0.3F, level, level}, Map.of(0, PlayerAuthInputData.START_SNEAKING), Set.of(0, 1, 2, 3));
    }

    // The player wears leggings of Swift Sneak III. The server's metadata takes the sneak flag from it while it holds the key, or gives it the flag without the key. The client puts the flag right in the next input, and one input has the slowdown without the enchantment. Not flagged.
    @ParameterizedTest(name = "holds the key: {0}")
    @ValueSource(booleans = {false, true})
    void putsRightTheSneakFlagOfTheServer(boolean sneaks) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.wearSwiftSneak(3);
        if (!sneaks) {
            this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.SNEAKING);
            this.assertWalks(new float[] {0.3F, 1, 1}, Map.of(0, PlayerAuthInputData.STOP_SNEAKING), Set.of());
            return;
        }
        Mover mover = new Mover(this.standing());
        this.send(mover.step(false, false, false, false, false, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.START_SNEAKING));
        this.send(mover.step(false, false, false, false, false, PlayerAuthInputData.SNEAK_DOWN));
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
        this.assertWalks(new float[] {0.75F, 0.3F, 0.75F, 0.75F}, Map.of(0, PlayerAuthInputData.START_SNEAKING), Set.of(0, 1, 2, 3));
    }

    // The player holds one of these keys and does not start to sneak. The key alone slows it. Not flagged.
    @ParameterizedTest
    @EnumSource(value = PlayerAuthInputData.class, names = {"SNEAK_DOWN", "DESCEND"})
    void isSlowedByTheKeyAlone(PlayerAuthInputData key) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        mover.slowdown = 0.3F;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(mover.step(false, false, true, false, false, key));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player flies down and east with the sneak key and the sneak flag, which do not slow a flight. Not flagged.
    @Test
    void isNotSlowedInAFlight() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        List<String> flags = this.flagsWhile(() -> {
            Mover mover = this.takeOff();
            this.send(mover.fly(true, false, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.START_SNEAKING));
            for (int i = 0; i < 4; i++) {
                this.send(mover.fly(true, false, PlayerAuthInputData.WANT_DOWN, PlayerAuthInputData.SNEAK_DOWN));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player sneaks east on the floor of a lava pool, a water pool, or a pool with lava on one side of it and water on the other. Lava does not lift the slowdown, and water does, but not with lava beside it. Not flagged.
    @ParameterizedTest(name = "in {0} and {1}")
    @CsvSource({"minecraft:lava, minecraft:lava, 0.3, 0.5", "minecraft:water, minecraft:water, 1, 0.8", "minecraft:lava, minecraft:water, 0.3, 0.5"})
    void sneaksInALiquid(String north, String south, float slowdown, float kept) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = -1; x < 4; x++) {
            for (int z = -1; z < 3; z++) {
                this.put(this.feet.add(x, 0, z), this.table().defaultIndex(z < 1 ? north : south));
            }
        }
        Vec3 start = this.standing().add(0, 0, 0.5F);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 10; i++) {
                velocity += 0.98F * slowdown * 0.02F;
                feet = feet.add(velocity, 0, 0);
                velocity *= kept;
                PlayerAuthInputPacket input = this.at(feet, new Vec3(velocity, -0.02F, 0));
                input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.UP));
                input.setMotion(Vector2f.from(0, slowdown));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player stands in lava with its head in water. It is not in water, but its eyes are under it.
    @Test
    void standsInLavaWithItsHeadInWater() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet, this.table().defaultIndex("minecraft:lava"));
        this.put(this.feet.add(0, 1, 0), this.table().defaultIndex("minecraft:water"));
        this.teleport(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(this.standing(), new Vec3(0, -0.02F, 0)));
            return null;
        });
        assertFalse(onLoop(this.session, () -> this.player.entityContext.hasComponent(WasInWaterFlagComponent.TYPE)));
        assertTrue(onLoop(this.session, () -> this.player.entityContext.hasComponent(ActorHeadInWaterFlagComponent.TYPE)));
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The water around a swimming player goes away while it holds the sneak key. It still swims at the start of the next input, so the key slows it from the one after that. Not flagged.
    @Test
    void isNotSlowedWhileItStillSwims() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 3; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        Vec3 start = this.standing().add(0, 1, 0);
        this.teleport(start);
        this.swimLevel(start);
        for (int y = 0; y < 3; y++) {
            this.put(this.feet.add(0, y, 0), this.airRuntimeId);
        }
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            PlayerAuthInputPacket stop = mover.step(false, false, true, false, false, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.STOP_SWIMMING);
            this.send(stop);
            mover.slowdown = 0.3F;
            for (int i = 0; i < 4; i++) {
                this.send(mover.step(false, false, true, false, false, PlayerAuthInputData.SNEAK_DOWN));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player walks east with these slowdowns, one for each input, these changes of a flag, and the sneak key held in these inputs. Not flagged.
    private void assertWalks(float[] slowdowns, Map<Integer, PlayerAuthInputData> changes, Set<Integer> held) throws Exception {
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < slowdowns.length; i++) {
                mover.slowdown = slowdowns[i];
                PlayerAuthInputPacket input = mover.step(false, false, true, false, false);
                if (changes.containsKey(i)) {
                    input.getInputData().add(changes.get(i));
                }
                if (held.contains(i)) {
                    input.getInputData().add(PlayerAuthInputData.SNEAK_DOWN);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // ---- friction and air drag ----

    // The server changes the player's friction and air drag modifiers, and gives it the USES_LEGACY_FRICTION flag or not. With the flag the friction modifier does not count. The player walks, stops, jumps, flies and comes down. Not flagged.
    @ParameterizedTest(name = "friction {0}, air drag {1}, legacy friction {2}")
    @CsvSource({"0.2, 1, false", "4, 1, false", "1, 0, false", "1, 3, false", "0.5, 20, false", "1.5, 3, true", "0.2, 1, true"})
    void movesWithOtherFrictionAndAirDrag(float friction, float airDrag, boolean legacy) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.dragModifiers(friction, airDrag, legacy);
        Mover mover = new Mover(this.standing());
        mover.frictionModifier = friction;
        mover.airDragModifier = airDrag;
        mover.legacyFriction = legacy;
        List<String> flags = this.flagsWhile(() -> {
            this.walkJumpAndFly(mover);
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server gives a walking player the USES_LEGACY_FRICTION flag and takes it away again. Only without it the friction modifier counts. Not flagged.
    @Test
    void takesItsFrictionModifierAgainWithoutLegacyFriction() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.dragModifiers(0.2F, 1, false);
        Mover mover = new Mover(this.standing());
        mover.frictionModifier = 0.2F;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 18; i++) {
                if (i == 6 || i == 12) {
                    mover.legacyFriction = i == 6;
                    this.actorFlags(mover.legacyFriction ? new EntityFlag[]{EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.USES_LEGACY_FRICTION} : new EntityFlag[]{EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION});
                }
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // As above, but the client does not count the modifiers without the flag, or counts the friction modifier with it. Flagged.
    @ParameterizedTest(name = "friction {0}, air drag {1}, legacy friction {2}")
    @CsvSource({"4, 1, false", "1, 3, false", "0.2, 1, true"})
    void flagsAPlayerWithTheWrongFrictionOrAirDrag(float friction, float airDrag, boolean legacy) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.dragModifiers(friction, airDrag, legacy);
        Mover mover = new Mover(this.standing());
        mover.frictionModifier = legacy ? friction : 1;
        List<String> flags = this.flagsWhile(() -> {
            this.walkJumpAndFly(mover);
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // The server lets the player fly, gives it these modifiers, and the flag or not, and the client answers.
    private void dragModifiers(float friction, float airDrag, boolean legacy) throws Exception {
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        this.attributes(new AttributeData("minecraft:friction_modifier", 0, 2048, friction, 1), new AttributeData("minecraft:air_drag_modifier", 0, 2048, airDrag, 1));
        this.actorFlags(legacy ? new EntityFlag[]{EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.USES_LEGACY_FRICTION} : new EntityFlag[]{EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION});
    }

    // The server gives the player these attributes, and the client answers.
    private void attributes(AttributeData... attributes) throws Exception {
        UpdateAttributesPacket packet = new UpdateAttributesPacket();
        packet.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        packet.setAttributes(List.of(attributes));
        this.server.send(packet);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateAttributesPacket.class);
    }

    // The server sends the player's size, and the client answers.
    private void size(float width, float height) throws Exception {
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        data.getMetadata().put(EntityDataTypes.WIDTH, width);
        data.getMetadata().put(EntityDataTypes.HEIGHT, height);
        this.server.send(data);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
    }

    // The server sets the player's health, by a SetHealthPacket or by its attribute, and the client answers.
    private void health(int health, boolean setHealth) throws Exception {
        if (!setHealth) {
            this.attributes(new AttributeData("minecraft:health", 0, 20, health, 20));
            return;
        }
        SetHealthPacket packet = new SetHealthPacket();
        packet.setHealth(health);
        this.server.send(packet);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetHealthPacket.class);
    }

    private void walkJumpAndFly(Mover mover) throws Exception {
        for (int i = 0; i < 6; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
        for (int i = 0; i < 6; i++) {
            this.send(mover.fall());
        }
        this.send(mover.jump());
        for (int i = 0; i < 16; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
        this.takeOff(mover);
        for (int i = 0; i < 4; i++) {
            this.send(mover.fly(true, false, PlayerAuthInputData.WANT_UP));
        }
        for (int i = 0; i < 4; i++) {
            this.send(mover.fly(true, false, PlayerAuthInputData.WANT_DOWN));
        }
        this.send(mover.toggle(false, false, PlayerAuthInputData.JUMP_DOWN));
        for (int i = 0; i < 20; i++) {
            this.send(mover.fall());
        }
    }

    // ---- bounciness ----

    // The server gives the player a bounciness. The player jumps, against a low ceiling or not, bounces off the floor, and walks east into a wall, which it bounces off too. Not flagged.
    @ParameterizedTest(name = "bounciness {0}, low ceiling {1}")
    @CsvSource({"0.5, false", "1, false", "0.5, true", "1, true"})
    void bouncesOffTheFloorTheCeilingAndAWall(float bounciness, boolean ceiling) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.bouncingRoom(bounciness, ceiling);
        mover.bounciness = bounciness;
        List<String> flags = this.flagsWhile(() -> {
            this.jumpAndWalkEast(mover);
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A player with a bounciness of 1 stands on a block and walks east off it. A fall slower than 0.08 a tick does not bounce (ComputeEntityRestitutionSystem::tick 1051240f4), so it stays on the block, and it bounces only off the floor below. Not flagged.
    @Test
    void walksOffABlockWithABounciness() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, 1, 0));
        this.put(this.feet);
        Vec3 start = this.standing().add(0, 1, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.bounciness = 1;
        mover.floor = x -> x - 0.3F < this.feet.getX() + 1 ? this.feet.getY() + 1 : this.feet.getY();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            for (int i = 0; i < 25; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server knocks a player with a bounciness south into a wall, which it bounces off. Not flagged.
    @ParameterizedTest
    @ValueSource(floats = {0.5F, 1})
    void bouncesOffAWallInTheSouth(float bounciness) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, bounciness, 0));
        this.put(this.feet.add(0, 0, 2));
        this.put(this.feet.add(0, 1, 2));
        Mover mover = new Mover(this.standing());
        mover.bounciness = bounciness;
        mover.southWall = this.feet.getZ() + 2;
        List<String> flags = this.flagsWhile(() -> {
            this.knock(Vector3f.from(0, 0.4F, 0.6F));
            mover.velocity = new Vec3(0, 0.4F, 0.6F);
            for (int i = 0; i < 20; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player jumps, bounces and walks into a wall as in bouncesOffTheFloorTheCeilingAndAWall, but the client moves with another bounciness than the server gave it. Flagged.
    @ParameterizedTest(name = "bounciness {0}, the client''s {1}")
    @CsvSource({"1, 0", "0, 1", "0.5, 0.7"})
    void flagsAPlayerWithAnotherBounciness(float bounciness, float client) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.bouncingRoom(bounciness, false);
        mover.bounciness = client;
        List<String> flags = this.flagsWhile(() -> {
            this.jumpAndWalkEast(mover);
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // A player with a bounciness of 1 lands without a bounce while it sneaks, and next to a chunk the client does not have. Not flagged.
    @ParameterizedTest(name = "sneaks: {0}")
    @ValueSource(booleans = {false, true})
    void landsWithoutABounceInASneakOrNextToAMissingChunk(boolean sneaks) throws Exception {
        this.stand(GameType.SURVIVAL, sneaks ? 1 : 0);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, 1, 0));
        Vec3 start = sneaks ? this.standing() : new Vec3(this.missingChunk() - 4, this.feet.getY(), this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 20; i++) {
                PlayerAuthInputPacket input = i == 2 ? mover.jump() : mover.fall();
                if (sneaks) {
                    input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN));
                }
                if (sneaks && i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A player with a bounciness jumps on a block that has one too. Honey takes the bounce away, and off a slime block or a bed the player bounces with the higher of the two. Not flagged.
    @ParameterizedTest(name = "bounciness {0} on {1}")
    @CsvSource({"1, honey_block, -1, 1, 0.25200002", "0.5, slime, 1, 1, 0.42", "0.5, bed, 0.75, 0.5625, 0.42", "1, bed, 0.75, 0.5625, 0.42"})
    void bouncesOffABlockThatHasABouncinessToo(float bounciness, String block, float blockBounciness, float top, float jumpPower) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, bounciness, 0));
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:" + block));
        Vec3 start = this.standing().add(0, top - 1, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> top;
        mover.bounciness = bounciness;
        mover.blockBounciness = blockBounciness;
        mover.jumpPower = jumpPower;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            this.send(mover.jump());
            for (int i = 0; i < 30; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A knock upward reaches a ceiling while the rise is slower than 0.08 a tick. It bounces, as only a slow fall does not. Not flagged.
    @Test
    void bouncesASlowRiseOffACeiling() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, 1, 0));
        this.put(this.feet.add(0, 2, 0));
        Mover mover = new Mover(this.standing());
        mover.bounciness = 1;
        mover.ceiling = this.feet.getY() + 0.2F;
        List<String> flags = this.flagsWhile(() -> {
            this.knock(Vector3f.from(0, 0.15F, 0));
            mover.velocity = new Vec3(0, 0.15F, 0);
            for (int i = 0; i < 12; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A player with a bounciness of 0.9 lands, or jumps against a low ceiling, in an exempt input. Boar takes the bounce the client claims.
    @ParameterizedTest(name = "off a low ceiling: {0}")
    @ValueSource(booleans = {false, true})
    void takesTheBounceOfABouncyPlayerInAnExemptInput(boolean ceiling) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = this.bouncingRoom(0.9F, ceiling);
        mover.bounciness = 0.9F;
        PlayerAuthInputPacket bounce = mover.jump();
        if (!ceiling) {
            while (!mover.onGround) {
                this.send(bounce);
                bounce = mover.fall();
            }
        }
        onLoop(this.session, () -> this.player.lostStateInput = true);
        bounce.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(bounce);
        assertEquals(mover.velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // The server knocks the player east and down on a block, or east and up under one. In an exempt input it bounces off the block and leaves it sideways in the same tick. Boar takes the bounce the client claims.
    @ParameterizedTest(name = "off a {0} with bounciness {1}, a ceiling: {3}")
    @CsvSource({"stone, 0.9, 0, false", "stone, 0.9, 0, true", "slime, 0, 1, false"})
    void takesTheBounceOffTheEdgeOfABlockInAnExemptInput(String block, float bounciness, float blockBounciness, boolean ceiling) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, bounciness, 0));
        this.put(this.feet.add(0, 10, 0), this.table().defaultIndex("minecraft:" + block));
        float height = this.feet.getY() + (ceiling ? 10 - 1.8F : 11);
        Vec3 start = this.standing().add(0.4F, 0, 0);
        start.y = ceiling ? height - 0.4F : height + 0.5F;
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = new Vec3(0.3F, ceiling ? 0.35F : -0.4F, 0);
        mover.onGround = false;
        mover.bounciness = bounciness;
        mover.blockBounciness = blockBounciness;
        mover.floor = x -> x - 0.3F < this.feet.getX() + 1 ? height : this.feet.getY();
        if (ceiling) {
            mover.floor = x -> this.feet.getY();
            mover.ceiling = height;
        }
        this.knock(mover.velocity.toVector3f());
        this.send(mover.fall());
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket bounce = mover.fall();
        assertTrue(mover.feet.x - 0.3F > this.feet.getX() + 1, mover.feet.toString());
        bounce.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(bounce);
        assertEquals(mover.velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // As takesTheBounceOffTheEdgeOfABlockInAnExemptInput, but the client claims feet half a block under the top of the block it left. The block at the old x and z is over those feet, so no client was there, and Boar does not take the bounce.
    @Test
    void capsABounceClaimedInsideTheBlockAtTheOldPlace() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, 0.9F, 0));
        this.put(this.feet.add(0, 10, 0));
        float height = this.feet.getY() + 11;
        Vec3 start = this.standing().add(0.4F, 0, 0);
        start.y = height + 0.5F;
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = new Vec3(0.3F, -0.4F, 0);
        mover.onGround = false;
        mover.bounciness = 0.9F;
        mover.floor = x -> x - 0.3F < this.feet.getX() + 1 ? height : this.feet.getY();
        this.knock(mover.velocity.toVector3f());
        this.send(mover.fall());
        onLoop(this.session, () -> this.player.lostStateInput = true);
        PlayerAuthInputPacket bounce = mover.fall();
        bounce.setPosition(bounce.getPosition().sub(0, 0.5F, 0));
        bounce.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(bounce);
        assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) < 0.1F);
        this.assertNothingFailed();
    }

    // The server gives the player this bounciness, and puts a wall 2 blocks east of it, and stone right over its head on the way there or not.
    private Mover bouncingRoom(float bounciness, boolean ceiling) throws Exception {
        this.attributes(new AttributeData("minecraft:bounciness", 0, 1, bounciness, 0));
        this.put(this.feet.add(2, 0, 0));
        this.put(this.feet.add(2, 1, 0));
        for (int x = -1; ceiling && x < 2; x++) {
            this.put(this.feet.add(x, 2, 0));
        }
        Mover mover = new Mover(this.standing());
        mover.wall = this.feet.getX() + 2;
        mover.wallTakesSpeed = true;
        mover.ceiling = ceiling ? 3 - 1.8F : Float.MAX_VALUE;
        return mover;
    }

    private void jumpAndWalkEast(Mover mover) throws Exception {
        this.send(mover.jump());
        for (int i = 0; i < 16; i++) {
            this.send(mover.fall());
        }
        for (int i = 0; i < 25; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
    }

    // ---- levitation ----

    // The player rises with Levitation II in water or lava. The liquid keeps a part of the velocity, and then the levitation keeps 0.8 of that and adds 0.01 for each level, with no gravity. Not flagged.
    @ParameterizedTest(name = "in {0}")
    @CsvSource({"minecraft:water, 0.8", "minecraft:lava, 0.5"})
    void risesInALiquidWithLevitation(String liquid, float kept) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(liquid));
        }
        this.levitate();
        Vec3 start = this.standing().add(0, 2, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 20; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = velocity * kept * 0.8F + 0.02F;
                this.send(this.at(feet, new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player climbs a vine with Levitation II. The climb sets its velocity to 0.2, and the levitation makes that 0.18. Not flagged.
    @Test
    void climbsAVineWithLevitation() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, 2, 0));
        for (int y = 3; y < 8; y++) {
            this.put(this.feet.add(1, y, 0));
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:vine"));
        }
        this.levitate();
        Vec3 start = this.standing().add(0.2F, 3, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            for (int i = 0; i < 10; i++) {
                feet = feet.add(0, i > 0 ? 0.18F : 0, 0);
                PlayerAuthInputPacket input = this.climb(feet, false);
                input.setDelta(Vector3f.from(0, 0.18F, 0));
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player with this level of Levitation sinks 0.15 in each input through scaffolding with the sneak held, and lets go. The levitation goes on while it sinks. Not flagged.
    @ParameterizedTest(name = "level {0}")
    @ValueSource(ints = {2, 30})
    void sinksThroughScaffoldingWithLevitation(int level) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:scaffolding"));
        }
        this.levitate(level);
        Vec3 start = this.standing().add(0, 3.9F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 10; i++) {
                boolean sneak = i < 4;
                velocity = sneak ? -0.15F : velocity;
                feet = feet.add(0, velocity, 0);
                velocity = (velocity * 0.8F + 0.01F * level) * 0.98F;
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, velocity, 0));
                if (sneak) {
                    input.getInputData().add(PlayerAuthInputData.SNEAKING);
                    input.getInputData().add(PlayerAuthInputData.WANT_DOWN);
                }
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                } else if (i == 4) {
                    input.getInputData().add(PlayerAuthInputData.STOP_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player on a touch screen rises with this level of Levitation past a scaffolding over air, with the sneak held, which does not sink it. Not flagged.
    @ParameterizedTest(name = "level {0}")
    @ValueSource(ints = {4, 10})
    void risesPastAScaffoldingWithLevitationAndTheSneakHeld(int level) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, 3, 0), this.table().defaultIndex("minecraft:scaffolding"));
        this.levitate(level);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = this.standing();
            float velocity = 0;
            for (int i = 0; i < 30; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = (velocity * 0.8F + 0.01F * level) * 0.98F;
                PlayerAuthInputPacket input = this.at(feet, new Vec3(0, velocity, 0));
                input.setInputMode(InputMode.TOUCH);
                input.getInputData().add(PlayerAuthInputData.SNEAKING);
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player sinks in lava with Levitation II, as without the effect. Flagged.
    @Test
    void flagsAPlayerThatSinksInLavaWithLevitation() throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:lava"));
        }
        this.levitate();
        Vec3 start = this.standing().add(0, 4, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 20; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = velocity * 0.5F - 0.02F;
                this.send(this.at(feet, new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // The player stands still for one input and rises with this level of Levitation through a run of exempt inputs, in water, in lava, or in a vine where it climbs from the third on. Boar takes each velocity the client claims.
    @ParameterizedTest(name = "{2} inputs in {0}, level {1}")
    @CsvSource({"minecraft:water, 128, 4", "minecraft:lava, 128, 4", "minecraft:vine, 10, 8"})
    void risesWithLevitationThroughALongRunOfExemptInputs(String block, int level, int inputs) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(block));
        }
        float lift = 0.01F * level;
        this.effect(24, level - 1);
        awaitOnLoop(this.session, () -> this.player.hasEffect(Effect.LEVITATION));
        Vec3 feet = this.standing().add(0, 0.5F, 0);
        Vec3 velocity = Vec3.ZERO;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < inputs; i++) {
            feet = feet.add(velocity);
            boolean climbs = block.equals("minecraft:vine") && i > 1;
            float y = i == 0 ? 0 : switch (block) {
                case "minecraft:water" -> velocity.y * 0.8F * 0.8F + lift;
                case "minecraft:lava" -> velocity.y * 0.5F * 0.8F + lift;
                default -> climbs ? 0.26F : (velocity.y * 0.8F + lift) * 0.98F;
            };
            velocity = new Vec3(0, y, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = this.at(feet, velocity);
            if (climbs) {
                input.getInputData().add(PlayerAuthInputData.HORIZONTAL_COLLISION);
            }
            this.send(input);
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The server knocks a player with Levitation X down on a slime block in a run of exempt inputs. The levitation lifts the bounce, and Boar takes the velocity the client claims.
    @Test
    void levitatesABounceInAnExemptInput() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        this.effect(24, 9);
        awaitOnLoop(this.session, () -> this.player.hasEffect(Effect.LEVITATION));
        this.teleport(this.standing().add(0, 0.5F, 0));
        this.knock(Vector3f.from(0, -0.4F, 0));
        onLoop(this.session, () -> this.player.lostStateInput = true);
        float fall = (-0.4F * 0.8F + 0.1F) * 0.98F;
        this.send(this.at(this.standing().add(0, 0.1F, 0), new Vec3(0, fall, 0)));
        onLoop(this.session, () -> this.player.lostStateInput = true);
        Vec3 bounce = new Vec3(0, (-fall * 0.8F + 0.1F) * 0.98F, 0);
        PlayerAuthInputPacket input = this.at(this.standing(), bounce);
        input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
        this.send(input);
        assertEquals(bounce.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    // Potent sulfur in the floor under the player, in this state, with this many water sources over it. The server sends each block, and the client answers.
    private void geyser(String state, int water) throws Exception {
        this.put(this.feet.down(), this.potentSulfur(state));
        for (int i = 0; i < water; i++) {
            this.put(this.feet.up(i), this.table().defaultIndex("minecraft:water"));
        }
    }

    private int potentSulfur(String state) {
        return this.table().index("minecraft:potent_sulfur", NbtMap.builder().putString("potent_sulfur_state", state).build());
    }

    // The server teleports a player into a geyser, which pushes it in that tick already, and it bobs there, at the top longer than the effect of 100 ticks lasts. No server tells the client of the effect. Scaffolding and powder snow on the water do not stop the geyser. Not flagged and not corrected.
    @ParameterizedTest(name = "{0}, with {1} water sources and {2} on them")
    @CsvSource({"erupting, 1, air", "continuous, 2, air", "erupting, 4, air", "erupting, 2, scaffolding", "erupting, 2, powder_snow"})
    void bobsInAGeyser(String state, int water, String onTheWater) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.geyser(state, water);
        this.put(this.feet.up(water), this.table().defaultIndex("minecraft:" + onTheWater));
        Vec3 start = this.standing().add(0, water * 6 - 2, 0);
        this.teleport(start, PUSHED);
        this.toClient.clear();
        Mover mover = new Mover(start);
        mover.velocity = PUSHED;
        mover.onGround = false;
        mover.sulfur = this.feet.down();
        mover.water = water;
        float[] top = new float[1];
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 260; i++) {
                this.send(mover.fall());
                top[0] = Math.max(top[0], mover.feet.y - this.feet.getY());
            }
            return null;
        });
        assertTrue(top[0] > water * 6, "top " + top[0]);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player starts on the sulfur, under 4 water sources, and the geyser lifts it out of the water. Not flagged and not corrected.
    @Test
    void risesOutOfTheWaterOfAGeyser() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.geyser("erupting", 4);
        Vec3 bottom = this.standing();
        this.teleport(bottom, PUSHED);
        this.toClient.clear();
        float[] y = {bottom.y, PUSHED.y};
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 60; i++) {
                y[0] += y[1];
                y[1] = y[0] + 0.001F < bottom.y + 4 ? y[1] * 0.8F - 0.005F : (y[1] - 0.08F) * 0.98F;
                if (y[1] < 0.7F && y[0] < bottom.y + 24) {
                    y[1] += 0.2F;
                }
                this.send(this.at(new Vec3(bottom.x, y[0], bottom.z), new Vec3(0, y[1], 0)));
            }
            return null;
        });
        assertTrue(y[0] > bottom.y + 20, "y " + y[0]);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A knock-back moves the player over a geyser from the west: its box is in the geyser some ticks before its middle is, and only then the geyser pushes. In the second case the player is above the height that gives the effect by then, and has it from the geyser's side. Not flagged and not corrected.
    @ParameterizedTest
    @CsvSource({"4, -1.3, 16, 0.12, 0.1", "1, -0.75, 4, 0.1, 0.6"})
    void fallsIntoAGeyserFromTheSide(int water, float x, float height, float east, float up) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.geyser("erupting", water);
        Vec3 start = this.standing().add(x, height, 0);
        this.teleport(start);
        this.toClient.clear();
        Mover mover = new Mover(start);
        mover.velocity = new Vec3(east, up, 0);
        mover.onGround = false;
        mover.sulfur = this.feet.down();
        mover.water = water;
        this.knock(mover.velocity.toVector3f());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 30; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertTrue(mover.feet.x > this.feet.getX() && mover.geyserTicks > 0);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The sulfur starts to erupt under a falling player. The client gives itself the effect before it moves, so the geyser pushes it in its next tick.
    @Test
    void isPushedInTheTickAfterTheSulfurErupts() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.geyser("dormant", 4);
        Vec3 start = this.standing().add(0, 20, 0);
        this.teleport(start);
        this.toClient.clear();
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            this.put(this.feet.down(), this.potentSulfur("erupting"));
            mover.sulfur = this.feet.down();
            mover.water = 4;
            for (int i = 0; i < 20; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertTrue(mover.velocity.y > 0, mover.velocity.toString());
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // Water over potent sulfur that does not push: the sulfur is not erupting, the water flows, a block lies on the water, or a block between the water and the player stops the geyser. The player falls as without it.
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"dry", "wet", "dormant", "flowing water", "a block on the water", "a block under the player"})
    void fallsOverSulfurThatDoesNotPush(String why) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean erupts = why.contains(" ");
        this.geyser(erupts ? "erupting" : why, 2);
        int water = this.table().defaultIndex("minecraft:water");
        switch (why) {
            case "flowing water" -> {
                int flowing = this.table().index("minecraft:water", this.table().states(water).toBuilder().putInt("liquid_depth", 1).build());
                this.put(this.feet, flowing);
            }
            case "a block on the water" -> this.put(this.feet.up(2), this.stoneRuntimeId);
            case "a block under the player" -> this.put(this.feet.up(4), this.stoneRuntimeId);
            default -> {
            }
        }
        Vec3 start = this.standing().add(0, 11, 0);
        this.teleport(start);
        this.toClient.clear();
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A geyser does not push a player that flies.
    @Test
    void fliesOverAGeyser() throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY)));
        this.geyser("continuous", 4);
        Vec3 start = this.standing().add(0, 10, 0);
        this.teleport(start, PUSHED);
        this.toClient.clear();
        Mover mover = new Mover(start);
        mover.creative = true;
        mover.velocity = PUSHED;
        mover.onGround = false;
        mover.sulfur = this.feet.down();
        mover.water = 4;
        List<String> flags = this.flagsWhile(() -> {
            this.send(mover.toggle(true, false));
            for (int i = 0; i < 20; i++) {
                this.send(mover.fly(false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // In exempt inputs Boar takes the claimed velocity of a player that a geyser pushes, and caps the same claims where no geyser is.
    @ParameterizedTest(name = "over a geyser: {0}")
    @ValueSource(booleans = {true, false})
    void takesThePushOfAGeyserInExemptInputs(boolean erupts) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.geyser(erupts ? "erupting" : "dormant", 4);
        Vec3 start = this.standing().add(0, 10, 0);
        this.teleport(start, erupts ? PUSHED : Vec3.ZERO);
        Mover mover = new Mover(start);
        mover.velocity = erupts ? PUSHED : Vec3.ZERO;
        mover.onGround = false;
        mover.sulfur = this.feet.down();
        mover.water = 4;
        float last = Float.MAX_VALUE;
        for (int i = 0; i < 12; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.fall());
            Vec3 kept = onLoop(this.session, () -> this.player.stateVector.velocity.clone());
            if (erupts) {
                assertEquals(mover.velocity.toString(), kept.toString());
            } else {
                assertTrue(kept.y < last && kept.y <= 0.1216F || kept.y == 0, kept + " after " + last);
                last = kept.y;
            }
        }
        this.assertNothingFailed();
    }

    // The player glides, and the server gives it this level of Levitation. The client glides on, and the levitation moves the velocity after each tick of the glide (measured on a real client). From the second input on it looks up at this pitch. Boar predicts each input, or none. Not flagged.
    @ParameterizedTest(name = "level {0}, pitch {1}, not predicted {2}")
    @CsvSource({"1, 0, false", "10, 0, false", "1, 0, true", "10, 0, true", "100, -15, true"})
    void glidesOnWithLevitation(int level, float pitch, boolean exempt) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(0, 0.08F, PlayerAuthInputData.START_GLIDING));
        for (int i = 0; i < 20; i++) {
            this.send(mover.glide(0, 0.08F));
        }
        this.levitate(level);
        mover.levitation = level;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 30; i++) {
                onLoop(this.session, () -> this.player.lostStateInput = exempt);
                this.send(mover.glide(i == 0 ? 0 : pitch, 0.08F));
                assertEquals(mover.velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player glides with Levitation X, in the air or in water, and claims to rise 100 in each input that Boar does not predict. Boar keeps at most the speed that the client's own glide settles at.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void boundsTheClaimedRiseOfAGlideWithLevitation(boolean water) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.elytra();
        Vec3 top = this.standing().add(0, 40, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        for (int i = 0; i < 3; i++) {
            this.send(mover.fall());
        }
        this.send(mover.glide(0, 0.08F, PlayerAuthInputData.START_GLIDING));
        for (int y = 36; water && y <= 42; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        this.levitate(10);
        for (int i = 0; i < 40; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = mover.input();
            input.setDelta(Vector3f.from(0, 100, 0));
            this.send(input);
            assertTrue(onLoop(this.session, () -> this.player.stateVector.velocity.y) < 0.3905F, "at input " + i);
        }
        this.assertNothingFailed();
    }

    // The player glides straight down onto a slime block in a run of exempt inputs, also with a firework or with water on the slime, and the block turns the whole fall of the landing's tick back up, with the glide's pull and the firework's push in it. Boar takes the velocity that the client claims.
    @ParameterizedTest(name = "from {0} blocks up, firework: {1}, water: {2}")
    @CsvSource({"10, false, false", "2, true, false", "13.15, false, true"})
    void takesTheBounceOfAGlideInAnExemptInput(float height, boolean firework, boolean water) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet.add(0, -1, 0), this.table().defaultIndex("minecraft:slime"));
        if (water) {
            this.put(this.feet, this.table().defaultIndex("minecraft:water"));
        }
        this.elytra();
        Vec3 top = this.standing().add(0, height, 0);
        this.teleport(top);
        Mover mover = new Mover(top);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.blockBounciness = 1;
        this.send(mover.fall());
        this.send(mover.glide(90, 0.08F, PlayerAuthInputData.START_GLIDING));
        for (int i = 0; mover.velocity.y < 0; i++) {
            if (firework && i == 3) {
                onLoop(this.session, () -> this.player.movementEffects.glideBoostTicks = 30);
                mover.firework = true;
            }
            onLoop(this.session, () -> this.player.lostStateInput = true);
            PlayerAuthInputPacket input = mover.glide(90, 0.08F);
            if (mover.velocity.y > 0) {
                input.getInputData().add(PlayerAuthInputData.VERTICAL_COLLISION);
            }
            this.send(input);
        }
        assertEquals(mover.velocity.y, onLoop(this.session, () -> this.player.stateVector.velocity.y));
        this.assertNothingFailed();
    }

    // The server gives the player Levitation II.
    private void levitate() throws Exception {
        this.levitate(2);
    }

    // The server gives the player this level of Levitation.
    private void levitate(int level) throws Exception {
        this.effect(24, level - 1);
        awaitOnLoop(this.session, () -> this.player.hasEffect(Effect.LEVITATION));
    }

    // The server gives the player Levitation, and a second one of another level or length while the first one runs or right after its end, and the player rises as its client does: with "2*4 5*3" at level 2 for 4 inputs, then at level 5 for 3. Without the effect it falls. Not flagged.
    @ParameterizedTest(name = "level {0} for {1}, then {4} level {2} for {3}: {5}")
    @CsvSource({"5, 10, 2, 100, MODIFY, 5*10 0*6", "5, 10, 2, 100, ADD, 5*10 0*6", "2, 10, 5, 3, MODIFY, 2*4 5*3 0*5", "2, 10, 2, 4, MODIFY, 2*10 0*4", "2, 10, 2, 10, ADD, 2*14 0*4", "2, -1, 2, 5, MODIFY, 2*16",
            "2, 10, 2, -1, MODIFY, 2*16", "2, 4, 1, 5, MODIFY, 2*4 1*5 0*3", "0, 0, 2, 0, ADD, 0*4 2*1 0*5", "0, 0, 2, -5, ADD, 0*4 2*1 0*5"})
    void keepsTheEffectTheClientKeeps(int level, int duration, int secondLevel, int secondDuration, MobEffectPacket.Event event, String levels) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 top = this.standing().add(0, 10, 0);
        this.teleport(top);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = top;
            float velocity = 0;
            int inputs = 0;
            if (level > 0) {
                this.effect(24, level - 1, duration, MobEffectPacket.Event.ADD);
            }
            for (String run : levels.split(" ")) {
                int now = Integer.parseInt(run.split("\\*")[0]);
                for (int i = Integer.parseInt(run.split("\\*")[1]); i > 0; i--) {
                    if (inputs++ == 4) {
                        this.effect(24, secondLevel - 1, secondDuration, event);
                    }
                    feet = feet.add(0, velocity, 0);
                    velocity = (now > 0 ? velocity + (0.05F * now - velocity) * 0.2F : velocity - 0.08F) * 0.98F;
                    this.send(this.at(feet, new Vec3(0, velocity, 0)));
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Timer refuses 3 inputs of a standing player with Jump Boost V for 8 inputs, and the client counts them all the same. The server's second effect comes this many inputs later, at the end of the first or one input before it, and after some more the player jumps with what its client has. Not flagged.
    @ParameterizedTest(name = "{2} inputs later level {0} for {1}, and a jump with {4}")
    @CsvSource({"2, 60, 2, 0, 0.62", "5, 2, 1, 2, 0.42"})
    void countsTheInputsThatTimerRefusesForTheNextEffect(int level, int duration, int before, int after, float jumpPower) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.effect(8, 4, 8, MobEffectPacket.Event.ADD);
            for (int i = 0; i < 3; i++) {
                this.send(mover.fall());
            }
            for (int i = 0; i < 3; i++) {
                this.sendRefusedByTimer(mover.fall());
            }
            creditTimer(this.session, this.player);
            for (int i = 0; i < before; i++) {
                this.send(mover.fall());
            }
            this.effect(8, level - 1, duration, MobEffectPacket.Event.ADD);
            for (int i = 0; i < after; i++) {
                this.send(mover.fall());
            }
            mover.jumpPower = jumpPower;
            this.send(mover.jump());
            for (int i = 0; i < 12; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Timer refuses all 3 inputs of a player's Speed II, so the effect has ended in the client when the server sends Speed I. The player walks on at 0.12. Not flagged.
    @Test
    void walksAtTheNextSpeedAfterTimerRefusedTheInputsOfTheFirst() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.effect(1, 1, 3, MobEffectPacket.Event.ADD);
            for (int i = 0; i < 3; i++) {
                this.sendRefusedByTimer(mover.fall());
            }
            creditTimer(this.session, this.player);
            this.effect(1, 0, 8, MobEffectPacket.Event.ADD);
            mover.speed = 0.12F;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    private void sendRefusedByTimer(PlayerAuthInputPacket input) throws Exception {
        long ticks = onLoop(this.session, () -> {
            setTimer(this.player, TimeUnit.MILLISECONDS.toNanos(80));
            return this.player.tick;
        });
        this.client.session.get().sendPacket(input);
        awaitOnLoop(this.session, () -> this.player.tick > ticks);
    }

    // Timer refuses an input of a player near a horse with Jump Boost III. The horse's effect runs on in the client, so Boar is not sure how long it still has it.
    @Test
    void isNotSureOfAHorsesEffectAfterAnInputThatTimerRefuses() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.server.send(this.addEntity(50, -50, "minecraft:horse"));
        MobEffectPacket effect = new MobEffectPacket();
        effect.setRuntimeEntityId(50);
        effect.setEvent(MobEffectPacket.Event.ADD);
        effect.setEffectId(8);
        effect.setAmplifier(2);
        effect.setDuration(600);
        this.server.send(effect);
        this.server.send(new Flush());
        this.answerLatencyAfter(MobEffectPacket.class);
        Mover mover = new Mover(this.standing());
        this.send(mover.fall());
        assertTrue(onLoop(this.session, () -> this.player.compensatedWorld.getEntity(50).getHorseJumpEffect().known()));
        this.sendRefusedByTimer(mover.fall());
        assertFalse(onLoop(this.session, () -> this.player.compensatedWorld.getEntity(50).getHorseJumpEffect().known()));
        this.assertNothingFailed();
    }

    // ---- the walking speed ----

    // The server sends these packets to a player that walks, and the player walks at this speed for the 8 ticks of the effects, and then at that one, with no other word from the server. "speed 0.14 of 0.1" is the speed attribute with its base, and "with" the name of its modifier for Speed II. The client takes away only the modifier with its own name. A speed packet without modifiers takes away the one of Speed, and the next level does not bring it back. Speed 0 changes nothing, so the client keeps the speed it has. Not flagged.
    @ParameterizedTest(name = "{0}, sprints {1}: {2}, then {3}")
    @CsvSource({"Speed II, false, 0.14, 0.1", "Speed II, true, 0.14, 0.1", "Slowness II, false, 0.07, 0.1", "Speed II + Slowness I, false, 0.119, 0.1", "speed 0.14 of 0.1 + Speed II, false, 0.14, 0.1",
            "Speed II + speed 0.2 of 0.1, false, 0.2, 0.1", "Speed II + speed 0.14 of 0.14, false, 0.14, 0.14", "Speed II + speed 0.14 of 0.14 + Speed II, false, 0.14, 0.14", "Speed II + Speed I, false, 0.14, 0.1",
            "Speed I + Speed II, true, 0.14, 0.1", "Speed II + no Speed, false, 0.1, 0.1", "speed 0.2 of 0.1 + no Speed, false, 0.2, 0.2", "Speed II + speed 0.14 of 0.1 with MovementSpeed, false, 0.14, 0.1",
            "Speed II + speed 0.14 of 0.1 with MovementSpeed + no Speed + Speed II, false, 0.14, 0.1", "Speed II + speed 0.14 of 0.1 with effect.moveSpeed, false, 0.14, 0.14",
            "Speed I + speed 0.2 of 0.1 + Speed II, false, 0.1, 0.1", "speed 0.14 of 0.1 + Speed 0, false, 0.14, 0.1", "Slowness 7, false, 0, 0.1"})
    void walksAtTheSpeedTheClientGivesItself(String packets, boolean sprints, float during, float after) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 16; i++) {
                if (i == 3) {
                    for (String packet : packets.split(" \\+ ")) {
                        String[] words = packet.split(" ");
                        switch (words[0]) {
                            case "speed" -> this.attributes(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, Float.parseFloat(words[1]), 0, Float.MAX_VALUE, Float.parseFloat(words[3]), words.length < 6 ? List.of()
                                    : List.of(new AttributeModifierData("91aeaa56-376b-4498-935b-2f7f68070635", words[5], 0.4F, AttributeOperation.MULTIPLY_TOTAL, 2, false))));
                            case "no" -> this.effect(1, 0, 0, MobEffectPacket.Event.REMOVE);
                            default -> this.effect(words[0].equals("Speed") ? 1 : 2, Character.isDigit(words[1].charAt(0)) ? Integer.parseInt(words[1]) - 1 : words[1].length() - 1, 8, MobEffectPacket.Event.ADD);
                        }
                    }
                }
                mover.speed = i < 3 ? 0.1F : i < 11 ? during : after;
                PlayerAuthInputPacket input = mover.step(false, false, true, sprints, false);
                if (sprints && i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server sends a health of 0 to a player that has sent no input yet. Its box is 0.2 wide and high.
    @Test
    void hasASmallBoxWhenItJoinsDead() throws Exception {
        this.session = this.spawn();
        this.player = this.inSurvival(this.session);
        this.health(0, false);
        awaitOnLoop(this.session, () -> this.player.isDead());
        assertEquals(0.2F, onLoop(this.session, () -> this.player.dimensions.height()));
        this.assertNothingFailed();
    }

    // A player dies, by an attribute or by a SetHealthPacket. Its box is 0.2 wide and high from then on, also in its next life, until the server sends a size. A size in the same tick as the death wins too. A second SetHealthPacket of 0 makes the box small again. The player walks into a wall. Not flagged.
    @ParameterizedTest(name = "the server sends a size: {0}, SetHealthPacket {1}")
    @CsvSource({"no, false, 0.1", "no, true, 0.1", "a tick before the death, false, 0.1", "right before the death, false, 0.3", "right before the death, true, 0.3", "after the death, false, 0.3", "between two deaths, true, 0.1", "between two deaths, false, 0.3", "in the next life, false, 0.3"})
    void hasASmallBoxAfterItDied(String size, boolean setHealth, float halfWidth) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 2; y++) {
            this.put(this.feet.add(2, y, 0));
        }
        Mover mover = new Mover(this.standing());
        mover.wall = this.feet.getX() + 2;
        mover.wallTakesSpeed = true;
        mover.halfWidth = halfWidth;
        List<String> flags = this.flagsWhile(() -> {
            if (size.equals("a tick before the death")) {
                this.size(0.6F, 1.8F);
            }
            this.send(mover.step(false, false, false, false, false));
            if (size.equals("right before the death")) {
                this.size(0.6F, 1.8F);
            }
            this.health(0, setHealth);
            if (size.equals("after the death")) {
                this.size(0.6F, 1.8F);
            }
            if (size.equals("between two deaths")) {
                this.size(0.6F, 1.8F);
                this.health(0, setHealth);
            }
            this.server.send(respawn(mover.feet));
            this.health(20, false);
            for (int i = 0; i < 20; i++) {
                if (i == 3 && size.equals("in the next life")) {
                    this.size(0.6F, 1.8F);
                }
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(mover.wall - halfWidth, mover.feet.x);
        this.assertNothingFailed();
    }

    // A player that dies with the size of a swim has its eyes at 1.62 again.
    @Test
    void hasItsEyesUpAfterItDiedInASwim() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.size(0.6F, 0.6F);
        this.send(this.at(this.standing(), Vec3.ZERO));
        this.health(0, false);
        awaitOnLoop(this.session, () -> this.player.isDead());
        assertEquals(1.62F, onLoop(this.session, () -> this.player.dimensions.eyeHeight()));
        this.assertNothingFailed();
    }

    // The server makes the player small, and the client has that before Boar's correction of an earlier input. The client plays its ticks again from the corrected one, and is small after it only when Boar's packet for that tick names the size too. The player walks under a block over the floor that only the small box fits under. Not corrected again.
    @ParameterizedTest(name = "{0} {2}, first {1}")
    @CsvSource({"HEIGHT, , 0.6, 0.3", "SCALE, , 0.5, 0.15", "HEIGHT, 1.5, 0.6, 0.3"})
    void staysSmallWhenACorrectionWasOnItsWay(String name, Float first, float value, float halfWidth) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
        this.put(this.feet.add(2, 1, 0));
        Mover mover = new Mover(this.standing());
        this.send(mover.step(false, false, false, false, false));

        EntityDataType<Float> type = name.equals("SCALE") ? EntityDataTypes.SCALE : EntityDataTypes.HEIGHT;
        for (Float size : first == null ? List.of(value) : List.of(first, value)) {
            SetEntityDataPacket packet = new SetEntityDataPacket();
            packet.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            packet.getMetadata().putType(type, size);
            this.server.send(packet);
        }
        List<BedrockPacket> unanswered = this.toClientUntilAFence();
        PlayerAuthInputPacket wrong = mover.step(false, false, false, false, false);
        wrong.setPosition(wrong.getPosition().add(0, 0, 1));
        this.sendHolding(wrong);
        List<BedrockPacket> corrected = this.toClientUntilAFence();
        assertTrue(corrected.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), corrected.toString());
        unanswered.addAll(corrected);
        this.answerLatencies(unanswered);

        if (corrected.stream().anyMatch(packet -> packet instanceof SetEntityDataPacket data && Objects.equals(data.getMetadata().get(type), value))) {
            mover.halfWidth = halfWidth;
        } else {
            mover.wall = this.feet.getX() + 2;
            mover.wallTakesSpeed = true;
        }
        this.toClient();
        for (int i = 0; i < 25; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        assertTrue(mover.feet.x > this.feet.getX() + 3, mover.feet.toString());
        this.assertNothingFailed();
    }

    // The server names the width, the height and the scale in a packet each, then a flag. The correction's packet for the player has all three sizes.
    @Test
    void namesEachUnansweredSizeInACorrection() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
        Mover mover = new Mover(this.standing());
        this.send(mover.step(false, false, false, false, false));

        List<EntityDataType<Float>> types = List.of(EntityDataTypes.WIDTH, EntityDataTypes.HEIGHT, EntityDataTypes.SCALE);
        for (EntityDataType<Float> type : types) {
            SetEntityDataPacket packet = new SetEntityDataPacket();
            packet.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            packet.getMetadata().putType(type, 0.5F);
            this.server.send(packet);
        }
        SetEntityDataPacket flags = new SetEntityDataPacket();
        flags.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        flags.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
        this.server.send(flags);
        List<BedrockPacket> unanswered = this.toClientUntilAFence();
        PlayerAuthInputPacket wrong = mover.step(false, false, false, false, false);
        wrong.setPosition(wrong.getPosition().add(0, 0, 1));
        this.sendHolding(wrong);
        List<BedrockPacket> corrected = this.toClientUntilAFence();
        unanswered.addAll(corrected);
        this.answerLatencies(unanswered);

        SetEntityDataPacket named = (SetEntityDataPacket) corrected.stream().filter(SetEntityDataPacket.class::isInstance).findFirst().orElseThrow();
        for (EntityDataType<Float> type : types) {
            assertEquals(0.5F, named.getMetadata().get(type), type.toString());
        }
        this.assertNothingFailed();
    }

    // A player with Speed II dies, and its client takes the effect and its speed away at the respawn. Not flagged.
    @Test
    void walksWithoutItsSpeedAfterItDied() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.effect(1, 1);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.attributes(new AttributeData("minecraft:health", 0, 20, 0, 20));
            this.server.send(respawn(mover.feet));
            this.attributes(new AttributeData("minecraft:health", 0, 20, 20, 20));
            for (int i = 0; i < 8; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server sends a sprinting player its speed without the modifier of the sprint. The client has nothing to take away when the sprint ends, so it keeps this speed. Not flagged.
    @Test
    void keepsTheSpeedOfTheServerAfterASprint() throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 12; i++) {
                if (i == 3) {
                    this.attributes(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.13F, 0.1F));
                    mover.speed = 0.13F;
                }
                PlayerAuthInputPacket input = mover.step(false, false, true, i < 3, false);
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
                } else if (i == 6) {
                    input.getInputData().add(PlayerAuthInputData.STOP_SPRINTING);
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player's speed changes between an input that Boar corrects and the client's answer: the player stops its sprint, its Speed II runs out, or the server sends a speed, an effect or a knock-back or takes the effect away. The client plays its ticks again from the corrected one. The end of the sprint and of the effect's time happen in the same tick again. What the server sent comes one tick earlier than the first time, and is lost if its packet names tick 0 (both measured on a real client), so Boar corrects the player once more. Not flagged.
    @ParameterizedTest(name = "{0}")
    @CsvSource({"speed, 0.2, 0.197", "Speed II, 0.14, 0.079", "no Speed, 0.1, 0.079", "knock-back, 0.1, 0.230", "end of Speed II, 0.1, 0", "end of the sprint, 0.1, 0"})
    void endsAtTheSpeedThatChangedWhileACorrectionWasOnItsWay(String change, float after, float corrected) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean sprints = change.equals("end of the sprint"), runsOut = change.equals("end of Speed II"), hadSpeed = runsOut || change.equals("no Speed");
        if (hadSpeed) {
            this.effect(1, 1, runsOut ? 7 : 600, MobEffectPacket.Event.ADD);
        }
        Mover mover = new Mover(this.standing());
        float before = hadSpeed ? 0.14F : 0.1F;
        mover.speed = before;
        for (int i = 0; i < 5; i++) {
            PlayerAuthInputPacket input = mover.step(false, false, true, sprints, false);
            if (sprints && i == 0) {
                input.getInputData().add(PlayerAuthInputData.START_SPRINTING);
            }
            this.send(input);
        }

        BedrockPacket fromServer = switch (change) {
            case "speed" -> {
                UpdateAttributesPacket speed = new UpdateAttributesPacket();
                speed.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                speed.setAttributes(List.of(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.2F, 0, Float.MAX_VALUE, 0.2F, List.of())));
                yield speed;
            }
            case "knock-back" -> {
                SetEntityMotionPacket motion = new SetEntityMotionPacket();
                motion.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                motion.setMotion(Vector3f.from(0, 0.4F, 0.3F));
                yield motion;
            }
            case "Speed II", "no Speed" -> {
                MobEffectPacket effect = new MobEffectPacket();
                effect.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                effect.setEvent(hadSpeed ? MobEffectPacket.Event.REMOVE : MobEffectPacket.Event.ADD);
                effect.setEffectId(1);
                effect.setAmplifier(1);
                effect.setDuration(600);
                yield effect;
            }
            default -> null;
        };
        List<NetworkStackLatencyPacket> withTheChange = List.of();
        long[] tick = {0};
        if (fromServer != null) {
            this.server.send(fromServer);
            this.server.send(new Flush());
            withTheChange = this.latencyAfter(fromServer.getClass(), packet -> tick[0] = packet instanceof SetEntityMotionPacket motion ? motion.getTick()
                    : packet instanceof MobEffectPacket effect ? effect.getTick() : ((UpdateAttributesPacket) packet).getTick());
        }
        PlayerAuthInputPacket wrong = mover.step(false, false, true, sprints, false);
        wrong.setPosition(wrong.getPosition().add(0, 0, 1));
        this.sendHolding(wrong);
        List<BedrockPacket> withTheCorrection = this.toClientUntilAFence();
        CorrectPlayerMovePredictionPacket first = withTheCorrection.stream().filter(CorrectPlayerMovePredictionPacket.class::isInstance).map(CorrectPlayerMovePredictionPacket.class::cast).findFirst().orElseThrow();

        this.sendHolding(mover.step(false, false, true, sprints, false));
        if (fromServer != null) {
            this.sendHolding(mover.step(false, false, true, sprints, false));
        }
        for (NetworkStackLatencyPacket latency : withTheChange) {
            this.answer(latency);
        }
        mover.speed = after;
        if (change.equals("knock-back")) {
            mover.velocity = new Vec3(0, 0.4F, 0.3F);
        }
        PlayerAuthInputPacket second = mover.step(false, false, true, false, false);
        if (sprints) {
            second.getInputData().add(PlayerAuthInputData.STOP_SPRINTING);
        }
        this.sendHolding(second);

        // The inputs after the corrected one again
        mover.feet = new Vec3(first.getPosition()).down(EYES + 0.001F);
        mover.velocity = new Vec3(first.getDelta());
        mover.onGround = true;
        boolean kept = tick[0] != 0;
        if (fromServer != null) {
            mover.speed = before;
            mover.step(false, false, true, sprints, false);
        }
        if (kept && change.equals("knock-back")) {
            mover.velocity = new Vec3(0, 0.4F, 0.3F);
        }
        mover.speed = kept ? after : before;
        mover.step(false, false, true, sprints, false);
        mover.speed = kept || fromServer == null ? after : before;
        mover.step(false, false, true, false, false);

        List<Float> corrections = new ArrayList<>();
        List<String> flags = this.flagsWhile(() -> {
            this.answerLatencies(withTheCorrection);
            for (int i = 0; i < 12; i++) {
                this.sendHolding(mover.step(false, false, true, false, false));
                List<BedrockPacket> packets = this.toClientUntilAFence();
                this.answerLatencies(packets);
                for (BedrockPacket packet : packets) {
                    if (packet instanceof UpdateAttributesPacket speed) {
                        mover.speed = speed.getAttributes().getFirst().getValue();
                    } else if (packet instanceof CorrectPlayerMovePredictionPacket correction) {
                        Vec3 feet = new Vec3(correction.getPosition()).down(EYES + 0.001F);
                        corrections.add(feet.distanceTo(mover.feet));
                        mover.feet = feet;
                        mover.velocity = new Vec3(correction.getDelta());
                        mover.onGround = correction.isOnGround();
                    }
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(corrected == 0 ? 0 : 1, corrections.size());
        assertEquals(corrected, corrections.isEmpty() ? 0 : corrections.getFirst(), 0.005F);
        assertEquals(after, mover.speed);
        this.assertNothingFailed();
    }

    private void answerLatencies(List<BedrockPacket> packets) throws Exception {
        for (BedrockPacket packet : packets) {
            if (packet instanceof NetworkStackLatencyPacket latency && latency.isFromServer()) {
                this.answer(latency);
            }
        }
    }

    // A creative player flies down onto the floor with the sneak key, or the server starts its flight while it stands there. It flies east along the floor for 15 ticks, with the sneak key held or not, and lets go of forward. The distances are the ones of a real client: it is on the ground only in a tick that presses it onto the floor. Not flagged and not corrected.
    @ParameterizedTest(name = "the server starts the flight: {0}, sneak held: {1}, {2}")
    @CsvSource({"false, false, 3.9996", "false, true, 1.4894", "true, false, 3.9996"})
    void fliesAlongTheFloorLikeTheClient(boolean started, boolean sneaks, float distance) throws Exception {
        this.stand(GameType.CREATIVE);
        this.abilities(base(Set.of(Ability.MAY_FLY), Set.of(Ability.MAY_FLY)));
        PlayerAuthInputData[] keys = sneaks ? new PlayerAuthInputData[]{PlayerAuthInputData.WANT_DOWN} : new PlayerAuthInputData[0];
        Mover mover = new Mover(this.standing());
        mover.creative = true;
        List<String> flags = this.flagsWhile(() -> {
            if (started) {
                this.send(mover.step(false, false, false, false, false));
                this.abilities(base(Set.of(Ability.MAY_FLY, Ability.FLYING), Set.of(Ability.MAY_FLY, Ability.FLYING)));
            } else {
                this.takeOff(mover);
                while (!mover.onGround) {
                    this.send(mover.fly(false, false, PlayerAuthInputData.WANT_DOWN));
                }
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(false, false, keys));
            }
            float from = mover.feet.x;
            for (int i = 0; i < 15; i++) {
                this.send(mover.fly(true, false, keys));
            }
            assertEquals(distance, mover.feet.x - from, 0.001F);
            for (int i = 0; i < 6; i++) {
                this.send(mover.fly(false, false, keys));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // ---- no gravity ----

    // The server turns the player's gravity off. The player walks, jumps and rises by the same height in every input, and falls once the server turns the gravity on again. Not flagged.
    @Test
    void risesAtTheSameSpeedWithoutGravity() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_COLLISION);
        Mover mover = new Mover(this.standing());
        mover.floats = true;
        List<String> flags = this.flagsWhile(() -> {
            this.walkAndRise(mover);
            this.actorFlags(EntityFlag.HAS_COLLISION, EntityFlag.HAS_GRAVITY);
            mover.floats = false;
            for (int i = 0; i < 25; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(mover.onGround);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // As above, but the client falls without gravity, or floats with it. Flagged.
    @ParameterizedTest(name = "gravity {0}")
    @ValueSource(booleans = {false, true})
    void flagsAPlayerThatMovesWithTheOtherGravity(boolean gravity) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(gravity ? new EntityFlag[]{EntityFlag.HAS_COLLISION, EntityFlag.HAS_GRAVITY} : new EntityFlag[]{EntityFlag.HAS_COLLISION});
        Mover mover = new Mover(this.standing());
        mover.floats = gravity;
        List<String> flags = this.flagsWhile(() -> {
            this.walkAndRise(mover);
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // A player without gravity sinks in water and lava like any other. Not flagged.
    @ParameterizedTest(name = "in {0}")
    @CsvSource({"minecraft:water, 0.8, 0.005", "minecraft:lava, 0.5, 0.02"})
    void sinksInALiquidWithoutGravity(String liquid, float kept, float gravity) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int y = 0; y < 8; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(liquid));
        }
        this.actorFlags(EntityFlag.HAS_COLLISION);
        Vec3 start = this.standing().add(0, 4, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 feet = start;
            float velocity = 0;
            for (int i = 0; i < 20; i++) {
                feet = feet.add(0, velocity, 0);
                velocity = velocity * kept - gravity;
                this.send(this.at(feet, new Vec3(0, velocity, 0)));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server turns the player's gravity off and sends it to the Nether, 3 blocks over a stone floor. LocalPlayer::changeDimension does not change the actor flags, so the client floats there. Not flagged.
    @Test
    void floatsOnAfterAChangeOfDimension() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_COLLISION);
        Mover mover = new Mover(this.standing());
        mover.floats = true;
        this.changeDimension(mover, this.standing().add(2, 3, 0));
        assertEquals(Set.of(EntityFlag.HAS_COLLISION), onLoop(this.session, this.player.actorDataFlag::cloneFlags));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 12; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player lies down in a bed two blocks away, and flags from the server leave it there. It gets up beside the bed with no teleport: when the server's data says so, or earlier, as at the wake-up AnimatePacket and at the client's own button.
    @ParameterizedTest(name = "before the server''s data says so: {0}")
    @ValueSource(booleans = {false, true})
    void getsUpBesideItsBedWithoutATeleport(boolean first) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(this.at(inBed(head), Vec3.ZERO));
            }
            this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.CAN_CLIMB);
            for (int i = 0; i < 5; i++) {
                this.send(this.at(inBed(head), Vec3.ZERO));
            }
            if (!first) {
                this.sleep((byte) 0, null);
            }
            Mover mover = this.gotUp(head.add(-1, 0, 0));
            // It walks into the bed.
            mover.wall = head.getX();
            mover.wallTakesSpeed = true;
            this.send(mover.fall());
            if (first) {
                this.sleep((byte) 0, null);
            }
            for (int i = 0; i < 12; i++) {
                this.send(mover.step(false, false, i > 4, false, false));
            }
            assertEquals(mover.feet.x, onLoop(this.session, () -> this.player.stateVector.position.x), 1.0E-4F);
            // The next night a server does not send the same bed again.
            this.sleep((byte) 2, null);
            for (int i = 0; i < 5; i++) {
                this.send(this.at(inBed(head), Vec3.ZERO));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A Java server teleports the player when it gets up. Geyser sends that with the wake-up AnimatePacket, and the data with it or a tick later. The client stands at the teleport's place at once.
    @ParameterizedTest(name = "the data comes with the teleport: {0}")
    @ValueSource(booleans = {true, false})
    void getsUpWhereTheServerTeleportsIt(boolean together) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            if (together) {
                this.server.send(playerFlags((byte) 0));
            }
            Mover mover = new Mover(new Vec3(head.getX() + 0.5F, head.getY(), head.getZ() + 2.5F));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            this.teleport(mover.feet);
            this.send(mover.step(false, false, true, false, false));
            if (!together) {
                this.sleep((byte) 0, null);
            }
            for (int i = 0; i < 8; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server teleports the player out of the bed and puts it back to sleep in the same batch, so the client lies in the bed from that input on.
    @Test
    void sleepsOnAfterATeleportOutOfItsBed() throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.server.send(move(new Vec3(head.getX() + 0.5F, head.getY(), head.getZ() + 2.5F), MovePlayerPacket.Mode.TELEPORT));
            this.sleep((byte) 2, head);
            PlayerAuthInputPacket handle = this.at(inBed(head), Vec3.ZERO);
            handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            this.send(handle);
            for (int i = 0; i < 8; i++) {
                this.send(this.at(inBed(head), Vec3.ZERO));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(onLoop(this.session, () -> this.player.sleep.isAsleep()));
        this.assertNothingFailed();
    }

    // The client takes a teleport before it lies down, which leaves the server's word that it sleeps: it lies down in the same tick, or later when the data came by day.
    @ParameterizedTest(name = "by day: {0}")
    @ValueSource(booleans = {true, false})
    void liesDownAfterATeleport(boolean byDay) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        List<String> flags = this.flagsWhile(() -> {
            this.sleep((byte) 2, head);
            Vec3 beside = new Vec3(head.getX() - 1.5F, head.getY(), head.getZ() + 0.5F);
            this.server.send(move(beside, MovePlayerPacket.Mode.TELEPORT));
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            PlayerAuthInputPacket handle = this.at(byDay ? beside : inBed(head), Vec3.ZERO);
            handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            this.send(handle);
            for (int i = 0; i < 8; i++) {
                this.send(this.at(inBed(head), Vec3.ZERO));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(onLoop(this.session, () -> this.player.sleep.isAsleep()));
        this.assertNothingFailed();
    }

    // A move that is no teleport leaves the player asleep, a block from its bed, and it gets up beside the bed in the morning.
    @ParameterizedTest
    @EnumSource(value = MovePlayerPacket.Mode.class, names = {"NORMAL", "RESPAWN"})
    void sleepsOnAfterAMove(MovePlayerPacket.Mode mode) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            Vec3 to = inBed(head).add(0, 0, 1);
            this.server.send(move(to, mode));
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            for (int i = 0; i < 5; i++) {
                this.send(this.at(to, Vec3.ZERO));
            }
            this.sleep((byte) 0, null);
            Mover mover = this.gotUp(head.add(-1, 0, 0));
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A player presses W some ticks after it gets up beside its bed. One tick after, it steps as on the ground, two ticks after as in the air, and later as on the ground. Not flagged.
    @ParameterizedTest(name = "{0} ticks after")
    @ValueSource(ints = {1, 2, 3})
    void walksFromBesideItsBed(int first) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.sleep((byte) 0, null);
            Mover mover = this.gotUp(head.add(-1, 0, 0));
            mover.wall = head.getX();
            mover.wallTakesSpeed = true;
            this.send(mover.fall());
            mover.onGround = true;
            for (int i = 1; i < 8; i++) {
                this.send(mover.step(false, false, i >= first, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server moves a living player from its bed to the floor over 3 ticks. It sleeps on there. Not flagged.
    @ParameterizedTest(name = "{0} blocks away")
    @ValueSource(ints = {2, 3})
    void sleepsOnWhileTheServerMovesIt(int z) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            Vec3 to = new Vec3(head.getX() + 0.5F, head.getY() + 0.01F, head.getZ() + z + 0.5F);
            this.server.send(move(to, MovePlayerPacket.Mode.NORMAL));
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            Vec3 feet = inBed(head);
            for (int steps = 3; steps > 0; steps--) {
                feet = PositionInterpolator.step(feet, to, steps);
                this.send(this.at(feet, Vec3.ZERO));
            }
            for (int i = 0; i < 4; i++) {
                this.send(this.at(to, Vec3.ZERO));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(onLoop(this.session, () -> this.player.sleep.isAsleep()));
        this.assertNothingFailed();
    }

    // A living player sleeps on where a RespawnPacket puts it, on the floor beside its bed or away from it, and gets up beside its bed.
    @ParameterizedTest(name = "{0} {1} from its bed")
    @CsvSource({"0, 3", "0, 2", "-1, 1", "2, 0"})
    void sleepsOnAtARespawnPacketWhileItLives(int x, int z) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            Vec3 to = new Vec3(head.getX() + x + 0.5F, head.getY() + 0.01F, head.getZ() + z + 0.5F);
            this.server.send(respawn(to));
            this.server.send(new Flush());
            this.answerLatencyAfter(RespawnPacket.class);
            for (int i = 0; i < 5; i++) {
                this.send(this.at(to, Vec3.ZERO));
            }
            assertTrue(onLoop(this.session, () -> this.player.sleep.isAsleep()));
            this.sleep((byte) 0, null);
            Mover mover = this.gotUp(head.add(-1, 0, 0));
            this.send(mover.fall());
            for (int k = 0; k < 5; k++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server ends the sleep of a living player and sends a RespawnPacket in one batch. The client gets up in its next tick, so it ends beside its bed and not where the packet put it.
    @ParameterizedTest(name = "the end of the sleep comes first: {0}")
    @ValueSource(booleans = {false, true})
    void getsUpBesideItsBedAfterARespawnPacket(boolean endFirst) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            BedrockPacket respawn = respawn(inBed(head).add(0, 0, 3));
            if (endFirst) {
                this.server.send(playerFlags((byte) 0));
                this.server.send(respawn);
                this.server.send(new Flush());
                this.answerLatencyAfter(RespawnPacket.class);
            } else {
                this.server.send(respawn);
                this.sleep((byte) 0, null);
            }
            Mover mover = this.gotUp(head.add(-1, 0, 0));
            this.send(mover.fall());
            for (int i = 0; i < 5; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A player dies in its bed. The client gets it up at once, whatever the server's data says. It goes on from where the RespawnPacket puts it, also when its health comes back before that packet.
    @ParameterizedTest(name = "the health comes before the RespawnPacket: {0}, in a SetHealthPacket: {1}")
    @CsvSource({"false, false", "true, false", "true, true"})
    void getsUpAtItsRespawn(boolean healthFirst, boolean setHealth) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.health(0, setHealth);
            Mover mover = new Mover(new Vec3(head.getX() + 0.5F, head.getY(), head.getZ() + 2.5F));
            mover.velocity = Vec3.ZERO;
            if (healthFirst) {
                this.health(20, setHealth);
                this.server.send(respawn(mover.feet));
                this.server.send(new Flush());
                this.answerLatencyAfter(RespawnPacket.class);
            } else {
                this.server.send(respawn(mover.feet));
                this.health(20, setHealth);
            }
            for (int i = 0; i < 8; i++) {
                this.send(mover.step(false, false, i > 2, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A player dies in its bed, and the server sends the size of a dead player right before the health. The player keeps that size.
    @Test
    void keepsTheSizeThatCameWithItsDeathInBed() throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        this.send(this.at(inBed(head), Vec3.ZERO));
        this.size(0.2F, 0.2F);
        this.health(0, false);
        awaitOnLoop(this.session, () -> this.player.isDead());
        assertEquals(0.2F, onLoop(this.session, () -> this.player.dimensions.height()));
        this.assertNothingFailed();
    }

    // The client also gets up in a block that is not solid to it (BlockSource::isSolidBlockingBlock 109737054), such as a chest, and that block pushes it out to the east in the same tick: from the end of the bed that is into a free block next to it. A second block stands beside the other half of the bed.
    @ParameterizedTest(name = "{0} at {1},{2}, before the server''s data says so: {4}")
    @CsvSource({"minecraft:chest, 1, 0, 0.975, false", "minecraft:chest, 1, 0, 0.975, true", "minecraft:chest, 0, -2, 0.975, false", "minecraft:oak_leaves, 1, 0, 1, true", "minecraft:undyed_shulker_box, 1, 0, 1, true", "minecraft:glowstone, 1, 0, 1, true"})
    void getsUpInABlockThatPushesItOut(String block, int x, int z, float side, boolean first) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.put(head.add(x, 0, z), this.table().defaultIndex(block));
        this.put(head.add(1, 0, -1), this.table().defaultIndex(block));
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            if (!first) {
                this.sleep((byte) 0, null);
            }
            Mover mover = this.gotUp(head.add(x, 0, z));
            mover.feet = new Vec3(head.getX() + x + side + 0.3F, mover.feet.y, mover.feet.z);
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            if (first) {
                this.sleep((byte) 0, null);
            }
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player stood in a door before it lay down, and gets up in a chest, which pushes it out at once. Not flagged.
    @Test
    void getsUpInAChestAfterItStoodInADoor() throws Exception {
        Vector3i head = this.bedOnTheFloor();
        Vector3i chest = head.add(0, 0, -2);
        this.put(chest, this.table().defaultIndex("minecraft:chest"));
        this.put(this.feet, this.table().defaultIndex("minecraft:wooden_door"));
        this.send(new Mover(this.standing()).step(false, false, false, false, false));
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            Mover mover = this.gotUp(chest);
            mover.feet = new Vec3(chest.getX() + 0.975F + 0.3F, mover.feet.y, mover.feet.z);
            for (int i = 0; i < 5; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The same with PUSH_TOWARDS_CLOSEST_SPACE, as on Mojang's server: the client gets up in the block and goes out of it at 0.1 a tick, from its exact middle to the south-east, or to the south with a wall behind the block. The numbers are those of a real client.
    @ParameterizedTest(name = "{0}, wall: {2}")
    @CsvSource({"minecraft:chest, 0.475, false", "minecraft:oak_leaves, 0.5, false", "minecraft:chest, 0.475, true"})
    void getsUpInABlockAndGoesOutOfItSlowly(String block, float half, boolean wall) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        this.put(head.add(1, 0, 0), this.table().defaultIndex(block));
        if (wall) {
            this.put(head.add(2, 0, 0));
        }
        this.send(new Mover(this.standing()).step(false, false, false, false, false));
        this.sleep((byte) 2, head);
        Mover mover = this.gotUp(head.add(1, 0, 0));
        float middle = mover.feet.z;
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.sleep((byte) 0, null);
            for (int i = 0; i < 16; i++) {
                PlayerAuthInputPacket input = mover.fall();
                this.send(mover.feet.z < middle + half + 0.3F ? this.pushedOut(mover, input, wall ? 0 : 1, 1) : input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // A hit wakes that player and throws it out of the chest, against a wall behind the next free place.
    @Test
    void isHitOutOfTheBlockItGetsUpIn() throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        this.put(head.add(1, 0, 0), this.table().defaultIndex("minecraft:chest"));
        this.put(head.add(1, 0, 2));
        this.put(head.add(1, 1, 2));
        this.send(new Mover(this.standing()).step(false, false, false, false, false));
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.server.send(motion(Vector3f.from(0, 0.4F, 0.5F)));
            this.sleep((byte) 0, null);
            Mover mover = this.gotUp(head.add(1, 0, 0));
            mover.velocity = new Vec3(0, 0.4F, 0.5F);
            mover.onGround = true;
            for (int i = 0; i < 2; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // A hit wakes the player, and its knock-back moves it in the tick in which it gets up.
    @ParameterizedTest
    @CsvSource({"-0.3, 0", "0, 0.8", "0, -0.8"})
    void getsUpWithAKnockBack(float x, float z) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.server.send(motion(Vector3f.from(x, 0.4F, z)));
            this.sleep((byte) 0, null);
            Mover mover = this.gotUp(head.add(-1, 0, 0));
            mover.velocity = new Vec3(x, 0.4F, z);
            // It lay down from the floor, and no move in bed changed that.
            mover.onGround = true;
            for (int i = 0; i < 12; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // With no free block beside the bed the player gets up on it, and the bed bounces it.
    @Test
    void getsUpOnABedInWalls() throws Exception {
        Vector3i head = this.bedOnTheFloor();
        for (int x = -1; x <= 1; x++) {
            for (int z = -2; z <= 1; z++) {
                if (x != 0 || z == -2 || z == 1) {
                    this.put(head.add(x, 0, z));
                    this.put(head.add(x, 1, z));
                }
            }
        }
        this.sleep((byte) 2, head);
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(inBed(head), Vec3.ZERO));
            this.sleep((byte) 0, null);
            Mover mover = this.gotUp(head.add(0, 1, 0));
            mover.floor = x -> head.getY() + 0.5625;
            mover.blockBounciness = 0.75F;
            for (int i = 0; i < 20; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // By day the client does not lie down, so Boar still checks the movement of a player whose server says it sleeps.
    @Test
    void walksOnWhenItDoesNotLieDown() throws Exception {
        this.sleep((byte) 2, this.bedOnTheFloor());
        Mover mover = new Mover(this.standing());
        assertEquals(List.of(), this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        }));
        assertFalse(this.flagsWhile(() -> this.send(this.at(mover.feet.add(0, 0, 2), Vec3.ZERO))).isEmpty());
        this.assertNothingFailed();
    }

    // A player in bed that says it is somewhere else: behind a wall next to the bed, in that wall, or a block over the bed
    @ParameterizedTest
    @CsvSource({"-2, 0", "-1, 0", "0, 2"})
    void cannotLeaveItsBedToAnyPlace(int x, int y) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        this.put(head.add(-1, 0, 0));
        this.put(head.add(-1, 1, 0));
        this.sleep((byte) 2, head);
        assertEquals(List.of(), this.flagsWhile(() -> this.send(this.at(inBed(head), Vec3.ZERO))));
        assertFalse(this.flagsWhile(() -> this.send(this.gotUp(head.add(x, y, 0)).fall())).isEmpty());
        this.assertNothingFailed();
    }

    // The client gets up in no solid block, so a low wall next to its bed does not push it out on the other side.
    @ParameterizedTest
    @ValueSource(strings = {"minecraft:stone", "minecraft:soul_sand"})
    void cannotGetUpInAWall(String block) throws Exception {
        Vector3i head = this.bedOnTheFloor();
        for (int z = -2; z <= 1; z++) {
            this.put(head.add(1, 0, z), this.table().defaultIndex(block));
        }
        this.sleep((byte) 2, head);
        assertEquals(List.of(), this.flagsWhile(() -> this.send(this.at(inBed(head), Vec3.ZERO))));
        Mover mover = this.gotUp(head);
        mover.feet = mover.feet.add(1.8F, 0, 0);
        assertFalse(this.flagsWhile(() -> this.send(mover.fall())).isEmpty());
        this.assertNothingFailed();
    }

    // Stands the player on the floor and puts a bed two blocks to its east. Returns the bed's head.
    private Vector3i bedOnTheFloor() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION);
        Vector3i head = this.feet.add(2, 0, 0);
        this.put(head.add(0, 0, -1), this.table().index("minecraft:bed", bed(false)));
        this.put(head, this.table().index("minecraft:bed", bed(true)));
        return head;
    }

    // The feet that give the position of a player in this bed: its eyes are 0.90625 over the bed's block (Player::startSleepInBed 109442940).
    private static Vec3 inBed(Vector3i head) {
        return new Vec3(head.getX() + 0.5F, head.getY() + 0.90625F - EYES, head.getZ() + 0.5F);
    }

    // A player that gets up in this block (Player::stopSleepInBed 109443584)
    private Mover gotUp(Vector3i block) {
        Mover mover = new Mover(new Vec3(block.getX() + 0.5F, block.getY() + 0.1F, block.getZ() + 0.5F));
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        return mover;
    }

    private static NbtMap bed(boolean head) {
        return NbtMap.builder().putInt("direction", 0).putByte("head_piece_bit", (byte) (head ? 1 : 0)).putByte("occupied_bit", (byte) 0).build();
    }

    private static MovePlayerPacket move(Vec3 feet, MovePlayerPacket.Mode mode) {
        MovePlayerPacket move = new MovePlayerPacket();
        move.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        move.setPosition(Vector3f.from(feet.x, feet.y + EYES, feet.z));
        move.setRotation(Vector3f.from(0, -90, -90));
        move.setMode(mode);
        move.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        return move;
    }

    private static SetEntityDataPacket playerFlags(byte playerFlags) {
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        data.getMetadata().put(EntityDataTypes.PLAYER_FLAGS, playerFlags);
        return data;
    }

    // The server sets the player flags (data item 26), with a bed its position (item 28), and for a sleep the size of a sleeping player, and the client answers.
    private void sleep(byte playerFlags, Vector3i bed) throws Exception {
        SetEntityDataPacket data = playerFlags(playerFlags);
        if (playerFlags != 0) {
            data.getMetadata().put(EntityDataTypes.WIDTH, 0.2F);
            data.getMetadata().put(EntityDataTypes.HEIGHT, 0.2F);
        }
        if (bed != null) {
            data.getMetadata().put(EntityDataTypes.BED_POSITION, bed);
        }
        this.server.send(data);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
    }

    // A player without gravity sinks in water, in lava and in a glide, from rest or after a rise, through 14 exempt inputs. Boar takes each velocity the client claims.
    @ParameterizedTest(name = "in {0} with {1} up")
    @CsvSource({"minecraft:water, 0", "minecraft:water, 0.4", "minecraft:lava, 0", "minecraft:lava, 0.4", "a glide, 0"})
    void sinksWithoutGravityThroughALongRunOfExemptInputs(String medium, float rise) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean glides = medium.equals("a glide");
        if (glides) {
            this.elytra();
        }
        this.actorFlags(EntityFlag.HAS_COLLISION);
        for (int y = 0; y < 8 && !glides; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex(medium));
        }
        Vec3 start = this.standing().add(0, glides ? 40 : 4, 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = new Vec3(0, rise, 0);
        mover.onGround = false;
        if (glides) {
            this.send(mover.glide(0, 0.08F, PlayerAuthInputData.START_GLIDING));
        }
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            if (glides) {
                this.send(mover.glide(0, 0.08F));
            } else {
                mover.feet = mover.feet.add(mover.velocity);
                mover.velocity = new Vec3(0, medium.equals("minecraft:lava") ? mover.velocity.y * 0.5F - 0.02F : mover.velocity.y * 0.8F - 0.005F, 0);
                this.send(this.at(mover.feet, mover.velocity));
            }
            String velocity = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!velocity.equals(mover.velocity.toString())) {
                taken.add(i + ": " + velocity + " for " + mover.velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // A player without gravity goes down in water with the sneak held, or swims straight down, through 14 exempt inputs. Boar takes each velocity the client claims.
    @ParameterizedTest(name = "swims {0}")
    @ValueSource(booleans = {false, true})
    void divesWithoutGravityThroughALongRunOfExemptInputs(boolean swims) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_COLLISION);
        for (int y = 0; y < 12; y++) {
            this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
        }
        Vec3 feet = this.standing().add(0, 8, 0);
        this.teleport(feet);
        float v = 0;
        List<String> taken = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            float move = swims ? v + 0.085F * (-1 - v) : v - 0.04F;
            feet = feet.add(0, move, 0);
            v = swims ? move * 0.8F : move * 0.8F - 0.005F;
            Vec3 velocity = new Vec3(0, v, 0);
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(this.at(feet, velocity));
            String got = onLoop(this.session, () -> this.player.stateVector.velocity.toString());
            if (!got.equals(velocity.toString())) {
                taken.add(i + ": " + got + " for " + velocity);
            }
        }
        assertEquals(List.of(), taken);
        this.assertNothingFailed();
    }

    // The server knocks a player without gravity 0.4 up four times, and the player stays on the floor. The velocity check flags it.
    @Test
    void flagsAPlayerWithoutGravityThatIgnoresKnockBacks() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_COLLISION);
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(true);
            return null;
        });
        List<String> flags = this.violationsWhile(this.player, () -> {
            for (int i = 0; i < 4; i++) {
                this.knock(Vector3f.from(0, 0.4F, 0));
                this.send(this.at(this.standing(), Vec3.ZERO));
                this.send(this.at(this.standing(), Vec3.ZERO));
            }
            return null;
        });
        assertTrue(flags.stream().anyMatch(flag -> flag.contains("kb=0.400")), flags.toString());
        this.assertNothingFailed();
    }

    // A player without gravity jumps and rises through 12 exempt inputs. Boar takes the velocity the client claims.
    @Test
    void risesWithoutGravityThroughALongRunOfExemptInputs() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_COLLISION);
        Mover mover = new Mover(this.standing());
        mover.floats = true;
        this.send(mover.jump());
        for (int i = 0; i < 12; i++) {
            onLoop(this.session, () -> this.player.lostStateInput = true);
            this.send(mover.fall());
        }
        assertEquals(mover.velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
        this.assertNothingFailed();
    }

    private void walkAndRise(Mover mover) throws Exception {
        for (int i = 0; i < 6; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
        this.send(mover.jump());
        for (int i = 0; i < 6; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
    }

    // ---- next to a chunk the client does not have ----

    // The player walks east into a chunk the client does not have, or into stone 6 blocks before one. The client takes the chunk as a wall, and near it no wall takes the speed (ResetHorizontalVelocitySystem::tick 104c0693c). Not flagged.
    @ParameterizedTest(name = "stone before it: {0}")
    @ValueSource(booleans = {false, true})
    void walksIntoAChunkTheClientDoesNotHave(boolean stone) throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        Mover mover = new Mover(this.standing());
        mover.wall = this.missingChunk() - (stone ? 6 : 0);
        if (stone) {
            this.put(this.feet.add(mover.wall - this.feet.getX(), 0, 0));
            this.put(this.feet.add(mover.wall - this.feet.getX(), 1, 0));
        }
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 70; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            assertEquals(mover.wall - 0.3F, mover.feet.x, 1.0E-5F);
            assertEquals(mover.velocity.x, onLoop(this.session, () -> this.player.stateVector.velocity.x));
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // On a server that lets the client make chunks itself, the client can have a chunk the server never sent, so the player walks on into it. Not flagged.
    @Test
    void walksIntoAChunkTheClientCanHaveMadeItself() throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        onLoop(this.session, () -> this.player.clientSideGeneration = true);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            while (mover.feet.x < this.missingChunk() - 0.13F) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Boar dropped the chunk east of the player's, which the player was far from, and the client, which keeps the chunks near its spawn, did not. The server sent only the player's own chunk again, and the player walks east. Not flagged.
    @Test
    void walksIntoAChunkThatOnlyBoarDropped() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.dropChunksInBoar();
        this.sendChunk(this.feet.getX() >> 4, this.feet.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.isChunkLoaded(this.feet.getX(), this.feet.getZ()));
        assertFalse(onLoop(this.session, () -> this.player.compensatedWorld.isChunkLoaded(this.missingChunk(), this.feet.getZ())));
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            while (mover.feet.x < this.missingChunk() + 0.5F) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player goes 60 chunks away and comes back, and the server sends only the player's chunk again. The client dropped the others too, since they are not near the spawn, and stops at them. Not flagged.
    @Test
    void stopsAtAChunkThatTheClientDroppedToo() throws Exception {
        this.stand(GameType.SURVIVAL);
        onLoop(this.session, () -> {
            for (CompensatedWorld.SpawnSource source : List.of(CompensatedWorld.SpawnSource.START_GAME_POSITION, CompensatedWorld.SpawnSource.START_GAME_WORLD_SPAWN)) {
                this.player.compensatedWorld.markSpawn(source, this.player.compensatedWorld.getDimension(), 100000, 100000);
            }
            return null;
        });
        this.dropChunksInBoar();
        this.sendChunk(this.feet.getX() >> 4, this.feet.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.isChunkLoaded(this.feet.getX(), this.feet.getZ()));
        Mover mover = new Mover(this.standing());
        mover.wall = this.missingChunk();
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 70; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(mover.wall - 0.3F, mover.feet.x, 1.0E-5F);
        this.assertNothingFailed();
    }

    // Boar drops the chunks near the spawn, which the client keeps until it changes dimension. The new dimension has none of them, and the client stops there. Not flagged.
    @Test
    void stopsAtAChunkThatBoarDroppedBeforeAChangeOfDimension() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.dropChunksInBoar();
        int home = this.feet.getX() >> 4;
        Mover mover = new Mover(this.standing());
        this.changeDimension(mover, new Vec3(((home - 2) << 4) + 14, this.feet.getY(), this.feet.getZ() + 0.5F));
        mover.wall = home << 4;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 130; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(mover.wall - 0.3F, mover.feet.x, 1.0E-5F);
        this.assertNothingFailed();
    }

    // Boar drops the chunks out of its view with the player 60 chunks east, and puts the player back.
    private void dropChunksInBoar() throws Exception {
        onLoop(this.session, () -> {
            Vec3 here = this.player.stateVector.position;
            this.player.stateVector.position = here.add(60 * 16, 0, 0);
            this.player.compensatedWorld.yeetOutOfRangeChunks();
            this.player.stateVector.position = here;
            return null;
        });
    }

    // The server puts the player 0.1 into a chunk the client does not have, and the client pushes it out as out of a block, away from the middle of the chunk. Not flagged.
    @Test
    void isPushedOutOfAChunkTheClientDoesNotHave() throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        this.pushOutSlowly();
        // The player falls to the floor, since at Y 1 a teleport to the floor leaves the box one float step in it.
        Mover mover = new Mover(new Vec3(this.missingChunk() - 0.2F, this.feet.getY() + 0.1F, this.feet.getZ() + 0.5F));
        mover.onGround = false;
        mover.velocity = new Vec3(0, 0, 0);
        this.teleport(mover.feet);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                PlayerAuthInputPacket input = mover.fall();
                if (mover.feet.x + 0.3F > this.missingChunk()) {
                    this.pushedOut(mover, input, mover.feet.x - (this.missingChunk() + 8), mover.feet.z - ((this.feet.getZ() >> 4 << 4) + 8));
                }
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(mover.feet.x + 0.3F <= this.missingChunk(), mover.feet.toString());
        this.assertNothingFailed();
    }

    // A player in the edge of a chunk the client does not have says that it stepped up a slab beside it. The client takes no step to a place in a wall. Flagged.
    @Test
    void flagsAStepUpInAChunkTheClientDoesNotHave() throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        this.pushOutSlowly();
        this.put(Vector3i.from(this.missingChunk() - 1, this.feet.getY(), this.feet.getZ() + 1), this.table().defaultIndex("minecraft:oak_slab"));
        Vec3 start = new Vec3(this.missingChunk() - 0.2F, this.feet.getY(), this.feet.getZ() + 0.6F);
        this.teleport(start);
        this.knock(Vector3f.from(0, -0.0784F, 0.3F));
        List<String> flags = this.flagsWhile(() -> {
            this.send(this.at(start.add(0, 0.5F, 0.3F), new Vec3(0, -0.0784F, 0.3F * 0.546F)));
            return null;
        });
        assertFalse(flags.isEmpty());
        this.assertNothingFailed();
    }

    // The server gives the player the flag for the slow push out of a block. The client needs a move with it, or it leaves the next block in one tick.
    private void pushOutSlowly() throws Exception {
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
    }

    // A knock-back takes a sneaking player over the edge of the floor, one block before a chunk the client does not have. The edge guard of the sneak takes that chunk as ground (SneakMovementSystem::tickEntity 104c68b44), so the player goes over the edge and falls. Not flagged.
    @Test
    void sneaksOverAnEdgeBeforeAChunkTheClientDoesNotHave() throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        int wall = this.missingChunk();
        this.put(Vector3i.from(wall - 1, this.feet.getY() - 1, this.feet.getZ()), this.airRuntimeId);
        Vec3 start = new Vec3(wall - 0.9F, this.feet.getY(), this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.wall = wall;
        mover.floor = x -> x - 0.3 < wall - 1 ? this.feet.getY() : -64;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 12; i++) {
                if (i == 6) {
                    this.knock(Vector3f.from(0.7F, 0, 0));
                    mover.velocity = new Vec3(0.7F, 0, 0);
                }
                PlayerAuthInputPacket input = mover.fall();
                input.getInputData().addAll(List.of(PlayerAuthInputData.SNEAKING, PlayerAuthInputData.SNEAK_DOWN));
                if (i == 0) {
                    input.getInputData().add(PlayerAuthInputData.START_SNEAKING);
                }
                this.send(input);
            }
            assertTrue(mover.feet.y < this.feet.getY(), "feet " + mover.feet);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The client has the chunk column in the east, but it still asks the server for its sections, also when it had the whole column before, with a floor or with air only. Each of their blocks is a full cube until then (LevelChunk::LevelChunk 10a09b6e0), so the player stops there. Once the section with the floor has come, it walks on. When the server sends the column again with fewer sections to ask for, the client keeps the floor. Not flagged.
    @ParameterizedTest(name = "had before: {0}")
    @ValueSource(strings = {"nothing", "floor", "air"})
    void stopsAtASectionTheClientStillAsksFor(String before) throws Exception {
        this.stand(GameType.SURVIVAL);
        int wall = this.missingChunk() + (before.equals("floor") ? 0 : 16);
        if (before.equals("air")) {
            this.sendRequestedChunks(wall >> 4, 0);
        }
        this.sendRequestedChunks(wall >> 4, -1);
        Vec3 start = new Vec3(wall - 1, this.feet.getY(), this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.wall = wall;
        mover.wallTakesSpeed = true;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 15; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            assertEquals(wall - 0.3F, mover.feet.x, 1.0E-5F);
            assertEquals(0, onLoop(this.session, () -> this.player.stateVector.velocity.x));
            this.sendRequestedSections(wall >> 4, 4);
            mover.wall = Integer.MAX_VALUE;
            for (int i = 0; i < 25; i++) {
                if (i == 10) {
                    this.sendRequestedChunks(wall >> 4, 5);
                }
                this.send(mover.step(false, false, true, false, false));
            }
            assertEquals(mover.feet.x, onLoop(this.session, () -> this.player.stateVector.position.x), 1.0E-3F);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The client drops a chunk column with a floor that Boar still has, and the server sends it again with the floor's section as air. The player walks into it and falls. Not flagged.
    @Test
    void fallsWhereADroppedColumnComesBackWithoutItsFloor() throws Exception {
        this.stand(GameType.SURVIVAL);
        int edge = this.missingChunk() + 16;
        this.sendRequestedChunks(edge >> 4, -1);
        this.sendRequestedSections(edge >> 4, 4);
        this.sendRequestedChunks(edge >> 4, 4);
        this.sendRequestedSections(edge >> 4, 3);
        Vec3 start = new Vec3(edge - 1, this.feet.getY(), this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> x - 0.3F < edge ? 1 : -1000;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 18; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            assertEquals(mover.feet.y, onLoop(this.session, () -> this.player.stateVector.position.y), 1.0E-3F);
            return null;
        });
        assertTrue(mover.feet.y < 0, "feet " + mover.feet);
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The client moves the player only while it has the section with the player's eyes (InitialTickFilterSystem::validChunkFilterTickEntity 104a540bc): with the feet in a section that has come and the eyes in the next one, which it still asks for, it hangs in the air. Once that has come too it has the tick of its teleport, still in the same place, and falls from the next one on. Not flagged.
    @Test
    void hangsInASectionTheClientStillAsksFor() throws Exception {
        this.stand(GameType.SURVIVAL);
        int chunkX = (this.missingChunk() >> 4) + 1;
        this.sendRequestedChunks(chunkX, -1);
        this.sendRequestedSections(chunkX, 4);
        Vec3 start = new Vec3((chunkX << 4) + 8.5F, 15, this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 5; i++) {
                this.send(this.at(start, Vec3.ZERO));
            }
            this.sendRequestedSections(chunkX, 5);
            this.send(this.at(start, Vec3.ZERO));
            for (int i = 0; i < 30; i++) {
                this.send(mover.fall());
            }
            assertEquals(1, onLoop(this.session, () -> this.player.stateVector.position.y), 1.0E-5F);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The client has the section with the player's eyes and still asks for the one below it, so the player falls onto that one, whose blocks are full cubes, and walks on it. Not flagged.
    @Test
    void walksOnASectionTheClientStillAsksFor() throws Exception {
        this.stand(GameType.SURVIVAL);
        int chunkX = (this.missingChunk() >> 4) + 1;
        this.sendRequestedChunks(chunkX, -1);
        this.sendRequestedSections(chunkX, 5);
        Vec3 start = new Vec3((chunkX << 4) + 2.5F, 17, this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> 16;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 30; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            assertEquals(mover.feet.x, onLoop(this.session, () -> this.player.stateVector.position.x), 1.0E-3F);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player walks east against a chunk the client does not have, or against a section it asked for, when the server sends that. The client has it at its answer: until then the player stays at the wall, and then it walks on. Not flagged.
    @ParameterizedTest(name = "a section: {0}")
    @ValueSource(booleans = {false, true})
    void walksIntoALateChunkOnceTheClientAnswers(boolean section) throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        int wall = this.missingChunk();
        if (section) {
            this.sendRequestedChunks(wall >> 4, -1);
        }
        Vec3 start = new Vec3(wall - 1, this.feet.getY(), this.feet.getZ() + 0.5F);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.wall = wall;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 15; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            if (section) {
                this.server.send(this.requestedSections(wall >> 4, 4));
            } else {
                this.server.send(chunk(wall >> 4, this.feet.getZ() >> 4, stoneFloor(this.airRuntimeId, this.stoneRuntimeId)));
            }
            this.server.send(new Flush());
            for (int i = 0; i < 5; i++) {
                this.sendHolding(mover.step(false, false, true, false, false));
            }
            assertEquals(wall - 0.3F, mover.feet.x, 1.0E-5F);
            mover.wall = Integer.MAX_VALUE;
            for (int i = 0; i < 10; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            assertEquals(mover.feet.x, onLoop(this.session, () -> this.player.stateVector.position.x), 1.0E-3F);
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The server teleports the player into water in a chunk that the client gets later, on the client's loading screen or after its end, and before or after the client says that its change of dimension is done.
    // Only a teleport after both leaves the client the tick of the teleport until it has the chunk: it takes the jump key, or the pull of a swim straight down, and stays where it is. The first tick of the others is a whole one (measured on a real client). Not flagged and not corrected.
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({"teleport end done, jumps", "teleport end done, sinks", "end teleport done, jumps", "end teleport done, sinks", "end teleport done, dives", "end done teleport, jumps", "end done teleport, sinks", "end done teleport, dives", "done end teleport, jumps"})
    void movesWhenTheChunkArrivesAfterTheLoadingScreen(String order, String way) throws Exception {
        this.stand(GameType.SURVIVAL);
        if (way.equals("dives")) {
            for (int y = 0; y < 2; y++) {
                this.put(this.feet.add(0, y, 0), this.table().defaultIndex("minecraft:water"));
            }
            this.startSwimming(this.standing());
        }
        this.enterDimension(new Mover(this.standing()), this.standing().add(0, 1, 0), 3);
        Vec3 at = this.standing().add(64, 3, 0);
        Mover mover = new Mover(at);
        mover.velocity = Vec3.ZERO;
        boolean keepsTheTick = order.endsWith("teleport"), jumps = way.equals("jumps"), dives = way.equals("dives");
        PlayerAuthInputData[] keys = jumps ? new PlayerAuthInputData[]{PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN} : new PlayerAuthInputData[0];
        List<String> flags = this.flagsWhile(() -> {
            for (String event : order.split(" ")) {
                switch (event) {
                    case "teleport" -> this.teleport(at);
                    case "end" -> this.endLoadingScreen();
                    default -> this.dimensionChangeDone();
                }
            }
            for (int i = 0; i < 3; i++) {
                this.send(mover.input());
            }
            LevelChunkPacket chunk = chunk(GenericMath.floor(at.x) >> 4, GenericMath.floor(at.z) >> 4, stoneFloor(this.table().defaultIndex("minecraft:water"), this.stoneRuntimeId));
            chunk.setDimension(1);
            this.server.send(chunk);
            this.server.send(new Flush());
            this.answerLatencyAfter(LevelChunkPacket.class);
            float velocity = 0;
            for (int i = 0; i < 5; i++) {
                velocity += jumps ? 0.04F : dives ? 0.085F * (-1 - velocity) : 0;
                if (i > 0 || !keepsTheTick) {
                    mover.feet = mover.feet.add(0, velocity, 0);
                    velocity = dives ? velocity * 0.8F : velocity * 0.8F - 0.005F;
                }
                PlayerAuthInputPacket input = this.swim(mover.feet, velocity, dives ? 90 : 0);
                input.getInputData().addAll(List.of(keys));
                this.send(input);
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server teleports the player into a chunk that the client does not have, into water with the jump key held, or onto the floor with W held, and sends the chunk some inputs later. It can do that on the loading screen of the client's join, or behind it while the client still stands.
    // The client stands still until it has the chunk, and then has the tick of the teleport, in which it takes the jump key but does not move. It moves from the next one on (measured on a real client). Not flagged and not corrected.
    @ParameterizedTest(name = "into water: {0}, inputs on the screen of a join: {1}")
    @CsvSource({"true, ", "false, ", "true, 0", "true, 2"})
    void movesOnceTheChunkOfItsTeleportArrives(boolean water, Integer onScreen) throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        if (onScreen != null) {
            onLoop(this.session, () -> this.player.inLoadingScreen = true);
            if (onScreen == 0) {
                this.endScreenOfJoin();
            }
        }
        int chunkX = this.missingChunk();
        Vec3 at = new Vec3(chunkX + 3.5F, this.feet.getY() + (water ? 3 : 0), this.feet.getZ() + 0.5F);
        PlayerAuthInputData[] keys = water ? new PlayerAuthInputData[]{PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN} : new PlayerAuthInputData[0];
        List<String> flags = this.flagsWhile(() -> {
            this.teleport(at, keys);
            Mover mover = new Mover(at);
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 1; i <= 5; i++) {
                this.send(water ? mover.input(keys) : holdingForward(mover));
                if (onScreen != null && onScreen == i) {
                    this.endScreenOfJoin();
                }
            }
            this.server.send(chunk(chunkX >> 4, this.feet.getZ() >> 4, stoneFloor(water ? this.table().defaultIndex("minecraft:water") : this.airRuntimeId, this.stoneRuntimeId)));
            this.server.send(new Flush());
            this.answerLatencyAfter(LevelChunkPacket.class);
            float velocity = water ? 0.04F : 0;
            PlayerAuthInputPacket first = water ? mover.input(keys) : holdingForward(mover);
            first.setDelta(Vector3f.from(0, velocity, 0));
            this.send(first);
            if (water) {
                for (int i = 0; i < 4; i++) {
                    velocity += 0.04F;
                    mover.feet = mover.feet.add(0, velocity, 0);
                    velocity = velocity * 0.8F - 0.005F;
                    PlayerAuthInputPacket input = mover.input(keys);
                    input.setDelta(Vector3f.from(0, velocity, 0));
                    this.send(input);
                }
            } else {
                for (int i = 0; i < 6; i++) {
                    this.send(mover.step(false, false, true, false, false));
                }
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server teleports the player and puts it in a boat right behind that, or teleports it into a chunk that the client does not have and puts it in a boat elsewhere before the chunk comes.
    // The tick of the teleport is over with the ride, so the player moves a whole tick when it gets off. Not flagged and not corrected.
    @ParameterizedTest(name = "into a missing chunk: {0}")
    @ValueSource(booleans = {true, false})
    void movesAWholeTickAfterARideThatATeleportBegan(boolean missing) throws Exception {
        this.stand(GameType.SURVIVAL, 0);
        Vector3f boatAt = this.standing().add(0, 0.375F, 0).toVector3f();
        List<String> flags = this.flagsWhile(() -> {
            if (missing) {
                Mover away = new Mover(new Vec3(this.missingChunk() + 3.5F, this.feet.getY(), this.feet.getZ() + 0.5F));
                away.velocity = Vec3.ZERO;
                this.teleport(away.feet);
                this.send(away.input());
            } else {
                MovePlayerPacket teleport = new MovePlayerPacket();
                teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                teleport.setPosition(this.standing().add(2, EYES, 0).toVector3f());
                teleport.setRotation(Vector3f.ZERO);
                teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
                teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
                this.server.send(teleport);
            }
            this.mountABoat(boatAt);
            for (int i = 0; i < 4; i++) {
                this.send(this.drive(boatAt));
            }
            this.leaveTheBoat();
            // The client puts the player a block north and 0.001 over the floor.
            Mover mover = new Mover(this.standing().add(0, 0.001F, -1));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player walks east on a stone floor when the server sends its chunk again, as air or without its sections. It walks on until the client answers. Then it falls, or hangs where it is, as the client moves the player only while it has the section with its eyes. Not flagged.
    @ParameterizedTest(name = "without its sections: {0}")
    @ValueSource(booleans = {false, true})
    void walksOnAChunkSentAgainUntilTheClientAnswers(boolean requested) throws Exception {
        this.stand(GameType.SURVIVAL);
        Mover mover = new Mover(this.standing());
        List<String> flags = this.flagsWhile(() -> {
            this.server.send(requested ? requestedChunk(this.feet.getX() >> 4, this.feet.getZ() >> 4, -1) : chunk(this.feet.getX() >> 4, this.feet.getZ() >> 4, stoneFloor(this.airRuntimeId, this.airRuntimeId)));
            this.server.send(new Flush());
            for (int i = 0; i < 5; i++) {
                this.sendHolding(mover.step(false, false, true, false, false));
            }
            mover.floor = x -> -64;
            for (int i = 0; i < 5; i++) {
                this.send(requested ? this.at(mover.feet, Vec3.ZERO) : mover.step(false, false, true, false, false));
            }
            assertEquals(mover.feet.toString(), onLoop(this.session, () -> this.player.stateVector.position.toString()));
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // The player stands where two chunk columns meet, the server sends the eastern one again, and the player claims a step it did not make before it answers. With the correction Boar sends the blocks around the player in the western column, and those in the eastern one only after the answer.
    @Test
    void sendsTheBlocksOfALoadedColumnWhileTheNextOneIsOnItsWay() throws Exception {
        this.stand(GameType.SURVIVAL);
        int chunkX = this.feet.getX() >> 4, chunkZ = this.feet.getZ() >> 4, border = chunkX << 4;
        Vec3 edge = new Vec3(border + 0.01F, this.feet.getY(), this.feet.getZ() + 0.5F), rest = new Vec3(0, -0.0784F, 0);
        this.teleport(edge);
        for (int i = 0; i < 3; i++) {
            this.send(this.at(edge, rest));
        }
        // A correction sends no blocks while a chunk around the player is younger than 200 ticks.
        Field loadedTick = BoarChunk.class.getDeclaredField("loadedTick");
        loadedTick.setAccessible(true);
        onLoop(this.session, () -> {
            for (int x = chunkX - 1; x <= chunkX; x++) {
                loadedTick.setLong(this.player.compensatedWorld.getChunk(x, chunkZ), this.player.tick - 200);
            }
            return null;
        });
        this.server.send(chunk(chunkX, chunkZ, stoneFloor(this.airRuntimeId, this.stoneRuntimeId)));
        this.server.send(new Flush());
        List<BedrockPacket> unanswered = new ArrayList<>(this.latencyAfter(LevelChunkPacket.class));

        this.sendHolding(this.at(edge.add(0, 0, 1), rest));
        List<BedrockPacket> corrected = this.toClientUntilAFence();
        assertTrue(corrected.stream().anyMatch(CorrectPlayerMovePredictionPacket.class::isInstance), corrected.toString());
        assertEquals(Set.of(border - 1), blockColumns(corrected));

        unanswered.addAll(corrected);
        this.answerLatencies(unanswered);
        this.sendHolding(this.at(edge, rest));
        assertEquals(Set.of(border, border + 1), blockColumns(this.toClientUntilAFence()));
        this.assertNothingFailed();
    }

    // The X of each block the client got
    private static Set<Integer> blockColumns(List<BedrockPacket> packets) {
        return packets.stream().filter(UpdateBlockPacket.class::isInstance).map(packet -> ((UpdateBlockPacket) packet).getBlockPosition().getX()).collect(Collectors.toSet());
    }

    // The server sends the chunk column at this X, and the ones next to it, without their sections, and the client answers.
    private void sendRequestedChunks(int chunkX, int limit) throws Exception {
        for (int dz = -1; dz <= 1; dz++) {
            this.server.send(requestedChunk(chunkX, (this.feet.getZ() >> 4) + dz, limit));
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(LevelChunkPacket.class);
    }

    // The server sends this section of the columns of sendRequestedChunks, and the client answers.
    private void sendRequestedSections(int chunkX, int section) throws Exception {
        this.server.send(this.requestedSections(chunkX, section));
        this.server.send(new Flush());
        this.answerLatencyAfter(SubChunkPacket.class);
    }

    // This section of the columns of sendRequestedChunks, the fifth with a stone floor at Y 0 and the others as air.
    private SubChunkPacket requestedSections(int chunkX, int section) {
        SubChunkPacket sections = new SubChunkPacket();
        sections.setDimension(0);
        sections.setCenterPosition(Vector3i.from(chunkX, section - 4, this.feet.getZ() >> 4));
        for (int dz = -1; dz <= 1; dz++) {
            SubChunkData data = new SubChunkData();
            data.setPosition(Vector3i.from(0, 0, dz));
            data.setResult(section == 4 ? SubChunkRequestResult.SUCCESS : SubChunkRequestResult.SUCCESS_ALL_AIR);
            data.setData(section == 4 ? stoneFloor(this.airRuntimeId, this.stoneRuntimeId) : Unpooled.EMPTY_BUFFER);
            data.setHeightMapType(HeightMapDataType.NO_DATA);
            data.setRenderHeightMapType(HeightMapDataType.NO_DATA);
            sections.getSubChunks().add(data);
        }
        return sections;
    }

    // The player walks into a wall one block high in water one block deep. The client hops out over the wall, but not with a chunk it does not have within 8 blocks (MobMovementClimbOutOfLiquid::climbOutOfLiquid 105b3cd8c). Not flagged.
    @ParameterizedTest(name = "chunks around: {0}")
    @ValueSource(ints = {1, 0})
    void hopsOutOfWaterOnlyWithTheChunksAroundIt(int chunksAround) throws Exception {
        this.stand(GameType.SURVIVAL, chunksAround);
        this.put(this.feet, this.table().defaultIndex("minecraft:water"));
        this.put(this.feet.add(1, 0, 0));
        Vec3 start = this.standing().add(0.19F, 0.5F, 0);
        this.teleport(start);
        List<String> flags = this.flagsWhile(() -> {
            Vec3 velocity = chunksAround > 0 ? new Vec3(0, 0.3F, 0) : new Vec3(0.02F * 0.98F * 0.8F, -0.005F, 0);
            PlayerAuthInputPacket input = this.at(new Vec3(this.feet.getX() + 0.7F, start.y, start.z), velocity);
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
            input.getInputData().addAll(List.of(PlayerAuthInputData.UP, PlayerAuthInputData.HORIZONTAL_COLLISION));
            this.send(input);
            assertEquals(velocity.toString(), onLoop(this.session, () -> this.player.stateVector.velocity.toString()));
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // Water of this depth level: 0 is a source, and higher ones are farther from it.
    private int water(int level) {
        return this.table().index("minecraft:flowing_water", this.table().states(this.table().defaultIndex("minecraft:flowing_water")).toBuilder().putInt("liquid_depth", level).build());
    }

    // The first X of the chunk east of the player's
    private int missingChunk() {
        return ((this.feet.getX() >> 4) + 1) << 4;
    }

    // ---- below the world ----

    // The player falls out of the world and lands on the floor the client puts 40 blocks below it, where it walks and jumps. With unpredicted, Boar does not predict the landing. Not flagged.
    @ParameterizedTest(name = "unpredicted: {0}")
    @ValueSource(booleans = {false, true})
    void landsOnTheFloorBelowTheWorld(boolean unpredicted) throws Exception {
        this.stand(GameType.SURVIVAL);
        int floor = onLoop(this.session, () -> this.player.compensatedWorld.getMinY()) - 40;
        Vec3 start = this.standing().add(0, floor + 10 - this.feet.getY(), 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> floor;
        List<String> flags = this.flagsWhile(() -> {
            while (!mover.onGround) {
                PlayerAuthInputPacket fall = mover.fall();
                onLoop(this.session, () -> this.player.lostStateInput = unpredicted && mover.onGround);
                this.send(fall);
            }
            for (int i = 0; i < 5; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            this.send(mover.jump());
            for (int i = 0; i < 15; i++) {
                this.send(mover.fall());
            }
            return null;
        });
        assertEquals(floor, mover.feet.y);
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server puts the player inside the floor below the world. The client pushes it sideways as out of a block, by 0.1 a tick, but the floor goes with it, and it falls on. Not flagged.
    @Test
    void isPushedInTheFloorBelowTheWorld() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.actorFlags(EntityFlag.HAS_GRAVITY, EntityFlag.HAS_COLLISION, EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE);
        // A move uses the push flag of the move before it, so an input with the flag comes before the teleport.
        this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
        Vec3 start = this.standing().add(0, onLoop(this.session, () -> this.player.compensatedWorld.getMinY()) - 50 - this.feet.getY(), 0);
        this.teleport(start);
        Mover mover = new Mover(start);
        mover.velocity = Vec3.ZERO;
        mover.onGround = false;
        mover.floor = x -> Integer.MIN_VALUE;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 10; i++) {
                this.send(this.pushedOut(mover, mover.fall(), 1, 1));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        this.assertNothingFailed();
    }

    // ---- the stand ----

    private void stand(GameType gameType) throws Exception {
        this.stand(gameType, 1);
    }

    // Spawns the player in this game mode on a stone floor with this many chunks around its own, and stands it there for enough inputs that Boar checks its movement.
    private void stand(GameType gameType, int chunksAround) throws Exception {
        this.stand(gameType, chunksAround, processors);
    }

    private void stand(GameType gameType, int chunksAround, Function<ClientLogin, Processor> processors) throws Exception {
        this.join(gameType, chunksAround, processors);
        for (int i = 0; i < 12; i++) {
            this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
        }
        this.toClient.clear();
    }

    // As above, without an input of the client.
    private void join(GameType gameType, int chunksAround) throws Exception {
        this.join(gameType, chunksAround, processors);
    }

    private void join(GameType gameType, int chunksAround, Function<ClientLogin, Processor> processors) throws Exception {
        this.session = this.spawn(processors);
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
        for (int x = (floor.getX() >> 4) - chunksAround; x <= (floor.getX() >> 4) + chunksAround; x++) {
            for (int z = (floor.getZ() >> 4) - chunksAround; z <= (floor.getZ() >> 4) + chunksAround; z++) {
                this.sendChunk(x, z, stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
            }
        }
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getChunk((floor.getX() >> 4) + chunksAround, (floor.getZ() >> 4) + chunksAround) != null);
        this.feet = floor.add(0, 1, 0);
    }

    // The server puts stone here, and the client answers.
    private void put(Vector3i position) throws Exception {
        this.put(position, this.stoneRuntimeId);
    }

    private void put(Vector3i position, int runtimeId) throws Exception {
        this.put(position, runtimeId, 0);
    }

    // The server puts this block here in this layer, and the client answers.
    private void put(Vector3i position, int runtimeId, int layer) throws Exception {
        UpdateBlockPacket update = new UpdateBlockPacket();
        update.setBlockPosition(position);
        update.setDataLayer(layer);
        update.setDefinition(Definitions.ANY_BLOCK.getDefinition(runtimeId));
        update.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
        this.server.send(update);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateBlockPacket.class);
        awaitOnLoop(this.session, () -> this.player.compensatedWorld.getRawBlockAt(position.getX(), position.getY(), position.getZ(), layer) == runtimeId);
    }

    // The player drives a boat in a cobweb, the web goes away, and the player gets off. The client puts it a block north and 0.001 over the floor before the server answers (ExitVehicleSystemImpl::_tickExitVehicle 10519c508), and it holds forward: its first step still has the web's slowdown. Not flagged.
    @Test
    void isSlowedOnceAfterItGetsOffABoatInAWeb() throws Exception {
        this.stand(GameType.SURVIVAL);
        this.put(this.feet, this.table().defaultIndex("minecraft:web"));
        Vector3f boatAt = Vector3f.from(this.standing().x, this.feet.getY() + 0.375F, this.standing().z);
        List<String> flags = this.flagsWhile(() -> {
            this.mountABoat(boatAt);
            for (int i = 0; i < 4; i++) {
                if (i == 2) {
                    this.put(this.feet, this.table().defaultIndex("minecraft:air"));
                }
                this.send(this.drive(boatAt));
            }
            this.leaveTheBoat();
            Mover mover = new Mover(this.standing().add(0.98F * 0.1F * 0.25F, 0.001F, -1));
            this.send(holdingForward(mover));
            assertEquals(null, onLoop(this.session, () -> this.player.getVehicleData()));
            for (int i = 0; i < 5; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player sits in a boat or on a seat with its chest in a bubble column that pushes up, and gets off without a teleport. The ride holds it against the push, but in a boat the push of the last tick lifts its first step on foot. A column that went away in the ride leaves nothing. Not flagged.
    @ParameterizedTest(name = "a ride of a {0} in a column, which goes away {1}")
    @CsvSource({"boat, false", "boat, true", "seat, true"})
    void isLiftedByTheLastTickOfARideInABubbleColumn(String ride, boolean goesAway) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, ride.equals("boat") ? 1 : 0, 0));
        this.server.send(seat);
        Vector3i column = this.feet.add(0, 1, 0);
        this.put(column, this.table().defaultIndex("minecraft:bubble_column"));
        Vector3f boatAt = Vector3f.from(this.standing().x, this.feet.getY() + 0.375F, this.standing().z);
        List<String> flags = this.flagsWhile(() -> {
            if (ride.equals("boat")) {
                this.mountABoat(boatAt);
            } else {
                this.seat(this.standing());
            }
            for (int i = 0; i < 4; i++) {
                if (goesAway && i == 2) {
                    this.put(column, this.table().defaultIndex("minecraft:air"));
                }
                this.send(ride.equals("boat") ? this.drive(boatAt) : this.at(this.standing(), Vec3.ZERO));
            }
            if (ride.equals("boat")) {
                this.leaveTheBoat();
            } else {
                SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                unlink.setEntityLink(new EntityLinkData(-SEAT_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, false, true));
                this.server.send(unlink);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityLinkPacket.class);
            }
            // The client puts the player a block north and 0.001 over the floor.
            Mover mover = new Mover(this.standing().add(0, 0.001F, -1));
            mover.velocity = goesAway ? Vec3.ZERO : new Vec3(0, 0.1F, 0);
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server knocks the player during a ride, and this many inputs later it ends the ride without a teleport, or the player gets off with Sneak. A tick of the ride uses the knock-back up. One that comes together with the end of the ride, before or after it, moves the player whole
    // (measured on a real client).
    @ParameterizedTest(name = "{0} inputs later, knock first {1}, Sneak {2}")
    @CsvSource({"5, true, false", "1, true, false", "0, true, false", "0, false, false", "1, true, true", "0, true, true"})
    void keepsAKnockBackFromTheEndOfARideOnly(int inputsLater, boolean knockFirst, boolean sneak) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, 0.375F, 0);
        this.mountABoat(at.toVector3f());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.drive(at.toVector3f()));
            }
            Vector3f knock = Vector3f.from(0.4F, 0.4F, 0);
            if (inputsLater > 0 || sneak) {
                this.knock(knock);
                for (int i = 0; i < inputsLater; i++) {
                    this.send(this.drive(at.toVector3f()));
                }
            }
            if (sneak) {
                this.leaveTheBoat();
            }
            List<BedrockPacket> end = sneak ? List.of() : inputsLater > 0 ? List.of(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE))
                    : knockFirst ? List.of(motion(knock), link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE)) : List.of(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE), motion(knock));
            for (BedrockPacket packet : end) {
                this.server.send(packet);
            }
            if (!sneak) {
                this.server.send(new Flush());
                this.answerLatencyAfter(end.getLast().getClass());
            }
            Mover mover = new Mover(sneak ? this.standing().add(0, 0.001F, -1) : at);
            mover.velocity = inputsLater > 0 ? Vec3.ZERO : new Vec3(knock);
            // The rider keeps the ground flag from before the ride.
            mover.onGround = true;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server takes the player off a boat that it drives, or off a pig that the server moves, or the pig dies, or the player gets off with Sneak and the server says nothing. The vehicle moves by this much in its last ticks or stands. The client looks for a free place from where the vehicle is after its last tick
    // (measured on a real client): with Sneak or the rider-initiated bit a block to the right of the move, or to the north of a vehicle that stands, or to the south when a stone is there. With the immediate bit, or when the vehicle is removed or dies, it is that very place.
    // It is 0.001 over the floor. Without a floor the player goes to the middle of its own body, 0.901 up.
    @ParameterizedTest(name = "{0} moving {1}, {2}, {3}, at {4}: {5}, {6}, {7}")
    @CsvSource({"boat, 0.4, 0, immediate, floor, 0, 0.001, 0", "boat, 0.4, 0, removed, floor, 0, 0.001, 0",
            "boat, 0.4, 0, rider, floor, 0, 0.001, 1", "boat, -0.4, 0, rider, floor, 0, 0.001, -1", "boat, 0, 0.4, rider, floor, -1, 0.001, 0", "boat, 0, -0.4, both, floor, 1, 0.001, 0",
            "boat, 0, 0, rider, floor, 0, 0.001, -1", "boat, 0, 0, rider, wall, 0, 0.001, 1", "boat, 0, 0, immediate, wall, 0, 0.001, 0",
            "pig, 0, 0, immediate, floor, 0, 0.001, 0", "pig, 0, 0, removed, floor, 0, 0.001, 0", "pig, 0, 0, rider, floor, 0, 0.001, -1", "pig, 0, 0, both, wall, 0, 0.001, 1", "pig, 0.5, 0, rider, floor, 0, 0.001, 1",
            "pig, 0, 0, immediate, air, 0, 0.901, 0", "pig, 0, 0, removed, air, 0, 0.901, 0", "pig, 0, 0, rider, air, 0, 0.901, 0",
            "boat, 0, 0, sneak, floor, 0, 0.001, -1", "boat, 0, 0, sneak, wall, 0, 0.001, 1", "boat, 0, 0, sneak, slab, 0, 0.501, -1", "boat, 0.4, 0, sneak, floor, 0, 0.001, 1", "boat, 0, -0.4, sneak, floor, 1, 0.001, 0",
            "pig, 0, 0, sneak, floor, 0, 0.001, -1", "pig, 0, 0, sneak, wall, 0, 0.001, 1", "pig, 0.5, 0, sneak, floor, 0, 0.001, 1", "pig, 0, 0, sneak, air, 0, 0.901, 0",
            "pig, 0, 0, dies, floor, 0, 0.001, 0", "pig, 0.5, 0, dies, floor, 0, 0.001, 0", "pig, 0, 0, dies, air, 0, 0.901, 0"})
    void standsWhereTheClientPutsItAtTheEndOfARide(String vehicle, float speedX, float speedZ, String end, String place, float x, float y, float z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        boolean boat = vehicle.equals("boat");
        Vec3 at = this.standing().add(0, boat ? 0.375F : place.equals("air") ? 6 : 0, 0);
        long id = boat ? BOAT_UNIQUE_ID : -PIG_RUNTIME_ID;
        if (boat) {
            this.mountABoat(at.toVector3f());
        } else {
            this.entity(PIG_RUNTIME_ID, "minecraft:pig", at);
            this.server.send(link(id, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(this.session, () -> hasLink(this.player));
        }
        Vec3[] vehicleAt = {at};
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(boat ? this.drive(at.toVector3f()) : this.at(at, Vec3.ZERO));
            }
            if (boat && (speedX != 0 || speedZ != 0)) {
                SetEntityMotionPacket motion = new SetEntityMotionPacket();
                motion.setRuntimeEntityId(BOAT_RUNTIME_ID);
                // Down too, or the boat is not on the ground after that tick
                motion.setMotion(Vector3f.from(speedX, -0.1F, speedZ));
                this.server.send(motion);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityMotionPacket.class);
                // A boat that its driver does not paddle has the friction of the stone, 0.6, twice in a tick.
                for (float slowed = 0.36F; slowed > 0.04F; slowed *= 0.36F) {
                    vehicleAt[0] = vehicleAt[0].add(speedX * slowed, 0, speedZ * slowed);
                    this.send(this.drive(vehicleAt[0].toVector3f()));
                }
            } else if (speedX != 0) {
                FollowerHistory pig = onLoop(this.session, () -> this.player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory());
                for (int i = 1; i <= 40 && onLoop(this.session, () -> pig.x() - pig.renderX() <= 0.1F); i++) {
                    this.moveEntity(PIG_RUNTIME_ID, at.add(i * speedX, 0, 0));
                    this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                    this.send(this.at(at, Vec3.ZERO));
                }
                // The client shows the pig on its way to this place.
                vehicleAt[0] = onLoop(this.session, () -> new Vec3(pig.target().x, at.y, at.z));
                assertTrue(vehicleAt[0].x > onLoop(this.session, pig::x) + 0.1F, vehicleAt[0].toString());
            }
            if (place.equals("wall") || place.equals("slab")) {
                this.put(this.feet.add(0, 0, -1), place.equals("wall") ? this.stoneRuntimeId : this.table().defaultIndex("minecraft:oak_slab"));
            }
            if (end.equals("sneak")) {
                this.getOff(boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID);
            } else if (end.equals("dies")) {
                EntityEventPacket death = new EntityEventPacket();
                death.setRuntimeEntityId(PIG_RUNTIME_ID);
                death.setType(EntityEventType.DEATH);
                this.server.send(death);
                this.server.send(new Flush());
                this.answerLatencyAfter(EntityEventPacket.class);
                // The client stays on for two more inputs.
                for (int i = 1; i <= 2; i++) {
                    this.send(this.at(new Vec3(onLoop(this.session, () -> this.player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory().x()), at.y, at.z), Vec3.ZERO));
                }
                vehicleAt[0] = new Vec3(onLoop(this.session, () -> this.player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory().target().x), at.y, at.z);
            } else if (end.equals("removed")) {
                RemoveEntityPacket remove = new RemoveEntityPacket();
                remove.setUniqueEntityId(id);
                this.server.send(remove);
                this.server.send(new Flush());
                this.answerLatencyAfter(RemoveEntityPacket.class);
            } else {
                SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                unlink.setEntityLink(new EntityLinkData(id, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, !end.equals("rider"), !end.equals("immediate")));
                this.server.send(unlink);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityLinkPacket.class);
            }
            Mover mover = new Mover(new Vec3(vehicleAt[0].x + x, (place.equals("air") ? at.y : this.standing().y) + y, vehicleAt[0].z + z));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            if (place.equals("slab")) {
                mover.floor = beside -> this.standing().y + 0.5F;
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertTrue(onLoop(this.session, () -> this.player.getVehicleData() == null));
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The mount dies under the player, by its health or by the death event, and something else happens before the client's next inputs. The client rides on for two inputs and is on foot in the third (measured on a real client), unless the server or a sneak takes it off earlier, or the mount lives again before that. A boat and a minecart do not die.
    // packets: what the client answers before its first, second and third input, "+" in one batch, "/" for the next input. rides: the inputs it still rides, or all. x and z: where it stands then, from the mount's old place. A move that the client answers before its first or second input takes the player along, unless a push comes in front of it.
    @ParameterizedTest(name = "{0}: {1}, rides {2}, at {3} {4}")
    @CsvSource({"pig, health0, 2, 0, 0", "pig, event, 2, 0, 0", "pig, health0+event, 2, 0, 0", "pig, event+health0, 2, 0, 0", "pig, health0//event, 2, 0, 0", "camel, event, 2, 0, 0", "llama, health0, 2, 0, 0", "skeleton_horse, event, 2, 0, 0",
            "pig, health0+link10, 0, 0, 0", "pig, health0/link10, 1, 0, 0", "pig, health0//link10, 2, 0, 0", "pig, health0/removed, 1, 0, 0", "pig, health0//removed, 2, 0, 0", "pig, health0+link01, 0, 0, -1", "pig, health0/link01, 1, 0, -1", "pig, health0//link01, 2, 0, 0",
            "pig, health0/sneak, 1, 0, -1", "pig, health0+health20, all, 0, 0", "pig, event/health20, all, 0, 0", "pig, health0//health20, 2, 0, 0", "minecart, health0+event, all, 0, 0", "boat, event, all, 0, 0",
            "pig, health0+move0.4, 2, 0.4, 0", "pig, move0.4+event, 2, 0.4, 0", "pig, event/move0.4, 2, 0.4, 0", "pig, event//move0.4, 2, 0, 0", "pig, event/move0.2/move0.4/move0.6, 2, 0.2, 0", "pig, event+push/move0.2/move0.4, 2, 0, 0", "pig, event+push+move0.4, 2, 0, 0", "pig, event+move0.4+push, 2, 0.4, 0"})
    void leavesADyingMountAfterTwoInputs(String kind, String packets, String rides, float x, float z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        boolean boat = kind.equals("boat");
        Vec3 at = this.standing().add(0, boat ? 0.375F : 0, 0);
        long runtimeId = boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID;
        if (boat) {
            this.mountABoat(at.toVector3f());
        } else {
            this.entity(PIG_RUNTIME_ID, "minecraft:" + kind, at);
            this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(this.session, () -> hasLink(this.player));
        }
        String[] steps = packets.split("/", -1);
        List<String> flags = this.flagsWhile(() -> {
            int left = rides.equals("all") ? 6 : Integer.parseInt(rides);
            for (int i = 0; i < (packets.contains("move") ? 20 : 3); i++) {
                Thread.sleep(packets.contains("move") ? 50 : 0);
                this.send(this.ride(boat, at));
            }
            Mover mover = new Mover(new Vec3(at.x + x, this.standing().y + 0.001F, at.z + z));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                if (i < steps.length && !steps[i].isEmpty()) {
                    this.send(steps[i].split("\\+"), runtimeId);
                }
                this.send(i < left ? this.ride(boat, at) : mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertEquals(rides.equals("all"), onLoop(this.session, () -> this.player.getVehicleData() != null));
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    private PlayerAuthInputPacket ride(boolean boat, Vec3 at) {
        return boat ? this.drive(at.toVector3f()) : this.at(at, Vec3.ZERO);
    }

    // Sends these packets about the player's mount in one batch, and the client answers it.
    private void send(String[] packets, long runtimeId) throws Exception {
        BedrockPacket last = null;
        for (String name : packets) {
            switch (name) {
                case "health0", "health20" -> {
                    UpdateAttributesPacket health = new UpdateAttributesPacket();
                    health.setRuntimeEntityId(runtimeId);
                    health.setAttributes(List.of(new AttributeData("minecraft:health", 0, 20, name.equals("health0") ? 0 : 20, 20)));
                    last = health;
                }
                case "push" -> {
                    SetEntityMotionPacket push = new SetEntityMotionPacket();
                    push.setRuntimeEntityId(runtimeId);
                    push.setMotion(Vector3f.from(0.4F, 0.4F, 0));
                    last = push;
                }
                case "move0.2", "move0.4", "move0.6" -> {
                    MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                    move.setRuntimeEntityId(runtimeId);
                    move.setPosition(this.standing().add(Float.parseFloat(name.substring(4)), 0, 0).toVector3f());
                    move.setRotation(Vector3f.ZERO);
                    move.setOnGround(true);
                    last = move;
                }
                case "event" -> {
                    EntityEventPacket death = new EntityEventPacket();
                    death.setRuntimeEntityId(runtimeId);
                    death.setType(EntityEventType.DEATH);
                    last = death;
                }
                case "removed" -> {
                    RemoveEntityPacket remove = new RemoveEntityPacket();
                    remove.setUniqueEntityId(-runtimeId);
                    last = remove;
                }
                case "link10", "link01" -> {
                    SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                    unlink.setEntityLink(new EntityLinkData(-runtimeId, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, name.equals("link10"), name.equals("link01")));
                    last = unlink;
                }
                case "sneak" -> {
                    this.getOff(runtimeId);
                    return;
                }
                default -> throw new IllegalArgumentException(name);
            }
            this.server.send(last);
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(last.getClass());
    }

    // The player leaves a boat that it drives through the air, or a pig that the server moves there. The client finds no place with a floor, or gets no exit bit and looks for none, and puts the player where its last frame drew it: at any
    // share of the vehicle's last move (measured on a real client). After a search it is in the middle of its own body there, 0.901 up.
    // After a removal without a bit the client asks to leave and names its seat, or the place 0.901 over it when the player sneaks.
    @ParameterizedTest(name = "{0}, {1}: at {2} of the last move, taken: {3}")
    @CsvSource({"boat, sneak, 0, true", "boat, sneak, 0.4, true", "boat, sneak, 1, true", "boat, sneak, 1.5, false", "boat, sneak, -0.5, false", "boat, rider, 0.6, true", "boat, immediate, 0.6, true", "boat, removed, 0.6, true",
            "boat, none, 0.6, true", "boat, none, 1.5, false", "boat, none sneak, 1, true",
            "pig, sneak, 0, true", "pig, sneak, 0.4, true", "pig, sneak, 1, true", "pig, sneak, 1.5, false", "pig, rider, 0.6, true", "pig, removed, 0.6, true", "pig, none, 0.9, true", "pig, none, 1.5, false", "pig, none sneak, 0.9, true"})
    void standsWhereTheLastFrameDrewItWithNoFloorBesideTheVehicle(String vehicle, String end, float share, boolean taken) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        boolean boat = vehicle.equals("boat");
        Vec3 at = this.standing().add(0, 12, 0);
        long id = boat ? BOAT_UNIQUE_ID : -PIG_RUNTIME_ID;
        this.entity(-id, "minecraft:" + vehicle, at);
        // The boat counts as on the ground until the server moves it.
        this.moveEntity(-id, at);
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
        this.server.send(link(id, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
        Vec3 from, move;
        if (boat) {
            SetEntityMotionPacket push = new SetEntityMotionPacket();
            push.setRuntimeEntityId(BOAT_RUNTIME_ID);
            push.setMotion(Vector3f.from(0.3F, 0, 0.1F));
            this.server.send(push);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityMotionPacket.class);
            from = at;
            move = new Vec3(0.3F, 0, 0.1F);
            this.send(this.drive(from.add(move).toVector3f()));
            for (int i = 0; i < 4; i++) {
                from = from.add(move);
                move = new Vec3(move.x, (move.y - 0.04F) * 0.98F, move.z);
                this.send(this.drive(from.add(move).toVector3f()));
            }
        } else {
            FollowerHistory pig = onLoop(this.session, () -> this.player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory());
            for (int i = 1; i <= 40 && onLoop(this.session, () -> pig.x() - pig.renderX() <= 0.3F); i++) {
                this.moveEntity(PIG_RUNTIME_ID, at.add(i * 0.4F, 0, 0));
                this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                this.send(this.at(at, Vec3.ZERO));
            }
            from = onLoop(this.session, () -> new Vec3(pig.renderX(), at.y, at.z));
            move = onLoop(this.session, () -> new Vec3(pig.x() - pig.renderX(), 0, 0));
            assertTrue(move.x > 0.1F, move.toString());
        }
        if (end.equals("sneak")) {
            this.getOff(boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID);
        } else {
            RemoveEntityPacket remove = new RemoveEntityPacket();
            remove.setUniqueEntityId(id);
            SetEntityLinkPacket unlink = new SetEntityLinkPacket();
            unlink.setEntityLink(new EntityLinkData(id, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, end.equals("immediate"), end.equals("rider")));
            BedrockPacket last = end.equals("removed") ? remove : unlink;
            this.server.send(last);
            this.server.send(new Flush());
            this.answerLatencyAfter(last.getClass());
        }
        Vec3 place = from.add(move.multiply(share)).add(0, end.equals("none") ? 0 : 0.901F, 0);
        if (end.startsWith("none")) {
            this.getOff(boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID, place.add(0, EYES, 0));
        }
        Mover mover = new Mover(place);
        mover.velocity = Vec3.ZERO;
        // The rider keeps the ground flag from before the ride.
        mover.onGround = true;
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, i < 3, false, false));
            }
            return null;
        });
        assertEquals(taken, flags.isEmpty(), flags.toString());
        assertEquals(taken, this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player's seat on a pig is so low that its feet are in the floor, and the server ends the ride without an exit bit. The client leaves the player there and pushes it up out of the floor in its first input on foot, in which it walks
    // as on the ground. In the second it walks as in the air (measured on a real client).
    @Test
    void walksOutOfTheFloorAtTheEndOfARideWithNoExit() throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 1, 0));
        this.server.send(seat);
        Vec3 at = this.standing();
        this.entity(PIG_RUNTIME_ID, "minecraft:pig", at);
        this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.at(at.add(0, 1 - EYES, 0), Vec3.ZERO));
            }
            this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.REMOVE));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            Mover mover = new Mover(at);
            mover.velocity = Vec3.ZERO;
            mover.onGround = true;
            this.send(mover.step(false, false, true, false, false));
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player gets on a saddled horse that the server never moved, or whose last move had the ground flag or not, with W held or no key, on the floor or 3 blocks over it. The rows are the horse's places after each input, less the place where it stood
    // (measured on a real client, speed 0.225, the player looks along +z). Not flagged and not corrected.
    @ParameterizedTest
    @CsvSource({
            "none, false, 0, 0, 0 0 0 | 0 0 0 | 0 0 0 | 0 0 0",
            "ground, false, 0, 0, 0 0 0 | 0 0 0 | 0 0 0 | 0 0 0",
            "air, false, 0, 0, 0 0 0 | 0 0 0 | 0 0 0 | 0 0 0",
            "none, true, 0, 0, 0 0 .2205 | 0 0 .5659 | 0 0 .9795 | 0 0 1.4303 | 0 0 1.9014",
            "ground, true, 0, 0, 0 0 .2205 | 0 0 .5659 | 0 0 .9795 | 0 0 1.4303 | 0 0 1.9014",
            "air, true, 0, 0, 0 0 0 | 0 0 .0225 | 0 0 .268 | 0 0 .627 | 0 0 1.048",
            "none, true, 0, 90, -.2162 0 .0434 | -.5439 0 .1486 | -.9179 0 .3183 | -1.3006 0 .5478 | -1.6712 0 .8297",
            "none, false, 3, 0, 0 0 0 | 0 -.0784 0 | 0 -.2336 0 | 0 -.4642 0 | 0 -.7685 0",
            "none, true, 3, 0, 0 0 .2205 | 0 -.0784 .5659 | 0 -.2336 .777 | 0 -.4642 .9916 | 0 -.7685 1.2093",
            "air, true, 3, 0, 0 0 0 | 0 -.0784 .0225 | 0 -.2336 .0655 | 0 -.4642 .1271 | 0 -.7685 .2056"})
    void drivesAHorseByTheClientsPlacesFromItsFirstInput(String lastMove, boolean forward, int over, float yaw, String places) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(2, over, 0);
        this.addHorse(at, yaw, SADDLED);
        if (!lastMove.equals("none")) {
            this.moveHorse(at, yaw, lastMove.equals("ground"));
        }
        this.assertDrives(() -> {
            for (int i = 0; i < 4; i++) {
                this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
            }
            this.mountTheHorse();
            Vec3 last = at;
            for (String place : places.split("\\|")) {
                String[] parts = place.trim().split(" ");
                Vec3 next = at.add(Float.parseFloat(parts[0]), Float.parseFloat(parts[1]), Float.parseFloat(parts[2]));
                this.send(driveHorse(last, next, yaw, forward));
                last = next;
            }
            return null;
        });
    }

    // The player gets on a saddled horse in a current to +x, with W held or no key. The current pushes the horse in the first input already, but not while the client still takes steps towards the server's last move, up to 18 inputs after it (measured on a real client,
    // speed 0.225, the player looks along +z). Not flagged and not corrected.
    @ParameterizedTest
    @CsvSource({"none, false", "none, true", "now, false", "seven inputs ago, false", "seven inputs ago, true", "24 inputs ago, false"})
    void pushesAHorseInACurrentFromItsFirstInput(String lastMove, boolean forward) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(4, 0, 0);
        this.putACurrent();
        this.addHorse(at, 0, SADDLED);
        float[] pushed = {0, .014F, .0392F, .0734F, .1147F, .1618F, .2134F}, keys = {0, .0196F, .0553F, .1038F, .1627F, .2297F, .3034F};
        this.assertDrives(() -> {
            for (int i = 0; i < 30; i++) {
                Thread.sleep(50);
                if (lastMove.equals("seven inputs ago") && i == 23 || lastMove.equals("24 inputs ago") && i == 6) {
                    this.moveHorse(at, 0, false);
                }
                this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
            }
            if (lastMove.equals("now")) {
                this.moveHorse(at, 0, false);
            }
            this.mountTheHorse();
            int late = lastMove.equals("seven inputs ago") ? 1 : 0;
            Vec3 last = at;
            for (int i = 1; i <= 6; i++) {
                Vec3 next = at.add(pushed[i - late], 0, forward ? keys[i] : 0);
                this.send(driveHorse(last, next, 0, forward));
                last = next;
            }
            return null;
        });
    }

    // A boat in a current with no key held is pushed from the first input, or from the second if the server moved it shortly before the link
    @ParameterizedTest
    @ValueSource(strings = {"none", "now", "seven inputs ago", "24 inputs ago"})
    void pushesABoatInACurrentFromItsFirstInput(String lastMove) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(4, 0.375F, 0);
        this.putACurrent();
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(at.toVector3f());
        this.server.send(boat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        float[] pushed = {0, .0113F, .0319F, .0598F, .0938F, .1327F, .1755F};
        this.assertDrives(() -> {
            for (int i = 0; i < 30; i++) {
                Thread.sleep(50);
                if (lastMove.equals("seven inputs ago") && i == 23 || lastMove.equals("24 inputs ago") && i == 6) {
                    this.moveEntity(BOAT_RUNTIME_ID, at);
                    this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                }
                this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
            }
            if (lastMove.equals("now")) {
                this.moveEntity(BOAT_RUNTIME_ID, at);
            }
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            awaitOnLoop(this.session, () -> hasLink(this.player));
            for (int i = 1; i <= 6; i++) {
                this.send(this.drive(at.add(pushed[i - (lastMove.equals("seven inputs ago") ? 1 : 0)], 0, 0).toVector3f()));
            }
            return null;
        });
    }

    // One block of flowing water, from 2 to 7 blocks east of the player, that goes east and is 5/9 deep at 4
    private void putACurrent() throws Exception {
        for (int x = 2; x <= 7; x++) {
            for (int z = -3; z <= 3; z++) {
                this.put(this.feet.add(x, 0, z), this.water(x - 1));
            }
        }
    }

    // The player drives a boat that stands 0.045 over the floor, or 3 blocks higher in the air, holds W in the inputs with a W, and looks along +x. The places are those of the boat, from where it stands, measured on a real client. Not flagged and not corrected.
    // The client counts a boat that the server never moved as on the ground, and takes the ground flag of the server's last move of any other. The floor then slows the boat until it falls. A rider that comes from on foot does not paddle in its first input. One that sat behind the driver does.
    // A boat with no movement type, as Geyser sends it, has waves, whatever its simulate_waves says. Waves differ from try to try.
    @ParameterizedTest(name = "{0}, {1}, {2}")
    @CsvSource({"land, new, WWWWWW, 0 0 | .0478 -.0392 | .0957 -.045 | .1608 -.045 | .2321 -.045 | .3056 -.045", "land, moved on the ground, WWWWWW, 0 0 | .0478 -.0392 | .0957 -.045 | .1608 -.045 | .2321 -.045 | .3056 -.045",
            "air, new, WWWWWWWW, 0 0 | .0718 -.0392 | .1435 -.1168 | .2153 -.2321 | .2871 -.3842 | .3589 -.5725 | .4306 -.7963 | .5024 -1.0548",
            "land, moved in the air, WWWWWW, 0 0 | 0 -.0392 | 0 -.045 | .0478 -.045 | .1129 -.045 | .1842 -.045", "land, passenger, WWWWWW, .0478 0 | .1129 -.0392 | .178 -.045 | .2493 -.045 | .3228 -.045 | .3971 -.045",
            "land, new, W-----, 0 0 | 0 -.0392 | 0 -.045 | 0 -.045 | 0 -.045 | 0 -.045", "land, new, -W----, 0 0 | .0478 -.0392 | .0957 -.045 | .1129 -.045 | .1191 -.045 | .1214 -.045", "land, new, --W---, 0 0 | 0 -.0392 | 0 -.045 | 0 -.045 | 0 -.045 | 0 -.045",
            "lava, new, ------, .0013 0 | .003 -.0392 | .0082 -.045 | .0113 -.045 | .0137 -.045 | .0158 -.045",
            "water, new, WWWWWW, 0 0 | .0718 .0226 | .2017 .0606 | .3787 .1093 | .5938 .1639 | .8399 .2101", "water, passenger, WWWWWW, .0718 0 | .2017 .0226 | .3787 .0606 | .5938 .1093 | .8399 .1629 | 1.111 .2087",
            "water, new, W-----, 0 0 | 0 .0226 | 0 .0606 | 0 .1093 | 0 .1652 | 0 .2146", "water, new, -W----, 0 0 | .0718 .0226 | .1299 .0606 | .177 .1093 | .2151 .1652 | .246 .2146", "water, new, --W---, 0 0 | 0 .0226 | .0718 .0606 | .1299 .1093 | .177 .1652 | .2151 .2146",
            "water, new, --------, 0 0 | 0 .0226 | 0 .0606 | 0 .1093 | 0 .1652 | 0 .2131 | 0 .2541 | 0 .2893", "water, new, --------, 0 0 | 0 .0226 | 0 .0606 | 0 .1093 | 0 .1634 | 0 .2099 | 0 .2499 | 0 .2843",
            "water, without waves, WWWWWWWWWWWWWWWWWWWW, 0 0 | .0718 .0226 | .2017 .0606 | .3787 .1093 | .5938 .1652 | .8399 .2212 | 1.111 .2696 | 1.4023 .3115 | 1.7101 .3478 | 2.0336 .3791 | 2.3674 .4062 | 2.7096 .4297 | 3.0586 .45 | 3.413 .4675 | 3.7719 .4827 | 4.1343 .4959 | 4.4997 .5072 | 4.8674 .517 | 5.237 .5255 | 5.6106 .5329",
            "water, without waves, ------------, 0 0 | 0 .0226 | 0 .0606 | 0 .1093 | 0 .1652 | 0 .2212 | 0 .2696 | 0 .3115 | 0 .3478 | 0 .3791 | 0 .4062 | 0 .4297", "water, bobbing, -------------------------, 0 0 | 0 -.0349 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0450 | 0 -.0275 | 0 .0071 | 0 .0534 | 0 .1059 | 0 .1549 | 0 .1936 | 0 .2164 | 0 .2196 | 0 .2014 | 0 .1625 | 0 .1057 | 0 .0357 | 0 -.0415 | 0 -.0450", "water, leashed, ------------, 0 0 | 0 .0226 | 0 .0606 | 0 .1093 | 0 .1728 | 0 .2278 | 0 .2753 | 0 .3165 | 0 .3520 | 0 .3828 | 0 .4094 | 0 .4325"})
    void drivesABoatByTheClientsPlacesFromItsFirstInput(String scene, String before, String keys, String places) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(4, scene.equals("air") ? 3.42F : 0.42F, 0);
        if (scene.equals("water") || scene.equals("lava")) {
            for (int x = 2; x <= (scene.equals("water") ? 12 : 7); x++) {
                for (int z = -3; z <= 3; z++) {
                    this.put(this.feet.add(x, 0, z), scene.equals("water") ? this.table().defaultIndex("minecraft:water") : this.table().index("minecraft:flowing_lava", this.table().states(this.table().defaultIndex("minecraft:flowing_lava")).toBuilder().putInt("liquid_depth", x - 1).build()));
                }
            }
        }
        this.assertDrives(() -> {
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(at.toVector3f());
            String movement = before.equals("without waves") || before.equals("leashed") ? ",\"movement_type\":\"none\"" : before.equals("bobbing") ? ",\"movement_type\":\"bobbing\"" : "";
            boat.getMetadata().put(EntityDataTypes.BUOYANCY_DATA, "{\"apply_gravity\":true,\"base_buoyancy\":1.0,\"liquid_blocks\":[\"minecraft:water\",\"minecraft:flowing_water\"],\"simulate_waves\":false" + movement + "}");
            boat.getMetadata().setFlag(EntityFlag.LEASHED, before.equals("leashed"));
            this.server.send(boat);
            if (before.startsWith("moved")) {
                MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                move.setRuntimeEntityId(BOAT_RUNTIME_ID);
                move.setPosition(at.toVector3f());
                move.setRotation(Vector3f.ZERO);
                move.setOnGround(before.equals("moved on the ground"));
                this.server.send(move);
                this.server.send(new Flush());
                this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                for (int i = 0; i < 8; i++) {
                    this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
                }
            }
            if (before.equals("passenger")) {
                this.takeTheDriversSeat(at);
            } else {
                this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityLinkPacket.class);
                awaitOnLoop(this.session, () -> hasLink(this.player));
            }
            String[] rows = places.split("\\|");
            for (int i = 0; i < rows.length; i++) {
                String[] parts = rows[i].trim().split(" "), next = rows[Math.min(i + 1, rows.length - 1)].trim().split(" ");
                PlayerAuthInputPacket drive = this.drive(at.add(Float.parseFloat(parts[0]), Float.parseFloat(parts[1]), 0).toVector3f());
                if (scene.equals("water")) {
                    drive.setDelta(Vector3f.from(Float.parseFloat(next[0]) - Float.parseFloat(parts[0]), Float.parseFloat(next[1]) - Float.parseFloat(parts[1]), 0));
                }
                if (keys.charAt(i) == 'W') {
                    drive.getInputData().add(PlayerAuthInputData.UP);
                    drive.setMotion(Vector2f.from(0, 1));
                    drive.setRawMoveVector(Vector2f.from(0, 1));
                    drive.setAnalogMoveVector(Vector2f.from(0, 1));
                }
                this.send(drive);
            }
            return null;
        });
    }

    // The server teleports the boat that the player drives from the floor into the air.
    @Test
    void takesTheGroundFlagOfABoatsTeleport() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(4, 0.375F, 0);
        this.mountABoat(at.toVector3f());
        for (int i = 0; i < 8; i++) {
            this.send(this.drive(at.toVector3f()));
        }
        assertTrue(onLoop(this.session, () -> this.player.getVehicleData().isOnGround()));
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(BOAT_RUNTIME_ID);
        move.setPosition(at.up(3).toVector3f());
        move.setRotation(Vector3f.ZERO);
        move.setTeleported(true);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
        this.send(this.drive(at.up(3).toVector3f()));
        assertFalse(onLoop(this.session, () -> this.player.getVehicleData().isOnGround()));
        this.assertNothingFailed();
    }

    // The server pushes the boat that the player drives on the floor, along the floor or also up. The floor slows only the boat that stays on it.
    @ParameterizedTest(name = "up {0}")
    @CsvSource({"0, 0.03888", "0.1, 0.108"})
    void slowsAPushedBoatOnTheFloor(float up, float speed) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(4, 0.375F, 0);
        this.mountABoat(at.toVector3f());
        for (int i = 0; i < 8; i++) {
            this.send(this.drive(at.toVector3f()));
        }
        SetEntityMotionPacket push = motion(Vector3f.from(0.3F, up, 0));
        push.setRuntimeEntityId(BOAT_RUNTIME_ID);
        this.server.send(push);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityMotionPacket.class);
        this.send(this.drive(at.add(0.3F, up, 0).toVector3f()));
        this.send(this.drive(at.add(0.408F, up, 0).toVector3f()));
        assertEquals(speed, onLoop(this.session, () -> this.player.getVehicleData().body.velocity().x), 1.0E-4F);
        this.assertNothingFailed();
    }

    // The player gets on the boat behind its driver, and the driver gets off.
    private void takeTheDriversSeat(Vec3 at) throws Exception {
        AddPlayerPacket driver = this.anotherPlayer();
        this.server.send(driver);
        this.server.send(link(BOAT_UNIQUE_ID, driver.getUniqueEntityId(), EntityLinkData.Type.RIDER));
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.PASSENGER));
        this.server.send(new Flush());
        this.answerUntil(this.session, () -> hasLink(this.player));
        for (int i = 0; i < 3; i++) {
            this.send(this.at(at, Vec3.ZERO));
        }
        this.server.send(link(BOAT_UNIQUE_ID, driver.getUniqueEntityId(), EntityLinkData.Type.REMOVE));
        this.server.send(new Flush());
        this.answerUntil(this.session, () -> !this.player.actorLinks.isEmpty());
    }

    // The server leads a horse 0.2 to +x or to +z in each input and puts the player on it. The client starts where it drew the horse last and drops the rest of its way, with W held or no key (measured on a real client).
    // Boar does not know when the client got each move, so the horse can also be at either end of the places where the client can have drawn it. In the last row a wall stands before the server's place of the horse, and not before the drawn one. Not flagged and not corrected.
    @ParameterizedTest
    @CsvSource({"false, true, x, drawn", "true, true, x, drawn", "true, false, x, drawn", "false, true, x, first", "true, true, x, first", "false, true, x, last", "true, true, x, last",
            "false, true, z, first", "true, true, z, first", "false, true, z, last", "true, true, z, last", "true, true, x, beside a wall"})
    void startsALedHorseWhereTheClientDrewIt(boolean forward, boolean onGround, char to, String place) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 from = this.standing().add(1, 0, 0.7F), step = to == 'x' ? new Vec3(0.2F, 0, 0) : new Vec3(0, 0, 0.2F);
        if (place.equals("beside a wall")) {
            this.put(this.feet.add(4, 0, 2));
            this.put(this.feet.add(4, 1, 2));
        }
        this.addHorse(from, 0, SADDLED);
        this.assertDrives(() -> {
            for (int i = 1; i <= 10; i++) {
                this.moveHorse(from.add(step.multiply(i)), 0, onGround);
                Thread.sleep(50);
                this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
            }
            this.mountTheHorse();
            Vec3 drawn = onLoop(this.session, () -> {
                FollowerHistory history = this.player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getFollowerHistory();
                PositionSet places = history.envelope().shownSet();
                return switch (place) {
                    case "first" -> new Vec3(places.minX(), from.y, places.minZ());
                    case "last" -> new Vec3(places.maxX(), from.y, places.maxZ());
                    default -> new Vec3(history.x(), from.y, history.z());
                };
            });
            float led = drawn.distanceTo(from);
            assertTrue(led > 0.5F && led < 2, "led " + led);
            float[] walked = onGround ? new float[]{.2205F, .5659F, .9795F, 1.4303F} : new float[]{0, .0225F, .268F, .627F};
            Vec3 last = drawn;
            for (int i = 0; i < 4; i++) {
                Vec3 next = drawn.add(0, 0, forward ? walked[i] : 0);
                this.send(driveHorse(last, next, 0, forward));
                last = next;
            }
            return null;
        });
    }

    // The server turns the horse 6 degrees in each input and puts the player on it, with W held. The client turns it on from the yaw that it drew last, so the horse can have any yaw between the ends of what Boar knows. Not flagged and not corrected.
    @ParameterizedTest
    @ValueSource(strings = {"drawn", "first", "last"})
    void turnsAHorseOnFromTheYawThatTheClientDrew(String drawn) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 from = this.standing().add(2, 0, 0);
        this.addHorse(from, 0, SADDLED);
        this.assertDrives(() -> {
            for (int i = 1; i <= 10; i++) {
                this.moveHorse(from, 6 * i, true);
                Thread.sleep(50);
                this.send(this.at(this.standing(), new Vec3(0, -0.0784F, 0)));
            }
            this.mountTheHorse();
            float yaw = onLoop(this.session, () -> {
                FollowerHistory history = this.player.compensatedWorld.getEntity(HORSE_RUNTIME_ID).getFollowerHistory();
                return switch (drawn) {
                    case "first" -> history.envelope().shownYaw().lo();
                    case "last" -> history.envelope().shownYaw().hi();
                    default -> history.yaw();
                };
            });
            assertTrue(yaw > 15 && yaw <= 60, "yaw " + yaw);
            Vec3 at = from, velocity = Vec3.ZERO;
            for (int i = 0; i < 3; i++) {
                yaw = HorseJumpPhysics.turn(yaw, 0);
                float speed = i == 0 ? .2205F : .225F;
                velocity = velocity.add(-speed * (float) Math.sin(Math.toRadians(yaw)), 0, speed * (float) Math.cos(Math.toRadians(yaw)));
                Vec3 next = at.add(velocity);
                this.send(driveHorse(at, next, yaw, true));
                velocity = velocity.multiply(0.546F);
                at = next;
            }
            return null;
        });
    }

    // The server saddles the horse under the player, which gets off with Sneak right after the first input in which it drove the horse. The horse did not move, so the player lands to the north. Not flagged and not corrected.
    @Test
    void getsOffAHorseAfterItsFirstInputWithTheSaddle() throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 2.4F, -0.2F));
        this.server.send(seat);
        Vec3 at = this.standing().add(2, 0, 0);
        this.addHorse(at, 0, EntityFlag.TAMED, EntityFlag.HAS_GRAVITY);
        this.moveHorse(at, 0, true);
        this.assertDrives(() -> {
            this.mountTheHorse();
            for (int i = 0; i < 7; i++) {
                this.send(this.at(onLoop(this.session, () -> PositionPassenger.feet(this.player)), Vec3.ZERO));
            }
            this.horseFlags(SADDLED);
            this.send(driveHorse(at, at, 0, false));
            this.getOff(HORSE_RUNTIME_ID);
            Mover mover = new Mover(at.add(0, 0.001F, -1.2F));
            mover.velocity = Vec3.ZERO;
            mover.onGround = true;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
    }

    // The player gets on a horse with W held and gets off with Sneak after some inputs in which it drove the horse. The client puts it to the right of the horse's way, along the nearest axis, from the first input on (measured on a real client). Not flagged and not corrected.
    @ParameterizedTest(name = "after {0} inputs, yaw {1}, to {2}, {3}")
    @CsvSource({"1, 0, -1, 0", "2, 0, -1, 0", "3, 0, -1, 0", "4, 0, -1, 0", "1, -90, 0, 1", "2, -90, 0, 1", "3, -90, 0, 1", "4, -90, 0, 1",
            "4, 44, -1, 0", "4, 46, 0, -1", "4, 120, 0, -1", "4, -44, -1, 0", "4, -46, 0, 1", "4, -136, 1, 0"})
    void getsOffBesideTheWayOfAHorse(int inputs, float yaw, int x, int z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 2.4F, -0.2F));
        this.server.send(seat);
        Vec3 at = this.standing().add(2, 0, 0), way = MathUtil.getInputVector(new Vec3(0, 0, 1), 1, yaw);
        this.addHorse(at, yaw, SADDLED);
        this.assertDrives(() -> {
            this.mountTheHorse();
            Vec3 last = at;
            for (float walked : Arrays.copyOf(new float[]{.2205F, .5659F, .9795F, 1.4303F}, inputs)) {
                Vec3 next = at.add(way.multiply(walked));
                PlayerAuthInputPacket input = driveHorse(last, next, yaw, true);
                input.setRotation(Vector3f.from(0, yaw, yaw));
                this.send(input);
                last = next;
            }
            this.getOff(HORSE_RUNTIME_ID);
            Mover mover = new Mover(last.add(x, 0.001F, z).add(way.multiply(-0.2F)));
            if (inputs > 1) {
                mover.velocity = Vec3.ZERO;
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
    }

    // The player gets off a horse that it drove along a wall to its right, 3 high, or between two walls 2 apart. With the one wall it lands to the left. Between two it goes to the right and keeps the X of its seat, 0.3 in the wall, and the client pushes it out of there (measured on a real client).
    @ParameterizedTest
    @CsvSource({"false, 2.2, 3.2", "true, 2.5, 1.8"})
    void getsOffAHorseBesideAWall(boolean both, float horse, float x) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        for (int z = -1; z <= 3; z++) {
            for (int y = 0; y < 3; y++) {
                this.put(this.feet.add(1, y, z));
                if (both) {
                    this.put(this.feet.add(4, y, z));
                }
            }
        }
        Vec3 at = this.standing().add(horse, 0, 0);
        this.addHorse(at, 0, SADDLED);
        this.assertDrives(() -> {
            this.mountTheHorse();
            Vec3 last = at;
            for (float walked : new float[]{.2205F, .5659F, .9795F}) {
                Vec3 next = at.add(0, 0, walked);
                this.send(driveHorse(last, next, 0, true));
                last = next;
            }
            this.getOff(HORSE_RUNTIME_ID);
            Mover mover = new Mover(new Vec3(this.standing().x + x, last.y + 0.001F, last.z));
            mover.velocity = Vec3.ZERO;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
    }

    // The player walks, and the server puts it on a vehicle that stands. The ride ends after one or two inputs, by Sneak or by the server, and the player walks on. After one input it still has its speed from before the ride, after two it starts from rest. A server that sets no bit in the link's removal leaves it at the height of its seat (measured on a real client).
    @ParameterizedTest(name = "{0}, {1}, after {2} inputs")
    @CsvSource({"pig, sneak, 1", "pig, sneak, 2", "pig, plain, 1", "pig, plain, 2", "pig, immediate, 1", "pig, immediate, 2",
            "boat, sneak, 1", "boat, sneak, 2", "boat, plain, 1", "boat, plain, 2", "boat, immediate, 1", "boat, immediate, 2",
            "horse, sneak, 1", "horse, sneak, 2", "horse, plain, 1", "horse, plain, 2", "horse, immediate, 1", "horse, immediate, 2",
            "seat, sneak, 1", "seat, sneak, 2", "seat, plain, 1", "seat, plain, 2", "seat, immediate, 1", "seat, immediate, 2"})
    void keepsItsSpeedForTheFirstInputOfARide(String vehicle, String end, int inputs) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean boat = vehicle.equals("boat"), pig = vehicle.equals("pig"), staticSeat = vehicle.equals("seat");
        // How much higher the player sits than it stands at the vehicle's place, and how far behind that place
        float up = boat ? 0 : pig ? 0.23F : staticSeat ? 0.5F : 0.7F, back = vehicle.equals("horse") ? 0.2F : 0;
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + up, -back));
        this.server.send(seat);
        this.assertDrives(() -> {
            Mover mover = new Mover(this.standing());
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            Vec3 at = mover.feet.add(0, boat ? 0.375F : 0, 0);
            if (boat) {
                this.mountABoat(at.toVector3f());
            } else if (pig) {
                this.mountAPig(at);
            } else if (staticSeat) {
                this.seat(at.down(EYES));
            } else {
                this.addHorse(at, 0, SADDLED);
                this.mountTheHorse();
            }
            for (int i = 0; i < inputs; i++) {
                this.send(boat ? this.drive(at.toVector3f()) : pig || staticSeat ? this.at(at.add(0, up, 0), Vec3.ZERO) : driveHorse(at, at, 0, false));
            }
            if (end.equals("sneak")) {
                this.getOff(boat ? BOAT_RUNTIME_ID : pig ? PIG_RUNTIME_ID : staticSeat ? SEAT_RUNTIME_ID : HORSE_RUNTIME_ID);
            } else {
                SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                unlink.setEntityLink(new EntityLinkData(boat ? BOAT_UNIQUE_ID : pig ? -PIG_RUNTIME_ID : staticSeat ? -SEAT_RUNTIME_ID : HORSE_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, end.equals("immediate"), false));
                this.server.send(unlink);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityLinkPacket.class);
            }
            mover.feet = end.equals("plain") ? at.add(0, up, -back) : mover.feet.add(0, 0.001F, (end.equals("sneak") ? -1 : 0) - back);
            if (inputs > 1) {
                mover.velocity = Vec3.ZERO;
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
    }

    // The player walks. The server puts it on a vehicle that stands 3 blocks away and ends the ride in the same batch. In the next input the client gets on and off without a step: it stays on the seat, or stands on the ground under it or beside the vehicle, as the bits of the link say.
    // Then it walks on with its speed from before, or from rest when the server also teleports it in the batch. With the vehicle removed in the batch it never rides (measured on a real client).
    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource({"pig, plain", "horse, plain", "pig, teleport", "horse, teleport", "pig, immediate", "horse, immediate", "pig, own exit", "horse, own exit", "pig, removed", "horse, removed",
            "seat, plain", "seat, teleport", "seat, immediate", "seat, own exit", "seat, removed"})
    void getsOnAndOffInOneInput(String vehicle, String end) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean pig = vehicle.equals("pig"), horse = vehicle.equals("horse");
        // How much higher the player sits than it stands at the vehicle's place, and how far behind that place
        float up = pig ? 0.23F : horse ? 0.7F : 0.5F, back = horse ? 0.2F : 0;
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + up, -back));
        this.server.send(seat);
        this.assertDrives(() -> {
            Mover mover = new Mover(this.standing());
            Vec3 at = this.standing().add(0, 0, 3);
            long runtimeId = pig ? PIG_RUNTIME_ID : horse ? HORSE_RUNTIME_ID : SEAT_RUNTIME_ID, uniqueId = horse ? HORSE_UNIQUE_ID : -runtimeId;
            if (!horse) {
                AddEntityPacket add = this.addEntity(runtimeId, uniqueId, pig ? "minecraft:pig" : TestBoar.STATIC_SEAT);
                add.setPosition(at.toVector3f());
                this.server.send(add);
                this.server.send(new Flush());
                this.answerLatencyAfter(AddEntityPacket.class);
            } else {
                this.addHorse(at, 0, SADDLED);
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            this.server.send(link(uniqueId, EntityLinkData.Type.RIDER));
            if (end.equals("teleport")) {
                MovePlayerPacket teleport = movePlayer(this.standing().add(0, 0, 6), MovePlayerPacket.Mode.TELEPORT);
                teleport.setOnGround(true);
                this.server.send(teleport);
            }
            if (end.equals("removed")) {
                RemoveEntityPacket remove = new RemoveEntityPacket();
                remove.setUniqueEntityId(uniqueId);
                this.server.send(remove);
            } else {
                SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                unlink.setEntityLink(new EntityLinkData(uniqueId, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, end.equals("immediate"), end.equals("own exit")));
                this.server.send(unlink);
            }
            this.server.send(new Flush());
            if (end.equals("removed")) {
                this.answerUntil(this.session, () -> this.player.compensatedWorld.getEntity(runtimeId) == null);
            } else {
                this.answerUntil(this.session, () -> this.player.actorLinks.size() == 2);
                boolean onGround = end.equals("immediate") || end.equals("own exit");
                mover.feet = at.add(0, onGround ? 0.001F : up, end.equals("own exit") ? -1 - back : -back);
                if (end.equals("own exit")) {
                    this.getOff(runtimeId, mover.feet.add(0, EYES, 0));
                }
                if (end.equals("teleport")) {
                    mover.velocity = Vec3.ZERO;
                }
                PlayerAuthInputPacket input = end.equals("teleport") ? mover.input(PlayerAuthInputData.HANDLE_TELEPORT) : mover.input();
                input.getInputData().add(PlayerAuthInputData.UP);
                input.setMotion(Vector2f.from(0, 1));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
                this.send(input);
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
    }

    // The server knocks back a player that stands, and puts it on a vehicle before or after that in the same batch. When the ride ends after one input, the player still has the knock-back and starts with it from where it gets off. After two inputs nothing is left (measured on a real client).
    @ParameterizedTest(name = "{0}, {1}, the push first: {2}, after {3} inputs")
    @CsvSource({"pig, immediate, true, 1", "pig, immediate, false, 1", "pig, plain, true, 1", "pig, plain, false, 1", "pig, immediate, true, 2", "pig, immediate, false, 2",
            "horse, immediate, true, 1", "horse, immediate, false, 1", "horse, plain, true, 1", "horse, plain, false, 1", "horse, immediate, true, 2", "horse, immediate, false, 2",
            "seat, immediate, true, 1", "seat, immediate, false, 1", "seat, plain, true, 1", "seat, plain, false, 1", "seat, immediate, true, 2", "seat, immediate, false, 2"})
    void keepsAKnockBackForTheFirstInputOfARide(String vehicle, String end, boolean pushFirst, int inputs) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean pig = vehicle.equals("pig"), horse = vehicle.equals("horse"), plain = end.equals("plain");
        // How much higher the player sits than it stands at the vehicle's place, and how far behind that place
        float up = pig ? 0.23F : horse ? 0.7F : 0.5F, back = horse ? 0.2F : 0;
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + up, -back));
        this.server.send(seat);
        this.assertDrives(() -> {
            Vec3 at = this.standing();
            long runtimeId = pig ? PIG_RUNTIME_ID : SEAT_RUNTIME_ID, uniqueId = horse ? HORSE_UNIQUE_ID : -runtimeId;
            if (!horse) {
                AddEntityPacket add = this.addEntity(runtimeId, uniqueId, pig ? "minecraft:pig" : TestBoar.STATIC_SEAT);
                add.setPosition(at.toVector3f());
                this.server.send(add);
                this.server.send(new Flush());
                this.answerLatencyAfter(AddEntityPacket.class);
            } else {
                this.addHorse(at, 0, SADDLED);
            }
            Mover mover = new Mover(at);
            this.send(mover.step(false, false, false, false, false));
            SetEntityMotionPacket push = motion(Vector3f.from(0.4F, 0.4F, 0));
            SetEntityLinkPacket link = link(uniqueId, EntityLinkData.Type.RIDER);
            this.server.send(pushFirst ? push : link);
            this.server.send(pushFirst ? link : push);
            this.server.send(new Flush());
            Class<? extends BedrockPacket> last = pushFirst ? SetEntityLinkPacket.class : SetEntityMotionPacket.class;
            this.answerLatencyAfter(last);
            awaitOnLoop(this.session, () -> this.player.actorLinks.size() == 1);
            for (int i = 0; i < inputs; i++) {
                this.send(!horse ? this.at(at.add(0, up, 0), Vec3.ZERO) : driveHorse(at, at, 0, false));
            }
            SetEntityLinkPacket unlink = new SetEntityLinkPacket();
            unlink.setEntityLink(new EntityLinkData(uniqueId, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, !plain, false));
            this.server.send(unlink);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            mover.feet = at.add(0, plain ? up : 0.001F, -back);
            mover.velocity = inputs == 1 ? new Vec3(0.4F, 0.4F, 0) : Vec3.ZERO;
            for (int i = 0; i < 14; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
    }

    // The server moves the rider with mode NORMAL and ends the ride in the same batch. The client goes a third, a half and then all of the way that is left from the seat to the place, and with W held it takes a step from rest after each of them. After mode RESPAWN it falls from the seat, and the place is never used (measured on a real client).
    @ParameterizedTest(name = "{0}, {1}, the move first: {2}, W: {3}")
    @CsvSource({"pig, NORMAL, true, false", "pig, NORMAL, false, false", "horse, NORMAL, true, false", "horse, NORMAL, false, false", "pig, NORMAL, true, true", "pig, NORMAL, false, true",
            "pig, RESPAWN, true, false", "pig, RESPAWN, false, false", "horse, RESPAWN, true, false", "horse, RESPAWN, false, false"})
    void goesOnFromItsSeatAfterAMoveInTheBatchThatEndsTheRide(String vehicle, MovePlayerPacket.Mode mode, boolean moveFirst, boolean forward) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean pig = vehicle.equals("pig");
        // How much higher the player sits than it stands at the vehicle's place, and how far behind that place
        float up = pig ? 0.23F : 0.7F, back = pig ? 0 : 0.2F;
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + up, -back));
        this.server.send(seat);
        this.assertDrives(() -> {
            Vec3 at = this.standing();
            if (pig) {
                this.mountAPig(at);
            } else {
                this.addHorse(at, 0, SADDLED);
                this.mountTheHorse();
            }
            for (int i = 0; i < 3; i++) {
                this.send(pig ? this.at(at, Vec3.ZERO) : driveHorse(at, at, 0, false));
            }
            // A place 0.00001 under the floor: the client's eyes are 1.62001 above its feet.
            Vec3 to = at.add(0, 1.62F - EYES, 2);
            MovePlayerPacket move = movePlayer(to, mode);
            move.setOnGround(true);
            SetEntityLinkPacket unlink = link(pig ? -PIG_RUNTIME_ID : HORSE_UNIQUE_ID, EntityLinkData.Type.REMOVE);
            this.server.send(moveFirst ? move : unlink);
            this.server.send(moveFirst ? unlink : move);
            this.server.send(new Flush());
            Class<? extends BedrockPacket> last = moveFirst ? SetEntityLinkPacket.class : MovePlayerPacket.class;
            this.answerLatencyAfter(last);
            awaitOnLoop(this.session, () -> !this.player.actorLinks.isEmpty());
            Mover mover = new Mover(at.add(0, up, -back));
            mover.velocity = Vec3.ZERO;
            if (mode == MovePlayerPacket.Mode.NORMAL) {
                for (int steps = 3; steps > 0; steps--) {
                    mover.feet = PositionInterpolator.step(mover.feet, to, steps);
                    mover.velocity = Vec3.ZERO;
                    this.send(mover.step(false, false, forward, false, false));
                }
            }
            for (int i = 0; i < 8; i++) {
                this.send(mover.step(false, false, forward, false, false));
            }
            return null;
        });
    }

    // The player rides, and the server teleports it 3 blocks away. The client is off the vehicle at once and takes the teleport in its next input, which can come before its answer. Then the player walks on (measured on a real client).
    @ParameterizedTest(name = "{0}, an input before the answer: {1}")
    @CsvSource({"pig, false", "pig, true", "boat, false", "boat, true", "horse, false", "horse, true", "seat, false", "seat, true"})
    void getsOffAtATeleport(String vehicle, boolean early) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean boat = vehicle.equals("boat"), pig = vehicle.equals("pig"), seat = vehicle.equals("seat");
        Vec3 at = this.standing().add(0, boat ? 0.375F : 0, 0);
        this.assertDrives(() -> {
            if (boat) {
                this.mountABoat(at.toVector3f());
            } else if (pig) {
                this.mountAPig(at);
            } else if (seat) {
                this.seat(at);
            } else {
                this.addHorse(at, 0, SADDLED);
                this.mountTheHorse();
            }
            for (int i = 0; i < 3; i++) {
                this.send(boat ? this.drive(at.toVector3f()) : pig || seat ? this.at(at, Vec3.ZERO) : driveHorse(at, at, 0, false));
            }
            Mover mover = new Mover(this.standing().add(0, 0, 3));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            if (early) {
                this.server.send(movePlayer(mover.feet, MovePlayerPacket.Mode.TELEPORT));
                this.server.send(new Flush());
                List<NetworkStackLatencyPacket> latency = this.latencyAfter(MovePlayerPacket.class);
                this.send(mover.input(PlayerAuthInputData.HANDLE_TELEPORT));
                for (NetworkStackLatencyPacket packet : latency) {
                    this.answer(packet);
                }
            } else {
                this.teleport(mover.feet);
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertFalse(onLoop(this.session, () -> this.player.isPassenger()));
    }

    // The player sits on a static seat over the floor, and the server moves the player with a packet of mode NORMAL or RESPAWN, or with a teleport that names the seat. The player sits on.
    @ParameterizedTest
    @EnumSource(value = MovePlayerPacket.Mode.class, names = {"NORMAL", "RESPAWN", "TELEPORT"})
    void sitsOnAfterAMoveOfTheServer(MovePlayerPacket.Mode mode) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(0, 1, 0);
        this.seat(at);
        this.assertDrives(() -> {
            this.send(this.at(at, Vec3.ZERO));
            MovePlayerPacket move = movePlayer(this.standing().add(0, 0, 3), mode);
            move.setRidingRuntimeEntityId(mode == MovePlayerPacket.Mode.TELEPORT ? SEAT_RUNTIME_ID : 0);
            this.server.send(move);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            for (int i = 0; i < 6; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            return null;
        });
    }

    // The player sits on a static seat. The server teleports it away, or the player gets off by itself, and the server sends the seat's link again with no removal before it. Or it sends the removal and the link in one batch, and the client asks to leave only for the stay that ends. The client sits down again.
    @ParameterizedTest
    @ValueSource(strings = {"teleport", "own exit", "removal"})
    void sitsDownAgainAtARepeatedLink(String end) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing();
        this.seat(at);
        this.assertDrives(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            if (end.equals("teleport")) {
                this.teleport(at.add(0, 0, 3));
            } else if (end.equals("own exit")) {
                Vec3 beside = at.add(0, 0.001F, -1);
                this.getOff(SEAT_RUNTIME_ID, beside.add(0, EYES, 0));
                Mover mover = new Mover(beside);
                mover.velocity = Vec3.ZERO;
                this.send(mover.step(false, false, false, false, false));
            } else {
                this.server.send(link(-SEAT_RUNTIME_ID, EntityLinkData.Type.REMOVE));
            }
            this.server.send(link(-SEAT_RUNTIME_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            if (end.equals("removal")) {
                this.getOff(SEAT_RUNTIME_ID, at.add(0, EYES, 0));
            }
            for (int i = 0; i < 6; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            assertFalse(onLoop(this.session, () -> this.player.staticSeat.leaveRequested));
            return null;
        });
    }

    // The server takes the player off a static seat on the floor, or removes the seat. The client puts it where it puts any rider: without a bit in the link's removal it falls from its seat, half a block over the floor, or stands beside the seat if it gets off by itself in that tick. A knock-back in the same batch moves it from there.
    @ParameterizedTest
    @CsvSource({"no bit, 0.5, 0, false", "immediate, 0.001, 0, false", "rider initiated, 0.001, -1, false", "the seat is removed, 0.001, 0, false", "rider initiated, 0.001, -1, true", "the seat is removed, 0.001, 0, true", "own exit, 0.001, -1, false"})
    void walksOnWhereTheServerTookItOffAStaticSeat(String how, float y, float z, boolean push) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket offset = new SetEntityDataPacket();
        offset.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        offset.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + 0.5F, 0));
        this.server.send(offset);
        this.seat(this.standing().down(EYES));
        Vec3 seat = this.standing().add(0, 0.5F, 0);
        this.assertDrives(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.at(seat, Vec3.ZERO));
            }
            if (push) {
                this.server.send(motion(Vector3f.from(0.4F, 0.4F, 0)));
            }
            if (how.equals("the seat is removed")) {
                RemoveEntityPacket remove = new RemoveEntityPacket();
                remove.setUniqueEntityId(-SEAT_RUNTIME_ID);
                this.server.send(remove);
                this.server.send(new Flush());
                this.answerLatencyAfter(RemoveEntityPacket.class);
            } else {
                SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                unlink.setEntityLink(new EntityLinkData(-SEAT_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, how.equals("immediate"), how.equals("rider initiated")));
                this.server.send(unlink);
                this.server.send(new Flush());
                this.answerLatencyAfter(SetEntityLinkPacket.class);
            }
            if (how.equals("own exit")) {
                this.getOff(SEAT_RUNTIME_ID, this.standing().add(0, y + EYES, z));
            }
            Mover mover = new Mover(this.standing().add(0, y, z));
            mover.velocity = push ? new Vec3(0.4F, 0.4F, 0) : Vec3.ZERO;
            for (int i = 0; i < 8; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
    }

    // The player rides a pig, and the server moves the player in a way that does not end the ride: with a packet of mode NORMAL or RESPAWN, or with a teleport that names the pig. The player rides on. When the server takes it off some inputs later, it walks from its seat.
    @ParameterizedTest
    @EnumSource(value = MovePlayerPacket.Mode.class, names = {"NORMAL", "RESPAWN", "TELEPORT"})
    void ridesOnAfterAMoveOfTheServer(MovePlayerPacket.Mode mode) throws Exception {
        this.stand(GameType.SURVIVAL);
        this.rideAlong(false, this.standing());
        this.assertDrives(() -> {
            this.send(this.at(this.standing(), Vec3.ZERO));
            MovePlayerPacket move = movePlayer(this.standing().add(0, 0, 3), mode);
            move.setRidingRuntimeEntityId(mode == MovePlayerPacket.Mode.TELEPORT ? PIG_RUNTIME_ID : 0);
            move.setOnGround(true);
            this.server.send(move);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            for (int i = 0; i < 4; i++) {
                this.send(this.at(this.standing(), Vec3.ZERO));
            }
            this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.REMOVE));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            Mover mover = new Mover(this.standing());
            mover.velocity = Vec3.ZERO;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
    }

    // Timer refuses the last input of a walking player's ride on a pig or a static seat. The client ran it all the same, so the player goes on with its speed after a ride of that one input and starts from rest after two.
    @ParameterizedTest
    @CsvSource({"false, 1", "false, 2", "true, 1", "true, 2"})
    void countsAnInputOfARideThatTimerRefuses(boolean staticSeat, int inputs) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + 0.5F, 0));
        this.server.send(seat);
        this.assertDrives(() -> {
            Mover mover = new Mover(this.standing());
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            Vec3 at = mover.feet;
            if (staticSeat) {
                this.seat(at.down(EYES));
            } else {
                this.mountAPig(at);
            }
            Vec3 sitting = at.add(0, 0.5F, 0);
            if (inputs == 2) {
                this.send(this.at(sitting, Vec3.ZERO));
                mover.velocity = Vec3.ZERO;
            }
            this.sendRefusedByTimer(this.at(sitting, Vec3.ZERO));
            creditTimer(this.session, this.player);
            this.getOff(staticSeat ? SEAT_RUNTIME_ID : PIG_RUNTIME_ID);
            mover.feet = at.add(0, 0.001F, -1);
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
    }

    // Timer refuses the input in which a walking player gets off after one input of a ride on a pig or a static seat. The client still has its speed from before the ride.
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void keepsItsSpeedWhenTimerRefusesTheInputThatGetsOff(boolean staticSeat) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + 0.5F, 0));
        this.server.send(seat);
        Mover mover = new Mover(this.standing());
        for (int i = 0; i < 6; i++) {
            this.send(mover.step(false, false, true, false, false));
        }
        Vec3 at = mover.feet;
        if (staticSeat) {
            this.seat(at.down(EYES));
        } else {
            this.mountAPig(at);
        }
        this.send(this.at(at.add(0, 0.5F, 0), Vec3.ZERO));
        this.getOff(staticSeat ? SEAT_RUNTIME_ID : PIG_RUNTIME_ID);
        mover.feet = at.add(0, 0.001F, -1);
        this.sendRefusedByTimer(mover.step(false, false, true, false, false));
        creditTimer(this.session, this.player);
        this.send(mover.step(false, false, true, false, false));
        assertEquals(0.2127F, onLoop(this.session, () -> this.player.beforeCollision.x), 0.002F);
    }

    // The jump key gets the player off a pig, in the input after the one that first has it, or out of a boat it steers, in that input itself, and the player jumps there (measured on a real client).
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void jumpsOffAVehicle(boolean boat) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, boat ? 0.375F : 0, 0);
        if (boat) {
            this.mountABoat(at.toVector3f());
        } else {
            this.mountAPig(at);
        }
        this.assertDrives(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(boat ? this.drive(at.toVector3f()) : this.at(at, Vec3.ZERO));
            }
            if (!boat) {
                PlayerAuthInputPacket pressed = this.at(at, Vec3.ZERO);
                pressed.getInputData().addAll(List.of(PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN));
                this.send(pressed);
            }
            this.getOff(boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID);
            Mover mover = new Mover(this.standing().add(0, 0.001F, -1));
            mover.velocity = Vec3.ZERO;
            this.send(mover.jump());
            for (int i = 0; i < 14; i++) {
                this.send(mover.fall());
            }
            return null;
        });
    }

    // The server moves a horse of any kind or a boat that the player drives without a key in a current to +x, to the place that the client named last. With the teleport or the ForceMoveLocalEntity flag, the client's next tick does not push the vehicle, and it starts from rest again.
    // An ordinary move does nothing (measured on a real client). Not flagged and not corrected.
    @ParameterizedTest
    @CsvSource({"horse, false, false", "horse, true, false", "horse, false, true", "donkey, true, false", "donkey, false, true", "mule, true, false", "mule, false, true", "skeleton_horse, true, false", "zombie_horse, true, false", "boat, false, false", "boat, true, false", "boat, false, true"})
    void stopsAVehicleInACurrentThatTheServerMoves(String kind, boolean teleported, boolean forced) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean horse = !kind.equals("boat");
        Vec3 at = this.standing().add(4, horse ? 0 : 0.375F, 0);
        this.putACurrent();
        if (horse) {
            this.addHorse("minecraft:" + kind, at, 0, SADDLED);
            this.mountTheHorse();
        } else {
            this.mountABoat(at.toVector3f());
        }
        this.assertDrives(() -> {
            Vec3 last = at;
            float velocity = 0;
            for (int i = 0; i < 11; i++) {
                if (i == 5) {
                    MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
                    move.setRuntimeEntityId(horse ? HORSE_RUNTIME_ID : BOAT_RUNTIME_ID);
                    move.setPosition(last.toVector3f());
                    move.setRotation(Vector3f.ZERO);
                    move.setOnGround(true);
                    move.setTeleported(teleported);
                    move.setForceMove(forced);
                    this.server.send(move);
                    this.server.send(new Flush());
                    this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                }
                velocity = i == 5 && (teleported || forced) ? 0 : horse ? velocity * 0.8F + 0.014F : (velocity + 0.014F) * 0.81F;
                Vec3 next = last.add(velocity, 0, 0);
                this.send(horse ? driveHorse(last, next, 0, false) : this.drive(next.toVector3f()));
                last = next;
            }
            return null;
        });
    }

    // The player holds the jump when it gets on a horse, and lets it go in its first input on it. The horse then jumps, as after a jump that starts on the horse. Not flagged and not corrected.
    @Test
    void jumpsWithAHorseWhenTheHeldKeyIsLetGo() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(2, 0, 0);
        this.addHorse(at, 0, SADDLED);
        this.moveHorse(at, 0, true);
        this.assertDrives(() -> {
            Mover mover = new Mover(this.standing());
            this.send(mover.step(false, false, false, false, true, PlayerAuthInputData.JUMPING));
            this.send(mover.step(false, false, false, false, false, PlayerAuthInputData.JUMPING));
            this.mountTheHorse();
            Vec3 last = at;
            // The horse's jump strength of 0.7, at the least power
            float rise = 0.28F;
            for (int i = 0; i < 6; i++) {
                Vec3 next = last.add(0, rise, 0);
                rise = (rise - 0.08F) * 0.98F;
                PlayerAuthInputPacket input = driveHorse(last, next, 0, false);
                input.setDelta(Vector3f.from(0, rise, 0));
                this.send(input);
                last = next;
            }
            return null;
        });
    }

    // The server sends the horse a motion before the player gets on it, or in the same batch behind the link. The horse still starts at rest (measured on a real client). Not flagged and not corrected.
    @ParameterizedTest
    @ValueSource(strings = {"before", "behind"})
    void startsAHorseAtRestThatTheServerPushes(String motion) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(2, 0, 0);
        this.addHorse(at, 0, SADDLED);
        SetEntityMotionPacket push = new SetEntityMotionPacket();
        push.setRuntimeEntityId(HORSE_RUNTIME_ID);
        push.setMotion(Vector3f.from(0.4F, 0.4F, 0));
        this.assertDrives(() -> {
            List<BedrockPacket> batch = new ArrayList<>(List.of(push, link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER)));
            if (motion.equals("behind")) {
                Collections.reverse(batch);
            }
            for (BedrockPacket packet : batch) {
                this.server.send(packet);
            }
            this.server.send(new Flush());
            this.answerLatencyAfter(batch.getLast().getClass());
            for (int i = 0; i < 4; i++) {
                this.send(driveHorse(at, at, 0, false));
            }
            return null;
        });
    }

    // The player sits on a horse without a saddle, and the server saddles it. The client drives it by a whole tick from its next input on, and W then counts in full (measured on a real client, speed 0.225). Not flagged and not corrected.
    @ParameterizedTest(name = "with W held: {0}")
    @ValueSource(booleans = {false, true})
    void drivesAHorseThatTheServerSaddlesDuringTheRide(boolean forward) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(2, 0, 0);
        this.addHorse(at, 0, EntityFlag.TAMED, EntityFlag.HAS_GRAVITY);
        this.moveHorse(at, 0, true);
        this.assertDrives(() -> {
            this.mountTheHorse();
            runLinks(this.session, this.player);
            for (int i = 0; i < 7; i++) {
                this.send(this.at(onLoop(this.session, () -> this.player.getVehicleData().riderSeat == null ? at : PositionPassenger.feet(this.player)), Vec3.ZERO));
            }
            this.horseFlags(SADDLED);
            float[] walked = {.225F, .5729F, .9878F};
            Vec3 last = at;
            for (float z : walked) {
                Vec3 next = at.add(0, 0, forward ? z : 0);
                this.send(driveHorse(last, next, 0, forward));
                last = next;
            }
            return null;
        });
    }

    // The server moves the horse one block to the side while the player drives it, which the client ignores, then takes the saddle and gives it back. The client drives on from its own place. Not flagged and not corrected.
    @Test
    void drivesItsHorseOnFromItsOwnPlaceWhenTheSaddleComesBack() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(2, 0, 0);
        this.addHorse(at, 0, SADDLED);
        this.moveHorse(at, 0, true);
        this.assertDrives(() -> {
            this.mountTheHorse();
            for (int i = 0; i < 3; i++) {
                this.send(driveHorse(at, at, 0, false));
            }
            this.moveHorse(at.add(1, 0, 0), 0, true);
            this.horseFlags(EntityFlag.TAMED, EntityFlag.HAS_GRAVITY);
            for (int i = 0; i < 4; i++) {
                this.send(this.at(onLoop(this.session, () -> PositionPassenger.feet(this.player)), Vec3.ZERO));
            }
            this.horseFlags(SADDLED);
            for (int i = 0; i < 3; i++) {
                this.send(driveHorse(at, at, 0, false));
            }
            return null;
        });
    }

    private void horseFlags(EntityFlag... flags) throws Exception {
        SetEntityDataPacket data = new SetEntityDataPacket();
        data.setRuntimeEntityId(HORSE_RUNTIME_ID);
        for (EntityFlag flag : flags) {
            data.getMetadata().setFlag(flag, true);
        }
        this.server.send(data);
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityDataPacket.class);
    }

    private static final EntityFlag[] SADDLED = {EntityFlag.TAMED, EntityFlag.SADDLED, EntityFlag.WASD_CONTROLLED, EntityFlag.CAN_POWER_JUMP, EntityFlag.HAS_GRAVITY};

    private void addHorse(Vec3 at, float yaw, EntityFlag... flags) throws Exception {
        this.addHorse("minecraft:horse", at, yaw, flags);
    }

    private void addHorse(String kind, Vec3 at, float yaw, EntityFlag... flags) throws Exception {
        AddEntityPacket horse = this.addEntity(HORSE_RUNTIME_ID, HORSE_UNIQUE_ID, kind);
        horse.setPosition(at.toVector3f());
        horse.setRotation(Vector2f.from(0, yaw));
        for (EntityFlag flag : flags) {
            horse.getMetadata().setFlag(flag, true);
        }
        horse.getAttributes().add(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.225F));
        horse.getAttributes().add(new AttributeData("minecraft:horse.jump_strength", 0, 2, 0.7F));
        this.server.send(horse);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
    }

    private void moveHorse(Vec3 to, float yaw, boolean onGround) throws Exception {
        MoveEntityAbsolutePacket move = new MoveEntityAbsolutePacket();
        move.setRuntimeEntityId(HORSE_RUNTIME_ID);
        move.setPosition(to.toVector3f());
        move.setRotation(Vector3f.from(0, yaw, yaw));
        move.setOnGround(onGround);
        this.server.send(move);
        this.server.send(new Flush());
        this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
    }

    private void mountTheHorse() throws Exception {
        this.server.send(link(HORSE_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
    }

    // The input of a player that looks along +z and drives the horse from one place on a floor to another, with W held or no key.
    private PlayerAuthInputPacket driveHorse(Vec3 from, Vec3 at, float yaw, boolean forward) {
        PlayerAuthInputPacket input = this.at(this.standing(), new Vec3((at.x - from.x) * 0.546F, -0.0784F, (at.z - from.z) * 0.546F));
        input.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        input.setPredictedVehicle(HORSE_UNIQUE_ID);
        input.setVehicleRotation(Vector2f.from(0, yaw));
        input.setRotation(Vector3f.ZERO);
        input.setPosition(at.toVector3f());
        if (forward) {
            input.getInputData().add(PlayerAuthInputData.UP);
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
        }
        return input;
    }

    private void assertDrives(Callable<?> drive) throws Exception {
        assertEquals(List.of(), this.flagsWhile(drive));
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player gets off in the tick that runs its link, before the input of that tick, and walks on. The server does not answer its request.
    @ParameterizedTest
    @ValueSource(strings = {"pig", "horse", "seat"})
    void getsOffInTheTickOfItsLink(String vehicle) throws Exception {
        this.stand(GameType.SURVIVAL);
        boolean pig = vehicle.equals("pig"), horse = vehicle.equals("horse");
        float up = pig ? 0.23F : horse ? 0.7F : 0.5F, back = horse ? 0.2F : 0;
        long runtimeId = pig ? PIG_RUNTIME_ID : horse ? HORSE_RUNTIME_ID : SEAT_RUNTIME_ID, uniqueId = horse ? HORSE_UNIQUE_ID : -runtimeId;
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES + up, -back));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, 0, 3);
        if (pig) {
            this.entity(PIG_RUNTIME_ID, "minecraft:pig", at);
        } else if (horse) {
            this.addHorse(at, 0, SADDLED);
        } else {
            AddEntityPacket add = this.addEntity(runtimeId, uniqueId, TestBoar.STATIC_SEAT);
            add.setPosition(at.toVector3f());
            this.server.send(add);
            this.server.send(new Flush());
            this.answerLatencyAfter(AddEntityPacket.class);
        }
        this.assertDrives(() -> {
            Mover mover = new Mover(this.standing());
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            this.server.send(link(uniqueId, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerUntil(this.session, () -> this.player.actorLinks.size() == 1);
            mover.feet = at.add(0, 0.001F, -1 - back);
            this.getOff(runtimeId, mover.feet.add(0, EYES, 0));
            PlayerAuthInputPacket input = mover.input();
            input.getInputData().add(PlayerAuthInputData.UP);
            input.setMotion(Vector2f.from(0, 1));
            input.setRawMoveVector(Vector2f.from(0, 1));
            input.setAnalogMoveVector(Vector2f.from(0, 1));
            this.send(input);
            assertFalse(onLoop(this.session, this.player::isPassenger));
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
    }

    // The server moves the player from one mount to another in one batch. When the client runs the end of the first ride, it also asks to leave that mount.
    @ParameterizedTest(name = "{0} to {1}")
    @CsvSource({"a pig, another pig", "a pig, the same pig", "a removed pig, another pig", "a static seat, another pig", "a pig, a static seat"})
    void movesFromOneMountToAnother(String from, String to) throws Exception {
        this.stand(GameType.SURVIVAL);
        long mount = from.equals("a static seat") ? SEAT_RUNTIME_ID : PIG_RUNTIME_ID;
        long next = to.equals("the same pig") ? mount : to.equals("a static seat") ? SEAT_RUNTIME_ID : PIG_RUNTIME_ID + 500;
        Vec3 first = this.standing().add(0, 0, 3), second = next == mount ? first : first.add(4, 0, 0);
        this.mountToGetOn(mount, first);
        if (next != mount) {
            this.mountToGetOn(next, second);
        }
        this.assertDrives(() -> {
            this.server.send(link(-mount, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            for (int i = 0; i < 3; i++) {
                this.send(this.at(first, Vec3.ZERO));
            }
            if (from.equals("a removed pig")) {
                RemoveEntityPacket remove = new RemoveEntityPacket();
                remove.setUniqueEntityId(-mount);
                this.server.send(remove);
            } else {
                this.server.send(link(-mount, EntityLinkData.Type.REMOVE));
            }
            this.server.send(link(-next, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            this.getOff(mount, first.add(0, EYES, 0));
            for (int i = 0; i < 6; i++) {
                this.send(this.at(second, Vec3.ZERO));
            }
            return null;
        });
        assertTrue(onLoop(this.session, this.player::isPassenger));
    }

    // The server puts the player on a pig and on a static seat in one batch, and the client sits on the seat.
    @Test
    void ridesTheLastOfTwoLinks() throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 seat = this.standing().add(0, 0.5F, 0);
        this.mountToGetOn(PIG_RUNTIME_ID, seat.add(4, 0, 0));
        this.mountToGetOn(SEAT_RUNTIME_ID, seat);
        this.assertDrives(() -> {
            this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.RIDER));
            this.server.send(link(-SEAT_RUNTIME_ID, EntityLinkData.Type.RIDER));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            for (int i = 0; i < 4; i++) {
                this.send(this.at(seat, Vec3.ZERO));
            }
            return null;
        });
    }

    // Spawns a pig or a static seat whose rider has its feet here: without a seat offset the rider's eyes are at the mount's own place.
    private void mountToGetOn(long runtimeId, Vec3 riderFeet) throws Exception {
        AddEntityPacket mount = this.addEntity(runtimeId, -runtimeId, runtimeId == SEAT_RUNTIME_ID ? TestBoar.STATIC_SEAT : "minecraft:pig");
        mount.setPosition(riderFeet.add(0, EYES, 0).toVector3f());
        this.server.send(mount);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
    }

    // The server takes a player off its boat when it is dead already, or in one batch before its death. The client sends no input while it is dead.
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void takesADeadPlayerOffItsBoat(boolean dead) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(4, 0.375F, 0);
        this.mountABoat(at.toVector3f());
        this.send(this.drive(at.toVector3f()));
        if (dead) {
            this.health(0, true);
            assertTrue(onLoop(this.session, this.player::isPassenger));
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
        } else {
            this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.REMOVE));
            this.health(0, true);
        }
        awaitOnLoop(this.session, () -> !this.player.isPassenger());
        this.assertNothingFailed();
    }

    // The server takes the player off a boat that stands still, in one batch with these packets. The client looks for the player's place in its next tick, with all of them, and a teleport wins.
    // The boat's removal takes the player off at once, whatever the link's removal in front of it says (measured on a real client).
    // A stone that comes behind it then pushes the player out by the shortest way. All four sides are as near, so the rounding of the coordinates picks one: the south on the real client at 2.5 20.5, and the east here.
    @ParameterizedTest
    @CsvSource({"unlink, 0, 0, -1", "unlink stone, 0, 0, 1", "stone unlink, 0, 0, 1", "unlink teleport, 5, 0, 0", "teleport unlink, 5, 0, 0", "link unlink, 0, 0, -1", "link immediate, 0, 0, 0",
            "remove, 0, 0, 0", "unlink remove, 0, 0, 0", "immediate remove, 0, 0, 0", "plain remove, 0, 0, 0", "stoneOver remove, 0, 1, 0", "remove stoneOver, 0.8, 0, 0"})
    void looksForItsPlaceAfterTheWholeBatch(String batch, float x, float y, float z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 1.02F, 0));
        this.server.send(seat);
        boolean onFoot = batch.startsWith("link");
        Vec3 floor = this.standing().add(onFoot ? -3 : 0, 0, 0);
        Vec3 at = floor.add(0, 0.375F, 0);
        if (onFoot) {
            AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
            boat.setPosition(at.toVector3f());
            this.server.send(boat);
            this.server.send(new Flush());
            this.answerLatencyAfter(AddEntityPacket.class);
        } else {
            this.mountABoat(at.toVector3f());
        }
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(onFoot ? this.at(this.standing(), new Vec3(0, -0.0784F, 0)) : this.drive(at.toVector3f()));
            }
            BedrockPacket last = null;
            for (String name : batch.split(" ")) {
                last = switch (name) {
                    case "remove" -> {
                        RemoveEntityPacket remove = new RemoveEntityPacket();
                        remove.setUniqueEntityId(BOAT_UNIQUE_ID);
                        yield remove;
                    }
                    case "stone", "stoneOver" -> {
                        UpdateBlockPacket stone = new UpdateBlockPacket();
                        stone.setBlockPosition(name.equals("stone") ? this.feet.add(0, 0, -1) : this.feet);
                        stone.setDefinition(Definitions.ANY_BLOCK.getDefinition(this.stoneRuntimeId));
                        yield stone;
                    }
                    case "teleport" -> {
                        MovePlayerPacket teleport = new MovePlayerPacket();
                        teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
                        teleport.setPosition(floor.add(x, EYES, z).toVector3f());
                        teleport.setRotation(Vector3f.ZERO);
                        teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
                        teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
                        yield teleport;
                    }
                    default -> {
                        SetEntityLinkPacket link = new SetEntityLinkPacket();
                        link.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, name.equals("link") ? EntityLinkData.Type.RIDER : EntityLinkData.Type.REMOVE, name.equals("immediate"), name.equals("unlink")));
                        yield link;
                    }
                };
                this.server.send(last);
            }
            this.server.send(new Flush());
            this.answerLatencyAfter(last.getClass());
            boolean teleported = batch.contains("teleport");
            Mover mover = new Mover(floor.add(x, teleported ? 0 : y + 0.001F, z));
            mover.floor = place -> floor.y + y;
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            if (teleported) {
                PlayerAuthInputPacket handle = this.at(mover.feet, Vec3.ZERO);
                handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
                this.send(handle);
            }
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server ends a ride in a boat that stands still, by the boat's removal or by the link's, and the player walks in its next input, or sneaks. The client takes the rider of a removed boat off at once, so it stands at the boat's place and sneaks on foot.
    // A removed link waits for the client's next tick, and there a player that sneaks gets off by itself first, one block north. Until then it is on its seat, for a hit too.
    // After the removal of a link without a bit the client asks to leave without a sneak too, and names its seat (measured on a real client).
    @ParameterizedTest
    @CsvSource({"removed, true, 0", "immediate, true, -1", "by the rider, true, -1", "plain, true, -1", "plain, false, 0"})
    void sneaksInTheInputAfterTheServerEndedTheRide(String end, boolean sneaks, float z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 1.02F, 0));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, 0.375F, 0);
        this.mountABoat(at.toVector3f());
        boolean removed = end.equals("removed");
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.drive(at.toVector3f()));
            }
            Vec3 seated = onLoop(this.session, () -> this.player.stateVector.position.clone());
            BedrockPacket last;
            if (removed) {
                RemoveEntityPacket remove = new RemoveEntityPacket();
                remove.setUniqueEntityId(BOAT_UNIQUE_ID);
                last = remove;
            } else {
                SetEntityLinkPacket link = new SetEntityLinkPacket();
                link.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, end.equals("immediate"), end.equals("by the rider")));
                last = link;
            }
            this.server.send(last);
            this.server.send(new Flush());
            this.answerLatencyAfter(last.getClass());
            awaitOnLoop(this.session, () -> hasNoRide(this.player));
            Vec3 exit = this.standing().add(0, sneaks ? 0.001F : 0, z);
            assertEquals(removed ? exit.y : seated.y, onLoop(this.session, () -> this.player.stateVector.position.y), 1.0E-5F);
            Mover mover = new Mover(exit);
            mover.velocity = Vec3.ZERO;
            if (removed) {
                mover.speed *= 0.3F;
                this.send(mover.step(false, false, true, false, false, PlayerAuthInputData.SNEAK_DOWN, PlayerAuthInputData.START_SNEAKING));
            } else {
                this.getOff(BOAT_RUNTIME_ID, (sneaks ? exit : seated).add(0, EYES, 0));
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player gets off a boat with Sneak, with a block of several boxes to its north. The client takes one box for the block, so the player lands to the south when that box is a full block high or more, and else (a brewing stand) on top of it. A custom block without volume is not in its way. Not flagged and not corrected.
    // y and z: the place, from where the player sits.
    @ParameterizedTest
    @CsvSource({"hopper, 0, 1.35", "cauldron, 0, 1.35", "composter, 0, 1.35", "oak_stairs, 0, 1.35", "piston_arm_collision, 0, 1.35", "oak_fence, 0, 1.35", "glass_pane, 0, 1.35", "brewing_stand, 0.875, -0.65",
            "custom, 0, 1.35", "custom slab under a thin sheet, 0, 1.35", "custom thin panel, 0, -0.65"})
    void getsOffBesideABlockOfSeveralBoxes(String block, float y, float z) throws Exception {
        NbtMap[] parts = block.equals("custom")
                ? new NbtMap[]{NbtMap.builder().putFloat("maxX", 2).putFloat("maxY", 16).putFloat("maxZ", 16).build(), NbtMap.builder().putFloat("minX", 14).putFloat("maxX", 16).putFloat("maxY", 16).putFloat("maxZ", 16).build()}
                : block.endsWith("panel") ? new NbtMap[]{NbtMap.builder().putFloat("minX", 8).putFloat("maxX", 8).putFloat("maxY", 16).putFloat("maxZ", 16).build()}
                : new NbtMap[]{NbtMap.builder().putFloat("maxX", 16).putFloat("maxY", 8).putFloat("maxZ", 16).build(), NbtMap.builder().putFloat("maxX", 16).putFloat("minY", 16).putFloat("maxY", 16).putFloat("maxZ", 16).build()};
        // Its name sorts after the other blocks here, so they keep their runtime IDs.
        BlockPropertyData gate = new BlockPropertyData("cubecraft:strongbox", NbtMap.builder()
                .putCompound("components", NbtMap.builder().putCompound("minecraft:collision_box", NbtMap.builder().putBoolean("enabled", true).putList("boxes", NbtType.COMPOUND, parts).build()).build())
                .putCompound("vanilla_block_data", NbtMap.builder().putInt("block_id", 0).build())
                .build());
        this.stand(GameType.SURVIVAL, 1, login -> new BoarSessionTest.AddsCustomBlocks(processors.apply(login), false, List.of(gate)));
        // Stone on two sides makes a corner of a fence and of a pane.
        this.put(this.feet.add(-1, 0, -1));
        this.put(this.feet.add(0, 0, -2));
        this.put(this.feet.add(0, 0, -1), block.startsWith("custom") ? firstCustomBlock(this.session, this.player) : this.table().defaultIndex("minecraft:" + block));
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, 1.02F, 0));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, 0.375F, 0.35F);
        this.mountABoat(at.toVector3f());
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.drive(at.toVector3f()));
            }
            this.leaveTheBoat();
            Mover mover = new Mover(this.standing().add(0, y + 0.001F, z));
            mover.floor = x -> this.standing().y + y;
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player rides a pig, or a boat that it does not steer, which only the server dismounts, and asks to get off. The client sends that request and rides on, also when the server later lets riders get off by themselves again.
    @ParameterizedTest(name = "boat: {0}")
    @ValueSource(booleans = {false, true})
    void ridesOnAVehicleThatOnlyTheServerDismounts(boolean boat) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(0, boat ? 0.375F : 0, 0);
        long runtimeId = this.rideAlong(boat, at, EntityFlag.DOES_SERVER_AUTH_ONLY_DISMOUNT);
        List<String> flags = this.flagsWhile(() -> {
            this.getOff(runtimeId);
            for (int i = 0; i < 3; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            SetEntityDataPacket unlock = new SetEntityDataPacket();
            unlock.setRuntimeEntityId(runtimeId);
            unlock.getMetadata().setFlag(EntityFlag.DOES_SERVER_AUTH_ONLY_DISMOUNT, false);
            this.server.send(unlock);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityDataPacket.class);
            for (int i = 0; i < 3; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(onLoop(this.session, () -> this.player.getVehicleData() != null));
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player rides a pig, or a boat that it does not steer, and the server sends it a teleport that names this vehicle, so it rides on. Later it gets off with Sneak and lands beside the vehicle, not at the place of that teleport.
    @ParameterizedTest(name = "boat: {0}")
    @ValueSource(booleans = {false, true})
    void getsOffByItselfAfterATeleportOnItsSeat(boolean boat) throws Exception {
        this.stand(GameType.SURVIVAL);
        Vec3 at = this.standing().add(0, boat ? 0.375F : 0, 0);
        long runtimeId = this.rideAlong(boat, at);
        List<String> flags = this.flagsWhile(() -> {
            MovePlayerPacket teleport = new MovePlayerPacket();
            teleport.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
            teleport.setRidingRuntimeEntityId(runtimeId);
            teleport.setPosition(at.add(0, EYES, 0).toVector3f());
            teleport.setRotation(Vector3f.from(0, -90, -90));
            teleport.setMode(MovePlayerPacket.Mode.TELEPORT);
            teleport.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
            this.server.send(teleport);
            this.server.send(new Flush());
            this.answerLatencyAfter(MovePlayerPacket.class);
            awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 0);
            PlayerAuthInputPacket handle = this.at(at, Vec3.ZERO);
            handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
            this.send(handle);
            for (int i = 0; i < 3; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            this.getOff(runtimeId);
            Mover mover = new Mover(this.standing().add(0, 0.001F, -1));
            mover.velocity = Vec3.ZERO;
            // The rider keeps the ground flag from before the ride.
            mover.onGround = true;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, true, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(onLoop(this.session, () -> this.player.getVehicleData() == null));
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player gets off a boat that is turned by this yaw with Sneak, from a seat that is not in the boat's middle. It lands a block to the north of its seat, which turns with the boat (measured on a real client).
    @ParameterizedTest
    @CsvSource({"0, 0.3, -1.2", "90, 0.2, -0.7"})
    void getsOffBesideItsOwnSeat(float yaw, float x, float z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0.3F, 1.02F, -0.2F));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, 0.375F, 0);
        this.mountABoat(at.toVector3f(), yaw);
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                PlayerAuthInputPacket drive = this.drive(at.toVector3f());
                drive.setVehicleRotation(Vector2f.from(0, yaw));
                this.send(drive);
            }
            this.leaveTheBoat();
            Mover mover = new Mover(this.standing().add(x, 0.001F, z));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The server leads the pig under the player to the east, then turns by this much in each input, and takes the player off with the rider-initiated bit. The client shows the pig still on its way to the east, but goes by the way from there to the
    // place where the pig is going: the player lands a block to the right of the larger part of it (measured on a real client). Not flagged and not corrected.
    @ParameterizedTest(name = "by {0}, {1}: lands at {2}, {3}")
    @CsvSource({"0, 3, -1, 0", "0, -3, 1, 0", "-0.2, 0, 0, -1", "0, 0.08, 0, 1"})
    void leavesATurningPigByTheWayThatIsLeft(float turnX, float turnZ, int x, int z) throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        Vec3 at = this.standing();
        this.entity(PIG_RUNTIME_ID, "minecraft:pig", at);
        this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
        FollowerHistory pig = onLoop(this.session, () -> this.player.compensatedWorld.getEntity(PIG_RUNTIME_ID).getFollowerHistory());
        List<String> flags = this.flagsWhile(() -> {
            Vec3 server = at, drawn = at, target = at;
            for (int i = 0; turnZ == 0 ? i < 10 || target.x >= drawn.x : Math.abs(turnZ) < 1 ? target.z == at.z : Math.abs(target.z - drawn.z) <= Math.abs(target.x - drawn.x); i++) {
                assertTrue(i < 40);
                server = i < 10 ? server.add(0.2F, 0, 0) : server.add(turnX, 0, turnZ);
                this.moveEntity(PIG_RUNTIME_ID, server);
                this.answerLatencyAfter(MoveEntityAbsolutePacket.class);
                this.send(this.at(at, Vec3.ZERO));
                target = onLoop(this.session, pig::target);
                drawn = onLoop(this.session, () -> new Vec3(pig.renderX(), pig.renderY(), pig.renderZ()));
            }
            SetEntityLinkPacket unlink = new SetEntityLinkPacket();
            unlink.setEntityLink(new EntityLinkData(-PIG_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.REMOVE, false, true));
            this.server.send(unlink);
            this.server.send(new Flush());
            this.answerLatencyAfter(SetEntityLinkPacket.class);
            Mover mover = new Mover(new Vec3(target.x + x, at.y + 0.001F, target.z + z));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    // The player sits behind the driver of a boat, and the server takes both off at once, the driver first. The player lands on the floor in the middle of the boat, as when it rides alone.
    @Test
    void standsInTheMiddleOfABoatThatLosesItsDriverToo() throws Exception {
        this.stand(GameType.SURVIVAL);
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        Vec3 at = this.standing().add(0, 0.375F, 0);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(at.toVector3f());
        this.server.send(boat);
        AddPlayerPacket driver = this.anotherPlayer();
        this.server.send(driver);
        long[] riders = {driver.getUniqueEntityId(), FakeSpectrumServer.UNIQUE_ID};
        for (long rider : riders) {
            SetEntityLinkPacket link = new SetEntityLinkPacket();
            link.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, rider, rider == riders[0] ? EntityLinkData.Type.RIDER : EntityLinkData.Type.PASSENGER, true, false));
            this.server.send(link);
        }
        this.server.send(new Flush());
        this.answerUntil(this.session, () -> hasLink(this.player));
        runLinks(this.session, this.player);
        assertFalse(onLoop(this.session, () -> this.player.getVehicleData().driver));
        List<String> flags = this.flagsWhile(() -> {
            for (int i = 0; i < 3; i++) {
                this.send(this.at(at, Vec3.ZERO));
            }
            for (long rider : riders) {
                SetEntityLinkPacket unlink = new SetEntityLinkPacket();
                unlink.setEntityLink(new EntityLinkData(BOAT_UNIQUE_ID, rider, EntityLinkData.Type.REMOVE, true, false));
                this.server.send(unlink);
            }
            this.server.send(new Flush());
            this.answerUntil(this.session, () -> hasNoRide(this.player));
            Mover mover = new Mover(this.standing().add(0, 0.001F, 0));
            mover.velocity = Vec3.ZERO;
            mover.onGround = false;
            for (int i = 0; i < 6; i++) {
                this.send(mover.step(false, false, false, false, false));
            }
            return null;
        });
        assertEquals(List.of(), flags);
        assertTrue(this.toClient().stream().noneMatch(CorrectPlayerMovePredictionPacket.class::isInstance));
        this.assertNothingFailed();
    }

    private void leaveTheBoat() throws Exception {
        this.getOff(BOAT_RUNTIME_ID);
    }

    private void getOff(long runtimeId) throws Exception {
        this.getOff(runtimeId, Vec3.ZERO);
    }

    private void getOff(long runtimeId, Vec3 place) throws Exception {
        InteractPacket leave = new InteractPacket();
        leave.setAction(InteractPacket.Action.LEAVE_VEHICLE);
        leave.setRuntimeEntityId(runtimeId);
        leave.setMousePosition(place.toVector3f());
        this.client.session.get().sendPacket(leave);
    }

    // The server puts a pig or a boat with the player on it here, and the client answers. The player steers neither, as the boat is steered from its second seat.
    private long rideAlong(boolean boat, Vec3 at, EntityFlag... flags) throws Exception {
        SetEntityDataPacket seat = new SetEntityDataPacket();
        seat.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        seat.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from(0, EYES, 0));
        this.server.send(seat);
        long runtimeId = boat ? BOAT_RUNTIME_ID : PIG_RUNTIME_ID;
        AddEntityPacket vehicle = this.addEntity(runtimeId, -runtimeId, boat ? "minecraft:boat" : "minecraft:pig");
        vehicle.setPosition(at.toVector3f());
        for (EntityFlag flag : flags) {
            vehicle.getMetadata().setFlag(flag, true);
        }
        if (boat) {
            vehicle.getMetadata().put(EntityDataTypes.CONTROLLING_RIDER_SEAT_INDEX, (byte) 1);
        }
        this.server.send(vehicle);
        this.server.send(link(-runtimeId, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
        return runtimeId;
    }

    private void mountAPig(Vec3 at) throws Exception {
        this.entity(PIG_RUNTIME_ID, "minecraft:pig", at);
        this.server.send(link(-PIG_RUNTIME_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
    }

    // The server puts a boat with the player in it here, and the client answers.
    private void mountABoat(Vector3f boatAt) throws Exception {
        this.mountABoat(boatAt, 0);
    }

    private void mountABoat(Vector3f boatAt, float yaw) throws Exception {
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setRotation(Vector2f.from(0, yaw));
        boat.setPosition(boatAt);
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
    }

    // The client's boat floats on waves and is once this far from where it should be. The client answers this many inputs late, and then plays the ticks since a correction again with the same waves.
    @ParameterizedTest
    @CsvSource({"2, -0.01", "10, -0.01", "10, 0.02", "6, -0.2"})
    void correctsABoatOnWavesOnce(int late, float off) throws Exception {
        this.stand(GameType.SURVIVAL);
        for (int x = 2; x <= 6; x++) {
            for (int z = -2; z <= 2; z++) {
                this.put(this.feet.add(x, 0, z), this.table().defaultIndex("minecraft:water"));
            }
        }
        Vec3 at = this.standing().add(4, 0.42F, 0);
        AddEntityPacket boat = this.addEntity(BOAT_RUNTIME_ID, BOAT_UNIQUE_ID, "minecraft:boat");
        boat.setPosition(at.toVector3f());
        boat.getMetadata().put(EntityDataTypes.BUOYANCY_DATA, "{\"apply_gravity\":true,\"base_buoyancy\":1.0,\"liquid_blocks\":[\"minecraft:water\",\"minecraft:flowing_water\"]}");
        this.server.send(boat);
        this.server.send(link(BOAT_UNIQUE_ID, EntityLinkData.Type.RIDER));
        this.server.send(new Flush());
        this.answerLatencyAfter(SetEntityLinkPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));

        float[] height = new float[100], speed = new float[100];
        height[0] = at.y;
        long firstTick = this.tick - 1;
        List<Map.Entry<Integer, BedrockPacket>> onTheWay = new LinkedList<>();
        int corrections = 0;
        for (int i = 1; i < height.length; i++) {
            while (!onTheWay.isEmpty() && onTheWay.getFirst().getKey() <= i) {
                switch (onTheWay.removeFirst().getValue()) {
                    case NetworkStackLatencyPacket latency -> this.answer(latency);
                    case CorrectPlayerMovePredictionPacket correction -> {
                        corrections++;
                        int from = (int) (correction.getTick() - firstTick);
                        height[from] = correction.getPosition().getY();
                        speed[from] = correction.getDelta().getY();
                        for (int again = from + 1; again < i; again++) {
                            floatOnWaves(height, speed, again, 0);
                        }
                    }
                    default -> {
                    }
                }
            }
            floatOnWaves(height, speed, i, i == 50 ? off : 0);
            PlayerAuthInputPacket input = this.drive(Vector3f.from(at.x, height[i], at.z));
            input.setDelta(Vector3f.from(0, speed[i], 0));
            this.sendHolding(input);
            for (BedrockPacket packet; (packet = this.client.received.poll()) != null; ) {
                onTheWay.add(Map.entry(i + late, packet));
            }
        }
        assertEquals(1, corrections);
        this.assertNothingFailed();
    }

    // BuoyancySystem::tickBuoyancyFloatSystem (1050e6490) for a boat in the top block of the water
    private static void floatOnWaves(float[] height, float[] speed, int tick, float off) {
        height[tick] = height[tick - 1] + speed[tick - 1] + off;
        float depth = (1 - (height[tick] - (float) Math.floor(height[tick]))) * 0.9F + 0.1F, wave = (MathUtil.sin(tick * 0.05F * 10430.378F) + 1) * 0.035F;
        speed[tick] = Math.min((depth - wave - 0.1F) * 0.15F, (speed[tick - 1] - 0.04F) * 0.98F * 0.7F + 0.05F);
    }

    // The input of a player that steers its boat with no key held, and the boat stands here.
    private PlayerAuthInputPacket drive(Vector3f boatAt) {
        PlayerAuthInputPacket drive = this.at(this.standing(), Vec3.ZERO);
        drive.getInputData().add(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE);
        drive.setPredictedVehicle(BOAT_UNIQUE_ID);
        drive.setVehicleRotation(Vector2f.ZERO);
        drive.setPosition(boatAt);
        return drive;
    }

    // The server puts a static seat with the player on it here, and the client answers.
    private void seat(Vec3 feet) throws Exception {
        AddEntityPacket seat = this.addEntity(SEAT_RUNTIME_ID, -SEAT_RUNTIME_ID, TestBoar.STATIC_SEAT);
        // The seat's position is the rider's eyes.
        seat.setPosition(Vector3f.from(feet.x, feet.y + EYES, feet.z));
        seat.getEntityLinks().add(new EntityLinkData(-SEAT_RUNTIME_ID, FakeSpectrumServer.UNIQUE_ID, EntityLinkData.Type.RIDER, false, false));
        this.server.send(seat);
        this.server.send(new Flush());
        this.answerLatencyAfter(AddEntityPacket.class);
        awaitOnLoop(this.session, () -> hasLink(this.player));
    }

    // The server teleports the player here, and the client takes the teleport in its next input, with these inputs held.
    private void teleport(Vec3 feet, PlayerAuthInputData... held) throws Exception {
        this.teleport(feet, Vec3.ZERO, held);
    }

    private void teleport(Vec3 feet, Vec3 velocityAfter, PlayerAuthInputData... held) throws Exception {
        this.server.send(movePlayer(feet, MovePlayerPacket.Mode.TELEPORT));
        this.server.send(new Flush());
        this.answerLatencyAfter(MovePlayerPacket.class);
        awaitOnLoop(this.session, () -> this.player.getTeleportUtil().getPendingTeleports() == 0);
        PlayerAuthInputPacket handle = this.at(feet, velocityAfter);
        handle.getInputData().add(PlayerAuthInputData.HANDLE_TELEPORT);
        handle.getInputData().addAll(List.of(held));
        this.send(handle);
    }

    private static MovePlayerPacket movePlayer(Vec3 feet, MovePlayerPacket.Mode mode) {
        MovePlayerPacket packet = new MovePlayerPacket();
        packet.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        packet.setPosition(Vector3f.from(feet.x, feet.y + EYES, feet.z));
        packet.setRotation(Vector3f.from(0, -90, -90));
        packet.setMode(mode);
        packet.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        return packet;
    }

    private void mitigationsOff(boolean off) throws Exception {
        onLoop(this.session, () -> {
            this.player.setDisableMitigations(off);
            return null;
        });
    }

    private Vec3 standing() {
        return new Vec3(this.feet.getX() + 0.5F, this.feet.getY(), this.feet.getZ() + 0.5F);
    }

    // ---- the server ----

    // The server gives the player Speed II, and its speed attribute with the effect's modifier, and the client answers.
    private void speedII() throws Exception {
        this.effect(1, 1);
        UpdateAttributesPacket attributes = new UpdateAttributesPacket();
        attributes.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        AttributeModifierData speed = new AttributeModifierData("91AEAA56-376B-4498-935B-2F7F68070635", "effect.moveSpeed", 0.4F, AttributeOperation.MULTIPLY_TOTAL, 2, false);
        attributes.setAttributes(new ArrayList<>(List.of(new AttributeData("minecraft:movement", 0, Float.MAX_VALUE, 0.14F, 0, Float.MAX_VALUE, 0.1F, List.of(speed)))));
        this.server.send(attributes);
        this.server.send(new Flush());
        this.answerLatencyAfter(UpdateAttributesPacket.class);
    }

    // The server puts an elytra in the player's armour, and the client answers.
    private void elytra() throws Exception {
        this.wear(ItemData.AIR, ItemData.builder().definition(ELYTRA).count(1).build(), ItemData.AIR, ItemData.AIR);
    }

    // The server gives the player this effect, and the client answers.
    private void effect(int id, int amplifier) throws Exception {
        this.effect(id, amplifier, 600, MobEffectPacket.Event.ADD);
    }

    private void effect(int id, int amplifier, int duration, MobEffectPacket.Event event) throws Exception {
        MobEffectPacket effect = new MobEffectPacket();
        effect.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        effect.setEvent(event);
        effect.setEffectId(id);
        effect.setAmplifier(amplifier);
        effect.setDuration(duration);
        this.server.send(effect);
        this.server.send(new Flush());
        this.answerLatencyAfter(MobEffectPacket.class);
    }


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

    // The server sends the player to the Nether with its feet here, over a stone floor. The client sends 3 inputs at rest in the loading screen, or this many, then ends it.
    private void changeDimension(Mover mover, Vec3 target) throws Exception {
        this.changeDimension(mover, target, 3);
    }

    private void changeDimension(Mover mover, Vec3 target, int inputs) throws Exception {
        this.enterDimension(mover, target, inputs);
        this.endLoadingScreen();
    }

    private void enterDimension(Mover mover, Vec3 target, int inputs) throws Exception {
        ChangeDimensionPacket change = new ChangeDimensionPacket();
        change.setDimension(1);
        change.setPosition(target.toVector3f());
        change.setLoadingScreenId(78);
        this.server.send(change);
        this.server.send(new Flush());
        this.answerLatencyAfter(ChangeDimensionPacket.class);
        awaitOnLoop(this.session, () -> this.player.pendingDimensionSwitches == 0);
        Vector3i at = target.toVector3i();
        for (int x = (at.getX() >> 4) - 1; x <= (at.getX() >> 4) + 1; x++) {
            for (int z = (at.getZ() >> 4) - 1; z <= (at.getZ() >> 4) + 1; z++) {
                LevelChunkPacket chunk = new LevelChunkPacket();
                chunk.setChunkX(x);
                chunk.setChunkZ(z);
                chunk.setDimension(1);
                chunk.setSubChunksLength(1);
                chunk.setData(stoneFloor(this.airRuntimeId, this.stoneRuntimeId));
                this.server.send(chunk);
            }
        }
        this.server.send(new Flush());
        this.answerLatencyAfter(LevelChunkPacket.class);
        mover.feet = target;
        mover.velocity = new Vec3(0, 0, 0);
        for (int i = 0; i < inputs; i++) {
            this.send(this.at(target, Vec3.ZERO));
        }
    }

    private void endScreenOfJoin() throws Exception {
        onLoop(this.session, () -> {
            this.player.endLoadingScreen();
            return null;
        });
    }

    private void endLoadingScreen() throws Exception {
        ServerboundLoadingScreenPacket end = new ServerboundLoadingScreenPacket();
        end.setType(ServerboundLoadingScreenPacketType.END_LOADING_SCREEN);
        end.setLoadingScreenId(78);
        this.client.session.get().sendPacket(end);
    }

    private void dimensionChangeDone() throws Exception {
        PlayerActionPacket done = new PlayerActionPacket();
        done.setRuntimeEntityId(FakeSpectrumServer.RUNTIME_ID);
        done.setAction(PlayerActionType.DIMENSION_CHANGE_SUCCESS);
        done.setBlockPosition(Vector3i.ZERO);
        done.setResultPosition(Vector3i.ZERO);
        this.client.session.get().sendPacket(done);
    }

    // ---- the client ----

    // From the floor: a jump, then the second press of the jump key in the air starts the flight (FlyTriggerSystem::doIntentTick 1051a67d4), then 3 ticks up and 4 of hover.
    private Mover takeOff() throws Exception {
        return this.takeOff(new Mover(this.standing()));
    }

    private Mover takeOff(Mover mover) throws Exception {
        this.send(mover.jump());
        this.send(mover.toggle(true, false, PlayerAuthInputData.WANT_UP, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN));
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
        private float halfWidth = 0.3F;
        private float flySpeed = 0.05F, verticalFlySpeed = 1.0F, jumpPower = 0.42F;
        // The friction of the floor, and the speed attribute without the sprint
        private float slip = 0.6F, speed = 0.1F;
        // What a sneak or a crawl multiplies the move input by
        private float slowdown = 1;
        // The friction and air drag modifiers the server gave the player, and its USES_LEGACY_FRICTION flag
        private float frictionModifier = 1, airDragModifier = 1;
        private boolean legacyFriction;
        // The bounciness the server gave the player, and the gravity of a tick, which a bounce changes
        private float bounciness, gravity;
        // The bounciness of the block under the player
        private float blockBounciness;
        // The server turned the player's gravity off
        private boolean floats;
        // Potent sulfur that erupts under this many water sources, and the ticks left of its effect on the player
        private Vector3i sulfur;
        private int water, geyserTicks;
        private boolean creative;
        // The level of Levitation in a glide
        private int levitation;
        // A firework boosts the glide
        private boolean firework;
        // The highest the feet go under the ceiling
        private float ceiling = Float.MAX_VALUE;
        // The X of a wall. With wallTakesSpeed it takes the speed, as blocks do. Else it does not, as next to a chunk column the client does not have.
        private int wall = Integer.MAX_VALUE;
        private boolean wallTakesSpeed;
        // The Z of a wall of blocks
        private int southWall = Integer.MAX_VALUE;
        // The top of the floor under the box with its centre at this X
        private DoubleUnaryOperator floor = x -> 1;

        private Mover(Vec3 feet) {
            this.feet = feet;
        }

        // A jump from the floor with no key held: the jump power as the Y velocity (MobJumpSystem), and a tick on the ground.
        private PlayerAuthInputPacket jump() {
            return this.step(false, false, false, false, true);
        }

        // A tick in the air, or on the floor, without flight and with no key held.
        private PlayerAuthInputPacket fall() {
            return this.step(false, false, false, false, false);
        }

        // A tick of flight, facing east, with forward held or not, sprinting or not, and these keys.
        private PlayerAuthInputPacket fly(boolean forward, boolean sprint, PlayerAuthInputData... keys) {
            return this.step(true, true, forward, sprint, false, keys);
        }

        // The tick of a flight toggle: the vertical control reads the new flight, the travel still the last tick's (1051a67d4, 105201618). The input has the start or the stop.
        private PlayerAuthInputPacket toggle(boolean start, boolean forward, PlayerAuthInputData... keys) {
            PlayerAuthInputPacket input = this.step(start, !start, forward, false, false, keys);
            input.getInputData().add(start ? PlayerAuthInputData.START_FLYING : PlayerAuthInputData.STOP_FLYING);
            return input;
        }

        // A tick facing east: the vertical control of a flight if the input's flight is on, then the travel of a flight or of the ground and the air, with forward held or not, sprinting or not, a jump from the floor or not, and these keys.
        private PlayerAuthInputPacket step(boolean control, boolean flying, boolean forward, boolean sprint, boolean jump, PlayerAuthInputData... keys) {
            Set<PlayerAuthInputData> held = Set.of(keys);
            boolean up = held.contains(PlayerAuthInputData.WANT_UP), down = held.contains(PlayerAuthInputData.WANT_DOWN);
            Float override = null;
            float y = this.velocity.y;
            if (control) {
                // VerticalFlySpeedControlSystem::doFlySpeedControlSystem (105ab9608)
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
            }
            boolean grounded = this.onGround;
            if (this.sulfur != null && this.feet.y < this.sulfur.getY() + this.water * 6 && Math.abs(this.feet.x - this.sulfur.getX() - 0.5F) < 0.8F) {
                this.geyserTicks = 100;
            }
            float friction = grounded ? this.slip : 1;
            float speed;
            if (flying) {
                // FlyingPlayerStuckOnGroundWorkaroundSystem::tickAutoLiftoff (105b5a978)
                if (this.onGround && y == 0) {
                    y = Float.MIN_VALUE;
                }
                // MobMovementSpeed::tickPlayerFlyingSpeed (105b87178)
                speed = this.flySpeed * (sprint ? 2 : 1);
            } else {
                if (jump && this.onGround) {
                    y = Math.max(this.jumpPower, y);
                    // A sprint jump adds 0.2 along the look.
                    if (sprint) {
                        this.velocity = this.velocity.add(0.2F, 0, 0);
                    }
                }
                speed = this.onGround ? this.speed * (sprint ? 1.3F : 1) * (0.21600002F / (friction * friction * friction)) : sprint ? 0.026F : 0.02F;
            }
            this.velocity = new Vec3(this.velocity.x, y, this.velocity.z);
            if (forward) {
                this.velocity = this.velocity.add(MathUtil.getInputVector(new Vec3(0, 0, 0.98F * this.slowdown), speed, -90));
            }
            this.move(flying);
            // The friction of the ground, the air or the flight, with the override of the vertical control (105b713bc, 105b738f4, 105b756a4)
            float horizontal;
            if (override != null || this.legacyFriction) {
                horizontal = friction * (override != null ? override : 1) * 0.91F;
            } else {
                float modifier = grounded && !flying ? this.frictionModifier : this.airDragModifier;
                horizontal = (1 - clamp01((1 - friction) * modifier)) * (1 - clamp01(0.089999974F * this.airDragModifier));
            }
            // MobMovementDrag (105b6c028 in a flight, 105b693d4 on the ground, 105b69e88 in the air, only with gravity)
            float drag = flying ? 0.39999998F : this.floats ? 0 : 0.01999998F;
            float nextY = (flying || this.floats ? this.velocity.y : this.velocity.y + this.gravity) * (1 - clamp01(drag * this.airDragModifier));
            // GeyserBoostSystem::tick (1051aabb8)
            if (this.geyserTicks-- > 0 && !flying && Math.floor(this.feet.x) == this.sulfur.getX() && this.feet.y < this.sulfur.getY() + this.water * 6 + 1 && nextY < 0.3F + 0.1F * this.water) {
                nextY += 0.2F;
            }
            this.velocity = new Vec3(this.velocity.x * horizontal, nextY, this.velocity.z * horizontal);
            List<PlayerAuthInputData> data = new ArrayList<>(held);
            if (jump) {
                data.addAll(List.of(PlayerAuthInputData.START_JUMPING, PlayerAuthInputData.JUMPING, PlayerAuthInputData.JUMP_DOWN));
            }
            if (forward) {
                data.add(PlayerAuthInputData.UP);
            }
            if (sprint) {
                data.add(PlayerAuthInputData.SPRINTING);
                data.add(PlayerAuthInputData.SPRINT_DOWN);
            }
            PlayerAuthInputPacket input = this.input(data.toArray(PlayerAuthInputData[]::new));
            if (forward) {
                input.setMotion(Vector2f.from(0, this.slowdown));
                input.setRawMoveVector(Vector2f.from(0, 1));
                input.setAnalogMoveVector(Vector2f.from(0, 1));
            }
            return input;
        }

        private static float clamp01(float value) {
            return value < 0 ? 0 : value > 1 ? 1 : value;
        }

        // A tick of an elytra glide facing east at pitch 0: gravity times 0.25 less, the lift of a fall turned east, the velocity turned toward the look, the push of a firework if one boosts it, and the glide's drag.
        private PlayerAuthInputPacket glide(PlayerAuthInputData... keys) {
            float horizontal = (float) Math.sqrt(this.velocity.x * this.velocity.x + this.velocity.z * this.velocity.z);
            Vec3 velocity = new Vec3(this.velocity.x, this.velocity.y - 0.02F, this.velocity.z);
            if (velocity.y < 0) {
                float lift = velocity.y * -0.1F;
                velocity = velocity.add(lift, lift, 0);
            }
            velocity = velocity.add((horizontal - velocity.x) * 0.1F, 0, -velocity.z * 0.1F);
            if (this.firework) {
                // The firework moves the velocity halfway to 1.5 along the look, and adds 0.1 along it.
                velocity = velocity.add(0.1F + (1.5F - velocity.x) * 0.5F, -velocity.y * 0.5F, -velocity.z * 0.5F);
            }
            this.velocity = velocity.multiply(0.99F, 0.98F, 0.99F);
            this.move(false);
            return this.input(keys);
        }

        // A tick of an elytra glide facing east at this pitch, with this gravity, as GlidingPredictionEngine moves it.
        private PlayerAuthInputPacket glide(float pitch, float gravity, PlayerAuthInputData... keys) {
            Vec3 look = MathUtil.getRotationVector(pitch, -90);
            float lean = pitch * MathUtil.DEGREE_TO_RAD;
            float lookHorizontal = look.horizontalLength();
            float horizontal = this.velocity.horizontalLength();
            float cos = TrigMath.cos(lean);
            float lift = cos * (Math.min((float) GenericMath.sqrt(look.lengthSquared()) * 2.5F, 1.0F) * cos);
            Vec3 movement = new Vec3(this.velocity.x, this.velocity.y - (lift * 0.75F - 1.0F) * -gravity, this.velocity.z);
            if (movement.y < 0.0 && lookHorizontal > 0.0) {
                float convert = movement.y * -0.1F * lift;
                movement = movement.add(look.x * convert / lookHorizontal, convert, look.z * convert / lookHorizontal);
            }
            if (lean < 0.0) {
                float convert = TrigMath.sin(lean) * horizontal * -0.04F;
                movement = movement.subtract(convert * look.x / lookHorizontal, convert * -3.2F, convert * look.z / lookHorizontal);
            }
            if (lookHorizontal > 0.0) {
                movement = movement.add((look.x / lookHorizontal * horizontal - movement.x) * 0.1F, 0, (look.z / lookHorizontal * horizontal - movement.z) * 0.1F);
            }
            if (this.firework) {
                movement = movement.add(look.x * 0.1F + (look.x * 1.5F - movement.x) * 0.5F, look.y * 0.1F + (look.y * 1.5F - movement.y) * 0.5F, look.z * 0.1F + (look.z * 1.5F - movement.z) * 0.5F);
            }
            this.velocity = movement.multiply(0.99F, 0.98F, 0.99F);
            this.move(false);
            if (this.levitation > 0) {
                // MobMovementLevitate::tickApplyLevitate (105b867b8)
                this.velocity.y = this.velocity.y * 0.8F + this.levitation * 0.01F;
            }
            PlayerAuthInputPacket input = this.input(keys);
            input.setRotation(Vector3f.from(pitch, -90, -90));
            return input;
        }

        // The move of the velocity, Y before X and Z as on the client: Y stopped by the floor under the box where it was and by the ceiling, then X and Z, which step up onto a higher floor from the ground or in a flight, and are stopped by it otherwise. A move with a Y of exactly 0 keeps the player on the ground.
        private void move(boolean flying) {
            float dy = this.velocity.y;
            float y = this.feet.y + dy;
            float floor = (float) this.floor.applyAsDouble(this.feet.x);
            boolean collided = false;
            if (y < floor) {
                y = floor;
                collided = true;
            } else if (y > this.ceiling) {
                y = this.ceiling;
                collided = true;
            }
            this.gravity = -0.08F;
            if (collided) {
                // ComputeEntityRestitutionSystem::tick (1051240f4)
                float bounce = dy >= 0 || dy <= -0.08000012F ? 0 - dy * this.bounciness : 0;
                if (dy <= -0.08000012F && this.blockBounciness != 0) {
                    // ComputeBlockRestitutionSystem::tick (1050fe364)
                    bounce = this.blockBounciness == -1 && bounce > 0 ? 0 : Math.max(bounce, 0 - dy * this.blockBounciness);
                }
                this.velocity = new Vec3(this.velocity.x, bounce, this.velocity.z);
                float moved = Math.abs(y - this.feet.y);
                if (bounce != 0 && moved > 1.1920929E-7F) {
                    // MobMovementGravity::tickApplyGravityWithBounceCorrection: the gravity of the part of the tick after the bounce, against the bounce
                    this.gravity = 0.08F * Math.signum(dy) * (1 - Math.abs(Math.abs(dy) - (float) Math.sqrt(dy * dy + 0.16F * moved)) / 0.08F);
                }
            }
            this.onGround = collided ? dy < 0 : this.onGround && dy == 0;
            float x = this.feet.x + this.velocity.x;
            float top = (float) this.floor.applyAsDouble(x);
            if (y < top && (this.onGround || flying)) {
                y = top;
                this.onGround = dy < 0;
                if (flying) {
                    this.velocity = new Vec3(this.velocity.x, 0, this.velocity.z);
                }
            } else if (y < top) {
                x = this.feet.x;
                this.velocity = new Vec3(0, this.velocity.y, this.velocity.z);
            }
            if (x > this.wall - this.halfWidth) {
                x = this.wall - this.halfWidth;
                if (this.wallTakesSpeed) {
                    this.velocity = new Vec3(0 - this.velocity.x * this.bounciness, this.velocity.y, this.velocity.z);
                }
            }
            float z = this.feet.z + this.velocity.z;
            if (z > this.southWall - this.halfWidth) {
                z = this.southWall - this.halfWidth;
                this.velocity = new Vec3(this.velocity.x, this.velocity.y, 0 - this.velocity.z * this.bounciness);
            }
            this.feet = new Vec3(x, y, z);
        }

        private PlayerAuthInputPacket input(PlayerAuthInputData... data) {
            PlayerAuthInputPacket input = BoarFlightTest.this.at(this.feet, this.velocity);
            input.getInputData().addAll(List.of(data));
            return input;
        }
    }

    // The server gives the player leggings of this level of Swift Sneak, or without it for 0, and the client answers.
    private void wearSwiftSneak(int level) throws Exception {
        NbtMap enchantment = NbtMap.builder().putShort("id", (short) 37).putShort("lvl", (short) level).build();
        this.wear(ItemData.AIR, ItemData.AIR, ItemData.builder().definition(LEATHER_LEGGINGS).count(1).tag(NbtMap.builder().putList("ench", NbtType.COMPOUND, level > 0 ? List.of(enchantment) : List.of()).build()).build(), ItemData.AIR);
    }

    // The server gives the player this armor, and the client answers.
    private void wear(ItemData... contents) throws Exception {
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(contents));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
    }

    private void wearLeatherBoots() throws Exception {
        InventoryContentPacket armor = new InventoryContentPacket();
        armor.setContainerId(ContainerId.ARMOR);
        armor.setContents(List.of(ItemData.AIR, ItemData.AIR, ItemData.AIR, ItemData.builder().definition(LEATHER_BOOTS).count(1).build()));
        this.server.send(armor);
        this.server.send(new Flush());
        this.answerLatencyAfter(InventoryContentPacket.class);
        awaitOnLoop(this.session, () -> !this.player.compensatedInventory.armorContainer.get(3).isEmpty());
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

    // Sends this input 50 ms after the last without answering a latency, so a teleport waits. Returns once the server gets it.
    private void sendHolding(PlayerAuthInputPacket input) throws Exception {
        Thread.sleep(50);
        this.client.session.get().sendPacket(input);
        while (true) {
            BedrockPacket packet = this.server.received.poll(10, TimeUnit.SECONDS);
            assertTrue(packet != null, "the server got no input " + input.getTick());
            if (packet instanceof PlayerAuthInputPacket sent && sent.getTick() == input.getTick()) {
                return;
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
