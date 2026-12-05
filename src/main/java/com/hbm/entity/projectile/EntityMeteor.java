package com.hbm.entity.projectile;

import com.hbm.config.CompatibilityConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.world.Meteorite;

import net.minecraft.block.material.Material;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityMeteor extends EntityThrowable {

	public boolean safe = false;
	private AudioWrapper audio;

	public EntityMeteor(World world) {
		super(world);
		this.ignoreFrustumCheck = true;
		this.isImmuneToFire = true;
	}

	@Override
	public void onUpdate() {
		this.lastTickPosX = this.prevPosX = posX;
		this.lastTickPosY = this.prevPosY = posY;
		this.lastTickPosZ = this.prevPosZ = posZ;
		this.setPosition(posX + this.motionX, posY + this.motionY, posZ + this.motionZ);

		this.motionY -= 0.03;
		if (0.0 > motionY + 2.5) {
			motionY = -2.5;
		}

		if (world.isRemote) {
						if (this.audio == null) {
				this.audio = MainRegistry.proxy.getLoopedSound(HBMSoundHandler.bombWhistle, SoundCategory.HOSTILE, (float) posX, (float) posY, (float) posZ, 10.0F, 0.85F);
				this.audio.updateVolume(10.0F);
				this.audio.updatePitch(0.85F);
				this.audio.startSound();
			} else {
				this.audio.updatePosition((float) posX, (float) posY, (float) posZ);
				this.audio.keepAlive();
			}


			NBTTagCompound data = new NBTTagCompound();
			data.setString("type", "exhaust");
			data.setString("mode", "meteor");
			data.setInteger("count", 10);
			data.setDouble("width", 1);
			data.setDouble("posX", posX - motionX);
			data.setDouble("posY", posY - motionY);
			data.setDouble("posZ", posZ - motionZ);

			MainRegistry.proxy.effectNT(data);
		}

		int bx = (int) Math.floor(this.posX);
		int by = (int) Math.floor(this.posY);
		int bz = (int) Math.floor(this.posZ);

		if (by >= 0 && 255 >= by) {
			Material mat = this.world.getBlockState(new BlockPos(bx, by, bz)).getMaterial();
			if (mat != Material.AIR && mat != Material.WATER && mat != Material.LAVA) {
				if (!this.world.isRemote && CompatibilityConfig.isWarDim(world)) {
					world.createExplosion(this, this.posX, this.posY, this.posZ, 5 + rand.nextFloat(), !safe);
					if (GeneralConfig.enableMeteorTails) {
						ExplosionLarge.spawnParticles(world, posX, posY + 5, posZ, 75);
						ExplosionLarge.spawnParticles(world, posX + 5, posY, posZ, 75);
						ExplosionLarge.spawnParticles(world, posX - 5, posY, posZ, 75);
						ExplosionLarge.spawnParticles(world, posX, posY, posZ + 5, 75);
						ExplosionLarge.spawnParticles(world, posX, posY, posZ - 5, 75);
					}
					(new Meteorite()).generate(world, rand, (int) Math.round(this.posX - 0.5D), (int) Math.round(this.posY - 0.5D), (int) Math.round(this.posZ - 0.5D));
				}
				this.world.playSound(null, this.posX, this.posY, this.posZ, HBMSoundHandler.oldExplosion, SoundCategory.HOSTILE, 10000.0F, 0.5F + this.rand.nextFloat() * 0.1F);
				this.setDead();
				return;
			}
		}

		if (!world.isRemote && 0.0 > posY) {
			this.setDead();
		}
	}

	@Override
	public void setDead() {
		super.setDead();
		if (this.audio != null) {
			this.audio.stopSound();
			this.audio = null;
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRenderDist(double distance) {
		return 25000.0 > distance;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender() {
		return 15728880;
	}

	@Override
	public float getBrightness() {
		return 1.0F;
	}

	@Override
	protected void onImpact(RayTraceResult result) {
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		this.safe = nbt.getBoolean("safe");
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setBoolean("safe", safe);
	}
}
