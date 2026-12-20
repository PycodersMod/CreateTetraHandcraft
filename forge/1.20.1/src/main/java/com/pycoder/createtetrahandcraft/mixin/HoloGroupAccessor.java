package com.pycoder.createtetrahandcraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@Mixin(value=HoloStatsGui.class, remap=false)
public interface HoloGroupAccessor {
    @Accessor("barGroup") GuiElement cth$group();
}
