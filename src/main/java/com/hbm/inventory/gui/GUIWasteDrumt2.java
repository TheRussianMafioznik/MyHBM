package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerWasteDrumt2;
import com.hbm.lib.RefStrings;
import com.hbm.tileentity.machine.TileEntityWasteDrumt2;
import com.hbm.util.I18nUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUIWasteDrumt2 extends GuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/gui_waste_drum_t2.png");
	private final TileEntityWasteDrumt2 diFurnace;

	public GUIWasteDrumt2(InventoryPlayer invPlayer, TileEntityWasteDrumt2 tedf) {
		super(new ContainerWasteDrumt2(invPlayer, tedf));
		this.diFurnace = tedf;

		this.xSize = 176;
		this.ySize = 194;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		String[] text = I18nUtil.resolveKey("desc.gui.waste_drum_t2.info").split("\\$");
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36, 16, 16, guiLeft - 8, guiTop + 36 + 16, text);
		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName());
		drawScaledCenteredTitle(name, 6, 4210752);
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	private void drawScaledCenteredTitle(String text, int y, int color) {
		int width = this.fontRenderer.getStringWidth(text);
		float maxWidth = this.xSize - 16.0F;
		float scale = width > maxWidth ? Math.max(0.75F, maxWidth / width) : 1.0F;

		GlStateManager.pushMatrix();
		GlStateManager.translate(this.xSize / 2.0F, y, 0.0F);
		GlStateManager.scale(scale, scale, 1.0F);
		this.fontRenderer.drawString(text, -width / 2, 0, color);
		GlStateManager.popMatrix();
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		this.drawInfoPanel(guiLeft - 16, guiTop + 36, 16, 16, 2);
	}
}
