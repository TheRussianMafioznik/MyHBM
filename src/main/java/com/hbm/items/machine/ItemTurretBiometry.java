package com.hbm.items.machine;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.hbm.items.ModItems;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.main.MainRegistry;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ItemTurretBiometry extends Item {

	public ItemTurretBiometry(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setCreativeTab(MainRegistry.weaponTab);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		String[] names = getNames(stack);
		if (names != null) {
			Collections.addAll(tooltip, names);
		}
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand handIn) {
		ItemStack stack = player.getHeldItem(handIn);
		addName(stack, player.getDisplayName().getUnformattedText());

		if (world.isRemote) {
			player.sendMessage(new TextComponentTranslation("chat.addpldata"));
		}

		world.playSound(player.posX, player.posY, player.posZ, HBMSoundHandler.techBleep, SoundCategory.PLAYERS, 1.0F, 1.0F, true);
		player.swingArm(handIn);

		return super.onItemRightClick(world, player, handIn);
	}

	public static String[] getNames(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) {
			return null;
		}

		int count = tag.getInteger("playercount");
		if (0 >= count) {
			return null;
		}

		String[] names = new String[count];
		for (int i = 0; count > i; i++) {
			names[i] = tag.getString("player_" + i);
		}

		return names;
	}

	public static void addName(ItemStack stack, String s) {
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) {
			tag = new NBTTagCompound();
			stack.setTagCompound(tag);
		}

		String[] names = getNames(stack);
		int count = 0;

		if (names != null) {
			if (Arrays.asList(names).contains(s)) {
				return;
			}
			count = names.length;
		}

		tag.setInteger("playercount", count + 1);
		tag.setString("player_" + count, s);
	}

	public static void clearNames(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) {
			tag = new NBTTagCompound();
			stack.setTagCompound(tag);
		}

		tag.setInteger("playercount", 0);
	}
}
