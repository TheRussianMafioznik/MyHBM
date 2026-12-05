package com.hbm.items.armor;

import java.util.List;

import com.hbm.capability.HbmLivingProps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.lib.HBMSoundHandler;

import api.hbm.entity.IRadarDetectable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class ItemModRadar extends ItemArmorMod {

	public final int range;

	public ItemModRadar(String s, int range) {
		super(ArmorModHandler.extra, true, false, false, false, s);
		this.range = range;
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
		list.add("§eAlerts when incoming missiles are detected");
		list.add("§eRange: " + range + "m");
		super.addInformation(stack, worldIn, list, flagIn);
	}

	@Override
	public void addDesc(List<String> list, ItemStack stack, ItemStack armor) {
		list.add("§5  " + stack.getDisplayName() + " (Range: " + range + "m)");
	}

	@Override
	public void modUpdate(EntityLivingBase entity, ItemStack armor) {
		if (entity.world.isRemote && entity.ticksExisted % 10 == 0 && isApproachingMissileDetected(entity, this.range)) {
			entity.playSound(HBMSoundHandler.nullRadar, 1.0F, 1.0F);
		}
	}

	public boolean isEntityApproaching(EntityLivingBase entity, Entity e) {
		double dx = e.posX - entity.posX;
		double dz = e.posZ - entity.posZ;
		return (0.0 > dx * e.motionX) && (0.0 > dz * e.motionZ);
	}


	private boolean isApproachingMissileDetected(EntityLivingBase entity, int r) {
		List<Entity> list = entity.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(entity.posX - r, 0D, entity.posZ - r, entity.posX + r, 10_000D, entity.posZ + r));
		for (Entity e : list) {
			if (e == entity || !(e instanceof IRadarDetectable)) {
				continue;
			}

			if (e instanceof EntityLivingBase && HbmLivingProps.getDigamma((EntityLivingBase) e) > 0.001) {
				continue;
			}

			if (e.motionY <= 0 && isEntityApproaching(entity, e)) {
				return true;
			}
		}
		return false;
	}
}
