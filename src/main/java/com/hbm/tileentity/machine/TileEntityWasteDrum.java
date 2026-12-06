package com.hbm.tileentity.machine;

import com.hbm.inventory.WasteDrumRecipes;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.tileentity.TileEntityMachineBase;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

public class TileEntityWasteDrum extends TileEntityMachineBase implements ITickable {

	private static final int[] slots_arr = new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 };

	private int water = 0;
	private boolean waterChecked = false;

	public TileEntityWasteDrum() {
		super(12, 1);
	}

	@Override
	public String getName() {
		return "container.wasteDrum";
	}

	public boolean isUseableByPlayer(EntityPlayer player) {
		if (world.getTileEntity(pos) != this) {
			return false;
		}
		return player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64;
	}

	@Override
	public boolean isItemValidForSlot(int i, ItemStack stack) {
		if (stack.getItem() instanceof ItemRBMKRod) {
			return true;
		}
		return WasteDrumRecipes.hasRecipe(stack);
	}

	@Override
	public int[] getAccessibleSlotsFromSide(EnumFacing e) {
		return slots_arr;
	}

	@Override
	public boolean canInsertItem(int slot, ItemStack itemStack, int amount) {
		return this.isItemValidForSlot(slot, itemStack);
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack itemStack, int amount) {
		if (itemStack.getItem() instanceof ItemRBMKRod) {
			return 50 > ItemRBMKRod.getCoreHeat(itemStack) && 50 > ItemRBMKRod.getHullHeat(itemStack);
		}
		return WasteDrumRecipes.isCold(itemStack);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		water = compound.getInteger("water");
		super.readFromNBT(compound);
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound.setInteger("water", water);
		return super.writeToNBT(compound);
	}

	public void updateWater() {
		if (world == null) {
			return;
		}
		water = 0;
		for (EnumFacing dir : EnumFacing.VALUES) {
			BlockPos offset = pos.offset(dir);
			if (!world.isBlockLoaded(offset)) {
				continue;
			}
			Block b = world.getBlockState(offset).getBlock();
			if (b == Blocks.WATER || b == Blocks.FLOWING_WATER) {
				water++;
			}
		}
	}

	@Override
	public void update() {
		if (!world.isRemote) {
			if (!waterChecked) {
				updateWater();
				waterChecked = true;
			}

			if (water > 0) {
				int r = 60 * 60 * 20 / water;

				for (int i = 0; 12 > i; i++) {
					ItemStack stack = inventory.getStackInSlot(i);
					if (stack.isEmpty()) {
						continue;
					}

					Item item = stack.getItem();
					if (item instanceof ItemRBMKRod) {
						ItemRBMKRod rod = (ItemRBMKRod) item;
						rod.updateHeat(world, stack, 0.025D);
						rod.provideHeat(world, stack, 20D, 0.025D);
						markDirty();
					} else if (world.rand.nextInt(r) == 0) {
						ItemStack wasteCold = WasteDrumRecipes.getOutput(stack);
						if (wasteCold != null) {
							inventory.setStackInSlot(i, wasteCold.copy());
							markDirty();
							world.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.5F, 1.0F);
						}
					}
				}
			}
		}
	}
}
