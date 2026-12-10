package com.hbm.items.special;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import com.hbm.config.GeneralConfig;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.handler.ArmorUtil;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.I18nUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemCustomLore extends Item {

	private EnumRarity rarity;
	private static int setSize = 0;

	private static Set<Item> epicItems;
	private static Set<Item> rareItems;
	private static Set<Item> uncommonItems;
	private static Set<Item> glintItems;

	public ItemCustomLore(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setCreativeTab(MainRegistry.controlTab);
		ModItems.ALL_ITEMS.add(this);
	}

	private static void addLines(List<String> list, String key) {
		String resolved = I18nUtil.resolveKey(key);
		for (String line : resolved.split("\\$")) {
			list.add(line);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flagIn) {
		String unloc = this.getTranslationKey() + ".desc";
		String loc = I18nUtil.resolveKey(unloc);

		if (!unloc.equals(loc)) {
			for (String s : loc.split("\\$")) {
				list.add(s);
			}
		}

		if (this == ModItems.powder_asbestos) {
			list.add(TextFormatting.ITALIC + I18nUtil.resolveKey("desc.lore.powder_asbestos"));
		} else if (this == ModItems.bismuth_tool) {
			addLines(list, "desc.lore.bismuth_tool");
		} else if (this == ModItems.iv_empty) {
			list.add(I18nUtil.resolveKey("desc.ivempty"));
		} else if (this == ModItems.radaway) {
			list.add(I18nUtil.resolveKey("desc.radamount", -250));
			list.add(I18nUtil.resolveKey("desc.radspeed", -25));
			list.add(I18nUtil.resolveKey("desc.duration", 10));
		} else if (this == ModItems.radaway_strong) {
			list.add(I18nUtil.resolveKey("desc.radamount", -500));
			list.add(I18nUtil.resolveKey("desc.radspeed", -100));
			list.add(I18nUtil.resolveKey("desc.duration", 5));
		} else if (this == ModItems.radaway_flush) {
			list.add(I18nUtil.resolveKey("desc.radamount", -1000));
			list.add(I18nUtil.resolveKey("desc.radspeed", -400));
			list.add(I18nUtil.resolveKey("desc.duration", 2.5));
		} else if (this == ModItems.ingot_schraranium) {
			if (GeneralConfig.enableBabyMode) {
				list.add("Peer can go die, I'm not putting any retarded niko stuff in the mod.");
			} else {
				list.add(I18nUtil.resolveKey("desc.lore.ingot_schraranium"));
			}
		} else if (this == ModItems.ingot_fiberglass) {
			list.add(I18nUtil.resolveKey("desc.lore.ingot_fiberglass"));
		} else if (this == ModItems.missile_soyuz_lander) {
			list.add(I18nUtil.resolveKey("desc.lore.missile_soyuz_lander"));
		} else if (this == ModItems.book_of_) {
			list.add("Denn wer den Walzer richtig tritt,");
			list.add("der ist auch für den Abgang fit.");
		} else if (this == ModItems.watch) {
			addLines(list, "desc.lore.watch");
		} else if (this == ModItems.reacher) {
			addLines(list, "desc.lore.reacher");
		} else if (this == ModItems.crystal_horn) {
			list.add(I18nUtil.resolveKey(MainRegistry.polaroidID == 11 ? "desc.lore.crystal_horn.p11" : "desc.lore.crystal_horn"));
		} else if (this == ModItems.crystal_charred) {
			list.add(I18nUtil.resolveKey(MainRegistry.polaroidID == 11 ? "desc.lore.crystal_charred.p11" : "desc.lore.crystal_charred"));
		} else if (this == ModItems.ingot_asbestos) {
			list.add(TextFormatting.ITALIC + I18nUtil.resolveKey("desc.lore.ingot_asbestos"));
		} else if (this == ModItems.entanglement_kit) {
			addLines(list, "desc.lore.entanglement_kit");
		} else if (this == ModItems.ams_focus_limiter) {
			addLines(list, "desc.lore.ams_focus_limiter");
		} else if (this == ModItems.ams_focus_booster) {
			addLines(list, "desc.lore.ams_focus_booster");
		} else if (this == ModItems.ams_muzzle) {
			list.add(I18nUtil.resolveKey("desc.lore.ams_muzzle"));
		} else if (this == ModItems.powder_poison) {
			addLines(list, "desc.lore.powder_poison");
		} else if (this == ModItems.pellet_cluster) {
			addLines(list, "desc.lore.pellet_cluster");
		} else if (this == ModItems.powder_fire) {
			addLines(list, "desc.lore.powder_fire");
		} else if (this == ModItems.pellet_gas) {
			addLines(list, "desc.lore.pellet_gas");
		} else if (this == ModItems.powder_tektite) {
			list.add(I18nUtil.resolveKey("desc.lore.powder_tektite"));
		} else if (this == ModItems.igniter) {
			addLines(list, "desc.lore.igniter");
		} else if (this == ModItems.overfuse) {
			list.add(I18nUtil.resolveKey("desc.lore.overfuse"));
		} else if (this == ModItems.tritium_deuterium_cake) {
			addLines(list, "desc.lore.tritium_deuterium_cake");
		} else if (this == ModItems.pin) {
			list.add(I18nUtil.resolveKey("desc.lore.pin"));
			EntityPlayer player = Minecraft.getMinecraft().player;
			if (player != null) {
				boolean hasJacket = ArmorUtil.checkArmorPiece(player, ModItems.jackt, 2) || ArmorUtil.checkArmorPiece(player, ModItems.jackt2, 2);
				list.add(I18nUtil.resolveKey(hasJacket ? "desc.lore.pin.jacket" : "desc.lore.pin.normal"));
			}
		} else if (this == ModItems.key_red) {
			if (MainRegistry.polaroidID == 11) {
				list.add(TextFormatting.DARK_RED + "" + TextFormatting.BOLD + "e");
			} else {
				list.add(I18nUtil.resolveKey("desc.lore.key_red"));
			}
		} else if (this == ModItems.crystal_energy) {
			addLines(list, "desc.lore.crystal_energy");
		} else if (this == ModItems.pellet_coolant) {
			addLines(list, "desc.lore.pellet_coolant");
		} else if (this == ModItems.fuse) {
			addLines(list, "desc.lore.fuse");
		} else if (this == ModItems.gun_super_shotgun) {
			list.add(I18nUtil.resolveKey("desc.lore.gun_super_shotgun"));
		} else if (this == ModItems.burnt_bark) {
			list.add(I18nUtil.resolveKey("desc.lore.burnt_bark"));
		} else if (this == ModItems.flame_pony) {
			list.add(I18nUtil.resolveKey("desc.flamepony"));
		} else if (this == ModItems.flame_conspiracy) {
			list.add(I18nUtil.resolveKey("desc.flameconspiracy"));
		} else if (this == ModItems.flame_politics) {
			list.add(I18nUtil.resolveKey("desc.flamepolitics"));
		} else if (this == ModItems.flame_opinion) {
			list.add(I18nUtil.resolveKey("desc.flameopinion"));
		} else if (this == ModItems.ingot_neptunium) {
			list.add(I18nUtil.resolveKey(MainRegistry.polaroidID == 11 ? "desc.lore.ingot_neptunium.p11" : "desc.lore.ingot_neptunium"));
		} else if (this == ModItems.pellet_rtg) {
			list.add(I18nUtil.resolveKey(MainRegistry.polaroidID == 11 ? "desc.lore.pellet_rtg.p11" : "desc.lore.pellet_rtg"));
		} else if (this == ModItems.rod_lithium) {
			list.add(I18nUtil.resolveKey("desc.lore.rod_lithium"));
		} else if (this == ModItems.rod_dual_lithium) {
			list.add(I18nUtil.resolveKey("desc.lore.rod_dual_lithium"));
		} else if (this == ModItems.rod_quad_lithium) {
			list.add(I18nUtil.resolveKey("desc.lore.rod_quad_lithium"));
		} else if (this == ModItems.ingot_combine_steel) {
			list.add(I18nUtil.resolveKey("desc.lore.ingot_combine_steel"));
		} else if (this == ModItems.ingot_euphemium) {
			list.add(I18nUtil.resolveKey("desc.lore.ingot_euphemium"));
		} else if (this == ModItems.powder_euphemium) {
			addLines(list, "desc.lore.powder_euphemium");
		} else if (this == ModItems.nugget_euphemium) {
			addLines(list, "desc.lore.nugget_euphemium");
		} else if (this == ModItems.rod_quad_euphemium) {
			addLines(list, "desc.lore.rod_quad_euphemium");
		} else if (this == ModItems.pellet_rtg_polonium) {
			list.add(I18nUtil.resolveKey(MainRegistry.polaroidID == 11 ? "desc.lore.pellet_rtg_polonium.p11" : "desc.lore.pellet_rtg_polonium"));
		} else if (this == ModItems.mech_key) {
			list.add(I18nUtil.resolveKey("desc.lore.mech_key"));
		} else if (this == ModItems.nugget_mox_fuel) {
			list.add(I18nUtil.resolveKey("desc.lore.nugget_mox_fuel"));
		} else if (this == ModItems.billet_mox_fuel) {
			list.add(TextFormatting.ITALIC + I18nUtil.resolveKey("desc.lore.billet_mox_fuel"));
		} else if (this == ModItems.ingot_lanthanium) {
			list.add(I18nUtil.resolveKey("desc.lore.ingot_lanthanium"));
		} else if (this == ModItems.ingot_gh336 || this == ModItems.billet_gh336 || this == ModItems.nugget_gh336) {
			list.add(I18nUtil.resolveKey("desc.lore.gh336"));
		} else if (this == ModItems.billet_flashlead) {
			list.add(I18nUtil.resolveKey("desc.lore.billet_flashlead"));
		} else if (this == ModItems.ingot_tantalium || this == ModItems.nugget_tantalium || this == ModItems.gem_tantalium || this == ModItems.powder_tantalium) {
			list.add(I18nUtil.resolveKey("desc.lore.tantalium"));
		} else if (this == ModItems.euphemium_capacitor) {
			list.add(I18nUtil.resolveKey("desc.lore.euphemium_capacitor"));
		} else if (this == ModItems.factory_core_titanium || this == ModItems.factory_core_advanced) {
			list.add(I18nUtil.resolveKey("desc.lore.factory_core"));
		} else if (this == ModItems.undefined && world != null) {
			if (world.rand.nextInt(10) == 0) {
				list.add(TextFormatting.DARK_RED + "UNDEFINED");
			} else {
				Random rand = new Random(System.currentTimeMillis() / 500);
				if (setSize == 0) {
					setSize = Item.REGISTRY.getKeys().size();
				}
				int r = rand.nextInt(setSize);
				Item item = Item.getItemById(r);
				if (item != null) {
					list.add(new ItemStack(item).getDisplayName());
				} else {
					list.add(TextFormatting.RED + "ERROR #" + r);
				}
			}
		}
	}
	@Override
	public EnumRarity getRarity(ItemStack stack) {
		if (epicItems == null) {
			initItemSets();
		}
		if (epicItems.contains(this)) {
			return EnumRarity.EPIC;
		}
		if (rareItems.contains(this) || ItemCell.hasFluid(stack, ModForgeFluids.sas3)) {
			return EnumRarity.RARE;
		}
		if (uncommonItems.contains(this)) {
			return EnumRarity.UNCOMMON;
		}
		return this.rarity != null ? this.rarity : EnumRarity.COMMON;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean hasEffect(ItemStack stack) {
		if (glintItems == null) {
			initItemSets();
		}
		if (glintItems.contains(this)) {
			return true;
		}
		return super.hasEffect(stack);
	}

	public ItemCustomLore setRarity(EnumRarity rarity) {
		this.rarity = rarity;
		return this;
	}

	private static void initItemSets() {
		Set<Item> epic = new HashSet<>();
		Collections.addAll(epic,
				ModItems.plate_euphemium, ModItems.ingot_euphemium, ModItems.ingot_osmiridium,
				ModItems.ingot_astatine, ModItems.ingot_iodine, ModItems.ingot_i131,
				ModItems.ingot_strontium, ModItems.ingot_sr90, ModItems.ingot_cobalt,
				ModItems.ingot_co60, ModItems.ingot_bromine, ModItems.ingot_tennessine,
				ModItems.ingot_cerium, ModItems.ingot_caesium, ModItems.ingot_niobium,
				ModItems.ingot_neodymium, ModItems.ingot_gh336, ModItems.euphemium_capacitor,
				ModItems.nugget_euphemium, ModItems.nugget_osmiridium, ModItems.nugget_strontium,
				ModItems.nugget_sr90, ModItems.nugget_cobalt, ModItems.nugget_co60,
				ModItems.nugget_gh336, ModItems.billet_gh336, ModItems.billet_co60,
				ModItems.billet_sr90, ModItems.powder_neptunium, ModItems.powder_euphemium,
				ModItems.powder_osmiridium, ModItems.powder_iodine, ModItems.powder_i131,
				ModItems.powder_strontium, ModItems.powder_sr90, ModItems.powder_astatine,
				ModItems.powder_at209, ModItems.powder_cobalt, ModItems.powder_co60,
				ModItems.powder_bromine, ModItems.powder_niobium, ModItems.powder_cerium,
				ModItems.powder_neodymium, ModItems.powder_tennessine, ModItems.powder_xe135,
				ModItems.powder_caesium, ModItems.powder_cs137, ModItems.powder_nitan_mix,
				ModItems.powder_spark_mix, ModItems.powder_magic, ModItems.powder_sr90_tiny,
				ModItems.powder_iodine_tiny, ModItems.powder_i131_tiny, ModItems.powder_co60_tiny,
				ModItems.powder_cobalt_tiny, ModItems.powder_niobium_tiny, ModItems.powder_cerium_tiny,
				ModItems.powder_neodymium_tiny, ModItems.powder_xe135_tiny, ModItems.powder_cs137_tiny,
				ModItems.nugget_daffergon, ModItems.powder_daffergon, ModItems.ingot_daffergon,
				ModItems.bathwater_mk3, ModItems.rod_euphemium, ModItems.rod_quad_euphemium,
				ModItems.rod_daffergon, ModItems.watch, ModItems.undefined);
		epicItems = epic;

		Set<Item> rare = new HashSet<>();
		Collections.addAll(rare,
				ModItems.ingot_schrabidium, ModItems.ingot_schraranium, ModItems.ingot_schrabidate,
				ModItems.ingot_saturnite, ModItems.ingot_solinium, ModItems.nugget_schrabidium,
				ModItems.nugget_solinium, ModItems.ingot_electronium, ModItems.billet_solinium,
				ModItems.billet_schrabidium, ModItems.powder_schrabidate, ModItems.powder_schrabidium,
				ModItems.wire_schrabidium, ModItems.plate_schrabidium, ModItems.plate_saturnite,
				ModItems.circuit_schrabidium, ModItems.gun_revolver_schrabidium_ammo,
				ModItems.powder_unobtainium, ModItems.nugget_unobtainium, ModItems.ingot_unobtainium,
				ModItems.nugget_unobtainium_greater, ModItems.nugget_unobtainium_lesser,
				ModItems.billet_unobtainium, ModItems.solinium_core, ModItems.powder_impure_osmiridium,
				ModItems.crystal_osmiridium, ModItems.crystal_schrabidium, ModItems.crystal_schraranium,
				ModItems.crystal_trixite, ModItems.rod_unobtainium, ModItems.rod_schrabidium,
				ModItems.rod_dual_schrabidium, ModItems.rod_quad_schrabidium,
				ModItems.rod_dual_solinium, ModItems.rod_quad_solinium);
		rareItems = rare;

		Set<Item> uncommon = new HashSet<>();
		Collections.addAll(uncommon,
				ModItems.bathwater_mk2, ModItems.plate_paa, ModItems.cladding_paa,
				ModItems.ammo_566_gold, ModItems.gun_revolver_cursed_ammo, ModItems.powder_power,
				ModItems.powder_yellowcake, ModItems.billet_australium,
				ModItems.billet_australium_greater, ModItems.billet_australium_lesser,
				ModItems.ingot_australium, ModItems.ingot_weidanium, ModItems.ingot_reiium,
				ModItems.ingot_verticium, ModItems.powder_paleogenite, ModItems.powder_paleogenite_tiny,
				ModItems.nugget_australium, ModItems.nugget_australium_greater,
				ModItems.nugget_australium_lesser, ModItems.nugget_weidanium,
				ModItems.nugget_reiium, ModItems.nugget_verticium, ModItems.powder_australium,
				ModItems.powder_weidanium, ModItems.powder_reiium, ModItems.powder_verticium);
		uncommonItems = uncommon;

		Set<Item> glint = new HashSet<>();
		Collections.addAll(glint,
				ModItems.rune_isa, ModItems.rune_dagaz, ModItems.rune_hagalaz,
				ModItems.rune_jera, ModItems.rune_thurisaz, ModItems.egg_balefire_shard,
				ModItems.egg_balefire, ModItems.coin_maskman, ModItems.coin_radiation,
				ModItems.coin_worm, ModItems.coin_ufo, ModItems.coin_creeper);
		glintItems = glint;
	}
}
