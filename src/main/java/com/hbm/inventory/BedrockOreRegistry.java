package com.hbm.inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

import com.hbm.config.BedrockOreJsonConfig;
import com.hbm.config.CompatibilityConfig;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.interfaces.Spaghetti;
import com.hbm.lib.Library;
import com.hbm.util.I18nUtil;
import com.hbm.util.WeightedRandomObject;

import net.minecraft.block.Block;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;

@Spaghetti("everything")
public class BedrockOreRegistry {

	private static final String[] OUTPUT_PREFIXES = { "gem", "dust", "ingot", "item", "food" };
	private static final Pattern CAMEL_CASE_PATTERN = Pattern.compile("([A-Z])");

	public static HashMap<Integer, String> oreIndexes = new HashMap<>();
	public static HashMap<String, Integer> oreToIndexes = new HashMap<>();

	public static HashMap<String, String> oreResults = new HashMap<>();
	public static HashMap<String, Integer> oreColors = new HashMap<>();
	public static HashMap<String, String> oreNames = new HashMap<>();
	public static HashMap<String, Integer> oreTiers = new HashMap<>();

	public static HashMap<Integer, List<WeightedRandomObject>> oreCasino = new HashMap<>();

	public static void registerBedrockOres() {
		collectBedrockOres();
		fillOreCasino();
	}

	public static boolean is3DBlock(String ore) {
		for (ItemStack item : OreDictionary.getOres(ore)) {
			if (item != null && !item.isEmpty() && item.getItem() instanceof ItemBlock) {
				return true;
			}
		}
		return false;
	}

	public static boolean isActualItem(String ore) {
		for (ItemStack item : OreDictionary.getOres(ore)) {
			if (item != null && !item.isEmpty() && item.getItem() != Items.AIR) {
				return true;
			}
		}
		return false;
	}

	public static boolean tryRegister(int index, String oreName, String output) {
		if (OreDictionary.doesOreNameExist(output) && isActualItem(output)) {
			oreIndexes.put(index, oreName);
			oreToIndexes.put(oreName, index);
			oreResults.put(oreName, output);
			oreTiers.put(oreName, Math.max(1, 1 + getDirectOreTier(oreName)));
			return true;
		}
		return false;
	}

	public static void collectBedrockOres() {
		int index = 0;
		for (String oreName : OreDictionary.getOreNames()) {
			if (oreName.startsWith("ore") && is3DBlock(oreName) && !CompatibilityConfig.bedrockOreBlacklist.contains(oreName)) {
				String resourceName = oreName.substring(3);
				for (String prefix : OUTPUT_PREFIXES) {
					if (tryRegister(index, oreName, prefix + resourceName)) {
						index++;
						break;
					}
				}
			}
		}
	}

	public static int getOreIndex(String ore) {
		return oreToIndexes.getOrDefault(ore, -1);
	}

	public static int getOreTier(String ore) {
		return oreTiers.getOrDefault(ore, 0);
	}

	public static FluidStack getFluidRequirement(int tier) {
		if (tier == 1) return new FluidStack(ModForgeFluids.acid, 8000);
		if (tier == 2) return new FluidStack(ModForgeFluids.sulfuric_acid, 500);
		if (tier == 3) return new FluidStack(ModForgeFluids.nitric_acid, 500);
		if (tier == 4) return new FluidStack(ModForgeFluids.radiosolvent, 200);
		if (tier == 5) return new FluidStack(ModForgeFluids.schrabidic, 200);
		if (tier == 6) return new FluidStack(ModForgeFluids.uu_matter, 200);
		if (tier > 6) return new FluidStack(ModForgeFluids.liquid_osmiridium, 100);
		return new FluidStack(ModForgeFluids.solvent, 300);
	}

	public static int getTierWeight(int tier) {
		if (1 >= tier) return 64;
		if (tier == 2) return 48;
		if (tier == 3) return 32;
		if (tier == 4) return 8;
		if (tier == 5) return 2;
		return 1;
	}

	public static void fillOreCasino() {
		for (Integer dimID : BedrockOreJsonConfig.dimOres.keySet()) {
			List<WeightedRandomObject> oreWeights = new ArrayList<>();
			for (String oreName : oreResults.keySet()) {
				if (BedrockOreJsonConfig.isOreAllowed(dimID, oreName)) {
					oreWeights.add(new WeightedRandomObject(oreName, getTierWeight(getOreTier(oreName))));
				}
			}
			oreCasino.put(dimID, oreWeights);
		}
	}

	public static String rollOreName(int dimID, Random rand) {
		List<WeightedRandomObject> list = oreCasino.get(dimID);
		if (list == null || list.isEmpty()) return null;
		return WeightedRandom.getRandomItem(rand, list).asString();
	}

	public static int getDirectOreTier(String oreName) {
		int tierCount = 0;
		int tierSum = 0;
		for (ItemStack stack : OreDictionary.getOres(oreName)) {
			Block ore = Block.getBlockFromItem(stack.getItem());
			int tier = ore.getHarvestLevel(ore.getDefaultState());
			if (tier > -1) {
				tierSum += tier;
				tierCount++;
			}
		}
		return tierCount > 0 ? (tierSum / tierCount) : 0;
	}

		public static String getOreName(String oreName) {
		if (oreName == null || 3 >= oreName.length()) {
			return "Unknown";
		}
		String key = "bedrockore." + oreName;
		if (FMLCommonHandler.instance().getSide() == Side.CLIENT && I18n.hasKey(key)) {
			return I18n.format(key).trim();
		}
		String resolved = I18nUtil.resolveKey(key);
		if (!resolved.equals(key)) {
			return resolved.trim();
		}
		return CAMEL_CASE_PATTERN.matcher(oreName.substring(3)).replaceAll(" $1").trim();
	}

	public static void registerOreColors() {
		for (Map.Entry<String, String> entry : oreResults.entrySet()) {
			List<ItemStack> oreResult = OreDictionary.getOres(entry.getValue());
			if (!oreResult.isEmpty()) {
				oreColors.put(entry.getKey(), Library.getColorFromItemStack(oreResult.get(0)));
			}
		}
		registerScannerOreColors();
	}

	//used by Resource Scanner Sat
	public static HashMap<String, Integer> oreScanColors = new HashMap<>();

	public static void registerScannerOreColors() {
		for (String entry : OreDictionary.getOreNames()) {
			if (!entry.startsWith("ore")) continue;
			List<ItemStack> oreResult = OreDictionary.getOres(entry);
			if (!oreResult.isEmpty()) {
				oreScanColors.put(entry, Library.getColorFromItemStack(oreResult.get(0)));
			}
		}
	}

	public static int getOreScanColor(String ore) {
		return oreScanColors.getOrDefault(ore, 0);
	}

	public static ItemStack getResource(String ore) {
		String resName = oreResults.get(ore);
		if (resName == null) {
			return new ItemStack(Items.AIR);
		}
		List<ItemStack> outputs = OreDictionary.getOres(resName);
		if (!outputs.isEmpty()) return outputs.get(0);
		return new ItemStack(Items.AIR);
	}

	public static int getOreColor(String ore) {
		return oreColors.getOrDefault(ore, 0xFFFFFF);
	}
}
