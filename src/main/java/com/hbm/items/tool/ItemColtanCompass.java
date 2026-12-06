package com.hbm.items.tool;

import java.util.Random;

import javax.annotation.Nullable;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.I18nUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemColtanCompass extends Item {

	public int lastX = 0;
	public int lastZ = 0;
	public long lease = 0;

	public ItemColtanCompass(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.addPropertyOverride(new ResourceLocation("angle"), new IItemPropertyGetter() {

			@SideOnly(Side.CLIENT)
			double rotation;
			@SideOnly(Side.CLIENT)
			double rota;
			@SideOnly(Side.CLIENT)
			long lastUpdateTick;

			@Override
			@SideOnly(Side.CLIENT)
			public float apply(ItemStack stack, @Nullable World worldIn, @Nullable EntityLivingBase entityIn) {
				if (entityIn == null && !stack.isOnItemFrame()) {
					return 0.0F;
				}
				boolean flag = entityIn != null;
				Entity entity = flag ? entityIn : stack.getItemFrame();
				if (entity == null) {
					return 0.0F;
				}

				if (worldIn == null) {
					worldIn = entity.world;
				}

				double d0;
				if (worldIn.provider.isSurfaceWorld()) {
					double d1 = flag ? (double) entity.rotationYaw : this.getFrameRotation((EntityItemFrame) entity);
					d1 = MathHelper.positiveModulo(d1 / 360.0D, 1.0D);
					double d2 = this.getColtToAngle(entity) / (Math.PI * 2D);
					d0 = 0.5D - (d1 - 0.25D - d2);
				} else {
					d0 = Math.random();
				}

				if (flag) {
					d0 = this.wobble(worldIn, d0);
				}

				return MathHelper.positiveModulo((float) d0, 1.0F);
			}

			@SideOnly(Side.CLIENT)
			private double wobble(World worldIn, double target) {
				if (worldIn.getTotalWorldTime() != this.lastUpdateTick) {
					this.lastUpdateTick = worldIn.getTotalWorldTime();
					double d0 = target - this.rotation;
					d0 = MathHelper.positiveModulo(d0 + 0.5D, 1.0D) - 0.5D;
					this.rota += d0 * 0.1D;
					this.rota *= 0.8D;
					this.rotation = MathHelper.positiveModulo(this.rotation + this.rota, 1.0D);
				}

				return this.rotation;
			}

			@SideOnly(Side.CLIENT)
			private double getFrameRotation(EntityItemFrame frame) {
				return (double) MathHelper.wrapDegrees(180 + frame.facingDirection.getHorizontalIndex() * 90);
			}

			@SideOnly(Side.CLIENT)
			private double getColtToAngle(Entity entity) {
				if (System.currentTimeMillis() > ItemColtanCompass.this.lease) {
					return Math.random() * Math.PI * 2.0D;
				}
				return Math.atan2((double) ItemColtanCompass.this.lastZ - entity.posZ, (double) ItemColtanCompass.this.lastX - entity.posX);
			}
		});

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
		if (world.isRemote) {
			NBTTagCompound tag = stack.getTagCompound();
			if (tag != null) {
				lastX = tag.getInteger("colX");
				lastZ = tag.getInteger("colZ");
				lease = System.currentTimeMillis() + 1000;

				int dist = (int) Math.hypot(entity.posX - lastX, entity.posZ - lastZ);
				MainRegistry.proxy.displayTooltip(I18nUtil.resolveKey("desc.item.coltan_compass.dist", dist));
			}

			if (System.currentTimeMillis() > ItemColtanCompass.this.lease) {
				lastX = 0;
				lastZ = 0;
			}
		} else {
			if (!stack.hasTagCompound()) {
				NBTTagCompound tag = new NBTTagCompound();
				Random colRand = new Random(world.getSeed() + 5);
				int colX = (int) (colRand.nextGaussian() * 1500);
				int colZ = (int) (colRand.nextGaussian() * 1500);

				tag.setInteger("colX", colX);
				tag.setInteger("colZ", colZ);
				stack.setTagCompound(tag);
			}
		}
	}
}
