package com.hbm.particle.gluon;

import org.lwjgl.opengl.GL11;

import com.hbm.items.weapon.ItemGunEgon;
import com.hbm.lib.Library;
import com.hbm.main.ClientProxy;
import com.hbm.main.ResourceManager;
import com.hbm.render.misc.LensVisibilityHandler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class ParticleGluonFlare extends Particle {

	private int visibilityId = -1;
	private final float rot;
	private final EntityPlayer player;

	public ParticleGluonFlare(World worldIn, double posXIn, double posYIn, double posZIn) {
		this(worldIn, posXIn, posYIn, posZIn, null);
	}

	public ParticleGluonFlare(World worldIn, double posXIn, double posYIn, double posZIn, EntityPlayer player) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.particleScale = 7;
		this.particleMaxAge = 3 + worldIn.rand.nextInt(3);
		this.rot = rand.nextFloat() * 0.1F + 0.1F;
		this.particleAngle = rand.nextFloat() * 6F;
		this.prevParticleAngle = this.particleAngle;
		this.particleGreen = 0.7F;
		this.particleRed = 0.5F;
		this.player = player;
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
		this.prevParticleAngle = this.particleAngle;
		this.particleAngle += rot;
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
	public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		GL11.glPushMatrix();
		Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.flare2);
		GlStateManager.disableDepth();
		GlStateManager.disableAlpha();
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);

		double entPosX = entityIn.lastTickPosX + (entityIn.posX - entityIn.lastTickPosX) * partialTicks;
		double entPosY = entityIn.lastTickPosY + (entityIn.posY - entityIn.lastTickPosY) * partialTicks;
		double entPosZ = entityIn.lastTickPosZ + (entityIn.posZ - entityIn.lastTickPosZ) * partialTicks;

		interpPosX = entPosX;
		interpPosY = entPosY;
		interpPosZ = entPosZ;

		float f5 = (float) (this.posX - interpPosX);
		float f6 = (float) (this.posY - interpPosY);
		float f7 = (float) (this.posZ - interpPosZ);
		if (player != null) {
			float[] angles = ItemGunEgon.getBeamDirectionOffset(player.world.getTotalWorldTime() + partialTicks);
			Vec3d look = Library.changeByAngle(player.getLook(partialTicks), angles[0], angles[1]);
			RayTraceResult r = Library.rayTraceIncludeEntitiesCustomDirection(player, look, 50, partialTicks);
			Vec3d pos;
			if (r != null && r.hitVec != null && r.typeOfHit != Type.MISS && r.sideHit != null) {
				Vec3i norm = r.sideHit.getDirectionVec();
				pos = r.hitVec.add(norm.getX() * 0.1F, norm.getY() * 0.1F, norm.getZ() * 0.1F);
			} else {
				pos = player.getPositionEyes(partialTicks).add(look.scale(50));
			}
			f5 = (float) (pos.x - interpPosX);
			f6 = (float) (pos.y - interpPosY);
			f7 = (float) (pos.z - interpPosZ);
		}

		GL11.glTranslated(f5, f6, f7);
		GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, ClientProxy.AUX_GL_BUFFER);
		if (visibilityId == -1) {
			visibilityId = LensVisibilityHandler.generate(ClientProxy.AUX_GL_BUFFER);
		} else {
			LensVisibilityHandler.putMatrixBuf(visibilityId, ClientProxy.AUX_GL_BUFFER);
		}

		float visibility = LensVisibilityHandler.getVisibility(visibilityId);
		visibility *= visibility;

		float ageN = (float) (this.particleAge + partialTicks) / (float) this.particleMaxAge;
		float scale = MathHelper.clamp(ageN * 2, 0, 1) * MathHelper.clamp(2 - ageN * 2 + 0.1F, 0, 1);
		float f4 = 0.1F * this.particleScale * visibility * scale;

		double x0 = -rotationX * f4 - rotationXY * f4;
		double y0 = -rotationZ * f4;
		double z0 = -rotationYZ * f4 - rotationXZ * f4;

		double x1 = -rotationX * f4 + rotationXY * f4;
		double y1 = rotationZ * f4;
		double z1 = -rotationYZ * f4 + rotationXZ * f4;

		double haloX0 = x0 * 5.0D;
		double haloY0 = y0 * 5.0D;
		double haloZ0 = z0 * 5.0D;

		double haloX1 = x1 * 5.0D;
		double haloY1 = y1 * 5.0D;
		double haloZ1 = z1 * 5.0D;

		if (this.particleAngle != 0.0F) {
			float f8 = this.particleAngle + (this.particleAngle - this.prevParticleAngle) * partialTicks;
			float f9 = MathHelper.cos(f8 * 0.5F);
			float sinHalf = MathHelper.sin(f8 * 0.5F);
			double vx = sinHalf * cameraViewDir.x;
			double vy = sinHalf * cameraViewDir.y;
			double vz = sinHalf * cameraViewDir.z;
			double vDotV = vx * vx + vy * vy + vz * vz;
			double f9SqMinusV = f9 * f9 - vDotV;
			double twoF9 = 2.0F * f9;

			double dot0 = x0 * vx + y0 * vy + z0 * vz;
			double rx0 = vx * (2.0D * dot0) + x0 * f9SqMinusV + (vy * z0 - vz * y0) * twoF9;
			double ry0 = vy * (2.0D * dot0) + y0 * f9SqMinusV + (vz * x0 - vx * z0) * twoF9;
			double rz0 = vz * (2.0D * dot0) + z0 * f9SqMinusV + (vx * y0 - vy * x0) * twoF9;

			double dot1 = x1 * vx + y1 * vy + z1 * vz;
			double rx1 = vx * (2.0D * dot1) + x1 * f9SqMinusV + (vy * z1 - vz * y1) * twoF9;
			double ry1 = vy * (2.0D * dot1) + y1 * f9SqMinusV + (vz * x1 - vx * z1) * twoF9;
			double rz1 = vz * (2.0D * dot1) + z1 * f9SqMinusV + (vx * y1 - vy * x1) * twoF9;

			x0 = rx0;
			y0 = ry0;
			z0 = rz0;
			x1 = rx1;
			y1 = ry1;
			z1 = rz1;
		}

		float coreAlpha = this.particleAlpha * visibility * visibility * 0.8F;
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
		buffer.pos(x0, y0, z0).tex(1, 1).color(this.particleRed, this.particleGreen, this.particleBlue, coreAlpha).lightmap(240, 240).endVertex();
		buffer.pos(x1, y1, z1).tex(1, 0).color(this.particleRed, this.particleGreen, this.particleBlue, coreAlpha).lightmap(240, 240).endVertex();
		buffer.pos(-x0, -y0, -z0).tex(0, 0).color(this.particleRed, this.particleGreen, this.particleBlue, coreAlpha).lightmap(240, 240).endVertex();
		buffer.pos(-x1, -y1, -z1).tex(0, 1).color(this.particleRed, this.particleGreen, this.particleBlue, coreAlpha).lightmap(240, 240).endVertex();
		Tessellator.getInstance().draw();

		float haloAlpha = this.particleAlpha * visibility * 0.2F;
		Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fresnel_ms);
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
		buffer.pos(haloX0, haloY0, haloZ0).tex(1, 1).color(this.particleRed, this.particleGreen, this.particleBlue, haloAlpha).lightmap(240, 240).endVertex();
		buffer.pos(haloX1, haloY1, haloZ1).tex(1, 0).color(this.particleRed, this.particleGreen, this.particleBlue, haloAlpha).lightmap(240, 240).endVertex();
		buffer.pos(-haloX0, -haloY0, -haloZ0).tex(0, 0).color(this.particleRed, this.particleGreen, this.particleBlue, haloAlpha).lightmap(240, 240).endVertex();
		buffer.pos(-haloX1, -haloY1, -haloZ1).tex(0, 1).color(this.particleRed, this.particleGreen, this.particleBlue, haloAlpha).lightmap(240, 240).endVertex();
		Tessellator.getInstance().draw();

		GlStateManager.disableBlend();
		GlStateManager.enableDepth();
		GlStateManager.enableAlpha();
		GL11.glPopMatrix();
	}
}
