package com.pycoder.createtetrahandcraft.tetra;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class HandSawBridgeContractTest {
    @Test
    void tetraSawDelegatesInteractionAndContinuousUseToNativeHandMadeLifecycle() throws Exception {
        Path path = Path.of(
                "src/main/java/com/pycoder/createtetrahandcraft/mixin/HandSawLifecycleMixin.java");
        assertTrue(Files.exists(path), "the Tetra hand-saw lifecycle bridge must exist");
        String source = Files.readString(path, StandardCharsets.UTF_8);

        for (String target : new String[] {
                "use", "useOn", "getUseAnimation", "getUseDuration",
                "onUseTick", "finishUsingItem", "releaseUsing",
                "getDestroySpeed", "isCorrectToolForDrops", "canPerformAction"
        }) {
            assertTrue(source.contains("\"" + target + "\""), "missing native Item target " + target);
        }
        assertTrue(source.contains("ModItems.HAND_SAW.get().use(level, player, hand)"));
        assertTrue(source.contains("ModItems.HAND_SAW.get().useOn(context)"));
        assertTrue(source.contains("ModItems.HAND_SAW.get().onUseTick(level, entity, stack, ticksRemaining)"));
        assertTrue(source.contains("TetraUseModePolicy.HAND_SAW::equals"));

        String mixins = Files.readString(Path.of(
                "src/main/resources/create_tetra_handcraft.mixins.json"), StandardCharsets.UTF_8);
        assertTrue(mixins.contains("\"HandSawLifecycleMixin\""),
                "the hand-saw lifecycle bridge must be registered");
    }

    @Test
    void tetraSawAdaptsNativeAttackDurabilityAndTreeFellingEvents() throws Exception {
        Path path = Path.of(
                "src/main/java/com/pycoder/createtetrahandcraft/tetra/HandSawEventHandler.java");
        assertTrue(Files.exists(path), "the Tetra hand-saw Forge event adapter must exist");
        String source = Files.readString(path, StandardCharsets.UTF_8);

        for (String required : new String[] {
                "AttackEntityEvent",
                "PlayerInteractEvent.LeftClickBlock",
                "BlockEvent.BreakEvent",
                "TickEvent.ServerTickEvent",
                "Config.INSTANCE.enableTreeFelling.get()",
                "SawBlockEntity.isSawable",
                "TreeCutter.findTree",
                "tree.destroyBlocks(level, saw, player",
                "FELL_PENDING.remove"
        }) {
            assertTrue(source.contains(required), "hand-saw event bridge must include " + required);
        }

        String entryPoint = Files.readString(Path.of(
                "src/main/java/com/pycoder/createtetrahandcraft/CreateTetraHandcraftMod.java"),
                StandardCharsets.UTF_8);
        assertTrue(entryPoint.contains("new HandSawEventHandler()"),
                "the hand-saw event adapter must be registered");
    }
}
