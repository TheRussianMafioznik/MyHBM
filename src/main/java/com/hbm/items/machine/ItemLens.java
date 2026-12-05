package com.hbm.items.machine;

import java.util.List;

import com.hbm.items.ModItems;
import com.hbm.util.I18nUtil;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class ItemLens extends Item {

	public final long maxDamage;
	public final float fieldMod;
	public final float drainMod;

	public ItemLens(long maxDamage, float fieldMod, float drainMod, String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.maxDamage = maxDamage;
		this.fieldMod = fieldMod;
		this.drainMod = drainMod;

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		long damage = getLensDamage(stack);
		long safeMax = Math.max(maxDamage, 1L);
		double percent = (long) ((safeMax - damage) * 100000000D / safeMax) / 1000000D;

		tooltip.add(TextFormatting.DARK_AQUA + I18nUtil.resolveKey("desc.durticks") + " " + (maxDamage - damage) + " / " + maxDamage);
		tooltip.add(TextFormatting.DARK_AQUA + I18nUtil.resolveKey("desc.durpercents") + " " + percent + "%");

		tooltip.add(TextFormatting.YELLOW + I18nUtil.resolveKey("desc.fieldmodifier") + " " + (fieldMod >= 1 ? "§a+" : "§c") + (Math.round(fieldMod * 1000) * 0.10 - 100) + "%");
		tooltip.add(TextFormatting.YELLOW + I18nUtil.resolveKey("desc.powdrainmodifier") + " " + (drainMod >= 1 ? "§c+" : "§a") + (Math.round(drainMod * 1000) * 0.10 - 100) + "%");
	}

	@Override
	public double getDurabilityForDisplay(ItemStack stack) {
		return (double) getLensDamage(stack) / (double) Math.max(maxDamage, 1L);
	}

	@Override
	public boolean showDurabilityBar(ItemStack stack) {
		return getLensDamage(stack) > 0L;
	}

	public static long getLensDamage(ItemStack stack) {
		if (!stack.hasTagCompound()) {
			return 0L;
		}
		return stack.getTagCompound().getLong("damage");
	}

	public static void setLensDamage(ItemStack stack, long damage) {
		if (!stack.hasTagCompound()) {
			stack.setTagCompound(new NBTTagCompound());
		}
		stack.getTagCompound().setLong("damage", Math.max(damage, 0L));
	}
}
