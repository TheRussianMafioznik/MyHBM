package com.hbm.inventory;

import static com.hbm.inventory.OreDictManager.*;
import static net.minecraft.item.ItemStack.areItemStacksEqual;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.interfaces.Spaghetti;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.NbtComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemFluidCanister;
import com.hbm.util.Tuple.Pair;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

@Spaghetti("everything")
public class DiFurnaceRecipes {

	public static LinkedHashMap<Pair<AStack, AStack>, ItemStack> diRecipes = new LinkedHashMap<>();
	public static LinkedHashMap<AStack, Integer> diFuels = new LinkedHashMap<>();

	public static void registerRecipes() {
		addRecipe(new OreDictStack(W.ingot()), new OreDictStack(COAL.gem()), new ItemStack(ModItems.neutron_reflector, 2));
		addRecipe(new OreDictStack(W.dust()), new OreDictStack(COAL.gem()), new ItemStack(ModItems.neutron_reflector, 2));

		addRecipe(new OreDictStack(CU.ingot()), new OreDictStack(PB.ingot()), new ItemStack(ModItems.neutron_reflector, 1));
		addRecipe(new OreDictStack(CU.dust()), new OreDictStack(PB.ingot()), new ItemStack(ModItems.neutron_reflector, 1));
		addRecipe(new OreDictStack(CU.ingot()), new OreDictStack(PB.dust()), new ItemStack(ModItems.neutron_reflector, 1));
		addRecipe(new OreDictStack(CU.dust()), new OreDictStack(PB.dust()), new ItemStack(ModItems.neutron_reflector, 1));

		addRecipe(new OreDictStack(CU.plate()), new OreDictStack(PB.plate()), new ItemStack(ModItems.neutron_reflector, 1));

		addRecipe(new OreDictStack(IRON.ingot()), new OreDictStack(COAL.gem()), new ItemStack(ModItems.ingot_steel, 2));
		addRecipe(new OreDictStack(IRON.dust()), new OreDictStack(COAL.gem()), new ItemStack(ModItems.ingot_steel, 2));
		addRecipe(new OreDictStack(IRON.ingot()), new OreDictStack(COAL.dust()), new ItemStack(ModItems.ingot_steel, 2));
		addRecipe(new OreDictStack(IRON.dust()), new OreDictStack(COAL.dust()), new ItemStack(ModItems.ingot_steel, 2));

		addRecipe(new OreDictStack(U238.ingot()), new OreDictStack(STEEL.ingot()), new ItemStack(ModItems.ingot_ferrouranium, 1));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(U238.ingot()), new ItemStack(ModItems.ingot_ferrouranium, 1));

		addRecipe(new OreDictStack(CU.ingot()), new OreDictStack(REDSTONE.dust()), new ItemStack(ModItems.ingot_red_copper, 2));
		addRecipe(new OreDictStack(CU.dust()), new OreDictStack(REDSTONE.dust()), new ItemStack(ModItems.ingot_red_copper, 2));

		addRecipe(new NbtComparableStack(ItemFluidCanister.getFullCanister(ModForgeFluids.diesel)), new ComparableStack(Items.SLIME_BALL), new ItemStack(ModItems.canister_napalm, 1));

		addRecipe(new OreDictStack(MINGRADE.ingot()), new OreDictStack(STEEL.ingot()), new ItemStack(ModItems.ingot_advanced_alloy, 2));
		addRecipe(new OreDictStack(MINGRADE.dust()), new OreDictStack(STEEL.ingot()), new ItemStack(ModItems.ingot_advanced_alloy, 2));
		addRecipe(new OreDictStack(MINGRADE.ingot()), new OreDictStack(STEEL.dust()), new ItemStack(ModItems.ingot_advanced_alloy, 2));
		addRecipe(new OreDictStack(MINGRADE.dust()), new OreDictStack(STEEL.dust()), new ItemStack(ModItems.ingot_advanced_alloy, 2));

		addRecipe(new OreDictStack(W.ingot()), new OreDictStack(SA326.nugget()), new ItemStack(ModItems.ingot_magnetized_tungsten, 1));
		addRecipe(new OreDictStack(W.dust()), new OreDictStack(SA326.nugget()), new ItemStack(ModItems.ingot_magnetized_tungsten, 1));
		addRecipe(new OreDictStack(IRON.crystal()), new OreDictStack(SA326.nugget()), new ItemStack(ModItems.lodestone, 1));

		addRecipe(new ComparableStack(ModItems.plate_mixed), new OreDictStack(GOLD.plate()), new ItemStack(ModItems.plate_paa, 2));

		addRecipe(new OreDictStack(STEEL.ingot()), new OreDictStack(W.ingot()), new ItemStack(ModItems.ingot_dura_steel, 2));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(W.ingot()), new ItemStack(ModItems.ingot_dura_steel, 2));
		addRecipe(new OreDictStack(STEEL.ingot()), new OreDictStack(W.dust()), new ItemStack(ModItems.ingot_dura_steel, 2));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(W.dust()), new ItemStack(ModItems.ingot_dura_steel, 2));

		addRecipe(new OreDictStack(STEEL.ingot()), new OreDictStack(CO.ingot()), new ItemStack(ModItems.ingot_dura_steel, 3));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(CO.ingot()), new ItemStack(ModItems.ingot_dura_steel, 3));
		addRecipe(new OreDictStack(STEEL.ingot()), new OreDictStack(CO.dust()), new ItemStack(ModItems.ingot_dura_steel, 3));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(CO.dust()), new ItemStack(ModItems.ingot_dura_steel, 3));

		addRecipe(new OreDictStack(BIGMT.ingot()), new ComparableStack(ModItems.powder_meteorite), new ItemStack(ModItems.ingot_starmetal, 2));

		addRecipe(new OreDictStack(STEEL.ingot()), new OreDictStack(TC99.nugget()), new ItemStack(ModItems.ingot_tcalloy, 1));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(TC99.nugget()), new ItemStack(ModItems.ingot_tcalloy, 1));

		addRecipe(new OreDictStack(STEEL.ingot()), new OreDictStack(CD.nugget()), new ItemStack(ModItems.ingot_cdalloy, 1));
		addRecipe(new OreDictStack(STEEL.dust()), new OreDictStack(CD.nugget()), new ItemStack(ModItems.ingot_cdalloy, 1));

		addRecipe(new ComparableStack(Item.getItemFromBlock(ModBlocks.block_meteor)), new OreDictStack(CO.ingot()), new ItemStack(ModItems.ingot_meteorite));
		addRecipe(new ComparableStack(Item.getItemFromBlock(ModBlocks.block_meteor)), new OreDictStack(CO.dust()), new ItemStack(ModItems.ingot_meteorite));

		addRecipe(new ComparableStack(ModItems.meteorite_sword_hardened), new OreDictStack(CO.ingot()), new ItemStack(ModItems.meteorite_sword_alloyed));
		addRecipe(new ComparableStack(ModItems.meteorite_sword_hardened), new OreDictStack(CO.dust()), new ItemStack(ModItems.meteorite_sword_alloyed));

		if (GeneralConfig.enableBabyMode) {
			addRecipe(new ComparableStack(ModItems.canister_generic), new OreDictStack(COAL.gem()), ItemFluidCanister.getFullCanister(ModForgeFluids.oil));
		}
	}

	public static void registerFuels() {
		addFuel(new OreDictStack(COAL.gem()), 200);
		addFuel(new OreDictStack(COAL.dust()), 220);
		addFuel(new OreDictStack(COAL.block()), 2000);
		addFuel(new OreDictStack(LIGNITE.gem()), 150);
		addFuel(new OreDictStack(LIGNITE.dust()), 150);
		addFuel(new OreDictStack(LIGNITE.block()), 1500);
		addFuel(new ComparableStack(ModItems.briquette_lignite), 200);
		addFuel(new OreDictStack("gemCharcoal"), 150);
		addFuel(new OreDictStack("blockCharcoal"), 1500);
		addFuel(new OreDictStack("fuelCoke"), 400);
		addFuel(new OreDictStack(ANY_COKE.gem()), 400);
		addFuel(new OreDictStack(ANY_COKE.block()), 4000);
		addFuel(new ComparableStack(Items.LAVA_BUCKET), 12800);
		addFuel(new ComparableStack(Items.BLAZE_ROD), 1000);
		addFuel(new ComparableStack(Items.BLAZE_POWDER), 300);
		addFuel(new ComparableStack(Items.COAL, 1, 1), 200);
		addFuel(new OreDictStack(INFERNAL.gem()), 300);
		addFuel(new OreDictStack(INFERNAL.block()), 3000);
		addFuel(new ComparableStack(ModItems.solid_fuel), 400);
		addFuel(new ComparableStack(ModItems.solid_fuel_presto), 800);
		addFuel(new ComparableStack(ModItems.solid_fuel_presto_triplet), 2400);
		addFuel(new ComparableStack(ModBlocks.block_solid_fuel), 4000);
		addFuel(new ComparableStack(ModBlocks.block_solid_fuel_presto), 8000);
		addFuel(new ComparableStack(ModBlocks.block_solid_fuel_presto_triplet), 12800);
	}
	public static void addRecipe(AStack inputTop, AStack inputBottom, ItemStack output) {
		diRecipes.put(new Pair<>(inputTop, inputBottom), output);
		diRecipes.put(new Pair<>(inputBottom, inputTop), output);
	}

	public static void removeRecipe(AStack inputTop, AStack inputBottom) {
		diRecipes.remove(new Pair<>(inputTop, inputBottom));
		diRecipes.remove(new Pair<>(inputBottom, inputTop));
	}

	public static void removeRecipe(ItemStack output) {
		diRecipes.values().removeIf(value -> areItemStacksEqual(value, output));
	}

	public static void addFuel(AStack fuel, int power) {
		diFuels.put(fuel, power);
	}

	public static void removeFuel(AStack fuel) {
		diFuels.remove(fuel);
	}

	private static OreDictStack[] getOreStacks(ItemStack stack) {
		int[] ids = OreDictionary.getOreIDs(stack);
		OreDictStack[] res = new OreDictStack[ids.length];
		for (int i = 0; ids.length > i; i++) {
			res[i] = new OreDictStack(OreDictionary.getOreName(ids[i]));
		}
		return res;
	}

	public static ItemStack getFurnaceProcessingResult(ItemStack stack1, ItemStack stack2) {
		if (stack1 == null || stack1.isEmpty() || stack2 == null || stack2.isEmpty()) {
			return null;
		}

		ComparableStack comp1 = new ComparableStack(stack1.getItem(), 1, stack1.getItemDamage());
		ComparableStack comp2 = new ComparableStack(stack2.getItem(), 1, stack2.getItemDamage());
		boolean hasNbt1 = stack1.hasTagCompound();
		boolean hasNbt2 = stack2.hasTagCompound();
		ComparableStack nbt1 = hasNbt1 ? new NbtComparableStack(stack1).makeSingular() : null;
		ComparableStack nbt2 = hasNbt2 ? new NbtComparableStack(stack2).makeSingular() : null;

		ItemStack outputItem = diRecipes.get(new Pair<>(comp1, comp2));
		if (outputItem != null) return outputItem.copy();

		if (hasNbt1) {
			outputItem = diRecipes.get(new Pair<>(nbt1, comp2));
			if (outputItem != null) return outputItem.copy();
		}
		if (hasNbt2) {
			outputItem = diRecipes.get(new Pair<>(comp1, nbt2));
			if (outputItem != null) return outputItem.copy();
		}
		if (hasNbt1 && hasNbt2) {
			outputItem = diRecipes.get(new Pair<>(nbt1, nbt2));
			if (outputItem != null) return outputItem.copy();
		}

		OreDictStack[] ores1 = getOreStacks(stack1);
		OreDictStack[] ores2 = getOreStacks(stack2);

		for (OreDictStack ore1 : ores1) {
			outputItem = diRecipes.get(new Pair<>(ore1, comp2));
			if (outputItem != null) return outputItem.copy();
			if (hasNbt2) {
				outputItem = diRecipes.get(new Pair<>(ore1, nbt2));
				if (outputItem != null) return outputItem.copy();
			}
		}

		for (OreDictStack ore2 : ores2) {
			outputItem = diRecipes.get(new Pair<>(comp1, ore2));
			if (outputItem != null) return outputItem.copy();
			if (hasNbt1) {
				outputItem = diRecipes.get(new Pair<>(nbt1, ore2));
				if (outputItem != null) return outputItem.copy();
			}
		}

		for (OreDictStack ore1 : ores1) {
			for (OreDictStack ore2 : ores2) {
				outputItem = diRecipes.get(new Pair<>(ore1, ore2));
				if (outputItem != null) return outputItem.copy();
			}
		}

		return null;
	}

	public static int getItemPower(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return 0;
		}
		Integer power = stack.hasTagCompound()
				? diFuels.get(new NbtComparableStack(stack).makeSingular())
				: diFuels.get(new ComparableStack(stack.getItem(), 1, stack.getItemDamage()));
		if (power != null && power > 0) {
			return power;
		}
		for (int id : OreDictionary.getOreIDs(stack)) {
			power = diFuels.get(new OreDictStack(OreDictionary.getOreName(id)));
			if (power != null && power > 0) {
				return power;
			}
		}
		return 0;
	}

	public static int toInt(Integer i) {
		return i == null ? 0 : i;
	}

	public static List<ItemStack> getAlloyFuels() {
		List<ItemStack> fuels = new ArrayList<>();
		for (AStack entry : DiFurnaceRecipes.diFuels.keySet()) {
			fuels.addAll(entry.getStackList());
		}
		return fuels;
	}
}
