package com.hbm.inventory;

import java.util.HashMap;

import com.hbm.forgefluid.HbmFluid;
import com.hbm.forgefluid.ModForgeFluids;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public class FluidCombustionRecipes {

	public static HashMap<Fluid, Integer> resultingTU = new HashMap<>();

	// for 1000 mb
	public static void registerFluidCombustionRecipes() {
		// oil and ethanol stay manual (kept as manual fluids); everything else via HbmFluid.applyAllFuels
		addBurnableFluid(ModForgeFluids.oil, 25);
		addBurnableFluid(ModForgeFluids.ethanol, 275);

		addBurnableFluid("liquidhydrogen", 5);
		addBurnableFluid("liquiddeuterium", 5);
		addBurnableFluid("liquidtritium", 5);
		addBurnableFluid("crude_oil", 25);
		addBurnableFluid("oilgc", 25);
		addBurnableFluid("fuel", 120);
		addBurnableFluid("refined_biofuel", 150);
		addBurnableFluid("pyrotheum", 1_500);
		addBurnableFluid("ethanol", 275);
		addBurnableFluid("plantoil", 50);
		addBurnableFluid("acetaldehyde", 80);
		addBurnableFluid("biodiesel", 175);

		HbmFluid.applyAllFuels();
	}

	public static int getFlameEnergy(Fluid f) {
		return f != null ? resultingTU.getOrDefault(f, 0) : 0;
	}

	public static boolean hasFuelRecipe(Fluid fluid) {
		return fluid != null && resultingTU.containsKey(fluid);
	}

	public static void addBurnableFluid(Fluid fluid, int heatPerMiliBucket) {
		if (fluid != null) {
			resultingTU.put(fluid, heatPerMiliBucket);
		}
	}

	public static void addBurnableFluid(String fluid, int heatPerMiliBucket) {
		Fluid f = FluidRegistry.getFluid(fluid);
		if (f != null) {
			resultingTU.put(f, heatPerMiliBucket);
		}
	}

	public static void removeBurnableFluid(Fluid fluid) {
		if (fluid != null) {
			resultingTU.remove(fluid);
		}
	}

	public static void removeBurnableFluid(String fluid) {
		Fluid f = FluidRegistry.getFluid(fluid);
		if (f != null) {
			resultingTU.remove(f);
		}
	}
}
