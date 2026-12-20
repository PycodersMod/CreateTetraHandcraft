package com.pycoder.createtetrahandcraft;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.item.CreativeModeTabs;
import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import com.pycoder.createtetrahandcraft.item.BasicToolItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import com.pycoder.createtetrahandcraft.item.FixedRingRecipe;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.pycoder.createtetrahandcraft.tetra.HandSawEventHandler;

@Mod(CreateTetraHandcraftMod.MOD_ID)
public final class CreateTetraHandcraftMod {
    public static final String MOD_ID = "create_tetra_handcraft";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<BasicToolItem> TOOL = ITEMS.register("universal_tool", BasicToolItem::new);
    public static final RegistryObject<UniversalToolItem> MODULAR = ITEMS.register("modular_universal_tool",
            () -> new UniversalToolItem("cth_modular_universal_tool"));

    private static final DeferredRegister<RecipeSerializer<?>> RECIPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);
    public static final RegistryObject<FixedRingRecipe.Serializer> RING =
            RECIPES.register("fixed_ring", FixedRingRecipe.Serializer::new);

    public CreateTetraHandcraftMod(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext context) {
        var modBus = context.getModEventBus();
        ITEMS.register(modBus);
        modBus.addListener(this::setup);
        RECIPES.register(modBus);
        com.pycoder.createtetrahandcraft.data.BalanceSync.register();
        modBus.addListener(this::addToolsToCreativeInventory);
        MinecraftForge.EVENT_BUS.register(new HandSawEventHandler());
        MinecraftForge.EVENT_BUS.register(new HandMadeStandaloneToolGate());
    }

    private void setup(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            se.mickelus.tetra.module.ItemUpgradeRegistry.instance.registerReplacementHook((source, target) -> {
                if (source.is(TOOL.get()) && target.is(MODULAR.get()) && source.hasTag()) {
                    for (String key : java.util.List.of("cth_fluid","cth_selected_recipe","display","Enchantments","RepairCost"))
                        if (source.getTag().contains(key) && !target.getOrCreateTag().contains(key))
                            target.getOrCreateTag().put(key,source.getTag().get(key).copy());
                }
                return target;
            });
        });
    }

    private void addToolsToCreativeInventory(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.INGREDIENTS) {
            return;
        }
        com.pycoder.createtetrahandcraft.client.ToolCatalog.entries().forEach(event::accept);
    }
}
