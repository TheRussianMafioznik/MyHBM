package com.hbm.items.tool;

import com.hbm.blocks.bomb.BlockCrashedBomb;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.items.special.ItemCell;
import com.hbm.items.special.ItemCustomLore;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemAmatExtractor extends ItemCustomLore {

	public ItemAmatExtractor(String s) {
		super(s);
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		Block block = world.getBlockState(pos).getBlock();
		if (block instanceof BlockCrashedBomb) {
			if (!world.isRemote && ItemCell.hasEmptyCell(player)) {
				float chance = world.rand.nextFloat();

				if (0.05F > chance) {
					((BlockCrashedBomb) block).explode(world, pos);
				} else {
					ItemCell.consumeEmptyCell(player);
					ItemStack resultCell = ItemCell.getFullCell(0.6F >= chance ? ModForgeFluids.balefire : ModForgeFluids.amat);
					if (!player.inventory.addItemStackToInventory(resultCell)) {
						player.dropItem(resultCell, false);
					}
				}

				player.inventoryContainer.detectAndSendChanges();
				ContaminationUtil.contaminate(player, HazardType.RADIATION, ContaminationType.CREATIVE, 50.0F);
			}

			player.swingArm(hand);
			return EnumActionResult.SUCCESS;
		}

		return EnumActionResult.PASS;
	}
}
