package com.hbm.items.special;

import java.util.List;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.I18nUtil;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

@SuppressWarnings("deprecation")
public class ItemFuelHazard extends ItemHazard {

	private final int burntime;

	public ItemFuelHazard(String s, int burntime, boolean pythonic) {
		super(0F, pythonic, s);
		this.burntime = burntime;
	}

	@Override
	public int getItemBurnTime(ItemStack itemStack) {
		return burntime;
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
		super.addInformation(stack, worldIn, list, flagIn);
		if (this == ModItems.dust) {
			if (MainRegistry.polaroidID == 11) {
				list.add(I18nUtil.resolveKey("desc.item.dust.polaroid11"));
			} else {
				list.add(I18nUtil.resolveKey("desc.item.dust.default"));
			}
		} else if (this == ModItems.powder_fire) {
			list.add(I18nUtil.resolveKey("desc.item.powder_fire.1"));
			list.add(I18nUtil.resolveKey("desc.item.powder_fire.2"));
		}
	}
}
