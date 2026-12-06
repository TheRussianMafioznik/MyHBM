package com.hbm.items.tool;

import java.util.List;

import com.hbm.items.ModItems;
import com.hbm.util.I18nUtil;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ItemWand extends Item {

	public ItemWand(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void addInformation(ItemStack itemstack, World worldIn, List<String> list, ITooltipFlag flagIn) {
		list.add(I18nUtil.resolveKey("desc.creative"));
		list.add(I18nUtil.resolveKey("desc.contructionwand.1"));
		list.add(I18nUtil.resolveKey("desc.contructionwand.2"));
		list.add(I18nUtil.resolveKey("desc.contructionwand.3"));

		NBTTagCompound tag = itemstack.getTagCompound();
		if (tag != null && (tag.getBoolean("hasPos") || tag.getInteger("x") != 0 || tag.getInteger("y") != 0 || tag.getInteger("z") != 0)) {
			list.add(I18nUtil.resolveKey("desc.contructionwand.pos", tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z")));
		} else {
			list.add(I18nUtil.resolveKey("desc.contructionwand.posnoset"));
		}
		if (tag != null) {
			Block savedBlock = Block.getBlockById(tag.getInteger("block"));
			list.add(I18nUtil.resolveKey("desc.contructionwand.blocksaved", I18nUtil.resolveKey(savedBlock.getTranslationKey())));
		}
	}

	@SuppressWarnings("deprecation")
	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem(hand);
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) {
			tag = new NBTTagCompound();
			stack.setTagCompound(tag);
		}

		if (player.isSneaking()) {
			IBlockState state = world.getBlockState(pos);
			int blockId = Block.getIdFromBlock(state.getBlock());
			tag.setInteger("block", blockId);
			tag.setInteger("meta", state.getBlock().getMetaFromState(state));
			if (world.isRemote) {
				player.sendMessage(new TextComponentTranslation("chat.constructionwand.setblock")
						.appendSibling(new TextComponentTranslation(Block.getBlockById(blockId).getTranslationKey())));
			}
		} else {
			boolean hasPos = tag.getBoolean("hasPos") || tag.getInteger("x") != 0 || tag.getInteger("y") != 0 || tag.getInteger("z") != 0;
			if (!hasPos) {
				tag.setBoolean("hasPos", true);
				tag.setInteger("x", pos.getX());
				tag.setInteger("y", pos.getY());
				tag.setInteger("z", pos.getZ());
				if (world.isRemote) {
					player.sendMessage(new TextComponentTranslation("chat.posset"));
				}
			} else {
				int x = tag.getInteger("x");
				int y = tag.getInteger("y");
				int z = tag.getInteger("z");

				tag.setBoolean("hasPos", false);
				tag.setInteger("x", 0);
				tag.setInteger("y", 0);
				tag.setInteger("z", 0);

				if (!world.isRemote) {
					IBlockState fillState = Block.getBlockById(tag.getInteger("block")).getStateFromMeta(tag.getInteger("meta"));
					MutableBlockPos mPos = new BlockPos.MutableBlockPos();
					int minX = Math.min(x, pos.getX());
					int maxX = Math.max(x, pos.getX());
					int minY = Math.min(y, pos.getY());
					int maxY = Math.max(y, pos.getY());
					int minZ = Math.min(z, pos.getZ());
					int maxZ = Math.max(z, pos.getZ());

					for (int i = minX; maxX >= i; i++) {
						for (int j = minY; maxY >= j; j++) {
							for (int k = minZ; maxZ >= k; k++) {
								world.setBlockState(mPos.setPos(i, j, k), fillState, 3);
							}
						}
					}
				}
				if (world.isRemote) {
					player.sendMessage(new TextComponentTranslation("chat.constructionwand.filled"));
				}
			}
		}

		return EnumActionResult.SUCCESS;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		if (player.isSneaking()) {
			NBTTagCompound tag = stack.getTagCompound();
			if (tag == null) {
				tag = new NBTTagCompound();
				stack.setTagCompound(tag);
			}
			tag.setInteger("block", 0);
			tag.setInteger("meta", 0);
			if (world.isRemote) {
				player.sendMessage(new TextComponentTranslation("chat.constructionwand.setblock")
						.appendSibling(new TextComponentTranslation(Block.getBlockById(0).getTranslationKey())));
			}
			return ActionResult.newResult(EnumActionResult.SUCCESS, stack);
		}

		return ActionResult.newResult(EnumActionResult.PASS, stack);
	}
}
