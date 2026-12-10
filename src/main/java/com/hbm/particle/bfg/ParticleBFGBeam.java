package com.hbm.particle.bfg;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import com.hbm.handler.HbmShaderManager;
import com.hbm.main.ResourceManager;
import com.hbm.util.BobMathUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ParticleBFGBeam extends Particle {

	private float prevAlpha;

	public ParticleBFGBeam(World worldIn, double posXIn, double posYIn, double posZIn) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.canCollide = false;
		this.particleMaxAge = 50;
		this.prevAlpha = 1.0F;
		this.particleAlpha = 1.0F;
		this.particleScale = 50.0F;
	}

	@Override
	public void onUpdate() {
		this.particleAge++;
		if (particleAge >= particleMaxAge) {
			this.setExpired();
		}
		float timeScale = this.particleAge / (float) this.particleMaxAge;

		this.prevAlpha = particleAlpha;
		this.particleAlpha = MathHelper.clamp(1.0F - BobMathUtil.remap(MathHelper.clamp(timeScale, 0.6F, 1.0F), 0.6F, 1.0F, 0.0F, 1.1F), 0.0F, 1.0F);
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@SuppressWarnings("deprecation")
	@Override
	public void renderParticle(BufferBuilder buffer, Entity entity, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		GL11.glPushMatrix();

		double d0 = this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks;
		double d1 = this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks;
		double d2 = this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks;

		double d3 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double) partialTicks;
		double d4 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double) partialTicks;
		double d5 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double) partialTicks;

		GL11.glTranslated(d0 - d3, d1 - d4, d2 - d5);

		GlStateManager.disableCull();
		GlStateManager.enableBlend();
		GlStateManager.depthMask(false);
		GlStateManager.disableAlpha();
		GlStateManager.disableFog();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		float alpha = prevAlpha + (particleAlpha - prevAlpha) * partialTicks;
		GlStateManager.color(0.5F, 1.0F, 0.5F, alpha * 0.5F);

		Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.bfg_beam2);
		GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL14.GL_MIRRORED_REPEAT);

		Tessellator tes = Tessellator.getInstance();
		BufferBuilder buf = tes.getBuffer();

		Vec3d look = entity.getPositionEyes(partialTicks).subtract(d0, d1, d2);
		double horizLen = Math.hypot(look.y, -look.x);
		double p1x = 0.0D;
		double p1y = 0.0D;
		if (horizLen > 1.0E-6D) {
			double scale = (0.5D * particleScale) / horizLen;
			p1x = look.y * scale;
			p1y = -look.x * scale;
		}

		float time = (world.getTotalWorldTime() + partialTicks) % 4.0F;
		time *= -0.25F;

		buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);

		int len = 5;
		for (int i = 0; 2 * len > i; i++) {
			int offset = i * 50;
			int texFlip = i % 2 == 1 ? 1 : 0;
			buf.pos(p1x, p1y, -offset).tex(texFlip + time, 0).endVertex();
			buf.pos(-p1x, -p1y, -offset).tex(texFlip + time, 1).endVertex();
			buf.pos(-p1x, -p1y, -50 - offset).tex(1 + texFlip + time, 1).endVertex();
			buf.pos(p1x, p1y, -50 - offset).tex(1 + texFlip + time, 0).endVertex();
		}

		tes.draw();

		time *= 2.0F;
		p1x *= 0.2D;
		p1y *= 0.2D;

		Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.bfg_beam1);
		GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL14.GL_MIRRORED_REPEAT);

		HbmShaderManager.useShader2(HbmShaderManager.bfg_beam);
		GlStateManager.color(0.5F, 1.0F, 0.5F, alpha);

		buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
		for (int i = 0; len > i; i++) {
			int offset = i * 100;
			int texFlip = i % 2 == 1 ? 1 : 0;

			buf.pos(p1x, p1y, -offset).tex(texFlip + time, 0).endVertex();
			buf.pos(-p1x, -p1y, -offset).tex(texFlip + time, 1).endVertex();
			buf.pos(-p1x, -p1y, -100 - offset).tex(1 + texFlip + time, 1).endVertex();
			buf.pos(p1x, p1y, -100 - offset).tex(1 + texFlip + time, 0).endVertex();
		}
		tes.draw();

		HbmShaderManager.releaseShader2();

		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.enableCull();
		GlStateManager.disableBlend();
		GlStateManager.enableFog();
		GlStateManager.enableAlpha();
		GlStateManager.depthMask(true);

		GL11.glPopMatrix();
	}
}
