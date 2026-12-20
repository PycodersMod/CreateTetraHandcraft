package com.pycoder.createtetrahandcraft.client;

import com.google.gson.JsonParser;
import com.pycoder.createtetrahandcraft.CreateTetraHandcraftMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/** Use synchronized recipe outputs in a world, bundled defaults before login. */
public final class ToolCatalog {
    private ToolCatalog() {}

    public static List<ItemStack> entries() {
        return List.of(output("universal_tool"),output("universal_scroll"));
    }

    public static ItemStack output(String name) {
        var level = Minecraft.getInstance().level;
        if(level != null) {
            var recipe = level.getRecipeManager().byKey(new ResourceLocation(CreateTetraHandcraftMod.MOD_ID,name));
            if(recipe.isPresent()) return recipe.get().getResultItem(level.registryAccess()).copy();
        }
        String path = "/data/"+CreateTetraHandcraftMod.MOD_ID+"/recipes/"+name+".json";
        try(var reader = new InputStreamReader(Objects.requireNonNull(ToolCatalog.class.getResourceAsStream(path)),
                StandardCharsets.UTF_8)) {
            return ShapedRecipe.itemStackFromJson(JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("result"));
        } catch(IOException e) {
            throw new IllegalStateException(path,e);
        }
    }
}
