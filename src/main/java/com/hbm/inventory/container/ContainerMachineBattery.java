package com.hbm.inventory.container;

import com.hbm.inventory.SlotMachineOutput;
import com.hbm.tileentity.machine.TileEntityMachineBattery;

import api.hbm.energy.IBatteryItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerMachineBattery extends Container {

	public TileEntityMachineBattery diFurnace;

	public ContainerMachineBattery(InventoryPlayer invPlayer, TileEntityMachineBattery tedf) {
		diFurnace = tedf;

		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 0, 53 - 18, 17));
		this.addSlotToContainer(new SlotMachineOutput(tedf.inventory, 1, 53 - 18, 53));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 2, 125, 17));
		this.addSlotToContainer(new SlotMachineOutput(tedf.inventory, 3, 125, 53));

		for (int i = 0; 3 > i; i++) {
			for (int j = 0; 9 > j; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}

		for (int i = 0; 9 > i; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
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
				if (!this.mergeItemStack(stack, 0, 1, false) && !this.mergeItemStack(stack, 2, 3, false)) {
					return ItemStack.EMPTY;
				}
			} else {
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
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		diFurnace.networkPackNT(10);
	}

	@Override
	public boolean canInteractWith(EntityPlayer playerIn) {
		return diFurnace.isUseableByPlayer(playerIn);
	}
}
