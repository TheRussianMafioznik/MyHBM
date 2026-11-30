package com.hbm.inventory;

import static com.hbm.inventory.OreDictManager.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.items.ModItems;
import com.hbm.util.Tuple.Pair;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class PressRecipes {

	public enum PressType {
		NONE,
		FLAT,
		PLATE,
		WIRE,
		CIRCUIT,
		THREEFIFESEVEN,
		FOURFOUR,
		NINE,
		FIVEZERO
	}

	public static final LinkedHashMap<Pair<PressType, AStack>, ItemStack> pressRecipes = new LinkedHashMap<>();

	public static void addRecipe(PressType stamp, AStack input, ItemStack output) {
		if (!input.getStackList().isEmpty()) {
			pressRecipes.put(new Pair<>(stamp, input), output);
		}
	}

	public static void registerOverrides() {
		addRecipe(PressType.FLAT, new OreDictStack(COAL.dust()), new ItemStack(Items.COAL));
		addRecipe(PressType.FLAT, new OreDictStack("dustQuartz"), new ItemStack(Items.QUARTZ));
		addRecipe(PressType.FLAT, new OreDictStack(NETHERQUARTZ.dust()), new ItemStack(Items.QUARTZ));
		addRecipe(PressType.FLAT, new OreDictStack(LAPIS.dust()), new ItemStack(Items.DYE, 1, 4));
		addRecipe(PressType.FLAT, new OreDictStack(DIAMOND.dust()), new ItemStack(Items.DIAMOND));
		addRecipe(PressType.FLAT, new OreDictStack(EMERALD.dust()), new ItemStack(Items.EMERALD));
		addRecipe(PressType.FLAT, new ComparableStack(ModItems.pellet_coal), new ItemStack(Items.DIAMOND));
		addRecipe(PressType.FLAT, new ComparableStack(ModItems.biomass), new ItemStack(ModItems.biomass_compressed));
		addRecipe(PressType.FLAT, new ComparableStack(ModItems.powder_lignite), new ItemStack(ModItems.briquette_lignite));
		addRecipe(PressType.FLAT, new ComparableStack(ModItems.meteorite_sword_reforged), new ItemStack(ModItems.meteorite_sword_hardened));
		addRecipe(PressType.FLAT, new OreDictStack("fuelCoke"), new ItemStack(ModItems.ingot_graphite));
		addRecipe(PressType.FLAT, new OreDictStack("sugarcane"), new ItemStack(Items.PAPER, 2));
		addRecipe(PressType.FLAT, new ComparableStack(Blocks.LOG, 1, 3), new ItemStack(ModItems.ball_resin, 1));

		addRecipe(PressType.PLATE, new OreDictStack(IRON.ingot()), new ItemStack(ModItems.plate_iron));
		addRecipe(PressType.PLATE, new OreDictStack(GOLD.ingot()), new ItemStack(ModItems.plate_gold));
		addRecipe(PressType.PLATE, new OreDictStack(TI.ingot()), new ItemStack(ModItems.plate_titanium));
		addRecipe(PressType.PLATE, new OreDictStack(AL.ingot()), new ItemStack(ModItems.plate_aluminium));
		addRecipe(PressType.PLATE, new OreDictStack(STEEL.ingot()), new ItemStack(ModItems.plate_steel));
		addRecipe(PressType.PLATE, new OreDictStack(PB.ingot()), new ItemStack(ModItems.plate_lead));
		addRecipe(PressType.PLATE, new OreDictStack(CU.ingot()), new ItemStack(ModItems.plate_copper));
		addRecipe(PressType.PLATE, new OreDictStack("ingotAdvanced"), new ItemStack(ModItems.plate_advanced_alloy));
		addRecipe(PressType.PLATE, new OreDictStack(ALLOY.ingot()), new ItemStack(ModItems.plate_advanced_alloy));
		addRecipe(PressType.PLATE, new OreDictStack(SA326.ingot()), new ItemStack(ModItems.plate_schrabidium));
		addRecipe(PressType.PLATE, new OreDictStack(CMB.ingot()), new ItemStack(ModItems.plate_combine_steel));
		addRecipe(PressType.PLATE, new OreDictStack(BIGMT.ingot()), new ItemStack(ModItems.plate_saturnite));

		addRecipe(PressType.WIRE, new OreDictStack(AL.ingot()), new ItemStack(ModItems.wire_aluminium, 8));
		addRecipe(PressType.WIRE, new OreDictStack(CU.ingot()), new ItemStack(ModItems.wire_copper, 8));
		addRecipe(PressType.WIRE, new OreDictStack(PB.ingot()), new ItemStack(ModItems.wire_lead, 8));
		addRecipe(PressType.WIRE, new OreDictStack(W.ingot()), new ItemStack(ModItems.wire_tungsten, 8));
		addRecipe(PressType.WIRE, new OreDictStack(MINGRADE.ingot()), new ItemStack(ModItems.wire_red_copper, 8));
		addRecipe(PressType.WIRE, new OreDictStack(GOLD.ingot()), new ItemStack(ModItems.wire_gold, 8));
		addRecipe(PressType.WIRE, new OreDictStack(SA326.ingot()), new ItemStack(ModItems.wire_schrabidium, 8));
		addRecipe(PressType.WIRE, new OreDictStack("ingotAdvanced"), new ItemStack(ModItems.wire_advanced_alloy, 8));
		addRecipe(PressType.WIRE, new OreDictStack(ALLOY.ingot()), new ItemStack(ModItems.wire_advanced_alloy, 8));
		addRecipe(PressType.WIRE, new OreDictStack(MAGTUNG.ingot()), new ItemStack(ModItems.wire_magnetized_tungsten, 8));

		addRecipe(PressType.CIRCUIT, new ComparableStack(ModItems.circuit_raw), new ItemStack(ModItems.circuit_aluminium));
		addRecipe(PressType.CIRCUIT, new ComparableStack(ModItems.circuit_bismuth_raw), new ItemStack(ModItems.circuit_bismuth));
		addRecipe(PressType.CIRCUIT, new ComparableStack(ModItems.circuit_arsenic_raw), new ItemStack(ModItems.circuit_arsenic));
		addRecipe(PressType.CIRCUIT, new ComparableStack(ModItems.circuit_tantalium_raw), new ItemStack(ModItems.circuit_tantalium));

		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_iron), new ItemStack(ModItems.gun_revolver_iron_ammo));
		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_steel), new ItemStack(ModItems.gun_revolver_ammo));
		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_lead), new ItemStack(ModItems.gun_revolver_lead_ammo));
		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_gold), new ItemStack(ModItems.gun_revolver_gold_ammo));
		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_schrabidium), new ItemStack(ModItems.gun_revolver_schrabidium_ammo));
		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_nightmare), new ItemStack(ModItems.gun_revolver_nightmare_ammo));
		addRecipe(PressType.THREEFIFESEVEN, new ComparableStack(ModItems.assembly_desh), new ItemStack(ModItems.ammo_357_desh));
		addRecipe(PressType.THREEFIFESEVEN, new OreDictStack(STEEL.ingot()), new ItemStack(ModItems.gun_revolver_cursed_ammo));

		addRecipe(PressType.FOURFOUR, new ComparableStack(ModItems.assembly_nopip), new ItemStack(ModItems.ammo_44));

		addRecipe(PressType.NINE, new ComparableStack(ModItems.assembly_smg), new ItemStack(ModItems.ammo_9mm));
		addRecipe(PressType.NINE, new ComparableStack(ModItems.assembly_uzi), new ItemStack(ModItems.ammo_22lr));
		addRecipe(PressType.NINE, new OreDictStack(GOLD.ingot()), new ItemStack(ModItems.ammo_566_gold));
		addRecipe(PressType.NINE, new ComparableStack(ModItems.assembly_lacunae), new ItemStack(ModItems.ammo_5mm));
		addRecipe(PressType.NINE, new ComparableStack(ModItems.assembly_556), new ItemStack(ModItems.ammo_556));

		addRecipe(PressType.FIVEZERO, new ComparableStack(ModItems.assembly_calamity), new ItemStack(ModItems.ammo_50bmg));
		addRecipe(PressType.FIVEZERO, new ComparableStack(ModItems.assembly_actionexpress), new ItemStack(ModItems.ammo_50ae));
	}
	public static PressType getStampType(Item stamp) {
		if (stamps_flat.contains(stamp)) {
			return PressType.FLAT;
		}
		if (stamps_plate.contains(stamp)) {
			return PressType.PLATE;
		}
		if (stamps_wire.contains(stamp)) {
			return PressType.WIRE;
		}
		if (stamps_circuit.contains(stamp)) {
			return PressType.CIRCUIT;
		}
		if (stamps_357.contains(stamp)) {
			return PressType.THREEFIFESEVEN;
		}
		if (stamps_44.contains(stamp)) {
			return PressType.FOURFOUR;
		}
		if (stamps_9.contains(stamp)) {
			return PressType.NINE;
		}
		if (stamps_50.contains(stamp)) {
			return PressType.FIVEZERO;
		}
		return PressType.NONE;
	}

	public static List<ItemStack> toStack(List<Item> iList) {
		List<ItemStack> iStamps = new ArrayList<>(iList.size());
		for (Item i : iList) {
			iStamps.add(new ItemStack(i));
		}
		return iStamps;
	}

	public static List<ItemStack> getStampList(PressType pType) {
		if (pType == PressType.FLAT) {
			return toStack(stamps_flat);
		}
		if (pType == PressType.PLATE) {
			return toStack(stamps_plate);
		}
		if (pType == PressType.WIRE) {
			return toStack(stamps_wire);
		}
		if (pType == PressType.CIRCUIT) {
			return toStack(stamps_circuit);
		}
		if (pType == PressType.THREEFIFESEVEN) {
			return toStack(stamps_357);
		}
		if (pType == PressType.FOURFOUR) {
			return toStack(stamps_44);
		}
		if (pType == PressType.NINE) {
			return toStack(stamps_9);
		}
		if (pType == PressType.FIVEZERO) {
			return toStack(stamps_50);
		}
		return Collections.emptyList();
	}

	public static ItemStack getPressResult(ItemStack input, ItemStack stamp) {
		if (input == null || input.isEmpty() || stamp == null || stamp.isEmpty()) {
			return null;
		}

		PressType pType = getStampType(stamp.getItem());
		if (pType == PressType.NONE) {
			return null;
		}

		return getPressOutput(pType, input);
	}

	public static ItemStack getPressOutput(PressType pType, ItemStack input) {
		ItemStack singleInput = new ItemStack(input.getItem(), 1, input.getItemDamage());
		ItemStack outputItem = pressRecipes.get(new Pair<>(pType, new ComparableStack(singleInput)));
		if (outputItem != null) {
			return outputItem;
		}

		int[] ids = OreDictionary.getOreIDs(singleInput);
		for (int id : ids) {
			OreDictStack oreStack = new OreDictStack(OreDictionary.getOreName(id));
			outputItem = pressRecipes.get(new Pair<>(pType, oreStack));
			if (outputItem != null) {
				return outputItem;
			}
		}
		return null;
	}

	public static final List<Item> stamps_flat = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_stone_flat,
			ModItems.stamp_iron_flat,
			ModItems.stamp_steel_flat,
			ModItems.stamp_titanium_flat,
			ModItems.stamp_obsidian_flat,
			ModItems.stamp_schrabidium_flat,
			ModItems.stamp_desh_flat,
			ModItems.stamp_advanced_flat));

	public static final List<Item> stamps_plate = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_stone_plate,
			ModItems.stamp_iron_plate,
			ModItems.stamp_steel_plate,
			ModItems.stamp_titanium_plate,
			ModItems.stamp_obsidian_plate,
			ModItems.stamp_schrabidium_plate,
			ModItems.stamp_desh_plate,
			ModItems.stamp_advanced_plate));

	public static final List<Item> stamps_wire = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_stone_wire,
			ModItems.stamp_iron_wire,
			ModItems.stamp_steel_wire,
			ModItems.stamp_titanium_wire,
			ModItems.stamp_obsidian_wire,
			ModItems.stamp_schrabidium_wire,
			ModItems.stamp_desh_wire,
			ModItems.stamp_advanced_wire));

	public static final List<Item> stamps_circuit = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_stone_circuit,
			ModItems.stamp_iron_circuit,
			ModItems.stamp_steel_circuit,
			ModItems.stamp_titanium_circuit,
			ModItems.stamp_obsidian_circuit,
			ModItems.stamp_schrabidium_circuit,
			ModItems.stamp_desh_circuit,
			ModItems.stamp_advanced_circuit));

	public static final List<Item> stamps_357 = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_357,
			ModItems.stamp_desh_357));

	public static final List<Item> stamps_44 = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_44,
			ModItems.stamp_desh_44));

	public static final List<Item> stamps_9 = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_9,
			ModItems.stamp_desh_9));

	public static final List<Item> stamps_50 = Collections.unmodifiableList(Arrays.asList(
			ModItems.stamp_50,
			ModItems.stamp_desh_50));
}
