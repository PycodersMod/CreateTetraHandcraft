package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.compat.tlm.PointerModeHandler;
import com.pycoder.createtetrahandcraft.HandMadeStandaloneToolPolicy;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skip Hand Made's optional maid controls without cancelling the Forge input event. */
@Mixin(value = PointerModeHandler.class, remap = false)
public abstract class StandalonePointerMixin {
    @Inject(method = {"onMouseScroll", "onClientTick", "onInteraction"},
            at = @At("HEAD"), cancellable = true, require = 3)
    private static void cth$skipPointerControls(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player != null && HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(player.getMainHandItem()))
            ci.cancel();
    }
}