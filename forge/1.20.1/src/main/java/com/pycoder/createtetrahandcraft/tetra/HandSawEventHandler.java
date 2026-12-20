package com.pycoder.createtetrahandcraft.tetra;

import com.alben.createhandmade.Config;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.saw.TreeCutter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import com.pycoder.createtetrahandcraft.item.ProcessingTool;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Adapts Hand Made's shift-to-fell behavior to Tetra hand-saw heads. */
public final class HandSawEventHandler {
    private static final int FELL_SOUND_INTERVAL = 4;
    private static final Map<UUID, BlockPos> FELL_PENDING = new HashMap<>();

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        if (!isTetraHandSaw(sawFor(player))) return;

        Level level = event.getLevel();
        if (level.isClientSide || !Config.INSTANCE.enableTreeFelling.get() || !player.isShiftKeyDown()) {
            if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.ABORT) {
                FELL_PENDING.remove(player.getUUID());
            }
            return;
        }

        BlockPos pos = event.getPos();
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
                && SawBlockEntity.isSawable(level.getBlockState(pos))) {
            FELL_PENDING.put(player.getUUID(), pos.immutable());
        } else if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.ABORT) {
            FELL_PENDING.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        FELL_PENDING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FELL_PENDING.isEmpty()) return;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        boolean playSound = server.getTickCount() % FELL_SOUND_INTERVAL == 0;

        Iterator<Map.Entry<UUID, BlockPos>> iterator = FELL_PENDING.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, BlockPos> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || !player.isShiftKeyDown() || !isTetraHandSaw(sawFor(player))) {
                iterator.remove();
                continue;
            }
            if (playSound) {
                player.level().playSound(null, entry.getValue(), SoundEvents.UI_STONECUTTER_TAKE_RESULT,
                        SoundSource.PLAYERS, 1.0f,
                        0.7f + player.level().random.nextFloat() * 0.2f);
            }
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (!isTetraHandSaw(sawFor(player)) || !player.isShiftKeyDown()
                || !Config.INSTANCE.enableTreeFelling.get()) return;

        Level level = player.level();
        if (!(level instanceof ServerLevel serverLevel)) return;

        BlockPos pos = event.getPos();
        BlockState brokenState = event.getState();
        if (!SawBlockEntity.isSawable(brokenState)) return;

        BlockPos pending = FELL_PENDING.get(player.getUUID());
        if (pending == null || !pending.equals(pos)) return;

        FELL_PENDING.remove(player.getUUID());
        ItemStack saw = sawFor(player);
        BlockPos immutablePos = pos.immutable();
        serverLevel.getServer().execute(() -> fellTreeFromBroken(serverLevel, player, saw, immutablePos, brokenState));
    }

    private static void fellTreeFromBroken(ServerLevel level, Player player, ItemStack saw,
                                           BlockPos pos, BlockState brokenState) {
        if (!Config.INSTANCE.enableTreeFelling.get() || !SawBlockEntity.isSawable(brokenState)) return;
        if (pos.distSqr(player.blockPosition()) > 64L * 64L) return;

        TreeCutter.Tree tree = TreeCutter.findTree(level, pos, brokenState);
        if (tree == TreeCutter.NO_TREE) return;

        tree.destroyBlocks(level, saw, player, (dropPos, dropStack) -> {
            if (!dropStack.isEmpty()) Block.popResource(level, dropPos, dropStack);
        });
        level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    private static ItemStack sawFor(Player player) {
        return isTetraHandSaw(player.getMainHandItem()) ? player.getMainHandItem() : player.getOffhandItem();
    }

    private static boolean isTetraHandSaw(ItemStack stack) {
        return stack.getItem() instanceof ProcessingTool item && !item.isBroken(stack)
                && com.pycoder.createtetrahandcraft.item.ToolProfile.read(stack,false).head("hand_saw").count()>0;
    }
}
