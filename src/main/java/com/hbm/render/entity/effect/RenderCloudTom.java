package com.hbm.render.entity.effect;

import org.lwjgl.opengl.GL11;

import com.hbm.entity.effect.EntityCloudTom;
import com.hbm.main.ClientProxy;
import com.hbm.main.ResourceManager;
import com.hbm.render.amlfrom1710.Tessellator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.registry.IRenderFactory;

public class RenderCloudTom extends Render<EntityCloudTom> {

	public static final IRenderFactory<EntityCloudTom> FACTORY = RenderCloudTom::new;

	protected RenderCloudTom(RenderManager renderManager) {
		super(renderManager);
	}

	@Override
	public void doRender(EntityCloudTom entity, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!ClientProxy.renderingConstant) {
			return;
		}
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, z);
		GlStateManager.disableLighting();
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.disableCull();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.depthMask(false);
		GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);

		double scale = entity.age + partialTicks;

		int segments = 16;
		float angle = (float) (Math.PI * 2.0D / segments);
		int height = 20;
		int depth = 20;

		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuadsColor();

		bindTexture(this.getEntityTexture(entity));

		GlStateManager.matrixMode(GL11.GL_TEXTURE);
		GlStateManager.loadIdentity();

		Minecraft mc = Minecraft.getMinecraft();
		float ticks = mc.player != null ? mc.player.ticksExisted : entity.age;
		float movement = -(ticks + partialTicks) * 0.05F;
		GlStateManager.translate(0F, movement, 0F);

		GlStateManager.matrixMode(GL11.GL_MODELVIEW);

		for (int i = 0; i < segments; i++) {
			float a0 = angle * i;
			float a1 = angle * (i + 1);
			double baseX0 = MathHelper.cos(a0) * scale;
			double baseZ0 = -MathHelper.sin(a0) * scale;
			double baseX1 = MathHelper.cos(a1) * scale;
			double baseZ1 = -MathHelper.sin(a1) * scale;

			for (int j = 0; j < 5; j++) {
				double mod = 1.0D - j * 0.025D;
				double h = height + j * 10;
				double off = 1.0D / (j + 1);

				double x0 = baseX0 * mod;
				double z0 = baseZ0 * mod;
				double x1 = baseX1 * mod;
				double z1 = baseZ1 * mod;

				tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
				tess.addVertexWithUV(x0, h, z0, 0, 1 + off);
				tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
				tess.addVertexWithUV(x0, -depth, z0, 0, off);

				tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
				tess.addVertexWithUV(x1, -depth, z1, 1, off);
				tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
				tess.addVertexWithUV(x1, h, z1, 1, 1 + off);
			}
		}

		tess.draw();

		GlStateManager.matrixMode(GL11.GL_TEXTURE);
		GlStateManager.loadIdentity();
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);

		GlStateManager.depthMask(true);
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableAlpha();
		GlStateManager.enableCull();
		GlStateManager.disableBlend();
		GlStateManager.enableLighting();
		GlStateManager.popMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityCloudTom entity) {
		return ResourceManager.tomblast;
	}
}
