package com.pycoder.createtetrahandcraft.client;

import com.pycoder.createtetrahandcraft.item.ToolProfile;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import se.mickelus.mutil.gui.*;
import se.mickelus.tetra.gui.stats.GuiStats;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.*;

public final class UniversalBars extends GuiStatBar {
    private record Value(String type) implements IStatGetter {
        public double getValue(Player p, ItemStack s) {
            var profile = ToolProfile.read(s, true);
            return type == null ? profile.effectiveBase(p) : profile.head(type).efficiency();
        }
        public double getValue(Player p, ItemStack s, String slot) { return getValue(p,s); }
        public double getValue(Player p, ItemStack s, String slot, String improvement) { return getValue(p,s); }
    }

    private UniversalBars(String type, String key) {
        super(0,0,55,type == null ? key : null,0,type == null ? 32 : 8,false,new Value(type),
                LabelGetterBasic.decimalLabel,(p,s)->I18n.get(key));
        if (type == null) labelString.setString(I18n.get(key));
        else {
            labelString.setVisible(false);
            addChild(new GuiTexture(0,-4,16,16,ToolProfile.ORDER.indexOf(type)*16,0,
                new ResourceLocation("create_tetra_handcraft","textures/gui/cth_head_glyphs.png")));
        }
    }

    public static void populate(GuiElement group, Player p, ItemStack s, ItemStack preview, String slot, String imp) {
        group.clearChildren();
        var bars = new java.util.ArrayList<GuiStatBar>();
        bars.add(new UniversalBars(null,"tetra.improvement.cth_hone/efficiency.name"));
        var before = ToolProfile.read(s,true);
        var after = ToolProfile.read(preview,true);
        for (String type : ToolProfile.ORDER)
            if (before.heads().containsKey(type) || after.heads().containsKey(type))
                bars.add(new UniversalBars(type,"tetra.module.universal/"+type+".name"));
        bars.add(GuiStats.durability);
        for (var bar : bars) {
            bar.update(p,s,preview,slot,imp);
            group.addChild(bar);
        }
    }
}
