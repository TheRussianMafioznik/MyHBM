package com.hbm.render.entity.effect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

import org.lwjgl.opengl.GL11;

import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.effect.EntityNukeTorex.Cloudlet;
import com.hbm.lib.RefStrings;
import com.hbm.main.MainRegistry;
import com.hbm.render.amlfrom1710.Vec3;

import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.client.registry.IRenderFactory;

public class RenderTorex extends Render<EntityNukeTorex> {

	public static final IRenderFactory<EntityNukeTorex> FACTORY = RenderTorex::new;

	private static final ResourceLocation cloudlet = new ResourceLocation(RefStrings.MODID + ":textures/particle/particle_base.png");
	private static final ResourceLocation flare = new ResourceLocation(RefStrings.MODID + ":textures/particle/flare.png");

	public static final int flashBaseDuration = 30;
	public static final int flareBaseDuration = 100;

	private final Random rand = new Random();

	private final Comparator<Cloudlet> cloudSorter = (first, second) -> {
		EntityPlayer player = MainRegistry.proxy.me();
		if (player == null) {
			return 0;
		}
		double dist1 = player.getDistanceSq(first.posX, first.posY, first.posZ);
		double dist2 = player.getDistanceSq(second.posX, second.posY, second.posZ);
		return Double.compare(dist2, dist1);
	};

	protected RenderTorex(RenderManager renderManager) {
		super(renderManager);
	}

	@Override
	public void doRender(EntityNukeTorex cloud, double x, double y, double z, float entityYaw, float partialTicks) {
		float scale = (float) cloud.getScale();
		float flashDuration = scale * flashBaseDuration;
		float flareDuration = scale * flareBaseDuration;

		doScreenShake(cloud, scale * 100F);

		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, z);

		boolean fog = GL11.glIsEnabled(GL11.GL_FOG);
		if (fog) {
			GlStateManager.disableFog();
		}

		cloudletWrapper(cloud, partialTicks);

		if (cloud.ticksExisted < flareDuration + 1) {
			flareWrapper(cloud, partialTicks, flareDuration);
		}

		if (cloud.ticksExisted < flashDuration + 1) {
			flashWrapper(cloud, partialTicks, flashDuration);
		}

		if (fog) {
			GlStateManager.enableFog();
		}

		GlStateManager.popMatrix();
	}

	private void doScreenShake(EntityNukeTorex cloud, float amplitude) {
		if (cloud.ticksExisted > 300) {
			return;
		}
		EntityPlayer player = MainRegistry.proxy.me();
		if (player == null) {
			return;
		}

		double dist = player.getDistance(cloud);
		double shockwaveDistance = dist - cloud.ticksExisted * 1.5;
		if (shockwaveDistance > 10 || shockwaveDistance < 0) {
			return;
		}
		amplitude = Math.min(amplitude, 125F);
		int duration = (int) (amplitude * Math.min(1D, (amplitude * amplitude) / Math.max(dist * dist, 1D)));
		int swingTimer = duration << 1;
		cloud.world.playSound(player, cloud.posX, cloud.posY, cloud.posZ, SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.AMBIENT, amplitude * 10F, 0.8F + cloud.world.rand.nextFloat() * 0.2F);

		if ("Vic4Games".equals(player.getName())) {
			player.hurtTime = swingTimer << 1;
			player.maxHurtTime = duration << 1;
		} else {
			player.hurtTime = swingTimer;
			player.maxHurtTime = duration;
		}
		player.attackedAtYaw = 0F;
	}

	private void cloudletWrapper(EntityNukeTorex cloud, float partialTicks) {
		GlStateManager.pushMatrix();
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0F);
		GlStateManager.disableAlpha();
		GlStateManager.depthMask(false);
		RenderHelper.disableStandardItemLighting();

		bindTexture(cloudlet);

		Tessellator tess = Tessellator.getInstance();
		BufferBuilder buf = tess.getBuffer();
		buf.begin(GL11.GL_QUADS, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);

		float f1 = ActiveRenderInfo.getRotationX();
		float f2 = ActiveRenderInfo.getRotationZ();
		float f3 = ActiveRenderInfo.getRotationYZ();
		float f4 = ActiveRenderInfo.getRotationXY();
		float f5 = ActiveRenderInfo.getRotationXZ();

		ArrayList<Cloudlet> cloudlets = new ArrayList<>(cloud.cloudlets);
		cloudlets.sort(cloudSorter);

		for (Cloudlet c : cloudlets) {
			Vec3 vec = c.getInterpPos(partialTicks);
			tessellateCloudlet(buf, vec.xCoord - cloud.posX, vec.yCoord - cloud.posY, vec.zCoord - cloud.posZ, c, partialTicks, f1, f2, f3, f4, f5);
		}

		tess.draw();

		GlStateManager.depthMask(true);
		GlStateManager.enableAlpha();
		RenderHelper.enableStandardItemLighting();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		GlStateManager.disableBlend();
		GlStateManager.popMatrix();
	}
	private void flareWrapper(EntityNukeTorex cloud, float partialTicks, float flareDuration) {
		GlStateManager.pushMatrix();
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0F);
		GlStateManager.disableAlpha();
		GlStateManager.depthMask(false);
		RenderHelper.disableStandardItemLighting();

		bindTexture(flare);

		Tessellator tess = Tessellator.getInstance();
		BufferBuilder buf = tess.getBuffer();
		buf.begin(GL11.GL_QUADS, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);

		double age = Math.min(cloud.ticksExisted + partialTicks, flareDuration);
		float alpha = (float) Math.min(1D, (flareDuration - age) / Math.max(flareDuration, 1F));

		float f1 = ActiveRenderInfo.getRotationX();
		float f2 = ActiveRenderInfo.getRotationZ();
		float f3 = ActiveRenderInfo.getRotationYZ();
		float f4 = ActiveRenderInfo.getRotationXY();
		float f5 = ActiveRenderInfo.getRotationXZ();

		rand.setSeed(cloud.getEntityId());

		for (int i = 0; i < 3; i++) {
			float x = (float) (rand.nextGaussian() * 0.5F * cloud.rollerSize);
			float y = (float) (rand.nextGaussian() * 0.5F * cloud.rollerSize);
			float z = (float) (rand.nextGaussian() * 0.5F * cloud.rollerSize);
			tessellateFlare(buf, x, y + cloud.coreHeight, z, (float) (10 * cloud.rollerSize), alpha, f1, f2, f3, f4, f5);
		}

		tess.draw();

		GlStateManager.depthMask(true);
		GlStateManager.enableAlpha();
		RenderHelper.enableStandardItemLighting();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		GlStateManager.disableBlend();
		GlStateManager.popMatrix();
	}

	private void tessellateCloudlet(BufferBuilder buf, double posX, double posY, double posZ, Cloudlet cloud, float partialTicks, float f1, float f2, float f3, float f4, float f5) {
		float a = cloud.getAlpha();
		float scale = cloud.getScale();

		float brightness = "CONDENSATION".equals(cloud.type.name()) ? 0.9F : 0.75F * cloud.colorMod;
		Vec3 color = cloud.getInterpColor(partialTicks);
		float r = Math.max(0.15F, (float) color.xCoord * brightness);
		float g = Math.max(0.15F, (float) color.yCoord * brightness);
		float b = Math.max(0.15F, (float) color.zCoord * brightness);

		int br = (int) Math.max(48, Math.min((r + g + b) / 3D, 1D) * 240);
		r = Math.min(1F, r);
		g = Math.min(1F, g);
		b = Math.min(1F, b);

		buf.pos(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale).tex(1, 1).color(r, g, b, a).lightmap(br, br).endVertex();
		buf.pos(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale).tex(1, 0).color(r, g, b, a).lightmap(br, br).endVertex();
		buf.pos(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale).tex(0, 0).color(r, g, b, a).lightmap(br, br).endVertex();
		buf.pos(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale).tex(0, 1).color(r, g, b, a).lightmap(br, br).endVertex();
	}

	private void tessellateFlare(BufferBuilder buf, double posX, double posY, double posZ, float scale, float a, float f1, float f2, float f3, float f4, float f5) {
		int br = (int) (a * 240);
		buf.pos(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale).tex(1, 1).color(1F, 1F, 1F, a).lightmap(br, br).endVertex();
		buf.pos(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale).tex(1, 0).color(1F, 1F, 1F, a).lightmap(br, br).endVertex();
		buf.pos(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale).tex(0, 0).color(1F, 1F, 1F, a).lightmap(br, br).endVertex();
		buf.pos(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale).tex(0, 1).color(1F, 1F, 1F, a).lightmap(br, br).endVertex();
	}

	private void flashWrapper(EntityNukeTorex cloud, float interp, float flashDuration) {
		if (cloud.ticksExisted < flashDuration) {
			GlStateManager.pushMatrix();
			double intensity = (cloud.ticksExisted + interp) / flashDuration;
			GlStateManager.alphaFunc(GL11.GL_GREATER, 0.0F);

			intensity = intensity * Math.pow(Math.E, -intensity) * 2.717391304D;

			renderFlash(50F * flashDuration / flashBaseDuration, intensity, cloud.coreHeight);
			GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
			GlStateManager.popMatrix();
		}
	}

	private void renderFlash(float scale, double intensity, double height) {
		GlStateManager.scale(0.2F, 0.2F, 0.2F);
		GlStateManager.translate(0, height * 4, 0);

		float inverse = (float) (1.0D - intensity);
		float mult = (float) (intensity * scale);

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buf = tessellator.getBuffer();
		RenderHelper.disableStandardItemLighting();

		rand.setSeed(432L);
		GlStateManager.disableTexture2D();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		GlStateManager.disableAlpha();
		GlStateManager.enableCull();
		GlStateManager.depthMask(false);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

		GlStateManager.pushMatrix();

		for (int i = 0; i < 300; i++) {
			GlStateManager.rotate(rand.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(rand.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
			GlStateManager.rotate(rand.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
			GlStateManager.rotate(rand.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(rand.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);

			float vert1 = (rand.nextFloat() * 20.0F + 15.0F) * mult;
			float vert2 = (rand.nextFloat() * 2.0F + 3.0F) * mult;

			buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
			buf.pos(0D, 0D, 0D).color(1.0F, 1.0F, 1.0F, inverse).endVertex();
			buf.pos(-0.866D * vert2, vert1, -0.5D * vert2).color(1.0F, 1.0F, 1.0F, 0.0F).endVertex();
			buf.pos(0.866D * vert2, vert1, -0.5D * vert2).color(1.0F, 1.0F, 1.0F, 0.0F).endVertex();
			buf.pos(0.0D, vert1, 1.0D * vert2).color(1.0F, 1.0F, 1.0F, 0.0F).endVertex();
			buf.pos(-0.866D * vert2, vert1, -0.5D * vert2).color(1.0F, 1.0F, 1.0F, 0.0F).endVertex();
			tessellator.draw();
		}

		GlStateManager.popMatrix();

		GlStateManager.depthMask(true);
		GlStateManager.disableCull();
		GlStateManager.disableBlend();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.color(1, 1, 1, 1);
		GlStateManager.enableTexture2D();
		GlStateManager.enableAlpha();
		RenderHelper.enableStandardItemLighting();
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityNukeTorex entity) {
		return null;
	}
}
