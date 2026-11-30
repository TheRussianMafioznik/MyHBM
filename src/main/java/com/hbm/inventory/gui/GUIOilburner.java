package com.hbm.inventory.gui;

import java.io.IOException;

import com.hbm.forgefluid.FFUtils;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.FluidCombustionRecipes;
import com.hbm.inventory.container.ContainerOilburner;
import com.hbm.packet.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityHeaterOilburner;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

public class GUIOilburner extends GuiInfoContainer {

	private final ResourceLocation texture;
	private final TileEntityHeaterOilburner heater;

	public GUIOilburner(InventoryPlayer player, TileEntityHeaterOilburner heater, ResourceLocation texture) {
		super(new ContainerOilburner(player, heater));

		this.heater = heater;
		this.texture = texture;

		this.xSize = 176;
		this.ySize = 203;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);

		if (isPointInRegion(116, 17, 16, 52, mouseX, mouseY)) {
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 116, guiTop + 17, 16, 52, mouseX, mouseY,
					new String[] { String.format("%,d", Math.min(heater.heatEnergy, TileEntityHeaterOilburner.maxHeatEnergy)) + " / "
							+ String.format("%,d", TileEntityHeaterOilburner.maxHeatEnergy) + " TU" });
		}

		if (isPointInRegion(79, 34, 18, 18, mouseX, mouseY)) {
			int energy = FluidCombustionRecipes.getFlameEnergy(heater.fluidType);
			if (energy != 0) {
				this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 79, guiTop + 34, 18, 18, mouseX, mouseY,
						new String[] { heater.setting + " mB/t", String.format("%,d", (long) energy * heater.setting) + " TU/t" });
			}
		}

		FFUtils.renderTankInfo(this, mouseX, mouseY, guiLeft + 44, guiTop + 17, 16, 52, heater.tank, heater.fluidType);

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		super.mouseClicked(mouseX, mouseY, mouseButton);

		if (mouseButton == 0 && isPointInRegion(80, 54, 16, 14, mouseX, mouseY)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			NBTTagCompound data = new NBTTagCompound();
			data.setBoolean("toggle", true);
			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, heater.getPos()));
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = this.heater.hasCustomInventoryName() ? this.heater.getInventoryName() : I18n.format(this.heater.getInventoryName());

		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int i = heater.heatEnergy * 52 / Math.max(TileEntityHeaterOilburner.maxHeatEnergy, 1);
		drawTexturedModalRect(guiLeft + 116, guiTop + 69 - i, 194, 52 - i, 16, i);

		if (heater.isOn) {
			drawTexturedModalRect(guiLeft + 70, guiTop + 54, 210, 0, 35, 14);

			if (heater.tank.getFluidAmount() > 0 && FluidCombustionRecipes.hasFuelRecipe(heater.fluidType)) {
				drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 0, 18, 18);
			}
		}

		FFUtils.drawLiquid(heater.tank, guiLeft, guiTop, zLevel, 16, 52, 44, 97);
	}
}
