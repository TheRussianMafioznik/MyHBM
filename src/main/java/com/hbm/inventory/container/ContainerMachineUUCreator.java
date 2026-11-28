package com.hbm.inventory.container;

import com.hbm.inventory.SlotBattery;
import com.hbm.inventory.SlotMachineOutput;
import com.hbm.tileentity.machine.TileEntityMachineUUCreator;

import api.hbm.energy.IBatteryItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerMachineUUCreator extends Container {

	private final TileEntityMachineUUCreator testNuke;

	public ContainerMachineUUCreator(InventoryPlayer invPlayer, TileEntityMachineUUCreator tedf) {
		testNuke = tedf;

		// Electricity (0-1)
		this.addSlotToContainer(new SlotBattery(tedf.inventory, 0, 48, 53));
		this.addSlotToContainer(new SlotMachineOutput(tedf.inventory, 1, 48, 69));
		// UU (2-3)
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 2, 112, 53));
		this.addSlotToContainer(new SlotMachineOutput(tedf.inventory, 3, 112, 69));

		for (int i = 0; 3 > i; i++) {
			for (int j = 0; 9 > j; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18 + 20));
			}
		}

		for (int i = 0; 9 > i; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142 + 20));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack copy = ItemStack.EMPTY;
		Slot slot = this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			copy = stack.copy();

			if (index <= 3) {
				if (!this.mergeItemStack(stack, 4, this.inventorySlots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.getItem() instanceof IBatteryItem) {
				if (!this.mergeItemStack(stack, 0, 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.mergeItemStack(stack, 2, 3, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.putStack(ItemStack.EMPTY);
			} else {
				slot.onSlotChanged();
			}

			if (stack.getCount() == copy.getCount()) {
				return ItemStack.EMPTY;
			}
		}

		return copy;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return testNuke.isUseableByPlayer(player);
	}
}
