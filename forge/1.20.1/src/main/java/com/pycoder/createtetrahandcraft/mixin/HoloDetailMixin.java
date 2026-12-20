package com.pycoder.createtetrahandcraft.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloVariantDetailGui;
import se.mickelus.tetra.module.schematic.OutcomePreview;

import com.pycoder.createtetrahandcraft.client.MaterialBars;
import net.minecraft.client.Minecraft;

@Mixin(value=HoloVariantDetailGui.class, remap=false)
public abstract class HoloDetailMixin {
    @Shadow @Final private HoloStatsGui stats;
    @Shadow private String slot;

    @Inject(method="updateStats", at=@At("HEAD"), cancellable=true)
    private void cth$details(OutcomePreview current, OutcomePreview preview, CallbackInfo ci) {
        var selected = preview == null ? current : preview;
        if (selected == null || slot == null || !slot.startsWith("universal/")
                || !(selected.itemStack.getItem() instanceof UniversalToolItem)) return;
        var before = current == null ? selected.itemStack : current.itemStack;
        if (MaterialBars.populate(((HoloGroupAccessor)stats).cth$group(), Minecraft.getInstance().player,
                before, selected.itemStack, slot)) {
            stats.setVisible(true);
            stats.realignBars();
            ci.cancel();
        }
    }
}
