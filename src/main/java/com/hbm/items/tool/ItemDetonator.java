package com.hbm.items.tool;

import java.util.List;

import org.apache.logging.log4j.Level;

import com.hbm.config.GeneralConfig;
import com.hbm.interfaces.IBomb;
import com.hbm.items.ModItems;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.main.MainRegistry;
import com.hbm.util.I18nUtil;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ItemDetonator extends Item {

	public ItemDetonator(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setCreativeTab(MainRegistry.controlTab);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
		list.add(I18nUtil.resolveKey("desc.calldet1"));
		list.add(I18nUtil.resolveKey("desc.calldet2"));
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null || !tag.hasKey("x")) {
			list.add("§e" + I18nUtil.resolveKey("chat.posnoset") + "§r");
		} else {
			list.add("§a" + I18nUtil.resolveKey("chat.possetxyz", tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z")) + "§r");
		}
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (player.isSneaking()) {
			ItemStack stack = player.getHeldItem(hand);
			NBTTagCompound tag = stack.getTagCompound();
			if (tag == null) {
				tag = new NBTTagCompound();
				stack.setTagCompound(tag);
			}

			tag.setInteger("x", pos.getX());
			tag.setInteger("y", pos.getY());
			tag.setInteger("z", pos.getZ());

			if (world.isRemote) {
				player.sendMessage(new TextComponentTranslation("§2[" + I18nUtil.resolveKey("chat.posset") + "]§r"));
			}

			world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.techBoop, SoundCategory.AMBIENT, 1.0F, 1.0F);
			return EnumActionResult.SUCCESS;
		}
		return EnumActionResult.PASS;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand handIn) {
		ItemStack stack = player.getHeldItem(handIn);
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null || !tag.hasKey("x")) {
			if (world.isRemote) {
				player.sendMessage(new TextComponentTranslation("§c" + I18nUtil.resolveKey("chat.posnoseterror") + "§r"));
			}
		} else {
			int x = tag.getInteger("x");
			int y = tag.getInteger("y");
			int z = tag.getInteger("z");
			BlockPos pos = new BlockPos(x, y, z);
			if (world.isBlockLoaded(pos)) {
				Block block = world.getBlockState(pos).getBlock();
				if (block instanceof IBomb) {
					world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.techBleep, SoundCategory.AMBIENT, 1.0F, 1.0F);

					if (!world.isRemote) {
						((IBomb) block).explode(world, pos);
						if (GeneralConfig.enableExtendedLogging) {
							MainRegistry.logger.log(Level.INFO, "[DET] Tried to detonate block at {} / {} / {} by {}!", x, y, z, player.getName());
						}
					} else {
						player.sendMessage(new TextComponentTranslation("§2[" + I18nUtil.resolveKey("chat.detonated") + "]§r"));
					}
					return super.onItemRightClick(world, player, handIn);
				}
			}
			if (world.isRemote) {
				player.sendMessage(new TextComponentTranslation("§c" + I18nUtil.resolveKey("chat.postoofarerror") + "§r"));
			}
		}
		return super.onItemRightClick(world, player, handIn);
	}
}
