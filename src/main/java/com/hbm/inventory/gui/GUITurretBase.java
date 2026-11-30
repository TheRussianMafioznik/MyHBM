package com.hbm.inventory.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.input.Keyboard;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerTurretBase;
import com.hbm.lib.RefStrings;
import com.hbm.packet.AuxButtonPacket;
import com.hbm.packet.NBTControlPacket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.tileentity.turret.TileEntityTurretBaseNT;
import com.hbm.util.I18nUtil;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

public abstract class GUITurretBase extends GuiInfoContainer {

	protected static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/weapon/gui_turret_base.png");
	protected final TileEntityTurretBaseNT turret;
	protected GuiTextField field;
	int index;

	public GUITurretBase(InventoryPlayer invPlayer, TileEntityTurretBaseNT tedf) {
		super(new ContainerTurretBase(invPlayer, tedf));
		turret = tedf;

		this.xSize = 176;
		this.ySize = 222;
	}

	@Override
	public void initGui() {
		super.initGui();

		Keyboard.enableRepeatEvents(true);
		this.field = new GuiTextField(0, this.fontRenderer, guiLeft + 10, guiTop + 65, 50, 14);
		this.field.setTextColor(-1);
		this.field.setDisabledTextColour(-1);
		this.field.setEnableBackgroundDrawing(false);
		this.field.setMaxStringLength(25);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		this.drawElectricityInfo(this, mouseX, mouseY, guiLeft + 152, guiTop + 45, 16, 52, turret.power, turret.getMaxPower());

		if (isPointInRegion(8, 29, 10, 10, mouseX, mouseY)) {
			String state = turret.targetPlayers ? "§a" + I18nUtil.resolveKey("turret.on") : "§c" + I18nUtil.resolveKey("turret.off");
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 8, guiTop + 29, 10, 10, mouseX, mouseY, I18nUtil.resolveKeyArray("turret.players", state));
		} else if (isPointInRegion(22, 29, 10, 10, mouseX, mouseY)) {
			String state = turret.targetAnimals ? "§a" + I18nUtil.resolveKey("turret.on") : "§c" + I18nUtil.resolveKey("turret.off");
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 22, guiTop + 29, 10, 10, mouseX, mouseY, I18nUtil.resolveKeyArray("turret.animals", state));
		} else if (isPointInRegion(36, 29, 10, 10, mouseX, mouseY)) {
			String state = turret.targetMobs ? "§a" + I18nUtil.resolveKey("turret.on") : "§c" + I18nUtil.resolveKey("turret.off");
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 36, guiTop + 29, 10, 10, mouseX, mouseY, I18nUtil.resolveKeyArray("turret.mobs", state));
		} else if (isPointInRegion(50, 29, 10, 10, mouseX, mouseY)) {
			String state = turret.targetMachines ? "§a" + I18nUtil.resolveKey("turret.on") : "§c" + I18nUtil.resolveKey("turret.off");
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 50, guiTop + 29, 10, 10, mouseX, mouseY, I18nUtil.resolveKeyArray("turret.machines", state));
		}

		drawAmmo(mouseX, mouseY);

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	public void drawAmmo(int mouseX, int mouseY) {
		if (isPointInRegion(79, 61, 54, 54, mouseX, mouseY)) {
			for (int i = 1; i < 10; i++) {
				if (this.isMouseOverSlot(this.inventorySlots.getSlot(i), mouseX, mouseY) && this.inventorySlots.getSlot(i).getHasStack()) {
					return;
				}
			}

			List<ItemStack> ammoTypes = turret.getAmmoTypesForDisplay();
			if (ammoTypes == null || ammoTypes.isEmpty()) {
				return;
			}

			List<ItemStack> list = new ArrayList<>(ammoTypes);
			List<Object[]> lines = new ArrayList<>();
			ItemStack selected = list.get(0);
			int highLight = 0;
			if (list.size() > 1) {
				int cycle = (int) ((System.currentTimeMillis() % (1000L * list.size())) / 1000L);
				selected = list.get(cycle).copy();
				highLight = cycle;
				list.set(cycle, selected);
			}

			if (list.size() < 10) {
				lines.add(list.toArray());
			} else if (list.size() < 24) {
				lines.add(list.subList(0, list.size() / 2).toArray());
				lines.add(list.subList(list.size() / 2, list.size()).toArray());
			} else {
				int bound0 = (int) Math.ceil(list.size() / 3D);
				int bound1 = (int) Math.ceil(list.size() / 3D * 2D);
				lines.add(list.subList(0, bound0).toArray());
				lines.add(list.subList(bound0, bound1).toArray());
				lines.add(list.subList(bound1, list.size()).toArray());
			}

			lines.add(new Object[] { I18nUtil.resolveKey(selected.getDisplayName()) });
			this.drawStackText(lines, mouseX, mouseY, this.fontRenderer, highLight);
		}
	}
	@Override
	protected void mouseClicked(int x, int y, int i) throws IOException {
		super.mouseClicked(x, y, i);

		boolean flag = x >= this.field.x && x < this.field.x + this.field.width && y >= this.field.y && y < this.field.y + this.field.height;
		this.field.setFocused(flag);

		if (i != 0) {
			return;
		}

		if (isPointInRegion(115, 25, 18, 18, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(turret.getPos().getX(), turret.getPos().getY(), turret.getPos().getZ(), 0, 0));
			return;
		}

		for (int t = 0; t < 4; t++) {
			if (isPointInRegion(8 + t * 14, 29, 10, 10, x, y)) {
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
				PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(turret.getPos().getX(), turret.getPos().getY(), turret.getPos().getZ(), 0, t + 1));
				return;
			}
		}

		int count = getCount();
		if (count > 0) {
			if (isPointInRegion(7, 80, 18, 18, x, y)) {
				index--;
				if (index < 0) {
					index = count - 1;
				}
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
				return;
			}

			if (isPointInRegion(43, 80, 18, 18, x, y)) {
				index = (index + 1) % count;
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
				return;
			}
		}

		if (isPointInRegion(7, 98, 18, 18, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));

			if (this.field.getText().isEmpty()) {
				return;
			}

			NBTTagCompound data = new NBTTagCompound();
			data.setString("name", this.field.getText());
			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, turret.getPos().getX(), turret.getPos().getY(), turret.getPos().getZ()));

			this.field.setText("");
			return;
		}

		if (isPointInRegion(43, 98, 18, 18, x, y)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));

			NBTTagCompound data = new NBTTagCompound();
			data.setInteger("del", this.index);
			PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, turret.getPos().getX(), turret.getPos().getY(), turret.getPos().getZ()));
		}
	}

	public int getTurretFontColor() {
		return 0x808080;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.turret.hasCustomInventoryName() ? this.turret.getInventoryName() : I18n.format(this.turret.getInventoryName());

		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, getTurretFontColor());
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, getTurretFontColor());

		List<String> names = turret.getWhitelist();

		String n = TextFormatting.ITALIC + "None";

		while (this.index >= this.getCount()) {
			this.index--;
		}
		if (index < 0) {
			index = 0;
		}

		if (names != null && !names.isEmpty()) {
			n = names.get(index);
		}

		String t = this.field.getText();
		String cursor = System.currentTimeMillis() % 1000 < 500 ? " " : "||";

		if (this.field.isFocused()) {
			t = t.substring(0, this.field.getCursorPosition()) + cursor + t.substring(this.field.getCursorPosition());
		}

		double scale = 2;
		GlStateManager.pushMatrix();
		GlStateManager.scale(1D / scale, 1D / scale, 1D);
		this.fontRenderer.drawString(n, (int) (12 * scale), (int) (51 * scale), 0x00ff00);
		this.fontRenderer.drawString(t, (int) (12 * scale), (int) (69 * scale), 0x00ff00);
		GlStateManager.popMatrix();
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int mX, int mY) {
		super.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(this.getTexture());
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (isPointInRegion(7, 80, 18, 18, mX, mY)) {
			drawTexturedModalRect(guiLeft + 7, guiTop + 80, 176, 58, 18, 18);
		}
		if (isPointInRegion(43, 80, 18, 18, mX, mY)) {
			drawTexturedModalRect(guiLeft + 43, guiTop + 80, 194, 58, 18, 18);
		}
		if (isPointInRegion(7, 98, 18, 18, mX, mY)) {
			drawTexturedModalRect(guiLeft + 7, guiTop + 98, 176, 76, 18, 18);
		}
		if (isPointInRegion(43, 98, 18, 18, mX, mY)) {
			drawTexturedModalRect(guiLeft + 43, guiTop + 98, 194, 76, 18, 18);
		}

		int i = turret.getPowerScaled(52);
		drawTexturedModalRect(guiLeft + 152, guiTop + 97 - i, 194, 52 - i, 16, i);

		if (turret.isOn) {
			drawTexturedModalRect(guiLeft + 115, guiTop + 26, 176, 40, 18, 18);
		}

		if (turret.targetPlayers) {
			drawTexturedModalRect(guiLeft + 8, guiTop + 30, 176, 0, 10, 10);
		}
		if (turret.targetAnimals) {
			drawTexturedModalRect(guiLeft + 22, guiTop + 30, 176, 10, 10, 10);
		}
		if (turret.targetMobs) {
			drawTexturedModalRect(guiLeft + 36, guiTop + 30, 176, 20, 10, 10);
		}
		if (turret.targetMachines) {
			drawTexturedModalRect(guiLeft + 50, guiTop + 30, 176, 30, 10, 10);
		}

		int tallies = turret.stattrak;
		if (tallies >= 36) {
			drawTexturedModalRect(guiLeft + 77, guiTop + 50, 176, 120, 63, 6);
		} else {
			int steps = (int) Math.ceil(tallies / 5D);
			for (int s = 0; s < steps; s++) {
				int m = tallies % 5;
				if (s < steps - 1 || m == 0) {
					drawTexturedModalRect(guiLeft + 77 + 9 * s, guiTop + 50, 194, 94, 9, 6);
				} else {
					drawTexturedModalRect(guiLeft + 77 + 9 * s, guiTop + 50, 176, 94, m * 2, 6);
				}
			}
		}
	}

	protected ResourceLocation getTexture() {
		return texture;
	}

	private int getCount() {
		List<String> names = turret.getWhitelist();
		return names == null ? 0 : names.size();
	}

	@Override
	protected void keyTyped(char p_73869_1_, int p_73869_2_) throws IOException {
		if (!this.field.textboxKeyTyped(p_73869_1_, p_73869_2_)) {
			super.keyTyped(p_73869_1_, p_73869_2_);
		}
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
}
