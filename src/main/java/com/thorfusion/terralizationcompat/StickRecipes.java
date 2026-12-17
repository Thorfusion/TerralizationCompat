package com.thorfusion.terralizationcompat;

import cpw.mods.fml.common.FMLLog;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;

/** Broaden ordinary stick slots without changing matching-wood recipes or special crafting results. */
final class StickRecipes {
    private static final String TAG = "stickWood";

    private StickRecipes() {}

    static int apply(List<IRecipe> recipes) {
        List<ItemStack> sticks = OreDictionary.getOres(TAG);
        if (!accepts(sticks, new ItemStack(Items.stick))) return 0;
        // Ender IO uses the reversed name. Keep the old tag if it has any exclusive ingredients.
        List<ItemStack> alias = OreDictionary.getOres("woodStick", false);
        if (alias.isEmpty() || !covers(sticks, alias)) alias = null;

        Field copiesNbt = copyFlag();
        int changed = 0;
        for (ListIterator<IRecipe> it = recipes.listIterator(); it.hasNext();) {
            IRecipe recipe = it.next();
            if (recipe == null) continue;
            Class<?> type = recipe.getClass();
            if (type == ShapedRecipes.class) {
                ShapedRecipes original = (ShapedRecipes) recipe;
                if (copiesNbt == null || !Arrays.stream(original.recipeItems).anyMatch(StickRecipes::stick)) continue;
                try {
                    if (copiesNbt.getBoolean(original)) continue;
                } catch (IllegalAccessException ex) {
                    FMLLog.warning("TerralizationCompat could not check the recipe NBT flag: %s", ex);
                    copiesNbt = null;
                    continue;
                }
                it.set(convert(original));
            } else if (type == ShapelessRecipes.class) {
                Object[] ingredients = ((ShapelessRecipes) recipe).recipeItems.toArray();
                if (!replace(Arrays.asList(ingredients), null, TAG)) continue;
                it.set(new ShapelessOreRecipe(recipe.getRecipeOutput(), ingredients));
            } else {
                List<Object> inputs = inputs(recipe);
                if (inputs == null || !replace(inputs, alias, sticks)) continue;
            }
            changed++;
        }
        return changed;
    }

    // Forge 1.7.10 delegates iteration of ore lists but not ArrayList's stream implementation.
    private static boolean covers(List<ItemStack> choices, List<ItemStack> alias) {
        for (ItemStack stack : alias) {
            if (!accepts(choices, stack)) return false;
        }
        return true;
    }

    private static boolean accepts(List<ItemStack> choices, ItemStack stack) {
        for (ItemStack candidate : choices) {
            if (OreDictionary.itemMatches(candidate, stack, false)) return true;
        }
        return false;
    }

    private static boolean stick(Object slot) {
        if (!(slot instanceof ItemStack)) return false;
        ItemStack stack = (ItemStack) slot;
        return stack.getItem() == Items.stick && !stack.hasTagCompound()
            && (stack.getItemDamage() == 0 || stack.getItemDamage() == OreDictionary.WILDCARD_VALUE);
    }

    private static boolean replace(List<Object> inputs, List<ItemStack> alias, Object replacement) {
        boolean changed = false;
        for (int i = 0; i < inputs.size(); i++) {
            Object slot = inputs.get(i);
            if (stick(slot) || (alias != null && slot == alias)) {
                inputs.set(i, replacement);
                changed = true;
            }
        }
        return changed;
    }

    // Use the public Forge constructor. A distinct key per occupied slot keeps metadata and blank spaces.
    private static ShapedOreRecipe convert(ShapedRecipes original) {
        String[] rows = new String[original.recipeHeight];
        List<Object> args = new ArrayList<>();
        args.add(rows);
        for (int y = 0; y < rows.length; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < original.recipeWidth; x++) {
                int index = y * original.recipeWidth + x;
                ItemStack stack = original.recipeItems[index];
                if (stack == null) {
                    row.append(' ');
                } else {
                    char key = (char) ('A' + index);
                    row.append(key);
                    args.add(key);
                    args.add(stick(stack) ? TAG : stack);
                }
            }
            rows[y] = row.toString();
        }
        return new ShapedOreRecipe(original.getRecipeOutput(), args.toArray());
    }

    // Only touch known live ingredient containers. Keep Mekanism's charge-transfer handler intact.
    @SuppressWarnings("unchecked")
    private static List<Object> inputs(IRecipe recipe) {
        Class<?> type = recipe.getClass();
        if (type == ShapedOreRecipe.class) return Arrays.asList(((ShapedOreRecipe) recipe).getInput());
        if (type == ShapelessOreRecipe.class) return ((ShapelessOreRecipe) recipe).getInput();
        if (type.getName().equals("mekanism.common.recipe.ShapedMekanismRecipe")
            || type.getName().equals("mekanism.common.recipe.ShapelessMekanismRecipe")) {
            try {
                Object inputs = type.getMethod("getInput").invoke(recipe);
                if (inputs != null && inputs.getClass() == Object[].class) return Arrays.asList((Object[]) inputs);
                if (inputs != null && inputs.getClass() == ArrayList.class) return (List<Object>) inputs;
            } catch (ReflectiveOperationException ignored) {
                // A different Mekanism version may not expose its ingredients.
            }
        }
        return null;
    }

    private static Field copyFlag() {
        try {
            Field field = ShapedRecipes.class.getDeclaredField("field_92101_f");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | SecurityException ex) {
            FMLLog.warning("TerralizationCompat could not identify vanilla NBT-copy recipes: %s", ex);
            return null;
        }
    }
}
