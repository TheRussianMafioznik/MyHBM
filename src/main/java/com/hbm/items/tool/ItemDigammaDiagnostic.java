package com.hbm.items.tool;

import java.util.ArrayList;
import java.util.List;

import com.hbm.capability.HbmLivingProps;
import com.hbm.items.ModItems;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.util.ContaminationUtil;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;

@Optional.Interface(iface = "baubles.api.IBauble", modid = "baubles")
public class ItemDigammaDiagnostic extends Item implements IBauble {

	public ItemDigammaDiagnostic(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand handIn) {
		if (!world.isRemote) {
			world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.techBoop, SoundCategory.PLAYERS, 1.0F, 1.0F);
			ContaminationUtil.printDiagnosticData(player);
		}

		return super.onItemRightClick(world, player, handIn);
	}

	public static void playVoices(World world, EntityPlayer player) {
		if (world.getTotalWorldTime() % 10 != 0) {
			return;
		}
		double x = HbmLivingProps.getDigamma(player);
		if (0.01 >= x) {
			return;
		}

		int bound = Math.max(1, (int) (20.0D / x));
		if (world.rand.nextInt(bound) == 0) {
			List<Integer> list = new ArrayList<>();

			if (x > 0.05 && 2 > x) list.add(0);
			if (x > 0.25 && 3 > x) list.add(1);
			if (x > 0.5 && 4 > x) list.add(2);
			if (x > 1 && 5 > x) list.add(3);
			if (x > 2 && 6 > x) list.add(4);
			if (x > 3 && 7 > x) list.add(5);
			if (x > 4 && 9 > x) list.add(6);
			if (x > 5) list.add(7);
			if (x > 6) list.add(8);

			if (!list.isEmpty()) {
				int r = list.get(world.rand.nextInt(list.size()));
				if (r > 0 && HBMSoundHandler.voiceSounds != null && HBMSoundHandler.voiceSounds.length >= r) {
					world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.voiceSounds[r - 1], SoundCategory.PLAYERS, (float) x * 0.04F + 0.04F, 1.0F);
				}
			}
		}
	}

	@Override
	public BaubleType getBaubleType(ItemStack itemstack) {
		return BaubleType.TRINKET;
	}
}
