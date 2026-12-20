package com.pycoder.createtetrahandcraft.item;

import com.pycoder.createtetrahandcraft.UniversalStats;
import com.pycoder.createtetrahandcraft.data.*;
import com.pycoder.createtetrahandcraft.tetra.UniversalSlots;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import se.mickelus.tetra.module.ItemModuleMajor;
import java.util.*;

/** Read the actual installed modules each time a session starts or changes. */
public record ToolProfile(double base, Map<String,UniversalStats> heads, ToolBalance balance) {
    public static final List<String> ORDER=List.of("press_hammer","mortar","crusher_mortar",
            "stirring_staff","pointer","hand_saw","bellows","infusion_gun");
    private static final UniversalStats NONE=new UniversalStats(0,0,0,false);

    public UniversalStats head(String id) { return heads.getOrDefault(id,NONE); }

    public double effectiveBase(LivingEntity actor) {
        var haste=actor.getEffect(MobEffects.DIG_SPEED);
        return haste==null ? base : base*(1+0.2*(haste.getAmplifier()+1));
    }

    public double speed(LivingEntity actor,String id) {
        return effectiveBase(actor)*head(id).efficiency()/balance.value("reference_speed");
    }

    public static ToolProfile read(ItemStack stack, boolean client) {
        if (stack.getItem() instanceof BasicToolItem)
            stack=se.mickelus.tetra.module.ItemUpgradeRegistry.instance.getReplacement(stack);
        var cfg=BalanceSync.get(client);
        var tag=stack.getTag();
        if(!(stack.getItem() instanceof UniversalToolItem item) || tag==null)
            return new ToolProfile(0,Map.of(),cfg);
        var socket=tag.getString("universal/socket_material");
        boolean precision=socket.equals("cth_precision");
        double base=switch(socket) {
            case "cth_socket/socket_diamond" -> cfg.value("socket_diamond");
            case "cth_socket/socket_pristine_diamond" -> cfg.value("socket_pristine_diamond");
            default -> 0;
        };
        Map<String,UniversalStats> heads=new LinkedHashMap<>();
        for(var slot:UniversalSlots.ALL) {
            String module=tag.getString(slot.key());
            String variant=tag.getString(module+"_material");
            int split=variant.indexOf('/');
            if (!variant.startsWith("cth_") || split<=4) continue;
            String type=variant.substring(4,split);
            String material=variant.substring(split+1);
            var props=cfg.material(material,type);
            if(!(item.getModuleFromSlot(stack,slot.key()) instanceof ItemModuleMajor major)) continue;
            int hone=Math.max(0,major.getImprovementLevel(stack,"cth_hone/efficiency"));
            if(type.equals("handle")) {
                base+=props.base()+hone*cfg.value("handle_hone");
                for(var imp:major.getImprovements(stack)) {
                    if(imp.key.startsWith("basic_handle/wrap/")) {
                        base+=cfg.value(switch(imp.key.substring(imp.key.lastIndexOf('/')+1)) {
                            case "dragon_sinew","phantom_membrane" -> "wrap_high";
                            case "leather","hide" -> "wrap_medium";
                            default -> "wrap_low";
                        });
                    }
                }
            } else if(type.equals("butt")) {
                base+=props.bonus()+hone*cfg.value("butt_hone");
            } else if(ORDER.contains(type)) {
                var prev=heads.getOrDefault(type,NONE);
                int volume=type.equals("infusion_gun") ? props.capacity() : 0;
                heads.put(type,new UniversalStats(prev.count()+1,
                        prev.bonus()+props.bonus()+hone*cfg.value("head_hone"),
                        prev.volume()+volume,precision));
            }
        }
        int level=stack.getEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY);
        if(level>0 && base>1) base+=level*level+1;
        return new ToolProfile(base,Collections.unmodifiableMap(heads),cfg);
    }
}