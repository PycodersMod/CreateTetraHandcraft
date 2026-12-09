package com.pycoder.createtetrahandcraft;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import com.pycoder.createtetrahandcraft.tetra.PressHammerBlockInteractionHandler;
import com.pycoder.createtetrahandcraft.tetra.StirringStaffAttackWearHandler;
import com.pycoder.createtetrahandcraft.tetra.StirringStaffBlockInteractionHandler;
import com.pycoder.createtetrahandcraft.tetra.SweatWetnessHandler;
import com.pycoder.createtetrahandcraft.tetra.StickySleepHandler;
import com.pycoder.createtetrahandcraft.tetra.PointerDepotInteractionHandler;
import com.pycoder.createtetrahandcraft.tetra.BellowsBlockInteractionHandler;
import com.pycoder.createtetrahandcraft.tetra.InfusionGunBlockInteractionHandler;
import com.pycoder.createtetrahandcraft.tetra.HandSawEventHandler;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** Minimal Forge entry point. Mod ID and Java package remain provisional pending U21. */
@Mod(CreateTetraHandcraftMod.MOD_ID)
public final class CreateTetraHandcraftMod {
    public static final String MOD_ID = "create_tetra_handcraft";

    public CreateTetraHandcraftMod() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEffects.register(modBus);
        modBus.addListener(this::removeStandaloneToolsFromCreativeTabs);
        MinecraftForge.EVENT_BUS.register(new PressHammerBlockInteractionHandler());
        MinecraftForge.EVENT_BUS.register(new StirringStaffAttackWearHandler());
        MinecraftForge.EVENT_BUS.register(new StirringStaffBlockInteractionHandler());
        MinecraftForge.EVENT_BUS.register(new SweatWetnessHandler());
        MinecraftForge.EVENT_BUS.register(new StickySleepHandler());
        MinecraftForge.EVENT_BUS.register(new PointerDepotInteractionHandler());
        MinecraftForge.EVENT_BUS.register(new BellowsBlockInteractionHandler());
        MinecraftForge.EVENT_BUS.register(new InfusionGunBlockInteractionHandler());
        MinecraftForge.EVENT_BUS.register(new HandSawEventHandler());
        MinecraftForge.EVENT_BUS.register(new HandMadeStandaloneToolGate());
    }

    private void removeStandaloneToolsFromCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        var entries = event.getEntries();
        List<ItemStack> hidden = new ArrayList<>();
        for (var entry : entries) {
            if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(entry.getKey())) {
                hidden.add(entry.getKey());
            }
        }
        hidden.forEach(entries::remove);
    }
}
