package com.thorfusion.terralizationcompat;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.Arrays;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Preserve the material and color when using slabs. */
final class SlabRecipes {
    private SlabRecipes() {}

    // BiblioWoods Forestry 1.7 maps its furniture indices to Forestry's planks in this order.
    // Its slab ingredients incorrectly use only the low three bits of those indices.
    private static final int[] FORESTRY = {
        2, 11, 6, 15, 4, 23, 9, 14, 8, 0, 3, 16, 10, 22, 18, 19, 20, 21, 17, 7, 1, 13, 5, 12
    };

    @SuppressWarnings("unchecked")
    static int fixForestry(List<IRecipe> recipes) {
        Item slab = GameRegistry.findItem("Forestry", "slabs");
        if (slab == null) return 0;
        int changed = 0;
        for (IRecipe recipe : recipes) {
            if (recipe == null) continue;
            List<ItemStack> inputs;
            if (recipe.getClass() == ShapedRecipes.class) {
                inputs = Arrays.asList(((ShapedRecipes) recipe).recipeItems);
            } else if (recipe.getClass() == ShapelessRecipes.class) {
                inputs = ((ShapelessRecipes) recipe).recipeItems;
            } else continue;
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null) continue;
            GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(out.getItem());
            if (id == null || !"BiblioWoodsForestry".equals(id.modId)) continue;
            int index = woodIndex(id.name, out.getItemDamage());
            if (index < 0 || index >= FORESTRY.length || FORESTRY[index] < 8) continue;
            int wood = FORESTRY[index];
            boolean fixed = false;
            for (int i = 0; i < inputs.size(); i++) {
                ItemStack old = inputs.get(i);
                if (old == null || old.getItem() != slab || old.getItemDamage() != (wood & 7)) continue;
                ItemStack replacement = old.copy();
                replacement.setItemDamage(wood);
                inputs.set(i, replacement);
                fixed = true;
            }
            if (fixed) changed++;
        }
        return changed;
    }

    private static int woodIndex(String name, int meta) {
        if (name.startsWith("seatBack")) return meta;
        if (!name.startsWith("BiblioWood") || meta < 0 || meta >= 16) return -1;
        boolean second = name.startsWith("BiblioWoodPaintingT") ? name.endsWith("b")
                : name.endsWith("2") || name.equals("BiblioWoodFstcase1");
        return second ? meta + 16 : meta;
    }

    static boolean fixWool(List<IRecipe> recipes) {
        Item first = GameRegistry.findItem("TConstruct", "WoolSlab1");
        Item second = GameRegistry.findItem("TConstruct", "WoolSlab2");
        if (first == null || second == null) return false;
        List<ItemStack> slabs = OreDictionary.getOres("slabCloth", false);
        if (slabs.isEmpty()) return false;
        for (ItemStack slab : slabs) {
            if (slab.getItem() != first && slab.getItem() != second) return false;
            int meta = slab.getItemDamage();
            if (meta != OreDictionary.WILDCARD_VALUE && (meta < 0 || meta > 7)) return false;
        }
        int colors = 0;
        IRecipe fallback = null;
        for (IRecipe recipe : recipes) {
            if (recipe == null || (recipe.getClass() != ShapelessRecipes.class
                    && recipe.getClass() != ShapelessOreRecipe.class)) continue;
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() != Item.getItemFromBlock(Blocks.wool) || out.stackSize != 1) continue;
            int color = out.getItemDamage();
            if (color < 0 || color >= 16) continue;
            if (recipe instanceof ShapelessRecipes) {
                List<?> inputs = ((ShapelessRecipes) recipe).recipeItems;
                if (inputs.size() == 2 && matches(inputs.get(0), color, first, second)
                        && matches(inputs.get(1), color, first, second)) colors |= 1 << color;
            } else if (color == 0) {
                List<?> inputs = ((ShapelessOreRecipe) recipe).getInput();
                if (inputs.size() == 2 && inputs.get(0) == slabs && inputs.get(1) == slabs) fallback = recipe;
            }
        }
        // Keep every other route to white wool, including woven cotton and dye.
        return colors == 0xffff && fallback != null && recipes.remove(fallback);
    }

    private static boolean matches(Object ingredient, int color, Item first, Item second) {
        if (!(ingredient instanceof ItemStack)) return false;
        ItemStack in = (ItemStack) ingredient;
        return in.getItem() == (color < 8 ? first : second) && in.getItemDamage() == (color & 7);
    }
}
