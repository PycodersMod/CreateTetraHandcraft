package com.pycoder.createtetrahandcraft.item;

import com.pycoder.createtetrahandcraft.tetra.UniversalSlots;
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
import com.pycoder.createtetrahandcraft.data.BalanceSync;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.ItemModule;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import se.mickelus.tetra.ConfigHandler;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.ItemModularHandheld;
import se.mickelus.tetra.module.SchematicRegistry;
import se.mickelus.tetra.module.schematic.RepairSchematic;

public final class UniversalToolItem extends ItemModularHandheld implements ProcessingTool {
    private static final GuiModuleOffsets MAJOR = new GuiModuleOffsets(UniversalSlots.offsets(true));
    private static final GuiModuleOffsets MINOR = new GuiModuleOffsets(UniversalSlots.offsets(false));

    public UniversalToolItem(String repairKey) {
        super(new Properties().stacksTo(1));
        majorModuleKeys = UniversalSlots.keys(true);
        minorModuleKeys = UniversalSlots.keys(false);
        requiredModules = majorModuleKeys.clone();
        honeBase = ConfigHandler.honedoubleBase.get();
        honeIntegrityMultiplier = ConfigHandler.honedoubleIntegrityMultiplier.get();
        SchematicRegistry.instance.registerSchematic(new RepairSchematic(this, repairKey));
    }

    @Override public GuiModuleOffsets getMajorGuiOffsets(ItemStack stack) { return MAJOR; }
    @Override public GuiModuleOffsets getMinorGuiOffsets(ItemStack stack) { return MINOR; }

    @Override public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment == Enchantments.BLOCK_EFFICIENCY || enchantment == Enchantments.UNBREAKING
                || enchantment == Enchantments.MENDING;
    }

    @Override public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(book)
                .keySet().stream().anyMatch(e -> canApplyAtEnchantingTable(stack,e));
    }

    @Override public ItemModule[] getRepairCycle(ItemStack tool) {
        return java.util.Arrays.stream(majorModuleKeys)
                .map(slot -> getModuleFromSlot(tool, slot))
                .filter(module -> module != null && !module.getRepairDefinitions(tool).isEmpty())
                .toArray(ItemModule[]::new);
    }

    @Override public java.util.Optional<ItemModule> getRepairModule(ItemStack tool) {
        var cycle = getRepairCycle(tool);
        return cycle.length == 0 ? java.util.Optional.empty()
                : java.util.Optional.of(cycle[Math.floorMod(getRepairCount(tool), cycle.length)]);
    }

    @Override public int getRepairMaterialCount(ItemStack tool, ItemStack material) {
        return Math.min(1, super.getRepairMaterialCount(tool, material));
    }

    @Override public int getMaxDamage(ItemStack stack) {
        int base = super.getMaxDamage(stack);
        if (!stack.hasTag()) return base;
        double contribution = 0;
        for (String key : majorModuleKeys) {
            if (getModuleFromSlot(stack,key) instanceof ItemModuleMajor module) {
                int level = module.getImprovementLevel(stack,"cth_hone/durability");
                if (level > 0) contribution += module.getVariantData(stack).durability * (double) level;
            }
        }
        return base + (int) Math.round(contribution *
                BalanceSync.get(EffectiveSide.get().isClient()).value("durability_hone"));
    }

    @Override public void applyDamage(int amount, ItemStack stack, LivingEntity actor) {
        super.applyDamage(amount,stack,actor);
    }
    @Override public boolean isBroken(ItemStack stack) { return super.isBroken(stack); }

    /** Commit only after the recipe consumed its inputs, including a probability miss. */
    public void completedRecipe(Player player, ItemStack stack) {
        if (player.level().isClientSide || isBroken(stack)) return;
        tickProgression(player,stack,(int) BalanceSync.get(false).value("craft_hone"));
        if (!player.getAbilities().instabuild) applyDamage(1,stack,player);
    }

    /** Only credit consumed fluid. Tank transfers alone cannot earn progress. */
    public void consumedFluid(Player player, ItemStack stack, int amount) {
        if (amount <= 0 || player.level().isClientSide) return;
        int unit = (int) BalanceSync.get(false).value("fluid_hone_mb");
        var tag = stack.getOrCreateTag();
        long total = (long) amount + Math.max(0,tag.getInt("cth_fluid_progress"));
        tag.putInt("cth_fluid_progress",(int)(total % unit));
        if (total >= unit) tickProgression(player,stack,(int)(total / unit));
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
    @Override public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity owner,
                                        int slot, boolean selected) {
        super.inventoryTick(stack,level,owner,slot,selected);
        if(!level.isClientSide) com.pycoder.createtetrahandcraft.fluid.UniversalTank.clamp(stack);
    }
    @Override public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return net.minecraft.network.chat.Component.translatable("item.create_tetra_handcraft.universal_tool");
    }
}
