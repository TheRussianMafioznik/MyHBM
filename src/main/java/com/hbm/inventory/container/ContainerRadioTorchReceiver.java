package com.hbm.inventory.container;

import com.hbm.tileentity.network.TileEntityRadioTorchReceiver;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public class ContainerRadioTorchReceiver extends Container {

	private final TileEntityRadioTorchReceiver torch;

	public ContainerRadioTorchReceiver(EntityPlayer player, TileEntityRadioTorchReceiver tedf) {
		this.torch = tedf;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		if (torch == null || torch.isInvalid() || torch.getWorld() == null) {
			return false;
		}
		BlockPos pos = torch.getPos();
		return torch.getWorld().getTileEntity(pos) == torch
				&& 64.0D >= player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
	}
}
