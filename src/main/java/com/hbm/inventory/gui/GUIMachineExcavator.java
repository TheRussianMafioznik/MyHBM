package com.hbm.inventory.gui;

import java.io.IOException;

import com.hbm.forgefluid.FFUtils;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerMachineExcavator;
import com.hbm.lib.RefStrings;
import com.hbm.packet.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import com.hbm.util.I18nUtil;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

public class GUIMachineExcavator extends GuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/machine/gui_mining_drill.png");
	private static final String[] DESC_KEYS = { "desc.excavator1", "desc.excavator2", "desc.excavator3", "desc.excavator4", "desc.excavator5" };
	private static final String[] TOGGLE_KEYS = { "drill", "silktouch", "crusher", "veinminer", "walling" };

	private final TileEntityMachineExcavator drill;

	public GUIMachineExcavator(InventoryPlayer inventory, TileEntityMachineExcavator tile) {
		super(new ContainerMachineExcavator(inventory, tile));
		this.drill = tile;

		this.xSize = 242;
		this.ySize = 204;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		for (int i = 0; i < DESC_KEYS.length; i++) {
			int x = 7 + i * 24;
			if (isPointInRegion(x, 16, 18, 18, mouseX, mouseY)) {
				this.drawCustomInfoStat(mouseX, mouseY, guiLeft + x, guiTop + 16, 18, 18, mouseX, mouseY, I18nUtil.resolveKeyArray(DESC_KEYS[i]));
				break;
			}
		}

		this.drawElectricityInfo(this, mouseX, mouseY, guiLeft + 220, guiTop + 17, 16, 52, drill.getPower(), TileEntityMachineExcavator.maxPower);
		FFUtils.renderTankInfo(this, mouseX, mouseY, guiLeft + 202, guiTop + 17, 16, 52, drill.tank, drill.fluidType);
		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int x, int y, int mouseButton) throws IOException {
		super.mouseClicked(x, y, mouseButton);

		if (mouseButton != 0) {
			return;
		}

		for (int i = 0; i < TOGGLE_KEYS.length; i++) {
			if (isPointInRegion(6 + i * 24, 42, 20, 40, x, y)) {
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
				NBTTagCompound data = new NBTTagCompound();
				data.setBoolean(TOGGLE_KEYS[i], true);
				PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, drill.getPos()));
				break;
			}
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8 + 33, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
		super.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, 242, 96);
		drawTexturedModalRect(guiLeft + 33, guiTop + 104, 33, 104, 176, 100);

		int i = (int) (drill.getPower() * 52 / Math.max(drill.getMaxPower(), 1));
		drawTexturedModalRect(guiLeft + 220, guiTop + 70 - i, 229, 156 - i, 16, i);

		if (drill.getPower() > drill.getPowerConsumption()) {
			drawTexturedModalRect(guiLeft + 224, guiTop + 4, 239, 156, 9, 12);
		}

		boolean blink = System.currentTimeMillis() % 1000 < 500;

		if (drill.getInstalledDrill() == null && blink) {
			drawTexturedModalRect(guiLeft + 171, guiTop + 74, 209, 154, 18, 18);
		}

		if (drill.enableDrill) {
			drawTexturedModalRect(guiLeft + 6, guiTop + 42, 209, 114, 20, 40);
			if (drill.getInstalledDrill() != null && drill.getPower() >= drill.getPowerConsumption()) {
				drawTexturedModalRect(guiLeft + 11, guiTop + 5, 209, 104, 10, 10);
			} else if (blink) {
				drawTexturedModalRect(guiLeft + 11, guiTop + 5, 219, 104, 10, 10);
			}
		}

		if (drill.enableSilkTouch) {
			drawTexturedModalRect(guiLeft + 30, guiTop + 42, 209, 114, 20, 40);
			if (drill.canSilkTouch()) {
				drawTexturedModalRect(guiLeft + 35, guiTop + 5, 209, 104, 10, 10);
			} else if (blink) {
				drawTexturedModalRect(guiLeft + 35, guiTop + 5, 219, 104, 10, 10);
			}
		}

		if (drill.enableCrusher) {
			drawTexturedModalRect(guiLeft + 54, guiTop + 42, 209, 114, 20, 40);
			drawTexturedModalRect(guiLeft + 59, guiTop + 5, 209, 104, 10, 10);
		}

		if (drill.enableVeinMiner) {
			drawTexturedModalRect(guiLeft + 78, guiTop + 42, 209, 114, 20, 40);
			if (drill.canVeinMine()) {
				drawTexturedModalRect(guiLeft + 83, guiTop + 5, 209, 104, 10, 10);
			} else if (blink) {
				drawTexturedModalRect(guiLeft + 83, guiTop + 5, 219, 104, 10, 10);
			}
		}

		if (drill.enableWalling) {
			drawTexturedModalRect(guiLeft + 102, guiTop + 42, 209, 114, 20, 40);
			drawTexturedModalRect(guiLeft + 107, guiTop + 5, 209, 104, 10, 10);
		}

		FFUtils.drawLiquid(drill.tank, guiLeft, guiTop, zLevel, 16, 52, 202, 98);
	}
}
