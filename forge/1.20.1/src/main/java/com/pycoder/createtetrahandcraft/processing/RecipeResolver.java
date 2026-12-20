package com.pycoder.createtetrahandcraft.processing;

import com.alben.createhandmade.Config;
import com.alben.createhandmade.item.*;
import com.pycoder.createtetrahandcraft.item.ToolProfile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import java.util.*;
import com.alben.createhandmade.recipe.*;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import net.minecraft.world.level.Level;

public final class RecipeResolver {
    private RecipeResolver() {}
    private static final String SELECTION = "cth_selected_recipe";

    public static List<RecipeCandidate> candidates(Player player, ToolProfile profile, net.minecraft.world.InteractionHand hand) {
        var input=player.getItemInHand(ActionSession.other(hand));

        var level=player.level();
        var config=Config.INSTANCE;
        Map<String,RecipeCandidate> options=new LinkedHashMap<>();
        WorldProcessing.find(player,profile,options,hand);
        if(input.isEmpty()) return ordered(options);
        for(String head:ToolProfile.ORDER) {
            if(profile.head(head).count()==0) continue;
            switch(head) {
                case "mortar" -> grind(options,head,level,input,ToolType.MORTAR,
                        config.mortarWindupTicks.get()+config.mortarProcessingTicks.get());
                case "crusher_mortar" -> grind(options,head,level,input,ToolType.CRUSHER_MORTAR,
                        config.crusherMortarWindupTicks.get()+config.crusherMortarProcessingTicks.get());
                case "hand_saw" -> {
                    for(var recipe:HandSawItem.getCuttingRecipes(level,input))
                        add(options,head,recipe,config.handSawWindupTicks.get()+config.handSawCutTicks.get());
                }
            }
        }
        return ordered(options);
    }

    // Recipe manager iteration order differs between client and server.
    private static List<RecipeCandidate> ordered(Map<String,RecipeCandidate> options) {
        return options.values().stream().sorted(Comparator
                .comparingInt((RecipeCandidate c) -> ToolProfile.ORDER.indexOf(c.head()))
                .thenComparing(RecipeCandidate::key)).toList();
    }

    private static void grind(Map<String,RecipeCandidate> options, String head, Level level,
                              ItemStack input, ToolType tool, int ticks) {
        var handler=new ItemStackHandler(1);
        handler.setStackInSlot(0,input.copyWithCount(1));
        var wrapper=new RecipeWrapper(handler);
        var manager=level.getRecipeManager();
        for (Recipe<?> r:manager.getAllRecipesFor(HandMadeRecipeTypes.TOOL_RECIPE.get())) {
            if (r instanceof HandMadeToolRecipeLike h && (h.getTool()==tool || h.getTool()==ToolType.MORTAR)
                    && r instanceof ProcessingRecipe<?> processing && matches(processing,wrapper,level))
                add(options,head,r,ticks);
        }
        for(var type:List.of(AllRecipeTypes.CRUSHING, AllRecipeTypes.MILLING)) {
            if(type==AllRecipeTypes.CRUSHING && tool==ToolType.MORTAR) continue;
            for(Recipe<?> r:manager.getAllRecipesFor(type.getType()))
                if(r instanceof ProcessingRecipe<?> processing && matches(processing,wrapper,level)
                        && !HandMadeRecipePool.applyFilter(tool,level,List.of(r)).isEmpty())
                    add(options,head,r,ticks);
        }
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    private static boolean matches(ProcessingRecipe recipe, RecipeWrapper wrapper, Level level) {
        return recipe.matches(wrapper, level);
    }

    private static void add(Map<String,RecipeCandidate> options,String head,Recipe<?> recipe,int ticks) {
        if(recipe==null) return;
        var candidate=new RecipeCandidate(head,recipe,ticks);
        options.putIfAbsent(candidate.key(),candidate);
    }

    public static int selected(ItemStack tool,List<RecipeCandidate> options) {
        var tag=tool.getTag();
        if(tag!=null) {
            String key=tag.getString(SELECTION);
            for(int i=0;i<options.size();i++) if(options.get(i).key().equals(key)) return i;
        }
        return 0;
    }

    static void cycle(ItemStack tool,List<RecipeCandidate> options) {
        int next=BatchPlanner.next(selected(tool,options),options.size());
        tool.getOrCreateTag().putString(SELECTION,options.get(next).key());
    }
}
