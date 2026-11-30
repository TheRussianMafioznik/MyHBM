package com.hbm.inventory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import com.hbm.blocks.BlockBaseVisualFluidConnectable;
import com.hbm.blocks.ModBlocks;
import com.hbm.forgefluid.ModForgeFluids;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class HeatRecipes {

	public static final HashMap<Fluid, Fluid> hotFluids = new HashMap<>();
	public static final HashMap<Fluid, Integer> requiredTU = new HashMap<>();
	public static final HashMap<Fluid, Integer> inputAmountHot = new HashMap<>();
	public static final HashMap<Fluid, Integer> outputAmountHot = new HashMap<>();

	public static final HashMap<Fluid, Fluid> coolFluids = new HashMap<>();
	public static final HashMap<Fluid, Integer> resultingTU = new HashMap<>();
	public static final HashMap<Fluid, Integer> inputAmountCold = new HashMap<>();
	public static final HashMap<Fluid, Integer> outputAmountCold = new HashMap<>();

	// for 100 mb
	public static void registerHeatRecipes() {
		addBoilRecipe(new FluidStack(FluidRegistry.WATER, 1), new FluidStack(ModForgeFluids.steam, 100), 200);
		addCoolRecipe(new FluidStack(ModForgeFluids.steam, 100), new FluidStack(ModForgeFluids.spentsteam, 1), 200);

		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.steam, 10), new FluidStack(ModForgeFluids.hotsteam, 1), 2);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.hotsteam, 10), new FluidStack(ModForgeFluids.superhotsteam, 1), 18);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.superhotsteam, 10), new FluidStack(ModForgeFluids.ultrahotsteam, 1), 120);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.oil, 1), new FluidStack(ModForgeFluids.hotoil, 1), 300);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.crackoil, 1), new FluidStack(ModForgeFluids.hotcrackoil, 1), 300);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.crackoil_pure, 1), new FluidStack(ModForgeFluids.hotcrackoil_pure, 1), 300);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.coolant, 1), new FluidStack(ModForgeFluids.hotcoolant, 1), 500);
		addBoilAndCoolRecipe(new FluidStack(ModForgeFluids.sodiumbase, 1), new FluidStack(ModForgeFluids.sodiumhot, 1), 750);

		// Compat
		addBoilRecipe("crude_oil", 1, "hotoil", 1, 300); // thermalfoundation
		addBoilRecipe("oil_medium", 1, "hotoil", 1, 300);
		addBoilRecipe("oilgc", 1, "hotoil", 1, 300); // galacticraft
		addBoilRecipe("biofuel", 1, "fuel", 1, 100); // galacticraft & industrialforegoing
		addBoilRecipe("petroil", 1, "fuel", 1, 100); // galacticraft
		addBoilRecipe("refined_fuel", 1, "petroil", 1, 100); // thermalfoundation
		addBoilRecipe("sulphuricacid", 1, "sulfuric_acid", 1, 100); // galacticraft
		addBoilRecipe("sulfuricacid", 1, "sulfuric_acid", 1, 100); // mekanism
		addBoilAndCoolRecipe("liquidoxygen", 1, "oxygen", 1, 1); // mekanism
		addBoilAndCoolRecipe("liquidtritium", 1, "tritium", 1, 1); // mekanism
		addBoilAndCoolRecipe("liquiddeuterium", 1, "deuterium", 1, 1); // mekanism
		addBoilAndCoolRecipe("liquidhydrogen", 1, "hydrogen", 1, 1); // mekanism
		addBoilRecipe("refined_biofuel", 1, "biofuel", 1, 10); // thermalfoundation
		addBoilAndCoolRecipe("ic2coolant", 1, "ic2hot_coolant", 1, 450); // IC2
	}

	public static void setFluidsForRBMKLoader() {
		if (!(ModBlocks.rbmk_loader instanceof BlockBaseVisualFluidConnectable)) {
			return;
		}
		HashSet<Fluid> fluids = new HashSet<>();
		for (Map.Entry<Fluid, Fluid> entry : hotFluids.entrySet()) {
			if (entry.getKey() != null) {
				fluids.add(entry.getKey());
			}
			if (entry.getValue() != null) {
				fluids.add(entry.getValue());
			}
		}
		((BlockBaseVisualFluidConnectable) ModBlocks.rbmk_loader).addFluids(fluids.toArray(new Fluid[0]));
	}

	public static Fluid getBoilFluid(Fluid f) {
		return f != null ? hotFluids.get(f) : null;
	}

	public static int getRequiredHeat(Fluid f) {
		Integer heat = f != null ? requiredTU.get(f) : null;
		return heat != null ? heat : -1;
	}

	public static int getInputAmountHot(Fluid f) {
		Integer amount = f != null ? inputAmountHot.get(f) : null;
		return amount != null ? amount : -1;
	}

	public static int getOutputAmountHot(Fluid f) {
		Integer amount = f != null ? outputAmountHot.get(f) : null;
		return amount != null ? amount : -1;
	}

	public static Fluid getCoolFluid(Fluid f) {
		return f != null ? coolFluids.get(f) : null;
	}

	public static int getResultingHeat(Fluid f) {
		Integer heat = f != null ? resultingTU.get(f) : null;
		return heat != null ? heat : -1;
	}

	public static int getInputAmountCold(Fluid f) {
		Integer amount = f != null ? inputAmountCold.get(f) : null;
		return amount != null ? amount : -1;
	}

	public static int getOutputAmountCold(Fluid f) {
		Integer amount = f != null ? outputAmountCold.get(f) : null;
		return amount != null ? amount : -1;
	}

	public static void addBoilAndCoolRecipe(FluidStack cold, FluidStack hot, int heat) {
		addBoilRecipe(cold, hot, heat);
		addCoolRecipe(hot, cold, heat);
	}

	public static void addBoilRecipe(FluidStack cold, FluidStack hot, int heat) {
		if (cold == null || hot == null || cold.getFluid() == null || hot.getFluid() == null) {
			return;
		}
		Fluid coldFluid = cold.getFluid();
		hotFluids.put(coldFluid, hot.getFluid());
		requiredTU.put(coldFluid, heat);
		inputAmountHot.put(coldFluid, cold.amount);
		outputAmountHot.put(coldFluid, hot.amount);
	}

	public static void addCoolRecipe(FluidStack hot, FluidStack cold, int heat) {
		if (hot == null || cold == null || hot.getFluid() == null || cold.getFluid() == null) {
			return;
		}
		Fluid hotFluid = hot.getFluid();
		coolFluids.put(hotFluid, cold.getFluid());
		resultingTU.put(hotFluid, heat);
		inputAmountCold.put(hotFluid, hot.amount);
		outputAmountCold.put(hotFluid, cold.amount);
	}

	public static boolean hasBoilRecipe(Fluid cold) {
		return cold != null && hotFluids.containsKey(cold);
	}

	public static boolean hasCoolRecipe(Fluid hot) {
		return hot != null && coolFluids.containsKey(hot);
	}

	public static void addBoilRecipe(String cold, int coldAmount, String hot, int hotAmount, int heat) {
		if (FluidRegistry.isFluidRegistered(hot) && FluidRegistry.isFluidRegistered(cold)) {
			addBoilRecipe(new FluidStack(FluidRegistry.getFluid(cold), coldAmount), new FluidStack(FluidRegistry.getFluid(hot), hotAmount), heat);
		}
	}

	public static void addCoolRecipe(String hot, int hotAmount, String cold, int coldAmount, int heat) {
		if (FluidRegistry.isFluidRegistered(hot) && FluidRegistry.isFluidRegistered(cold)) {
			addCoolRecipe(new FluidStack(FluidRegistry.getFluid(hot), hotAmount), new FluidStack(FluidRegistry.getFluid(cold), coldAmount), heat);
		}
	}

	public static void addBoilAndCoolRecipe(String cold, int coldAmount, String hot, int hotAmount, int heat) {
		if (FluidRegistry.isFluidRegistered(hot) && FluidRegistry.isFluidRegistered(cold)) {
			addBoilRecipe(new FluidStack(FluidRegistry.getFluid(cold), coldAmount), new FluidStack(FluidRegistry.getFluid(hot), hotAmount), heat);
			addCoolRecipe(new FluidStack(FluidRegistry.getFluid(hot), hotAmount), new FluidStack(FluidRegistry.getFluid(cold), coldAmount), heat);
		}
	}

	public static void removeBoilRecipe(String cold) {
		if (FluidRegistry.isFluidRegistered(cold)) {
			Fluid f = FluidRegistry.getFluid(cold);
			hotFluids.remove(f);
			requiredTU.remove(f);
			inputAmountHot.remove(f);
			outputAmountHot.remove(f);
		}
	}

	public static void removeCoolRecipe(String hot) {
		if (FluidRegistry.isFluidRegistered(hot)) {
			Fluid f = FluidRegistry.getFluid(hot);
			coolFluids.remove(f);
			resultingTU.remove(f);
			inputAmountCold.remove(f);
			outputAmountCold.remove(f);
		}
	}

	// return: FluidType, amount produced, amount required, heat required (°C * 100)
	public static Object[] getBoilerOutput(Fluid type) {
		Fluid boil = getBoilFluid(type);
		if (boil != null) {
			return new Object[] { boil, getOutputAmountHot(type), getInputAmountHot(type), (boil.getTemperature() - 273) * 100 };
		}
		return null;
	}
}
