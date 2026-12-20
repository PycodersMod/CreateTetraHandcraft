package com.pycoder.createtetrahandcraft.fluid;

import com.alben.createhandmade.item.InfusionGunItem;
import com.pycoder.createtetrahandcraft.item.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.*;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.IFluidHandler;
import java.util.*;

public final class FluidSession {
    private static final Map<Player,FluidSession> ACTIVE=new WeakHashMap<>();
    private final BlockHitResult target;
    private final boolean source;
    private int transferred;
    private final boolean output;
    private double progress;

    private FluidSession(BlockHitResult hit, boolean source, boolean output) {
        this.target=hit;
        this.source=source;
        this.output=output;
    }

    private static BlockHitResult hit(Player p) {
        var hit=p.pick(p.getBlockReach(),1,true);
        return hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK ? block:null;
    }

    public static boolean available(Player p,ToolProfile profile,InteractionHand hand) {
        if(profile.head("infusion_gun").capacity()==0) return false;
        var hit=hit(p);
        if(hit==null) return false;
        var level=p.level();
        var pos=hit.getBlockPos();
        if(!level.mayInteract(p,pos)) return false;
        boolean source=level.getBlockState(pos).getBlock() instanceof LiquidBlock && level.getFluidState(pos).isSource();
        var tank=new UniversalTank(p.getItemInHand(hand),profile);
        if(source && !p.isShiftKeyDown()) {
            var bucket=new FluidStack(level.getFluidState(pos).getType(),1000);
            return tank.fill(bucket,IFluidHandler.FluidAction.SIMULATE)==1000;
        }
        var handler=InfusionGunItem.getFluidHandler(level,pos);
        if(!source && handler!=null)
            return !(p.isShiftKeyDown() ? FluidUtil.tryFluidTransfer(handler,tank,1,false)
                    : FluidUtil.tryFluidTransfer(tank,handler,1,false)).isEmpty();
        return p.isShiftKeyDown() && tank.getFluidAmount()>=1000;
    }

    public static boolean begin(Player p,ToolProfile profile,InteractionHand hand) {
        if(!available(p,profile,hand)) return false;
        var hit=hit(p);
        if(hit==null) return false;
        var level=p.level();
        var pos=hit.getBlockPos();
        boolean source=level.getBlockState(pos).getBlock() instanceof LiquidBlock && level.getFluidState(pos).isSource();
        if(!level.isClientSide) ACTIVE.put(p,new FluidSession(hit,source,p.isShiftKeyDown()));
        p.startUsingItem(hand);
        return true;
    }

    public static boolean tick(Player p,ItemStack stack) {
        var session=ACTIVE.get(p);
        if(session==null) return false;
        if(!session.advance(p,stack)) {
            ACTIVE.remove(p);
            p.stopUsingItem();
        }
        return true;
    }

    public static void cancel(Player p) { ACTIVE.remove(p); }

    private boolean advance(Player p,ItemStack stack) {
        var current=hit(p);
        var pos=target.getBlockPos();
        var level=p.level();
        if(current==null || !pos.equals(current.getBlockPos()) || !level.mayInteract(p,pos)
                || !(stack.getItem() instanceof ProcessingTool tool) || tool.isBroken(stack)) return false;
        var profile=ToolProfile.read(stack,false);
        var tank=new UniversalTank(stack,profile);
        var handler=InfusionGunItem.getFluidHandler(level,pos);
        int rate=TransferMath.rate(profile.balance().value(output?"output_mb":"intake_mb"),
                profile.speed(p,"infusion_gun"));
        if(rate<=0) return false;
        if(handler!=null && !source) {
            FluidStack moved=output ? FluidUtil.tryFluidTransfer(handler,tank,rate,true)
                    : FluidUtil.tryFluidTransfer(tank,handler,rate,true);
            if(moved.isEmpty()) return false;
            tank.commit();
            if(transferred==0 && !p.getAbilities().instabuild) tool.applyDamage(1,stack,p);
            transferred+=moved.getAmount();
            return true;
        }
        progress+=rate;
        if(progress<1000) return true;
        if(source && !output) {
            var state=level.getBlockState(pos);
            if(!(state.getBlock() instanceof LiquidBlock liquid) || !state.getFluidState().isSource()) return false;
            var bucket=new FluidStack(state.getFluidState().getType(),1000);
            if(tank.fill(bucket,IFluidHandler.FluidAction.SIMULATE)!=1000 ||
                    liquid.pickupBlock(level,pos,state).isEmpty()) return false;
            tank.fill(bucket,IFluidHandler.FluidAction.EXECUTE);
        } else {
            BlockPos to=pos.relative(target.getDirection());
            if(!output || !level.mayInteract(p,to) || tank.getFluidAmount()<1000 ||
                    !FluidUtil.tryPlaceFluid(p,level,p.getUsedItemHand(),to,tank,tank.getFluid().copy())) return false;
        }
        tank.commit();
        if(!p.getAbilities().instabuild) tool.applyDamage(1,stack,p);
        return false;
    }
}