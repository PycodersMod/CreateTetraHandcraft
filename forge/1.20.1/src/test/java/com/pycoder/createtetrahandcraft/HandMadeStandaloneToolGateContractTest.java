package com.pycoder.createtetrahandcraft;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HandMadeStandaloneToolGateContractTest {
    @Test
    void registersHighPriorityGateForItemBlockAndEntityUseWithoutChangingRecipes() throws IOException {
        String entry = Files.readString(Path.of("src/main/java/com/pycoder/createtetrahandcraft/CreateTetraHandcraftMod.java"));
        String gate = Files.readString(Path.of("src/main/java/com/pycoder/createtetrahandcraft/HandMadeStandaloneToolGate.java"));

        assertTrue(entry.contains("new HandMadeStandaloneToolGate()"));
        assertTrue(gate.contains("EventPriority.HIGHEST"));
        assertTrue(gate.contains("PlayerInteractEvent.RightClickItem"));
        assertTrue(gate.contains("PlayerInteractEvent.RightClickBlock"));
        assertTrue(!gate.contains("PlayerInteractEvent.LeftClickBlock"));
        assertTrue(!gate.contains("AttackEntityEvent"));
        assertTrue(gate.contains("event.clearModifiers()"));
        assertTrue(gate.contains("getHoverName()"));
        assertTrue(gate.contains("event.setUseItem("));
        assertTrue(!gate.contains("event.setNewSpeed(0.0f)"));
    }

    private static final Path ROOT = Path.of("src/main/java/com/pycoder/createtetrahandcraft");

    @Test
    void standaloneItemsCannotActAsAxesOrEnchantableTools() throws IOException {
        String actions = Files.readString(ROOT.resolve("mixin/HandMadeStandaloneToolActionMixin.java"));
        for (String method : java.util.List.of("getEnchantmentValue","canApplyAtEnchantingTable",
                "canPerformAction","isCorrectToolForDrops","getDestroySpeed","m_8102_"))
            assertTrue(actions.contains("\"" + method + "\""), method);
        String gate = Files.readString(ROOT.resolve("HandMadeStandaloneToolGate.java"));
        assertTrue(!gate.contains("setNewSpeed("));
        assertTrue(gate.contains("AnvilUpdateEvent"));
    }

    @Test
    void suppressesBothOriginalHudsAndPointerControls() throws IOException {
        String config = Files.readString(Path.of("src/main/resources/create_tetra_handcraft.mixins.json"));
        for (String mixin : java.util.List.of("StandaloneHudMixin","StandalonePointerMixin")) {
            assertTrue(config.contains(mixin));
            String source = Files.readString(ROOT.resolve("mixin/" + mixin + ".java"));
            assertTrue(source.contains("isDisabledStandaloneTool"));
            if (mixin.equals("StandaloneHudMixin")) {
                assertTrue(source.contains("HandSawHudRenderer") && source.contains("PointerHudRenderer"));
            } else {
                for(String handler : java.util.List.of("onMouseScroll","onClientTick","onInteraction"))
                    assertTrue(source.contains(handler));
            }
        }
    }
}