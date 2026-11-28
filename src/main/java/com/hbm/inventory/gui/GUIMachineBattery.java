package com.hbm.inventory.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hbm.inventory.container.ContainerMachineBattery;
import com.hbm.lib.Library;
import com.hbm.lib.RefStrings;
import com.hbm.packet.AuxButtonPacket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.tileentity.machine.TileEntityMachineBattery;
import com.hbm.util.I18nUtil;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

public class GUIMachineBattery extends GuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/storage/gui_battery.png");
	private final TileEntityMachineBattery battery;

	public GUIMachineBattery(InventoryPlayer invPlayer, TileEntityMachineBattery tedf) {
		super(new ContainerMachineBattery(invPlayer, tedf));
		battery = tedf;

		this.xSize = 176;
		this.ySize = 166;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);

		if (isPointInRegion(71, 17, 34, 52, mouseX, mouseY)) {
			String deltaText = Library.getShortNumber(Math.abs(battery.powerDelta)) + "HE/s";
			if (battery.powerDelta > 0) {
				deltaText = TextFormatting.GREEN + "+" + deltaText;
			} else if (battery.powerDelta < 0) {
				deltaText = TextFormatting.RED + "-" + deltaText;
			} else {
				deltaText = TextFormatting.YELLOW + "0HE/s";
			}

			String[] info = new String[] { Library.getShortNumber(battery.power) + "HE/" + Library.getShortNumber(battery.getMaxPower()) + "HE", deltaText };
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 71, guiTop + 17, 34, 52, mouseX, mouseY, info);
		}

		if (isPointInRegion(152, 17, 16, 16, mouseX, mouseY)) {
			String lang = battery.priority.name().toLowerCase();
			List<String> priority = new ArrayList<>();
			priority.add(I18nUtil.resolveKey("battery.priority." + lang));
			priority.add(I18nUtil.resolveKey("battery.priority.recommended"));
			Collections.addAll(priority, I18nUtil.resolveKeyArray("battery.priority." + lang + ".desc"));

			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 152, guiTop + 17, 16, 16, mouseX, mouseY, priority.toArray(new String[0]));
		}

		if (isPointInRegion(-16, 36, 16, 16, mouseX, mouseY)) {
			String[] text = I18nUtil.resolveKeyArray("desc.guimachbattery");
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36, 16, 16, guiLeft - 8, guiTop + 36 + 16, text);
		}

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int x, int y, int i) throws IOException {
		super.mouseClicked(x, y, i);

		if (i != 0) {
			return;
		}

		if (isPointInRegion(7, 34, 18, 18, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(battery.getPos(), 0, 0));
		}

		if (isPointInRegion(151, 34, 18, 18, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(battery.getPos(), 0, 1));
		}

		if (isPointInRegion(152, 17, 16, 16, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(battery.getPos(), 0, 2));
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = this.battery.hasCustomInventoryName() ? this.battery.getInventoryName() : I18n.format(this.battery.getInventoryName());
		name += (" (" + Library.getShortNumber(battery.power) + " HE)");

		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (battery.power > 0) {
			int i = (int) battery.getPowerRemainingScaled(52);
			drawTexturedModalRect(guiLeft + 71, guiTop + 69 - i, 176, 52 - i, 34, i);
		}

		int i = Math.floorMod(battery.redLow, 4);
		drawTexturedModalRect(guiLeft + 7, guiTop + 34, 176, 52 + i * 18, 18, 18);

		int j = Math.floorMod(battery.redHigh, 4);
		drawTexturedModalRect(guiLeft + 151, guiTop + 34, 176, 52 + j * 18, 18, 18);

		drawTexturedModalRect(guiLeft + 152, guiTop + 17, 194, 52 + battery.priority.ordinal() * 16, 16, 16);

		this.drawInfoPanel(guiLeft - 16, guiTop + 36, 16, 16, 2);
	}
}
