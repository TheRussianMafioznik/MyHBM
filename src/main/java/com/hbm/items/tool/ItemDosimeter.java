package com.hbm.items.tool;

import java.util.ArrayList;
import java.util.List;

import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorFSBPowered;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.util.ContaminationUtil;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;

@Optional.Interface(iface = "baubles.api.IBauble", modid = "baubles")
public class ItemDosimeter extends Item implements IBauble {

	public ItemDosimeter(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int i, boolean bool) {
		if (world.isRemote || world.getTotalWorldTime() % 5 != 0 || !(entity instanceof EntityPlayer)) {
			return;
		}

		EntityPlayer player = (EntityPlayer) entity;
		if (ArmorFSBPowered.hasGeigerCounter(player)) {
			return;
		}

		double x = ContaminationUtil.getActualPlayerRads(player);
		if (x > 0.001) {
			List<Integer> list = new ArrayList<>();

			if (0.5 > x) list.add(0);
			if (1.0 > x) list.add(1);
			if (x >= 0.5 && 2.0 > x) list.add(2);
			if (x >= 2.0) list.add(3);

			if (!list.isEmpty()) {
				int r = list.get(world.rand.nextInt(list.size()));
				if (r > 0 && HBMSoundHandler.geigerSounds != null && HBMSoundHandler.geigerSounds.length >= r) {
					world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.geigerSounds[r - 1], SoundCategory.PLAYERS, 1.0F, 1.0F);
				}
			}
		} else if (world.rand.nextInt(100) == 0 && HBMSoundHandler.geigerSounds != null && HBMSoundHandler.geigerSounds.length > 0) {
			world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.geigerSounds[0], SoundCategory.PLAYERS, 1.0F, 1.0F);
		}
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand handIn) {
		if (!world.isRemote) {
			world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.techBoop, SoundCategory.PLAYERS, 1.0F, 1.0F);
			ContaminationUtil.printDosimeterData(player);
		}

		return super.onItemRightClick(world, player, handIn);
	}

	@Override
	public BaubleType getBaubleType(ItemStack itemstack) {
		return BaubleType.TRINKET;
	}

	@Override
	public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
		onUpdate(itemstack, player.world, player, 0, true);
	}
}
