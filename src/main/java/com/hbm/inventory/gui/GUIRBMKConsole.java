package com.hbm.inventory.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.lib.RefStrings;
import com.hbm.packet.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.ColumnType;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.RBMKColumn;
import com.hbm.util.I18nUtil;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public class GUIRBMKConsole extends GuiScreen {

	private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/reactors/gui_rbmk_console.png");
	private static final String[] GROUP_LABELS = {
			"Select red group",
			"Select yellow group",
			"Select green group",
			"Select blue group",
			"Select purple group"
	};

	private final TileEntityRBMKConsole console;
	protected int guiLeft;
	protected int guiTop;
	protected int xSize;
	protected int ySize;

	private boolean[] selection = new boolean[15 * 15];
	private boolean az5Lid = true;
	private long lastPress = 0;

	private GuiTextField field;

	public GUIRBMKConsole(InventoryPlayer invPlayer, TileEntityRBMKConsole tedf) {
		super();
		this.console = tedf;

		this.xSize = 244;
		this.ySize = 172;
	}

	@Override
	public void initGui() {
		super.initGui();

		this.guiLeft = (this.width - this.xSize) / 2;
		this.guiTop = (this.height - this.ySize) / 2;

		Keyboard.enableRepeatEvents(true);

		this.field = new GuiTextField(0, this.fontRenderer, guiLeft + 9, guiTop + 84, 35, 9);
		this.field.setTextColor(0x00ff00);
		this.field.setDisabledTextColour(0x008000);
		this.field.setEnableBackgroundDrawing(false);
		this.field.setMaxStringLength(3);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawDefaultBackground();
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);

		int bX = 86;
		int bY = 11;
		int size = 10;

		if (guiLeft + 86 <= mouseX && guiLeft + 86 + 150 > mouseX && guiTop + 11 <= mouseY && guiTop + 11 + 150 > mouseY) {
			int index = ((mouseX - bX - guiLeft) / size + (mouseY - bY - guiTop) / size * 15);

			if (index >= 0 && index < console.columns.length) {
				RBMKColumn col = console.columns[index];

				if (col != null) {
					List<String> list = new ArrayList<>();
					list.add(col.type.toString());
					list.addAll(col.getFancyStats());
					this.drawHoveringText(list, mouseX, mouseY);
				}
			}
		}

		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 61, guiTop + 70, 10, 10, mouseX, mouseY, "Select all control rods");
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 72, guiTop + 70, 10, 10, mouseX, mouseY, "Deselect all");

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 2; j++) {
				int id = i * 2 + j + 1;
				if (isInRect(mouseX, mouseY, guiLeft + 6 + 40 * j, guiTop + 8 + 21 * i, 18, 18)) {
					this.drawHoveringText(Collections.singletonList("§e" + I18nUtil.resolveKey("rbmk.console." + console.screens[id - 1].type.name().toLowerCase(), id)), mouseX, mouseY);
				}
				if (isInRect(mouseX, mouseY, guiLeft + 24 + 40 * j, guiTop + 8 + 21 * i, 18, 18)) {
					this.drawHoveringText(Collections.singletonList(I18nUtil.resolveKey("rbmk.console.assign", id)), mouseX, mouseY);
				}
			}
		}

		if (isInRect(mouseX, mouseY, guiLeft + 62, guiTop + 83, 10, 10)) {
			this.drawHoveringText(Collections.singletonList("§e" + I18nUtil.resolveKey("rbmk.console." + console.graph.type.name().toLowerCase())), mouseX, mouseY);
		}
		if (isInRect(mouseX, mouseY, guiLeft + 72, guiTop + 83, 10, 10)) {
			this.drawHoveringText(Collections.singletonList(I18nUtil.resolveKey("rbmk.console.assignG")), mouseX, mouseY);
		}
		if (isInRect(mouseX, mouseY, guiLeft + 6, guiTop + 96, 76, 38)) {
			this.drawHoveringText(Collections.singletonList(I18nUtil.resolveKey("rbmk.graph." + console.graph.type.name().toLowerCase(), console.graph.dataBuffer[console.graph.dataBuffer.length - 1])), mouseX, mouseY);
		}

		for (int k = 0; k < GROUP_LABELS.length; k++) {
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 6 + k * 11, guiTop + 70, 10, 10, mouseX, mouseY, GROUP_LABELS[k]);
		}
	}

	private static boolean isInRect(int mouseX, int mouseY, int x, int y, int width, int height) {
		return x <= mouseX && x + width > mouseX && y <= mouseY && y + height > mouseY;
	}

	public void drawCustomInfoStat(int mouseX, int mouseY, int x, int y, int width, int height, int tPosX, int tPosY, String text) {
		if (isInRect(mouseX, mouseY, x, y, width, height)) {
			this.drawHoveringText(Collections.singletonList(text), tPosX, tPosY);
		}
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int i) throws IOException {
		super.mouseClicked(mouseX, mouseY, i);
		this.field.mouseClicked(mouseX, mouseY, i);

		if (i != 0) {
			return;
		}

		int bX = 86;
		int bY = 11;
		int size = 10;

		// toggle column selection
		if (isInRect(mouseX, mouseY, guiLeft + 86, guiTop + 11, 150, 150)) {
			int index = ((mouseX - bX - guiLeft) / size + (mouseY - bY - guiTop) / size * 15);

			if (index >= 0 && index < selection.length && console.columns[index] != null) {
				this.selection[index] = !this.selection[index];

				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 0.75F + (this.selection[index] ? 0.25F : 0.0F)));
				return;
			}
		}

		// clear selection
		if (isInRect(mouseX, mouseY, guiLeft + 72, guiTop + 70, 10, 10)) {
			Arrays.fill(this.selection, false);
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 0.5F));
			return;
		}

		// select all control rods
		if (isInRect(mouseX, mouseY, guiLeft + 61, guiTop + 70, 10, 10)) {
			Arrays.fill(this.selection, false);

			for (int j = 0; j < console.columns.length; j++) {
				if (console.columns[j] != null && console.columns[j].type == ColumnType.CONTROL) {
					this.selection[j] = true;
				}
			}
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.5F));
			return;
		}

		// select color groups
		for (int k = 0; k < 5; k++) {
			if (isInRect(mouseX, mouseY, guiLeft + 6 + k * 11, guiTop + 70, 10, 10)) {
				Arrays.fill(this.selection, false);

				for (int j = 0; j < console.columns.length; j++) {
					if (console.columns[j] != null && console.columns[j].type == ColumnType.CONTROL && console.columns[j].data.getShort("color") == k) {
						this.selection[j] = true;
					}
				}

				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 0.8F + k * 0.1F));
				return;
			}
		}

		// AZ-5
		if (isInRect(mouseX, mouseY, guiLeft + 30, guiTop + 138, 28, 28)) {
			if (az5Lid) {
				az5Lid = false;
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(HBMSoundHandler.rbmk_az5_cover, 0.5F));
			} else if (lastPress + 3000 < System.currentTimeMillis()) {
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(HBMSoundHandler.shutdown, 1));
				lastPress = System.currentTimeMillis();

				NBTTagCompound control = new NBTTagCompound();
				control.setDouble("level", 0);

				for (int j = 0; j < console.columns.length; j++) {
					if (console.columns[j] != null && console.columns[j].type == ColumnType.CONTROL)
						control.setInteger("sel_" + j, j);
				}

				PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(control, console.getPos()));
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
			}
			return;
		}

		// save control rod setting
		if (isInRect(mouseX, mouseY, guiLeft + 48, guiTop + 82, 12, 12)) {
			double level;

			if (NumberUtils.isCreatable(field.getText())) {
				int j = (int) MathHelper.clamp(Double.parseDouble(field.getText()), 0, 100);
				field.setText(Integer.toString(j));
				level = j * 0.01D;
			} else {
				return;
			}

			NBTTagCompound control = new NBTTagCompound();
			control.setDouble("level", level);

			for (int j = 0; j < selection.length; j++) {
				if (selection[j])
					control.setInteger("sel_" + j, j);
			}

			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(control, console.getPos()));
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
			return;
		}

		// submit selection for status screen
		for (int j = 0; j < 3; j++) {
			for (int k = 0; k < 2; k++) {
				int id = j * 2 + k;

				if (isInRect(mouseX, mouseY, guiLeft + 6 + 40 * k, guiTop + 8 + 21 * j, 18, 18)) {
					NBTTagCompound control = new NBTTagCompound();
					control.setByte("toggle", (byte) id);
					PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(control, console.getPos()));
					mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
					return;
				}

				if (isInRect(mouseX, mouseY, guiLeft + 24 + 40 * k, guiTop + 8 + 21 * j, 18, 18)) {
					NBTTagCompound control = new NBTTagCompound();
					control.setByte("id", (byte) id);

					for (int s = 0; s < selection.length; s++) {
						if (selection[s]) {
							control.setBoolean("s" + s, true);
						}
					}

					PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(control, console.getPos()));
					mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
					return;
				}
			}
		}

		// Graph Selections
		if (isInRect(mouseX, mouseY, guiLeft + 62, guiTop + 83, 10, 10)) {
			NBTTagCompound control = new NBTTagCompound();
			control.setByte("toggle", (byte) 99);
			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(control, console.getPos()));
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
			return;
		}

		if (isInRect(mouseX, mouseY, guiLeft + 72, guiTop + 83, 10, 10)) {
			NBTTagCompound control = new NBTTagCompound();
			control.setByte("id", (byte) 99);

			for (int s = 0; s < selection.length; s++) {
				if (selection[s]) {
					control.setBoolean("s" + s, true);
				}
			}

			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(control, console.getPos()));
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
		}
	}
	protected void drawGuiContainerBackgroundLayer(float interp, int mX, int mY) {
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (az5Lid) {
			drawTexturedModalRect(guiLeft + 30, guiTop + 138, 228, 172, 28, 28);
		} else if (lastPress + 3000 >= System.currentTimeMillis()) {
			drawTexturedModalRect(guiLeft + 30, guiTop + 138, 228, 228, 28, 28);
		}

		for (int j = 0; j < 3; j++) {
			for (int k = 0; k < 2; k++) {
				int id = j * 2 + k;
				drawTexturedModalRect(guiLeft + 6 + 40 * k, guiTop + 8 + 21 * j, this.console.screens[id].type.offset, 238, 18, 18);
			}
		}
		drawTexturedModalRect(guiLeft + 62, guiTop + 83, (int) (this.console.graph.type.offset * 10D / 18D), 228, 10, 10);
		int bX = 86;
		int bY = 11;
		int size = 10;

		for (int i = 0; i < console.columns.length; i++) {
			RBMKColumn col = console.columns[i];
			if (col == null) {
				continue;
			}

			int x = bX + size * (i % 15);
			int y = bY + size * (i / 15);

			int tX = col.type.offset;
			int tY = 172;

			drawTexturedModalRect(guiLeft + x, guiTop + y, tX, tY, size, size);

			double maxHeat = Math.max(col.data.getDouble("maxHeat"), 1.0D);
			int h = (int) Math.ceil((col.data.getDouble("heat") - 20) * 10 / maxHeat);
			drawTexturedModalRect(guiLeft + x, guiTop + y + size - h, 0, 192 - h, 10, h);

			switch (col.type) {
			case ABSORBER:
			case BLANK:
			case MODERATOR:
			case REFLECTOR:
			case OUTGASSER:
			case BREEDER:
			case STORAGE:
				break;

			case COOLER:
				int cryo = (int) Math.ceil(col.data.getShort("cryo") * 8 / 16000.0D);
				if (cryo > 0) {
					drawTexturedModalRect(guiLeft + x + 3, guiTop + y + size - cryo - 1, 123, 191 - cryo, 4, cryo);
				}
				break;

			case CONTROL:
				int color = col.data.getShort("color");
				if (color > -1) {
					drawTexturedModalRect(guiLeft + x, guiTop + y, color * size, 202, 10, 10);
				}
				// fallthrough to draw rod insertion level

			case CONTROL_AUTO:
				int fr = 8 - (int) Math.ceil(col.data.getDouble("level") * 8);
				drawTexturedModalRect(guiLeft + x + 4, guiTop + y + 1, 24, 183, 2, fr);
				break;

			case FUEL:
			case FUEL_SIM:
				if (col.data.hasKey("c_heat")) {
					double cMaxHeat = Math.max(col.data.getDouble("c_maxHeat"), 1.0D);
					int fh = (int) Math.ceil((col.data.getDouble("c_heat") - 20) * 8 / cMaxHeat);
					drawTexturedModalRect(guiLeft + x + 1, guiTop + y + size - fh - 1, 11, 191 - fh, 2, fh);

					int fe = (int) Math.ceil(col.data.getDouble("enrichment") * 8);
					drawTexturedModalRect(guiLeft + x + 4, guiTop + y + size - fe - 1, 14, 191 - fe, 2, fe);
				}
				break;

			case HEATEX:
				double inMax = Math.max(col.data.getDouble("inputFluidMax"), 1.0D);
				int fk = (int) Math.ceil(col.data.getInteger("inputFluidAmount") * 8 / inMax);
				drawTexturedModalRect(guiLeft + x + 1, guiTop + y + size - fk - 1, 131, 191 - fk, 3, fk);
				double outMax = Math.max(col.data.getDouble("outputFluidMax"), 1.0D);
				int fz = (int) Math.ceil(col.data.getInteger("outputFluidAmount") * 8 / outMax);
				drawTexturedModalRect(guiLeft + x + 6, guiTop + y + size - fz - 1, 136, 191 - fz, 3, fz);
				break;

			case BOILER:
				double maxWater = Math.max(col.data.getDouble("maxWater"), 1.0D);
				int fw = (int) Math.ceil(col.data.getInteger("water") * 8 / maxWater);
				drawTexturedModalRect(guiLeft + x + 1, guiTop + y + size - fw - 1, 41, 191 - fw, 3, fw);
				double maxSteam = Math.max(col.data.getDouble("maxSteam"), 1.0D);
				int fs = (int) Math.ceil(col.data.getInteger("steam") * 8 / maxSteam);
				drawTexturedModalRect(guiLeft + x + 6, guiTop + y + size - fs - 1, 46, 191 - fs, 3, fs);

				Fluid fluid = FluidRegistry.getFluid(col.data.getString("type"));

				if (fluid == ModForgeFluids.steam) {
					drawTexturedModalRect(guiLeft + x + 4, guiTop + y + 1, 44, 183, 2, 2);
				} else if (fluid == ModForgeFluids.hotsteam) {
					drawTexturedModalRect(guiLeft + x + 4, guiTop + y + 3, 44, 185, 2, 2);
				} else if (fluid == ModForgeFluids.superhotsteam) {
					drawTexturedModalRect(guiLeft + x + 4, guiTop + y + 5, 44, 187, 2, 2);
				} else if (fluid == ModForgeFluids.ultrahotsteam) {
					drawTexturedModalRect(guiLeft + x + 4, guiTop + y + 7, 44, 189, 2, 2);
				}
				break;

			default:
				break;
			}

			if (this.selection[i]) {
				drawTexturedModalRect(guiLeft + x, guiTop + y, 0, 192, 10, 10);
			}
		}

		this.field.drawTextBox();
		drawGraph(8, 98, 72, 34, scaleData(this.console.graph.dataBuffer), 0x4CFF00, 3F);
	}

	@Override
	protected void keyTyped(char c, int i) throws IOException {
		if (this.field.textboxKeyTyped(c, i)) {
			return;
		}

		if (i == 1 || i == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.player.closeScreen();
			return;
		}

		super.keyTyped(c, i);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	private double[] scaleData(int[] arrayData) {
		int max = 0;
		for (int n : arrayData) {
			if (n > max) {
				max = n;
			}
		}
		int median = 2 * arrayData[arrayData.length / 2];
		if (max < median) {
			max = median;
		}
		double[] scaledData = new double[arrayData.length];
		if (max != 0) {
			for (int i = 0; i < scaledData.length; i++) {
				scaledData[i] = ((double) arrayData[i]) / ((double) max);
			}
		}
		return scaledData;
	}

	private void drawGraph(int x, int y, int width, int height, double[] data, int color, float thickness) {
		GlStateManager.disableTexture2D();
		GlStateManager.disableLighting();
		GlStateManager.color(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, 1.0F);
		GlStateManager.glLineWidth(thickness);
		GL11.glEnable(GL11.GL_LINE_SMOOTH);
		BufferBuilder buf = Tessellator.getInstance().getBuffer();
		buf.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION);

		float stepsize = ((float) width) / (data.length - 1);
		double currentX = x;
		double currentY = y + height - data[0] * height;
		buf.pos(guiLeft + currentX, guiTop + currentY, this.zLevel).endVertex();
		for (int i = 1; i < data.length; i++) {
			currentX = x + i * stepsize;
			currentY = y + height - data[i] * height;
			buf.pos(guiLeft + currentX, guiTop + currentY, this.zLevel).endVertex();
		}

		Tessellator.getInstance().draw();
		GL11.glDisable(GL11.GL_LINE_SMOOTH);
		GlStateManager.enableTexture2D();
	}
}
