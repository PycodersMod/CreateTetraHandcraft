package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.client.HandSawHudRenderer;
import com.pycoder.createtetrahandcraft.HandMadeStandaloneToolPolicy;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGuiEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HandSawHudRenderer.class, com.alben.createhandmade.compat.tlm.PointerHudRenderer.class},remap=false)
public abstract class StandaloneHudMixin {
    @Inject(method="onRenderGui",at=@At("HEAD"),cancellable=true)
    private static void cth$hideMaterialChoices(RenderGuiEvent.Post event, CallbackInfo ci) {
        var player=Minecraft.getInstance().player;
        if(player!=null && HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(player.getMainHandItem()))
            ci.cancel();
    }
}