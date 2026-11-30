package com.hbm.particle_instanced;

import java.nio.ByteBuffer;

import com.hbm.main.ModEventHandlerClient;

import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ParticleContrailInstanced extends ParticleInstanced {

	private int age = 0;
	private final int maxAge;
	private final float scale;
	private final float[] vals = new float[3 * 6];
	private boolean doFlames = false;
	private float flameRed;
	private float flameGreen;
	private float flameBlue;
	private float lowRed;
	private float lowGreen;
	private float lowBlue;

	public ParticleContrailInstanced(World worldIn, double posXIn, double posYIn, double posZIn) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.particleTexture = ModEventHandlerClient.contrail;
		this.maxAge = 100 + rand.nextInt(20);

		this.lowRed = this.lowGreen = this.lowBlue = 0F;
		this.particleRed = this.particleGreen = this.particleBlue = 0F;
		this.scale = 1F;
		initVals();
	}

	public ParticleContrailInstanced(World worldIn, double posXIn, double posYIn, double posZIn, float red, float green, float blue, float scale) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.particleTexture = ModEventHandlerClient.contrail;
		this.maxAge = 100 + rand.nextInt(20);

		this.lowRed = red;
		this.lowGreen = green;
		this.lowBlue = blue;

		this.scale = scale;
		initVals();
	}

	public ParticleContrailInstanced(World worldIn, double posXIn, double posYIn, double posZIn, float flameRed, float flameGreen, float flameBlue, float red, float green, float blue, float scale) {
		this(worldIn, posXIn, posYIn, posZIn, red, green, blue, scale);
		this.flameRed = flameRed;
		this.flameGreen = flameGreen;
		this.flameBlue = flameBlue;

		this.doFlames = true;
	}

	public void initVals() {
		for (int i = 0; i < 6; i++) {
			vals[i * 3] = (float) (this.rand.nextGaussian() * 0.5F);
			vals[i * 3 + 1] = (float) (this.rand.nextGaussian() * 0.5F);
			vals[i * 3 + 2] = (float) (this.rand.nextGaussian() * 0.5F);
		}
	}

	public void setMotion(double x, double y, double z) {
		this.motionX = x;
		this.motionY = y;
		this.motionZ = z;
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		this.particleAlpha = 1F - ((float) this.age / (float) this.maxAge);

		this.age++;

		if (this.age >= this.maxAge) {
			this.setExpired();
		}
		this.motionX *= 0.91D;
		this.motionY *= 0.91D;
		this.motionZ *= 0.91D;

		this.move(this.motionX, this.motionY, this.motionZ);
	}

	private byte computeColor(int index) {
		float pColor = 0F;
		if (index == 0) {
			pColor = doFlames ? this.lowRed + (this.flameRed - this.lowRed) * particleAlpha * 0.1F : this.lowRed;
			this.particleRed = pColor;
		} else if (index == 1) {
			pColor = doFlames ? this.lowGreen + (this.flameGreen - this.lowGreen) * particleAlpha * 0.1F : this.lowGreen;
			this.particleGreen = pColor;
		} else if (index == 2) {
			pColor = doFlames ? this.lowBlue + (this.flameBlue - this.lowBlue) * particleAlpha * 0.1F : this.lowBlue;
			this.particleBlue = pColor;
		}
		return (byte) (MathHelper.clamp(pColor, 0F, 1F) * 255F);
	}

	@Override
	public void addDataToBuffer(ByteBuffer buf, float partialTicks) {
		float x = (float) (this.prevPosX + (this.posX - this.prevPosX) * partialTicks - interpPosX);
		float y = (float) (this.prevPosY + (this.posY - this.prevPosY) * partialTicks - interpPosY);
		float z = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * partialTicks - interpPosZ);
		this.particleScale = (1F - particleAlpha * particleAlpha) * 4F * this.scale + 0.25F;

		float minU = this.particleTexture.getMinU();
		float minV = this.particleTexture.getMinV();
		float rangeU = this.particleTexture.getMaxU() - minU;
		float rangeV = this.particleTexture.getMaxV() - minV;

		byte r = computeColor(0);
		byte g = computeColor(1);
		byte b = computeColor(2);
		byte a = (byte) (MathHelper.clamp(this.particleAlpha, 0F, 1F) * 255F);

		for (int ii = 0; ii < 6; ii++) {
			int base = ii * 3;
			buf.putFloat(x + vals[base]);
			buf.putFloat(y + vals[base + 1]);
			buf.putFloat(z + vals[base + 2]);

			buf.putFloat(this.particleScale);

			buf.putFloat(minU);
			buf.putFloat(minV);
			buf.putFloat(rangeU);
			buf.putFloat(rangeV);

			buf.put(r);
			buf.put(g);
			buf.put(b);
			buf.put(a);

			buf.put((byte) 240);
			buf.put((byte) 240);
		}
	}

	@Override
	public int getFaceCount() {
		return 6;
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return (int) (240 * particleAlpha);
	}

	@Override
	public int getFXLayer() {
		return 1;
	}
}
