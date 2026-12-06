package com.hbm.items.special;

import java.util.List;

import com.hbm.util.I18nUtil;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemHotDusted extends ItemHot {

	public ItemHotDusted(int heat, String s) {
		super(heat, s);
		setHasSubtypes(true);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		tooltip.add(I18nUtil.resolveKey("desc.item.forged", stack.getItemDamage()));
	}

	public static int getMaxHeat(ItemStack stack) {
		return Math.max(0, heat - stack.getItemDamage() * 10);
	}
}
