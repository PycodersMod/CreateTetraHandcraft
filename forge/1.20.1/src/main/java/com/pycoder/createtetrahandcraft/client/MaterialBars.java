package com.pycoder.createtetrahandcraft.client;

import com.pycoder.createtetrahandcraft.data.BalanceSync;
import com.pycoder.createtetrahandcraft.item.ToolProfile;
import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import java.util.function.ToDoubleFunction;

/** Compare the selected slot only, independent of the other default heads. */
public final class MaterialBars {
    private record Part(String type, int integrity, int durability, double efficiency, int capacity) {
        static Part read(ItemStack stack, String slot) {
            if (!(stack.getItem() instanceof UniversalToolItem tool) || !stack.hasTag()) return null;
            var module = tool.getModuleFromSlot(stack, slot);
            if (module == null) return null;
            var tag = stack.getTag();
            String key = tag.getString(tag.getString(slot) + "_material");
            int split = key.indexOf('/');
            if (!key.startsWith("cth_") || split <= 4) return null;
            String type = key.substring(4, split);
            var material = BalanceSync.get(true).material(key.substring(split + 1), type);
            double efficiency;
            if (ToolProfile.ORDER.contains(type)) efficiency = 1 + material.bonus();
            else if (type.equals("handle")) efficiency = material.base();
            else if (type.equals("butt")) efficiency = material.bonus();
            else return null;
            return new Part(type, module.getIntegrityGain(stack) - Math.abs(module.getIntegrityCost(stack)),
                    module.getDurability(stack), efficiency, material.capacity());
        }
    }

    private record Value(String slot, ToDoubleFunction<Part> getter) implements IStatGetter {
        public double getValue(Player p, ItemStack stack) {
            var part = Part.read(stack, slot);
            return part == null ? 0 : getter.applyAsDouble(part);
        }
        public double getValue(Player p, ItemStack s, String key) { return getValue(p,s); }
        public double getValue(Player p, ItemStack s, String key, String imp) { return getValue(p,s); }
    }

    public static boolean populate(GuiElement group, Player player, ItemStack before, ItemStack after, String slot) {
        var part = Part.read(after, slot);
        if (part == null) return false;
        group.clearChildren();
        boolean head = ToolProfile.ORDER.contains(part.type());
        var bars = new java.util.ArrayList<GuiStatBar>();
        bars.add(bar(slot, "cth.integrity", part.integrity() < 0 ? -8 : 0, part.integrity() < 0 ? 0 : 80, Part::integrity, false));
        bars.add(bar(slot, "cth.durability", 0, 1600, Part::durability, false));
        bars.add(bar(slot, head ? "cth.head" : "cth.base", 0, head ? 2 : 16, Part::efficiency, true));
        if (part.type().equals("infusion_gun"))
            bars.add(bar(slot, "cth.volume", 0, 4000, Part::capacity, false));
        for (var bar : bars) {
            bar.update(player, before, after, slot, null);
            group.addChild(bar);
        }
        return true;
    }

    private static GuiStatBar bar(String slot, String key, int min, int max, ToDoubleFunction<Part> read, boolean decimal) {
        return new GuiStatBar(0, 0, 59, key, min, max, false, new Value(slot,read),
                decimal ? LabelGetterBasic.decimalLabel : LabelGetterBasic.integerLabel, (p,s) -> I18n.get(key));
    }
}
