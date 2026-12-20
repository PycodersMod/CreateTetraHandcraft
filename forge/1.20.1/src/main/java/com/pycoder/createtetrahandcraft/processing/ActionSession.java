package com.pycoder.createtetrahandcraft.processing;

import com.pycoder.createtetrahandcraft.item.*;
import com.pycoder.createtetrahandcraft.fluid.FluidSession;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.*;
import java.util.*;

/** Server-only, bound to one continuous use and one immutable recipe snapshot. */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="create_tetra_handcraft")
public final class ActionSession {
    private static final Map<Player,ActionSession> ACTIVE = new WeakHashMap<>();
    private final ItemStack input, original;
    private final RecipeCandidate candidate;
    private final ToolProfile profile;
    private double progress;
    private final InteractionHand hand;

    static InteractionHand other(InteractionHand hand) {
        return hand==InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public record Choice(InteractionHand hand, ToolProfile profile, List<RecipeCandidate> options) {}

    public static Choice choose(Player player) {
        Choice fallback=null;
        for (var hand : InteractionHand.values()) {
            var tool=player.getItemInHand(hand);
            if (!(tool.getItem() instanceof ProcessingTool item)) continue;
            var profile=ToolProfile.read(tool,player.level().isClientSide);
            boolean broken=item.isBroken(tool);
            var options=broken ? List.<RecipeCandidate>of() : RecipeResolver.candidates(player,profile,hand);
            var choice=new Choice(hand,profile,options);
            if (!options.isEmpty() || (!broken && FluidSession.available(player,profile,hand))) return choice;
            if (fallback==null || fallback.profile().head("infusion_gun").count()==0) fallback=choice;
        }
        return fallback;
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void routeBlock(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        var player=event.getEntity();
        if (event.getHand()!=InteractionHand.MAIN_HAND || player.isSpectator()
                || !(player.getOffhandItem().getItem() instanceof ProcessingTool)) return;
        var choice=choose(player);
        if (choice==null || choice.hand()!=InteractionHand.OFF_HAND) return;
        var result=start(player,choice.hand(),choice).getResult();
        if (result.consumesAction()) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void routeAir(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        var player=event.getEntity();
        if (event.getHand()!=InteractionHand.MAIN_HAND || player.isSpectator()
                || !(player.getOffhandItem().getItem() instanceof ProcessingTool)) return;
        var choice=choose(player);
        if (choice!=null && choice.hand()==InteractionHand.OFF_HAND && !choice.options().isEmpty()) {
            // Let vanilla send the offhand interaction instead of using the ingredient.
            event.setCancellationResult(net.minecraft.world.InteractionResult.PASS);
            event.setCanceled(true);
        }
    }

    private ActionSession(Player player, RecipeCandidate candidate, ToolProfile profile,InteractionHand hand) {
        this.hand=hand;
        this.input=player.getItemInHand(other(hand)).copy();
        this.original=player.getItemInHand(hand).copy();
        this.candidate=candidate;
        this.profile=profile;
    }

    public static InteractionResultHolder<ItemStack> start(Player player, InteractionHand hand) {
        return start(player,hand,choose(player));
    }

    private static InteractionResultHolder<ItemStack> start(Player player, InteractionHand hand, Choice choice) {
        var tool=player.getItemInHand(hand);
        if(choice==null || hand!=choice.hand() || !(tool.getItem() instanceof ProcessingTool item)
                || item.isBroken(tool)) return InteractionResultHolder.pass(tool);
        boolean client=player.level().isClientSide;
        var profile=choice.profile();
        var options=choice.options();
        if(!client) cancel(player);
        if(options.isEmpty()) return FluidSession.begin(player,profile,hand)
                ? InteractionResultHolder.consume(tool) : InteractionResultHolder.pass(tool);
        if(player.isShiftKeyDown() && options.size()>1) {
            if(!client) RecipeResolver.cycle(tool,options);
            return InteractionResultHolder.sidedSuccess(tool,client);
        }
        var candidate=options.get(RecipeResolver.selected(tool,options));
        if(!client) ACTIVE.put(player,new ActionSession(player,candidate,profile,hand));
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(tool);
    }

    public static void cancel(Player player) { ACTIVE.remove(player); FluidSession.cancel(player); }

    public static void tick(Player player,ItemStack stack) {
        if(player.level().isClientSide) return;
        if(FluidSession.tick(player,stack)) return;
        var session=ACTIVE.get(player);
        if(session==null || session.advance(player,stack)) {
            cancel(player);
            player.stopUsingItem();
        }
    }

    private boolean advance(Player player, ItemStack stack) {
        var held=player.getItemInHand(other(hand));
        if(!ItemStack.matches(input,held) || !ItemStack.matches(original,stack)
                || !(stack.getItem() instanceof ProcessingTool item) || item.isBroken(stack)
                || player.getItemInHand(hand)!=stack || player.getUsedItemHand()!=hand) return true;
        double speed=profile.speed(player,candidate.head());
        if(speed<=0) return true;
        progress+=speed;
        if(progress+1e-8<candidate.normalTicks()) return false;
        var current=ToolProfile.read(stack,false);
        if(!profile.equals(current)) return true;
        var options=RecipeResolver.candidates(player,current,hand);
        if(options.isEmpty()) return true;
        var selected=options.get(RecipeResolver.selected(stack,options));
        if(!candidate.sameTarget(selected)) return true;
        int limit=current.head(candidate.head()).parallel();
        int remaining=player.getAbilities().instabuild ? limit : stack.getMaxDamage()-stack.getDamageValue();
        if(selected.pos()!=null) {
            WorldProcessing.commit(player,stack,item,selected,Math.min(limit,remaining),hand);
            return true;
        }
        int batch=BatchPlanner.count(limit,held.getCount(),remaining);
        List<ItemStack> outputs=new ArrayList<>();
        for(int i=0;i<batch && !item.isBroken(stack);i++) {
            var results=selected.roll(player.level(),held);
            held.shrink(1);
            item.completedRecipe(player,stack);
            for(var result:results) if(!result.isEmpty()) outputs.add(result.copy());
        }
        for(var result:outputs) player.getInventory().placeItemBackInInventory(result);
        if(batch>0) player.level().playSound(null,player.blockPosition(),
                candidate.head().equals("hand_saw") ? SoundEvents.WOOD_BREAK : SoundEvents.GRINDSTONE_USE,
                SoundSource.PLAYERS,1,1);
        return true;
    }
}