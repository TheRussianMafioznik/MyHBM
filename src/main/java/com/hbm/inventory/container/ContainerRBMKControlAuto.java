package com.hbm.inventory.container;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlAuto;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public class ContainerRBMKControlAuto extends Container {

	private final TileEntityRBMKControlAuto rbmk;

	public ContainerRBMKControlAuto(InventoryPlayer invPlayer, TileEntityRBMKControlAuto tedf) {
		rbmk = tedf;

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
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		if (rbmk == null || rbmk.isInvalid() || rbmk.getWorld() == null) {
			return false;
		}
		BlockPos pos = rbmk.getPos();
		return rbmk.getWorld().getTileEntity(pos) == rbmk
				&& 64.0D >= player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
	}
}
