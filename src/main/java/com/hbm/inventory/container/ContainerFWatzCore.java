package com.hbm.inventory.container;

import com.hbm.inventory.SlotMachineOutput;
import com.hbm.tileentity.machine.TileEntityFWatzCore;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerFWatzCore extends Container {

	private final TileEntityFWatzCore diFurnace;

	public ContainerFWatzCore(InventoryPlayer invPlayer, TileEntityFWatzCore tedf) {
		diFurnace = tedf;

		// battery input (container slot 0)
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 0, 130, 90));
		// S.A.F.E. Core (container slot 1)
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 2, 80, 45));
		// Fluid Input Slots (container slots 2, 3)
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 3, 8, 90)); // Amat
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 4, 152, 90)); // Aschrab
		// Fluid Output Slots (container slots 4, 5)
		this.addSlotToContainer(new SlotMachineOutput(tedf.inventory, 5, 8, 108)); // Amat
		this.addSlotToContainer(new SlotMachineOutput(tedf.inventory, 6, 152, 108)); // Aschrab

		for (int i = 0; 3 > i; i++) {
			for (int j = 0; 9 > j; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18 + 56));
			}
		}

		for (int i = 0; 9 > i; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142 + 56));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack copy = ItemStack.EMPTY;
		Slot slot = this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			copy = stack.copy();

			if (index <= 5) {
				if (!this.mergeItemStack(stack, 6, this.inventorySlots.size(), true)) {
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
	public boolean canInteractWith(EntityPlayer player) {
		return diFurnace.isUseableByPlayer(player);
	}
}
