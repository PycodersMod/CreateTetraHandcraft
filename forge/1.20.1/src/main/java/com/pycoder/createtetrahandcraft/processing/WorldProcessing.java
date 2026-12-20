package com.pycoder.createtetrahandcraft.processing;

import com.alben.createhandmade.Config;
import com.pycoder.createtetrahandcraft.fluid.*;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import com.alben.createhandmade.bellows.BellowsMediaRegistry;
import com.alben.createhandmade.item.*;
import com.alben.createhandmade.recipe.*;
import com.alben.createhandmade.recipe.type.HandMadeToolRecipe;
import com.pycoder.createtetrahandcraft.item.*;
import com.pycoder.createtetrahandcraft.mixin.*;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.processing.basin.*;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.recipe.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.phys.BlockHitResult;
import java.util.*;

public final class WorldProcessing {
    private static final Object COMPACTING=new Object(), MIXING=new Object();
    private WorldProcessing() {}

    static void find(Player p,ToolProfile profile,Map<String,RecipeCandidate> options,net.minecraft.world.InteractionHand hand) {
        if(!(p.pick(p.getBlockReach(),1,false) instanceof BlockHitResult hit)
                || hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        var pos=hit.getBlockPos();
        var level=p.level();
        if(!level.mayInteract(p,pos)) return;
        var config=Config.INSTANCE;
        if(level.getBlockEntity(pos) instanceof BasinBlockEntity basin && !basin.isEmpty()) {
            if(profile.head("stirring_staff").count()>0) {
                int ticks=config.stirringStaffWindupTicks.get()+config.stirringStaffProcessingTicks.get();
                for(Recipe<?> r:level.getRecipeManager().getAllRecipesFor(HandMadeRecipeTypes.TOOL_RECIPE.get()))
                    if(r instanceof HandMadeToolRecipeLike tool && tool.getTool()==ToolType.STIRRING_STAFF
                            && BasinRecipe.match(basin,r))
                        add(options,new RecipeCandidate("stirring_staff",r,ticks,pos,ItemStack.EMPTY,null));
                for(var r:RecipeFinder.get(MIXING,level,StirInvoker::cth$matches))
                    if(BasinRecipe.match(basin,r) && !HandMadeRecipePool.applyFilter(
                            ToolType.STIRRING_STAFF,level,List.of(r)).isEmpty())
                        add(options,new RecipeCandidate("stirring_staff",r,ticks,pos,ItemStack.EMPTY,null));
            }
            if(profile.head("press_hammer").count()>0) {
                for(Recipe<?> r:level.getRecipeManager().getAllRecipesFor(HandMadeRecipeTypes.TOOL_RECIPE.get()))
                    if(r instanceof HandMadeToolRecipe tool && tool.getTool()==ToolType.PRESS_HAMMER_BASIN
                            && BasinRecipe.match(basin,r)) press(options,pos,ItemStack.EMPTY,r);
                for(var r:RecipeFinder.get(COMPACTING,level,PressInvoker::cth$matches))
                    if(BasinRecipe.match(basin,r) && !HandMadeRecipePool.applyFilter(
                            ToolType.PRESS_HAMMER_BASIN,level,List.of(r)).isEmpty())
                        press(options,pos,ItemStack.EMPTY,r);
            }
            return;
        }
        var belt=BlockEntityBehaviour.get(level,pos,TransportedItemStackHandlerBehaviour.TYPE);
        if(belt==null) return;
        var off=p.getItemInHand(ActionSession.other(hand));
        var tank=new UniversalTank(p.getItemInHand(hand),profile);
        belt.handleProcessingOnAllItems(t->{
            var input=t.stack.copy();
            if(input.isEmpty()) return TransportedResult.doNothing();
            if(profile.head("press_hammer").count()>0) {
                var r=PressHammerItem.findPressingRecipe(level,input);
                if(r!=null) press(options,pos,input,r);
            }
            if(profile.head("pointer").count()>0 && !off.isEmpty()) {
                var r=PointerItemInvoker.createTetraHandcraft$findRecipe(level,input,off);
                if(r!=null && PointerItemInvoker.createTetraHandcraft$isApplicationRecipe(r))
                    add(options,new RecipeCandidate("pointer",r,1,pos,input,null));
            }
            var fill=Infusion.find(level,input.copyWithCount(1),tank.getFluid());
            if(fill!=null) add(options,new RecipeCandidate("infusion_gun",fill.recipe(),
                    BatchPlanner.ticks(fill.amount(),profile.balance().value("output_mb")),pos,input,null));
            if(profile.head("bellows").count()>0) {
                var fan=BellowsMediaRegistry.resolve(off);
                if(fan!=null && fan.canProcess(input.copyWithCount(1),level))
                    add(options,new RecipeCandidate("bellows",null,config.bellowsChargeTicks.get(),pos,input,fan));
            }
            return TransportedResult.doNothing();
        });
    }

    private static void press(Map<String,RecipeCandidate> options,BlockPos pos,ItemStack input,Recipe<?> r) {
        add(options,new RecipeCandidate("press_hammer",r,Config.INSTANCE.pressHammerChargeTicks.get(),pos,input,null));
    }

    private static void add(Map<String,RecipeCandidate> options,RecipeCandidate c) {
        options.putIfAbsent(c.key(),c);
    }

    static void commit(Player player,ItemStack stack,ProcessingTool item,RecipeCandidate c,int limit,net.minecraft.world.InteractionHand hand) {
        var level=player.level();
        if(level.getBlockEntity(c.pos()) instanceof BasinBlockEntity basin) {
            BatchPlanner.repeat(limit,()->{
                if(item.isBroken(stack) || !BasinRecipe.match(basin,c.recipe()) ||
                        !BasinRecipe.apply(basin,c.recipe())) return false;
                basin.notifyChangeOfContents();
                item.completedRecipe(player,stack);
                return true;
            });
            return;
        }
        var belt=BlockEntityBehaviour.get(level,c.pos(),TransportedItemStackHandlerBehaviour.TYPE);
        if(belt==null) return;
        int[] left={limit};
        belt.handleProcessingOnAllItems(t->{
            if(left[0]<=0 || !ItemStack.isSameItemSameTags(t.stack,c.input())) return TransportedResult.doNothing();
            List<TransportedItemStack> outputs=new ArrayList<>();
            int done=BatchPlanner.repeat(Math.min(t.stack.getCount(),left[0]),()->{
                if(item.isBroken(stack)) return false;
                var input=t.stack.copyWithCount(1);
                var held=player.getItemInHand(ActionSession.other(hand));
                List<ItemStack> results;
                if(c.head().equals("infusion_gun")) {
                    var tank=new UniversalTank(stack,ToolProfile.read(stack,false));
                    var fill=Infusion.find(level,input,tank.getFluid());
                    if(fill==null) return false;
                    if(fill.recipe()==null) {
                        var result=GenericItemFilling.fillItem(level,fill.amount(),input,tank.getFluid().copy());
                        if(result.isEmpty()) return false;
                        results=List.of(result);
                    } else results=c.roll(level,input);
                    tank.drain(fill.amount(),FluidAction.EXECUTE);
                    tank.commit();
                    item.consumedFluid(player,stack,fill.amount());
                } else if(c.fan()!=null) {
                    if(!c.fan().canProcess(input,level)) return false;
                    results=c.fan().process(input,level);
                    if(results==null) return false;
                } else if(c.head().equals("pointer")) {
                    if(held.isEmpty()) return false;
                    var r=PointerItemInvoker.createTetraHandcraft$findRecipe(level,input,held);
                    if(r==null || !r.getId().equals(c.recipe().getId())) return false;
                    results=RecipeApplier.applyRecipeOn(level,input,r,true);
                    PointerItemInvoker.cth$consume(player,held,r);
                } else results=c.roll(level,input);
                for(var result:results) if(!result.isEmpty()) {
                    var output=t.copy();
                    output.stack=result.copy();
                    outputs.add(output);
                }
                item.completedRecipe(player,stack);
                return true;
            });
            if(done==0) return TransportedResult.doNothing();
            left[0]-=done;
            var remainder=t.copy();
            remainder.stack=t.stack.copyWithCount(t.stack.getCount()-done);
            if(!remainder.stack.isEmpty()) {
                if(level.getBlockEntity(c.pos()) instanceof com.simibubi.create.content.logistics.depot.DepotBlockEntity)
                    return TransportedResult.convertToAndLeaveHeld(outputs,remainder);
                outputs.add(remainder);
            }
            return outputs.isEmpty()?TransportedResult.removeItem():TransportedResult.convertTo(outputs);
        });
    }
}
