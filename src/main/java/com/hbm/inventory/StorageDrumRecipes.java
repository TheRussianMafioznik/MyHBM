package com.hbm.inventory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

import com.hbm.config.VersatileConfig;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemWasteLong;
import com.hbm.items.special.ItemWasteShort;

import net.minecraft.item.ItemStack;

public class StorageDrumRecipes {

	public static final LinkedHashMap<ComparableStack, ItemStack> recipeOutputs = new LinkedHashMap<>();
	public static final HashSet<ComparableStack> outputs = new HashSet<>();
	public static final HashMap<ComparableStack, int[]> recipeWastes = new HashMap<>();

	public static void registerRecipes() {
		ItemWasteLong.WasteClass[] longClasses = ItemWasteLong.WasteClass.values();
		for (int i = 0; i < longClasses.length; i++) {
			ItemWasteLong.WasteClass waste = longClasses[i];
			addRecipe(new ComparableStack(ModItems.nuclear_waste_long, 1, i),
					new ItemStack(ModItems.nuclear_waste_long_depleted, 1, i),
					VersatileConfig.getLongDecayChance(),
					waste.liquid,
					waste.gas);
			addRecipe(new ComparableStack(ModItems.nuclear_waste_long_tiny, 1, i),
					new ItemStack(ModItems.nuclear_waste_long_depleted_tiny, 1, i),
					(int) (VersatileConfig.getLongDecayChance() * 0.1),
					(int) (waste.liquid * 0.1),
					(int) (waste.gas * 0.1));
		}

		ItemWasteShort.WasteClass[] shortClasses = ItemWasteShort.WasteClass.values();
		for (int i = 0; i < shortClasses.length; i++) {
			ItemWasteShort.WasteClass waste = shortClasses[i];
			addRecipe(new ComparableStack(ModItems.nuclear_waste_short, 1, i),
					new ItemStack(ModItems.nuclear_waste_short_depleted, 1, i),
					VersatileConfig.getShortDecayChance(),
					waste.liquid,
					waste.gas);
			addRecipe(new ComparableStack(ModItems.nuclear_waste_short_tiny, 1, i),
					new ItemStack(ModItems.nuclear_waste_short_depleted_tiny, 1, i),
					(int) (VersatileConfig.getShortDecayChance() * 0.1),
					(int) (waste.liquid * 0.1),
					(int) (waste.gas * 0.1));
		}

		addRecipe(new ComparableStack(ModItems.ingot_au198, 1), new ItemStack(ModItems.bottle_mercury, 1), (int) (VersatileConfig.getShortDecayChance() * 0.01), 500, 500);
		addRecipe(new ComparableStack(ModItems.nugget_au198, 1), new ItemStack(ModItems.nugget_mercury, 1), (int) (VersatileConfig.getShortDecayChance() * 0.001), 50, 50);
	}

	public static void addRecipe(ComparableStack input, ItemStack output, int chance, int wasteLiquid, int wasteGas) {
		if (input == null || output == null || output.isEmpty()) {
			return;
		}
		ComparableStack singularInput = input.makeSingular();
		recipeOutputs.put(singularInput, output);
		recipeWastes.put(singularInput, new int[] { chance, wasteLiquid, wasteGas });
		outputs.add(new ComparableStack(output).makeSingular());
	}

	public static ItemStack getOutput(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		ItemStack out = recipeOutputs.get(new ComparableStack(stack).makeSingular());
		return out != null ? out.copy() : null;
	}

	public static int[] getWaste(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		return recipeWastes.get(new ComparableStack(stack).makeSingular());
	}

	public static boolean isOutputItem(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		return outputs.contains(new ComparableStack(stack).makeSingular());
	}
}
