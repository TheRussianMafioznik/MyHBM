package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityBlackHole;
import com.hbm.entity.effect.EntityQuasar;
import com.hbm.lib.RefStrings;
import com.hbm.main.ClientProxy;
import com.hbm.render.entity.RenderBlackHole;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

public class RenderQuasar extends RenderBlackHole {

	public static final IRenderFactory<EntityQuasar> FACTORY = RenderQuasar::new;

	protected final ResourceLocation quasar = new ResourceLocation(RefStrings.MODID, "textures/entity/bholeD.png");

	public RenderQuasar(RenderManager renderManager) {
		super(renderManager);
	}

	@Override
	public void doRender(EntityBlackHole entity, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!ClientProxy.renderingConstant) {
			return;
		}
		GlStateManager.pushMatrix();
		GlStateManager.translate((float) x, (float) y, (float) z);
		GlStateManager.disableLighting();
		GlStateManager.disableCull();

		float size = entity.getDataManager().get(EntityBlackHole.SIZE);

		GlStateManager.scale(size, size, size);

		bindTexture(hole);
		blastModel.renderAll();

		renderDisc(entity, partialTicks);
		renderJets(entity, partialTicks);

		GlStateManager.enableCull();
		GlStateManager.enableLighting();

		GlStateManager.popMatrix();
	}

	@Override
	protected ResourceLocation discTex() {
		return this.quasar;
	}

	@Override
	protected void setColorFromIteration(int iteration, float alpha, float[] col) {
		float t = iteration / 15.0F;
		float gb = t * t;

		col[0] = 1.0F;
		col[1] = gb;
		col[2] = gb;
		col[3] = alpha;
	}

	@Override
	protected int steps() {
		return 15;
	}
}
