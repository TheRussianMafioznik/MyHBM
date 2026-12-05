package com.hbm.inventory;

import org.jetbrains.annotations.NotNull;

import api.hbm.energy.IBatteryItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class SlotBattery extends SlotItemHandler {

	public SlotBattery(IItemHandler inventory, int index, int xPosition, int yPosition) {
		super(inventory, index, xPosition, yPosition);
	}

	@Override
	public boolean isItemValid(@NotNull ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof IBatteryItem;
	}
}
