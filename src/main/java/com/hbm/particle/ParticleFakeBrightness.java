package com.hbm.particle;

import java.nio.FloatBuffer;

import org.lwjgl.opengl.GL11;

import com.hbm.main.ClientProxy;
import com.hbm.main.ResourceManager;
import com.hbm.render.misc.LensVisibilityHandler;
import com.hbm.util.BobMathUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public class ParticleFakeBrightness extends Particle {

	int visibilityId = -1;
	boolean local;
	public float fadeInKoeff = 2;

	public ParticleFakeBrightness(World worldIn, double posXIn, double posYIn, double posZIn, float scale, int age) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.particleScale = scale;
		this.particleMaxAge = Math.max(1, age);
	}

	public ParticleFakeBrightness color(float r, float g, float b, float a) {
		this.particleRed = r;
		this.particleGreen = g;
		this.particleBlue = b;
		this.particleAlpha = a;
		return this;
	}

	public ParticleFakeBrightness enableLocalSpaceCorrection() {
		local = true;
		return this;
	}

	@Override
	public void setExpired() {
		super.setExpired();
		if (visibilityId != -1) {
			LensVisibilityHandler.delete(visibilityId);
			visibilityId = -1;
		}
	}

	@Override
	public void onUpdate() {
		this.particleAge++;
		if (particleAge >= particleMaxAge) {
			setExpired();
		}
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public boolean shouldDisableDepth() {
		return true;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		GL11.glPushMatrix();
		GlStateManager.disableDepth();

		if (local) {
			float f5 = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks);
			float f6 = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks);
			float f7 = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks);
			GL11.glTranslated(f5, f6, f7);
			if (BobMathUtil.r_viewMat == null) {
				BobMathUtil.r_viewMat = ReflectionHelper.findField(ActiveRenderInfo.class, "MODELVIEW", "field_178812_b");
			}
			try {
				FloatBuffer viewMat = (FloatBuffer) BobMathUtil.r_viewMat.get(null);
				viewMat.rewind();
				GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, ClientProxy.AUX_GL_BUFFER);
				for (int i = 0; 12 > i; i++) {
					ClientProxy.AUX_GL_BUFFER.put(i, viewMat.get(i));
				}
				ClientProxy.AUX_GL_BUFFER.rewind();
				GL11.glLoadMatrix(ClientProxy.AUX_GL_BUFFER);
			} catch (IllegalArgumentException | IllegalAccessException e) {
				e.printStackTrace();
			}
		} else {
			double entPosX = entityIn.lastTickPosX + (entityIn.posX - entityIn.lastTickPosX) * partialTicks;
			double entPosY = entityIn.lastTickPosY + (entityIn.posY - entityIn.lastTickPosY) * partialTicks;
			double entPosZ = entityIn.lastTickPosZ + (entityIn.posZ - entityIn.lastTickPosZ) * partialTicks;

			interpPosX = entPosX;
			interpPosY = entPosY;
			interpPosZ = entPosZ;
			float f5 = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
			float f6 = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
			float f7 = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);
			GL11.glTranslated(f5, f6, f7);
		}

		GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, ClientProxy.AUX_GL_BUFFER);
		if (visibilityId == -1) {
			visibilityId = LensVisibilityHandler.generate(ClientProxy.AUX_GL_BUFFER);
		} else {
			LensVisibilityHandler.putMatrixBuf(visibilityId, ClientProxy.AUX_GL_BUFFER);
		}

		float visibility = LensVisibilityHandler.getVisibility(visibilityId);
		visibility *= visibility;

		float ageN = (float) (this.particleAge + partialTicks) / (float) this.particleMaxAge;
		float scale = MathHelper.clamp(ageN * fadeInKoeff, 0, 1) * MathHelper.clamp(2 - ageN * fadeInKoeff + 0.1F, 0, 1);
		float f4 = 0.1F * this.particleScale * visibility * scale;
		float alpha = this.particleAlpha * visibility;

		double x0 = -rotationX * f4 - rotationXY * f4;
		double y0 = -rotationZ * f4;
		double z0 = -rotationYZ * f4 - rotationXZ * f4;

		double x1 = -rotationX * f4 + rotationXY * f4;
		double y1 = rotationZ * f4;
		double z1 = -rotationYZ * f4 + rotationXZ * f4;

		if (!local) {
			GlStateManager.enableBlend();
			GlStateManager.disableAlpha();
			GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		}

		Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fresnel_ms);
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
		buffer.pos(x0, y0, z0).tex(1, 1).color(this.particleRed, this.particleGreen, this.particleBlue, alpha).lightmap(240, 240).endVertex();
		buffer.pos(x1, y1, z1).tex(1, 0).color(this.particleRed, this.particleGreen, this.particleBlue, alpha).lightmap(240, 240).endVertex();
		buffer.pos(-x0, -y0, -z0).tex(0, 0).color(this.particleRed, this.particleGreen, this.particleBlue, alpha).lightmap(240, 240).endVertex();
		buffer.pos(-x1, -y1, -z1).tex(0, 1).color(this.particleRed, this.particleGreen, this.particleBlue, alpha).lightmap(240, 240).endVertex();
		Tessellator.getInstance().draw();

		if (!local) {
			GlStateManager.disableBlend();
			GlStateManager.enableAlpha();
		}
		GlStateManager.enableDepth();
		GL11.glPopMatrix();
	}
}
