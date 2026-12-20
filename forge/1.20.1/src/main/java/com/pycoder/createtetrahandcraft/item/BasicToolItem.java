package com.pycoder.createtetrahandcraft.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import com.pycoder.createtetrahandcraft.processing.ActionSession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Item;
import se.mickelus.tetra.module.ItemUpgradeRegistry;

public final class BasicToolItem extends Item implements ProcessingTool {
    public BasicToolItem() { super(new Properties().durability(1129)); }

    @Override public int getEnchantmentValue() { return 14; }
    // Vanilla item predicates may query durability while matching the replacement itself.
    private static final ThreadLocal<Boolean> RESOLVING = new ThreadLocal<>();

    @Override public int getMaxDamage(ItemStack stack) {
        if (ItemUpgradeRegistry.instance == null || RESOLVING.get()!=null) return super.getMaxDamage(stack);
        RESOLVING.set(true);
        try {
            var preview = ItemUpgradeRegistry.instance.getReplacement(stack);
            int max = preview.getItem() instanceof UniversalToolItem ? preview.getMaxDamage() : 0;
            return max>0 ? max : super.getMaxDamage(stack);
        } finally {
            RESOLVING.remove();
        }
    }
    public boolean isBroken(ItemStack stack) { return stack.getDamageValue() >= stack.getMaxDamage(); }
    public void applyDamage(int amount, ItemStack stack, LivingEntity actor) {
        if (actor instanceof net.minecraft.server.level.ServerPlayer player && !player.getAbilities().instabuild)
            stack.hurt(amount,player.getRandom(),player);
    }
    public void completedRecipe(Player player, ItemStack stack) { applyDamage(1,stack,player); }
    public void consumedFluid(Player player, ItemStack stack, int amount) {}

    @Override public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment == Enchantments.BLOCK_EFFICIENCY || enchantment == Enchantments.UNBREAKING
                || enchantment == Enchantments.MENDING;
    }

    @Override public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(book)
                .keySet().stream().anyMatch(e -> canApplyAtEnchantingTable(stack,e));
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(com.pycoder.createtetrahandcraft.client.ToolRenderer.EXTENSIONS);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ActionSession.start(player,hand);
    }

    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BRUSH; }
    @Override public int getUseDuration(ItemStack stack) { return 72000; }

    @Override public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if(entity instanceof Player player) ActionSession.tick(player,stack);
    }

    @Override public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if(!level.isClientSide && entity instanceof Player player) ActionSession.cancel(player);
    }
    @Override public net.minecraft.world.InteractionResult onItemUseFirst(ItemStack stack,
            net.minecraft.world.item.context.UseOnContext context) {
        var player=context.getPlayer();
        if(player==null) return net.minecraft.world.InteractionResult.PASS;
        return ActionSession.start(player,context.getHand()).getResult();
    }
}
