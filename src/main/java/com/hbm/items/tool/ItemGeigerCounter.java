package com.hbm.items.tool;

import java.util.ArrayList;
import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorFSBPowered;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.lib.Library;
import com.hbm.util.ContaminationUtil;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;

@Optional.Interface(iface = "baubles.api.IBauble", modid = "baubles")
public class ItemGeigerCounter extends Item implements IBauble {

	public ItemGeigerCounter(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
		if (world.isRemote || world.getTotalWorldTime() % 5 != 0 || !(entity instanceof EntityPlayer)) {
			return;
		}

		EntityPlayer player = (EntityPlayer) entity;
		if (ArmorFSBPowered.hasGeigerCounter(player)) {
			return;
		}

		playGeiger(world, player);
	}

	public static void playGeiger(World world, EntityPlayer player) {
		if (world.getTotalWorldTime() % 5 != 0) {
			return;
		}

		double x = ContaminationUtil.getActualPlayerRads(player);
		if (x > 0.001) {
			List<Integer> list = new ArrayList<>();

			if (1.0 > x) list.add(0);
			if (5.0 > x) list.add(0);
			if (x > 2.0 && 10.0 > x) list.add(1);
			if (x > 5.0 && 20.0 > x) list.add(2);
			if (x > 15.0 && 40.0 > x) list.add(3);
			if (x > 30.0 && 80.0 > x) list.add(4);
			if (x > 60.0 && 160.0 > x) list.add(5);
			if (x > 120.0 && 320.0 > x) list.add(6);
			if (x > 240.0 && 640.0 > x) list.add(7);
			if (x > 480.0) list.add(8);

			if (!list.isEmpty()) {
				int r = list.get(world.rand.nextInt(list.size()));
				if (r > 0 && HBMSoundHandler.geigerSounds != null && HBMSoundHandler.geigerSounds.length >= r) {
					world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.geigerSounds[r - 1], SoundCategory.PLAYERS, 1.0F, 1.0F);
				}
			}
		} else if (world.rand.nextInt(100) == 0 && HBMSoundHandler.geigerSounds != null && HBMSoundHandler.geigerSounds.length > 0) {
			world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.geigerSounds[0], SoundCategory.PLAYERS, 1.0F, 1.0F);
		}
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (world.getBlockState(pos).getBlock() == ModBlocks.block_red_copper) {
			if (!world.isRemote) {
				Library.consumeInventoryItem(player.inventory, ModItems.geiger_counter);
				ItemStack scanner = new ItemStack(ModItems.survey_scanner);
				if (!player.inventory.addItemStackToInventory(scanner)) {
					player.dropItem(scanner, false);
				}
			}
			return EnumActionResult.SUCCESS;
		}

		return EnumActionResult.PASS;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand handIn) {
		if (!world.isRemote) {
			world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.techBoop, SoundCategory.PLAYERS, 1.0F, 1.0F);
			ContaminationUtil.printGeigerData(player);
		}

		return super.onItemRightClick(world, player, handIn);
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return !ItemStack.areItemsEqual(oldStack, newStack);
	}

	@Override
	public BaubleType getBaubleType(ItemStack itemstack) {
		return BaubleType.TRINKET;
	}

	@Override
	public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
		onUpdate(itemstack, player.world, player, 0, true);
	}
}
