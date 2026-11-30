package com.hbm.inventory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.items.ModItems;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

public class MixerRecipes {

	public static final HashMap<Fluid, FluidStack[]> recipesFluidInputs = new HashMap<>();
	public static final HashMap<Fluid, Integer> recipesFluidOutputAmount = new HashMap<>();
	public static final LinkedHashMap<Fluid, Integer> recipesDurations = new LinkedHashMap<>();
	public static final HashMap<Fluid, AStack> recipesItemInputs = new HashMap<>();

	private static final HashSet<String> blacklistedRecipes = new HashSet<>();

	static {
		blacklistedRecipes.add("XENON");
		blacklistedRecipes.add("XENON_OXY");
		blacklistedRecipes.add("ELECTROLYSIS");
		blacklistedRecipes.add("COOLANT");
		blacklistedRecipes.add("CRYOGEL");
		blacklistedRecipes.add("SULFURIC_ACID");
		blacklistedRecipes.add("GASOLINE");
		blacklistedRecipes.add("GASOLINE_HQ");
		blacklistedRecipes.add("GAS_METHANE");
		blacklistedRecipes.add("RAWGAS_PETROLEUM");
		blacklistedRecipes.add("CHLOROMETHANE");
		blacklistedRecipes.add("DICHLOROMETHANE");
		blacklistedRecipes.add("CHLOROFORM");
		blacklistedRecipes.add("TETRACHROMETHANE");
		blacklistedRecipes.add("CHLORINE");
	}

	public static void copyChemplantRecipes() {
		for (Map.Entry<Integer, String> entry : ChemplantRecipes.recipeNames.entrySet()) {
			if (blacklistedRecipes.contains(entry.getValue())) {
				continue;
			}

			int i = entry.getKey();
			FluidStack[] fStacks = ChemplantRecipes.recipeFluidOutputs.get(i);
			if (fStacks == null || fStacks.length != 1 || fStacks[0] == null) {
				continue;
			}

			AStack[] itemOut = ChemplantRecipes.recipeItemOutputs.get(i);
			if (itemOut != null) {
				continue;
			}

			AStack[] itemInputs = ChemplantRecipes.recipeItemInputs.get(i);
			AStack itemInput = null;
			if (itemInputs != null) {
				if (itemInputs.length != 1) {
					continue;
				}
				itemInput = itemInputs[0];
			}

			Integer duration = ChemplantRecipes.recipeDurations.get(i);
			addRecipe(fStacks[0], ChemplantRecipes.recipeFluidInputs.get(i), itemInput, duration != null ? duration : 100);
		}
	}

	public static void registerRecipes() {
		addRecipe(new FluidStack(ModForgeFluids.ethanol, 100), new FluidStack[] { new FluidStack(FluidRegistry.WATER, 500) }, new ComparableStack(Items.SUGAR), 200);
		addRecipe(new FluidStack(ModForgeFluids.colloid, 500), new FluidStack[] { new FluidStack(FluidRegistry.WATER, 500) }, new ComparableStack(ModItems.dust), 20);
		addRecipe(new FluidStack(ModForgeFluids.fishoil, 100), null, new ComparableStack(Items.FISH, 1, OreDictionary.WILDCARD_VALUE), 50);
		addRecipe(new FluidStack(ModForgeFluids.sunfloweroil, 100), null, new ComparableStack(Blocks.DOUBLE_PLANT, 1, 0), 50);
		addRecipe(new FluidStack(ModForgeFluids.nitroglycerin, 1000), new FluidStack[] { new FluidStack(ModForgeFluids.petroleum, 1000), new FluidStack(ModForgeFluids.nitric_acid, 1000) }, null, 20);
		addRecipe(new FluidStack(ModForgeFluids.biofuel, 250), new FluidStack[] { new FluidStack(ModForgeFluids.fishoil, 500), new FluidStack(ModForgeFluids.sunfloweroil, 500) }, null, 20);
		addRecipe(new FluidStack(ModForgeFluids.lubricant, 1000), new FluidStack[] { new FluidStack(ModForgeFluids.ethanol, 200), new FluidStack(ModForgeFluids.sunfloweroil, 800) }, null, 20);
		addRecipe(new FluidStack(ModForgeFluids.solvent, 300), new FluidStack[] { new FluidStack(ModForgeFluids.chloroform, 450) }, null, 100);
		addRecipe(new FluidStack(ModForgeFluids.phosgene, 1000), new FluidStack[] { new FluidStack(ModForgeFluids.chlorine, 500), new FluidStack(ModForgeFluids.unsaturateds, 500) }, null, 40);
		addRecipe(new FluidStack(ModForgeFluids.sulfuric_acid, 500), new FluidStack[] { new FluidStack(ModForgeFluids.acid, 800) }, new ComparableStack(ModItems.sulfur), 50);
		addRecipe(new FluidStack(ModForgeFluids.iongel, 1000), new FluidStack[] { new FluidStack(FluidRegistry.WATER, 1000), new FluidStack(ModForgeFluids.hydrogen, 200) }, new ComparableStack(ModItems.pellet_charged), 50);
		addRecipe(new FluidStack(ModForgeFluids.electrosolvent, 1000), new FluidStack[] { new FluidStack(ModForgeFluids.sodiumhydroxide, 500), new FluidStack(ModForgeFluids.radiosolvent, 500) }, null, 40);
		addRecipe(new FluidStack(ModForgeFluids.diesel_hq, 1000), new FluidStack[] { new FluidStack(ModForgeFluids.diesel, 900), new FluidStack(ModForgeFluids.reformate, 100) }, null, 20);
		addRecipe(new FluidStack(ModForgeFluids.kerosene_hq, 1000), new FluidStack[] { new FluidStack(ModForgeFluids.kerosene, 900), new FluidStack(ModForgeFluids.reformate, 100) }, null, 20);
	}

	public static void addRecipe(FluidStack output, FluidStack[] inputs, AStack inputItem, int duration) {
		if (output == null || output.getFluid() == null) {
			return;
		}
		Fluid f = output.getFluid();
		if (inputs != null) {
			recipesFluidInputs.put(f, inputs);
		}
		recipesFluidOutputAmount.put(f, output.amount);
		recipesDurations.put(f, duration > 0 ? duration : 100);
		if (inputItem != null) {
			recipesItemInputs.put(f, inputItem);
		}
	}

	public static int getFluidOutputAmount(Fluid output) {
		Integer x = recipesFluidOutputAmount.get(output);
		return x != null ? x : 1;
	}

	public static int getRecipeDuration(Fluid output) {
		Integer x = recipesDurations.get(output);
		return x != null ? x : 20;
	}

	public static boolean hasMixerRecipe(Fluid output) {
		return output != null && recipesDurations.containsKey(output);
	}

	public static FluidStack[] getInputFluidStacks(Fluid output) {
		return recipesFluidInputs.get(output);
	}

	public static boolean matchesInputItem(Fluid output, ItemStack inputItem) {
		if (output == null) {
			return false;
		}
		AStack in = recipesItemInputs.get(output);
		if (in == null) {
			return true;
		}
		return in.matchesRecipe(inputItem, true);
	}

	public static int getInputItemCount(Fluid output) {
		AStack in = recipesItemInputs.get(output);
		return in != null ? in.count() : 0;
	}

	public static AStack getInputItem(Fluid output) {
		return recipesItemInputs.get(output);
	}

	public static Fluid[] getInputFluids(Fluid output) {
		FluidStack[] f = recipesFluidInputs.get(output);
		if (f == null) {
			return null;
		}
		if (f.length == 1) {
			return new Fluid[] { f[0].getFluid() };
		}
		if (f.length == 2) {
			return new Fluid[] { f[0].getFluid(), f[1].getFluid() };
		}
		return null;
	}
}
