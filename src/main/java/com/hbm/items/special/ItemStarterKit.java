package com.hbm.items.special;

import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.handler.ArmorUtil;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBattery;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.lib.Library;
import com.hbm.util.I18nUtil;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ItemStarterKit extends Item {

	public ItemStarterKit(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.maxStackSize = 1;

		ModItems.ALL_ITEMS.add(this);
	}

	private static void giveItem(World world, EntityPlayer player, ItemStack stack) {
		if (!player.inventory.addItemStackToInventory(stack) && !world.isRemote) {
			player.dropItem(stack, false);
		}
	}

	private void giveHaz(World world, EntityPlayer p, int tier) {
		for (int i = 0; 4 > i; i++) {
			if (!p.inventory.armorInventory.get(i).isEmpty() && !world.isRemote) {
				world.spawnEntity(new EntityItem(world, p.posX, p.posY + p.eyeHeight, p.posZ, p.inventory.armorInventory.get(i)));
			}
		}
		switch (tier) {
		case 0:
			ItemStack mask1 = new ItemStack(ModItems.hazmat_helmet);
			ArmorUtil.installGasMaskFilter(mask1, new ItemStack(ModItems.gas_mask_filter));

			p.inventory.armorInventory.set(3, mask1);
			p.inventory.armorInventory.set(2, new ItemStack(ModItems.hazmat_plate));
			p.inventory.armorInventory.set(1, new ItemStack(ModItems.hazmat_legs));
			p.inventory.armorInventory.set(0, new ItemStack(ModItems.hazmat_boots));
			break;
		case 1:
			ItemStack mask2 = new ItemStack(ModItems.hazmat_helmet_red);
			ArmorUtil.installGasMaskFilter(mask2, new ItemStack(ModItems.gas_mask_filter));

			p.inventory.armorInventory.set(3, mask2);
			p.inventory.armorInventory.set(2, new ItemStack(ModItems.hazmat_plate_red));
			p.inventory.armorInventory.set(1, new ItemStack(ModItems.hazmat_legs_red));
			p.inventory.armorInventory.set(0, new ItemStack(ModItems.hazmat_boots_red));
			break;
		case 2:
			ItemStack mask3 = new ItemStack(ModItems.hazmat_helmet_grey);
			ArmorUtil.installGasMaskFilter(mask3, new ItemStack(ModItems.gas_mask_filter_combo));

			p.inventory.armorInventory.set(3, mask3);
			p.inventory.armorInventory.set(2, new ItemStack(ModItems.hazmat_plate_grey));
			p.inventory.armorInventory.set(1, new ItemStack(ModItems.hazmat_legs_grey));
			p.inventory.armorInventory.set(0, new ItemStack(ModItems.hazmat_boots_grey));
			break;
		}
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);

		if (this == ModItems.nuke_starter_kit) {
			giveItem(world, player, new ItemStack(ModItems.template_folder, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_press, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_difurnace_off, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_difurnace_ext, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_assembly, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_chemical, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_gascent, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_reactor, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_reactor_small, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_turbine, 3));
			giveItem(world, player, new ItemStack(ModBlocks.block_niter, 2));
			giveItem(world, player, new ItemStack(ModBlocks.red_cable, 16));
			giveItem(world, player, new ItemStack(ModItems.stamp_titanium_flat, 1));
			giveItem(world, player, new ItemStack(ModItems.stamp_titanium_plate, 1));
			giveItem(world, player, new ItemStack(ModItems.stamp_titanium_wire, 1));
			giveItem(world, player, new ItemStack(ModItems.ingot_steel, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_lead, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_copper, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_uranium, 32));
			giveItem(world, player, new ItemStack(ModItems.geiger_counter, 1));
			giveItem(world, player, new ItemStack(ModItems.radaway, 8));
			giveItem(world, player, new ItemStack(ModItems.radx, 2));
			giveItem(world, player, new ItemStack(ModItems.gas_mask_filter, 1));

			giveHaz(world, player, 1);
		} else if (this == ModItems.nuke_advanced_kit) {
			giveItem(world, player, new ItemStack(ModItems.ingot_plutonium, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_steel, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_copper, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_tungsten, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_lead, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_aluminium, 64));
			giveItem(world, player, new ItemStack(ModItems.ingot_polymer, 32));
			giveItem(world, player, new ItemStack(ModBlocks.machine_difurnace_off, 3));
			giveItem(world, player, new ItemStack(ModBlocks.machine_gascent, 3));
			giveItem(world, player, new ItemStack(ModBlocks.machine_centrifuge, 2));
			giveItem(world, player, new ItemStack(ModBlocks.machine_reactor, 2));
			giveItem(world, player, new ItemStack(ModBlocks.machine_rtg_furnace_off, 2));
			giveItem(world, player, new ItemStack(ModBlocks.machine_reactor_small, 4));
			giveItem(world, player, new ItemStack(ModBlocks.machine_large_turbine, 3));
			giveItem(world, player, new ItemStack(ModBlocks.machine_radgen, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_rtg_grey, 1));
			giveItem(world, player, new ItemStack(ModBlocks.machine_assembler, 3));
			giveItem(world, player, new ItemStack(ModBlocks.machine_chemical, 2));
			giveItem(world, player, new ItemStack(ModBlocks.machine_fluidtank, 1));
			giveItem(world, player, new ItemStack(ModBlocks.red_cable, 32));
			giveItem(world, player, new ItemStack(ModItems.pellet_rtg, 1));
			giveItem(world, player, new ItemStack(ModItems.pellet_rtg, 1));
			giveItem(world, player, new ItemStack(ModItems.pellet_rtg, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_empty, 32));
			giveItem(world, player, new ItemStack(ModItems.radaway_strong, 4));
			giveItem(world, player, new ItemStack(ModItems.radx, 4));
			giveItem(world, player, new ItemStack(ModItems.geiger_counter, 1));
			giveItem(world, player, new ItemStack(ModItems.survey_scanner, 1));
			giveItem(world, player, new ItemStack(ModItems.gas_mask_filter_combo, 4));

			giveHaz(world, player, 2);
		} else if (this == ModItems.grenade_kit) {
			giveItem(world, player, new ItemStack(ModItems.grenade_generic, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_strong, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_frag, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_fire, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_shrapnel, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_cluster, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_flare, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_electric, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_poison, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_gas, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_cloud, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_pink_cloud, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_smart, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_mirv, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_breach, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_burst, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_pulse, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_plasma, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_tau, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_schrabidium, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_lemon, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_gascan, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_mk2, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_aschrab, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_nuke, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_nuclear, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_zomg, 16));
			giveItem(world, player, new ItemStack(ModItems.grenade_black_hole, 16));
		} else if (this == ModItems.gadget_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_gadget), 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_wireing, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_core, 1));

			giveHaz(world, player, 0);
		} else if (this == ModItems.boy_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_boy), 1));
			giveItem(world, player, new ItemStack(ModItems.boy_shielding, 1));
			giveItem(world, player, new ItemStack(ModItems.boy_target, 1));
			giveItem(world, player, new ItemStack(ModItems.boy_bullet, 1));
			giveItem(world, player, new ItemStack(ModItems.boy_propellant, 1));
			giveItem(world, player, new ItemStack(ModItems.boy_igniter, 1));

			giveHaz(world, player, 0);
		} else if (this == ModItems.man_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_man), 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.gadget_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_igniter, 1));
			giveItem(world, player, new ItemStack(ModItems.man_core, 1));

			giveHaz(world, player, 0);
		} else if (this == ModItems.mike_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_mike), 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_core, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_core, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_deut, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_cooling_unit, 1));

			giveHaz(world, player, 1);
		} else if (this == ModItems.tsar_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_tsar), 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_explosive8, 1));
			giveItem(world, player, new ItemStack(ModItems.man_core, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_core, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_deut, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_core, 1));
			giveItem(world, player, new ItemStack(ModItems.mike_deut, 1));

			giveHaz(world, player, 2);
		} else if (this == ModItems.multi_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.bomb_multi), 6));
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(Blocks.TNT), 26));
			giveItem(world, player, new ItemStack(Items.GUNPOWDER, 2));
			giveItem(world, player, new ItemStack(ModItems.pellet_cluster, 2));
			giveItem(world, player, new ItemStack(ModItems.powder_fire, 2));
			giveItem(world, player, new ItemStack(ModItems.powder_poison, 2));
			giveItem(world, player, new ItemStack(ModItems.pellet_gas, 2));
		} else if (this == ModItems.custom_kit) {
			giveItem(world, player, new ItemStack(ModBlocks.nuke_custom));
			giveItem(world, player, new ItemStack(ModItems.custom_tnt, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_tnt, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_tnt, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_tnt, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_tnt, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_tnt, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_nuke, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_nuke, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_nuke, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_nuke, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_hydro, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_hydro, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_amat, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_amat, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_dirty, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_dirty, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_dirty, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_schrab, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_sol, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_euph, 1));
			giveItem(world, player, new ItemStack(ModItems.custom_fall, 1));
		} else if (this == ModItems.missile_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.launch_pad), 1));
			giveItem(world, player, new ItemStack(ModItems.designator, 1));
			giveItem(world, player, new ItemStack(ModItems.designator_range, 1));
			giveItem(world, player, new ItemStack(ModItems.designator_manual, 1));
			giveItem(world, player, new ItemStack(ModItems.battery_schrabidium_cell_4, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_generic, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_strong, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_burst, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_incendiary, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_incendiary_strong, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_inferno, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_cluster, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_cluster_strong, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_rain, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_buster, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_buster_strong, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_drill, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_n2, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_nuclear, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_nuclear_cluster, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_volcano, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_endo, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_exo, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_doomsday, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_taint, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_micro, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_bhole, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_schrabidium, 1));
			giveItem(world, player, new ItemStack(ModItems.missile_emp, 1));
		} else if (this == ModItems.t45_kit) {
			giveItem(world, player, new ItemStack(ModItems.t45_helmet, 1));
			giveItem(world, player, new ItemStack(ModItems.t45_plate, 1));
			giveItem(world, player, new ItemStack(ModItems.t45_legs, 1));
			giveItem(world, player, new ItemStack(ModItems.t45_boots, 1));
			for (int i = 0; 7 > i; i++) {
				giveItem(world, player, ItemBattery.getFullBattery(ModItems.fusion_core));
			}
		} else if (this == ModItems.fleija_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_fleija), 1));
			giveItem(world, player, new ItemStack(ModItems.fleija_igniter, 1));
			giveItem(world, player, new ItemStack(ModItems.fleija_igniter, 1));
			giveItem(world, player, new ItemStack(ModItems.fleija_propellant, 1));
			giveItem(world, player, new ItemStack(ModItems.fleija_propellant, 1));
			giveItem(world, player, new ItemStack(ModItems.fleija_propellant, 1));
			for (int i = 0; 6 > i; i++) {
				giveItem(world, player, new ItemStack(ModItems.fleija_core, 1));
			}

			giveHaz(world, player, 2);
		} else if (this == ModItems.solinium_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_solinium), 1));
			for (int i = 0; 4 > i; i++) {
				giveItem(world, player, new ItemStack(ModItems.solinium_igniter, 1));
			}
			for (int i = 0; 4 > i; i++) {
				giveItem(world, player, new ItemStack(ModItems.solinium_propellant, 1));
			}
			giveItem(world, player, new ItemStack(ModItems.solinium_core, 1));

			giveHaz(world, player, 1);
		} else if (this == ModItems.balefire_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_fstbmb), 1));
			giveItem(world, player, new ItemStack(ModItems.egg_balefire, 1));
			giveItem(world, player, ItemBattery.getFullBattery(ModItems.battery_spark));

			giveHaz(world, player, 2);
		} else if (this == ModItems.prototype_kit) {
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.nuke_prototype), 1));
			giveItem(world, player, new ItemStack(ModItems.igniter, 1));
			for (int i = 0; 4 > i; i++) {
				giveItem(world, player, ItemCell.getFullCell(ModForgeFluids.sas3));
			}
			giveItem(world, player, new ItemStack(ModItems.rod_quad_uranium, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_uranium, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_lead, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_lead, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_neptunium, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_neptunium, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_lead, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_lead, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_uranium, 1));
			giveItem(world, player, new ItemStack(ModItems.rod_quad_uranium, 1));

			giveHaz(world, player, 2);
		} else if (this == ModItems.hazmat_kit) {
			giveHaz(world, player, 0);
		} else if (this == ModItems.hazmat_red_kit) {
			giveHaz(world, player, 1);
		} else if (this == ModItems.hazmat_grey_kit) {
			giveHaz(world, player, 2);
		} else if (this == ModItems.stealth_boy) {
			player.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 30 * 20, 1, false, false));
		} else if (this == ModItems.euphemium_kit) {
			giveItem(world, player, new ItemStack(ModItems.euphemium_helmet, 1));
			giveItem(world, player, new ItemStack(ModItems.euphemium_plate, 1));
			giveItem(world, player, new ItemStack(ModItems.euphemium_legs, 1));
			giveItem(world, player, new ItemStack(ModItems.euphemium_boots, 1));
			giveItem(world, player, new ItemStack(Item.getItemFromBlock(ModBlocks.statue_elb), 1));
			giveItem(world, player, new ItemStack(ModItems.gun_revolver_cursed, 1));
			giveItem(world, player, new ItemStack(ModItems.watch, 1));
		} else if (this == ModItems.letter && world.isRemote) {
			if (player.getUniqueID().toString().equals(Library.a20)) {
				player.sendMessage(new TextComponentTranslation("chat.letter.a20"));
			} else {
				player.sendMessage(new TextComponentTranslation("chat.letter.open"));
			}
		}

		if (!world.isRemote) {
			player.inventoryContainer.detectAndSendChanges();
		}
		world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.itemUnpack, SoundCategory.PLAYERS, 1.0F, 1.0F);
		stack.shrink(1);
		return super.onItemRightClick(world, player, hand);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		if (this == ModItems.gadget_kit ||
				this == ModItems.boy_kit ||
				this == ModItems.man_kit ||
				this == ModItems.mike_kit ||
				this == ModItems.tsar_kit ||
				this == ModItems.prototype_kit ||
				this == ModItems.fleija_kit ||
				this == ModItems.solinium_kit ||
				this == ModItems.balefire_kit ||
				this == ModItems.grenade_kit ||
				this == ModItems.missile_kit ||
				this == ModItems.t45_kit ||
				this == ModItems.multi_kit) {
			tooltip.add(I18nUtil.resolveKey("desc.kit.inventory"));
		}
		if (this == ModItems.nuke_starter_kit ||
				this == ModItems.nuke_advanced_kit ||
				this == ModItems.gadget_kit ||
				this == ModItems.boy_kit ||
				this == ModItems.man_kit ||
				this == ModItems.mike_kit ||
				this == ModItems.tsar_kit ||
				this == ModItems.prototype_kit ||
				this == ModItems.fleija_kit ||
				this == ModItems.solinium_kit ||
				this == ModItems.balefire_kit ||
				this == ModItems.hazmat_kit ||
				this == ModItems.hazmat_red_kit ||
				this == ModItems.hazmat_grey_kit) {
			tooltip.add(I18nUtil.resolveKey("desc.kit.armor"));
		}
	}
}
