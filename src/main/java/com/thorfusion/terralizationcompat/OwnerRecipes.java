package com.thorfusion.terralizationcompat;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Keep the owner's wrapped recipe, including Uncomplication's ingot substitutions. */
final class OwnerRecipes {
    private static final String WRAPPER = "aroma1997.uncomplication.recipe.UncomplicationRecipe";
    private static final String COPY = "aroma1997.core.recipes.ShapedAromicRecipe";

    private OwnerRecipes() {}

    static int apply(List<IRecipe> recipes) {
        // Aroma1997Core's hideRecipe reuses the original input array and output stack.
        // Comparing by identity avoids touching unrelated recipes with similar ingredients.
        Map<Object[], ItemStack> originals = new IdentityHashMap<>();
        Set<IRecipe> copies = Collections.newSetFromMap(new IdentityHashMap<IRecipe, Boolean>());
        try {
            for (IRecipe wrapper : recipes) {
                if (wrapper == null || !WRAPPER.equals(wrapper.getClass().getName())) continue;
                ItemStack output = wrapper.getRecipeOutput();
                if (!reviewedOwner(output)) continue;
                Object original = wrapper.getClass().getField("toOverride").get(wrapper);
                if (!(original instanceof IRecipe) || ((IRecipe) original).getRecipeOutput() != output) continue;
                if (original.getClass() == ShapedRecipes.class) {
                    ShapedRecipes shape = (ShapedRecipes) original;
                    if (shape.recipeWidth == 3 && validHeight(shape.recipeHeight)) {
                        originals.put(shape.recipeItems, output);
                    }
                } else if (original.getClass() == ShapedOreRecipe.class) {
                    ShapedOreRecipe shape = (ShapedOreRecipe) original;
                    if (field("width").getInt(shape) == 3 && validHeight(field("height").getInt(shape))
                            && field("mirrored").getBoolean(shape)) {
                        originals.put(shape.getInput(), output);
                    }
                }
            }
            if (originals.isEmpty()) return 0;
            for (IRecipe recipe : recipes) {
                if (recipe == null) continue;
                Class<?> type = recipe.getClass();
                if (!COPY.equals(type.getName()) || !Boolean.TRUE.equals(type.getMethod("isHidden").invoke(recipe))) continue;
                Object[] input = (Object[]) type.getMethod("getInput").invoke(recipe);
                if (input != null && input.length % 3 == 0 && validHeight(input.length / 3) && originals.containsKey(input)
                        && originals.get(input) == recipe.getRecipeOutput()
                        && Integer.valueOf(3).equals(type.getMethod("getRecipeWidth").invoke(recipe))
                        && Integer.valueOf(input.length / 3).equals(type.getMethod("getRecipeHeight").invoke(recipe))) {
                    copies.add(recipe);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            FMLLog.warning("[TerralizationCompat] Keeping hidden crafting recipes after a failed check (%s)", e);
            return 0;
        }
        recipes.removeIf(copies::contains);
        return copies.size();
    }

    private static boolean validHeight(int rows) {
        return rows >= 1 && rows <= 3;
    }

    private static Field field(String name) throws NoSuchFieldException {
        Field field = ShapedOreRecipe.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static boolean reviewedOwner(ItemStack output) {
        if (output == null || output.getItem() == null) return false;
        GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(output.getItem());
        return id != null && ("NuclearCraft".equals(id.modId) || "Eln".equals(id.modId)
            || "AdvancedRepulsionSystems".equals(id.modId) || "GraviSuite".equals(id.modId));
    }
}
