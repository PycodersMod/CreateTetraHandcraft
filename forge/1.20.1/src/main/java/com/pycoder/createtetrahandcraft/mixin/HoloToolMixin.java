package com.pycoder.createtetrahandcraft.mixin;

import com.pycoder.createtetrahandcraft.client.ToolCatalog;
import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereEntryData;

@Mixin(value = HolosphereEntryData.class, remap = false)
public abstract class HoloToolMixin {
    @Inject(method = "getDefaultStack", at = @At("RETURN"), cancellable = true)
    private void cth$showInstalledHeads(CallbackInfoReturnable<ItemStack> cir) {
        if (cir.getReturnValue().getItem() instanceof UniversalToolItem)
            cir.setReturnValue(se.mickelus.tetra.module.ItemUpgradeRegistry.instance.getReplacement(ToolCatalog.output("universal_tool")));
    }
}
