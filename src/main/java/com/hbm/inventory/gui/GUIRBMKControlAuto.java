package com.hbm.inventory.gui;

import java.io.IOException;

import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerRBMKControlAuto;
import com.hbm.lib.RefStrings;
import com.hbm.packet.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlAuto;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class GUIRBMKControlAuto extends GuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/reactors/gui_rbmk_control_auto.png");
	private static final String[][] INTERP_TIPS = {
			{ "Select linear interpolation" },
			{ "Select quadratic interpolation" },
			{ "Select inverse quadratic interpolation" }
	};
	private static final String[][] PARAM_TIPS = {
			{ "Level at max heat", "Should be smaller than level at min heat" },
			{ "Level at min heat", "Should be larger than level at min heat" },
			{ "Max heat", "Must be larger than min heat" },
			{ "Min heat", "Must be smaller than max heat" },
			{ "Save parameters" }
	};

	private final TileEntityRBMKControlAuto rod;
	private final GuiTextField[] fields;

	public GUIRBMKControlAuto(InventoryPlayer invPlayer, TileEntityRBMKControlAuto tedf) {
		super(new ContainerRBMKControlAuto(invPlayer, tedf));
		rod = tedf;

		fields = new GuiTextField[4];

		this.xSize = 176;
		this.ySize = 186;
	}

	@Override
	public void initGui() {
		super.initGui();
		Keyboard.enableRepeatEvents(true);

		for (int i = 0; i < 4; i++) {
			this.fields[i] = new GuiTextField(i, this.fontRenderer, guiLeft + 30, guiTop + 27 + 11 * i, 26, 6);
			this.fields[i].setTextColor(-1);
			this.fields[i].setDisabledTextColour(-1);
			this.fields[i].setEnableBackgroundDrawing(false);
			this.fields[i].setMaxStringLength(i < 2 ? 3 : 4);
		}

		this.fields[0].setText(String.valueOf((int) rod.levelUpper));
		this.fields[1].setText(String.valueOf((int) rod.levelLower));
		this.fields[2].setText(String.valueOf((int) rod.heatUpper));
		this.fields[3].setText(String.valueOf((int) rod.heatLower));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		if (isPointInRegion(124, 29, 16, 56, mouseX, mouseY)) {
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 124, guiTop + 29, 16, 56, mouseX, mouseY, new String[] { (int) (rod.level * 100) + "%" });
		}

		if (isPointInRegion(58, 26, 28, 19, mouseX, mouseY) && rod.function != null) {
			String func = "Function: ";
			switch (rod.function) {
			case LINEAR:
				func += "Linear";
				break;
			case QUAD_UP:
				func += "Quadratic";
				break;
			case QUAD_DOWN:
				func += "Inverse Quadratic";
				break;
			}
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 58, guiTop + 26, 28, 19, mouseX, mouseY, new String[] { func });
		}

		for (int k = 0; k < 3; k++) {
			int yPos = 48 + k * 11;
			if (isPointInRegion(61, yPos, 22, 10, mouseX, mouseY)) {
				this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 61, guiTop + yPos, 22, 10, mouseX, mouseY, INTERP_TIPS[k]);
			}
		}

		for (int k = 0; k < 5; k++) {
			int yPos = 26 + k * 11;
			if (isPointInRegion(28, yPos, 30, 10, mouseX, mouseY)) {
				this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 28, guiTop + yPos, 30, 10, mouseX, mouseY, PARAM_TIPS[k]);
			}
		}

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int x, int y, int i) throws IOException {
		super.mouseClicked(x, y, i);

		for (int j = 0; j < 4; j++) {
			this.fields[j].mouseClicked(x, y, i);
		}

		if (i != 0) {
			return;
		}

		if (isPointInRegion(28, 70, 30, 10, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			NBTTagCompound data = new NBTTagCompound();

			double[] vals = new double[] { 0D, 0D, 0D, 0D };

			for (int k = 0; k < 4; k++) {
				double clamp = k < 2 ? 100 : 9999;

				if (NumberUtils.isCreatable(fields[k].getText())) {
					int j = (int) MathHelper.clamp(Double.parseDouble(fields[k].getText()), 0, clamp);
					fields[k].setText(Integer.toString(j));
					vals[k] = j;
				} else {
					fields[k].setText("0");
				}
			}

			data.setDouble("levelUpper", vals[0]);
			data.setDouble("levelLower", vals[1]);
			data.setDouble("heatUpper", vals[2]);
			data.setDouble("heatLower", vals[3]);

			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, rod.getPos()));
			return;
		}

		for (int k = 0; k < 3; k++) {
			if (isPointInRegion(61, 48 + k * 11, 22, 10, x, y)) {
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
				NBTTagCompound data = new NBTTagCompound();
				data.setInteger("function", k);
				PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, rod.getPos()));
				break;
			}
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = I18n.format(this.rod.getName());

		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
		super.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int height = (int) (56 * (1D - rod.level));

		if (height > 0) {
			drawTexturedModalRect(guiLeft + 124, guiTop + 29, 176, 56 - height, 8, height);
		}

		if (rod.function != null) {
			int f = rod.function.ordinal();
			drawTexturedModalRect(guiLeft + 59, guiTop + 27, 184, f * 19, 26, 19);
		}

		for (int i = 0; i < 4; i++) {
			this.fields[i].drawTextBox();
		}
	}

	@Override
	protected void keyTyped(char c, int i) throws IOException {
		for (int j = 0; j < 4; j++) {
			if (this.fields[j].textboxKeyTyped(c, i)) {
				return;
			}
		}

		super.keyTyped(c, i);
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
}
