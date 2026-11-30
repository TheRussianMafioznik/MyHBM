package com.hbm.inventory.gui;

import java.io.IOException;

import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;

import com.hbm.items.ModItems;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.lib.RefStrings;
import com.hbm.packet.ItemDesignatorPacket;
import com.hbm.packet.PacketDispatcher;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;

public class GUIScreenDesignator extends GuiScreen {

	protected static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/gui_designator.png");
	protected int xSize = 176;
	protected int ySize = 126;
	protected int guiLeft;
	protected int guiTop;

	protected short hereButtonCoolDown = 0;
	protected short saveButtonCoolDown = 0;

	private final EntityPlayer player;

	private GuiTextField xField;
	private GuiTextField zField;

	public GUIScreenDesignator(EntityPlayer player) {
		this.player = player;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawDefaultBackground();
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
		GlStateManager.disableLighting();
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GlStateManager.enableLighting();

		if (isOnXButton(mouseX, mouseY)) {
			this.drawHoveringText("Click to Flip X to -X", mouseX, mouseY);
		} else if (isOnZButton(mouseX, mouseY)) {
			this.drawHoveringText("Click to Flip Z to -Z", mouseX, mouseY);
		} else if (isOnHereButton(mouseX, mouseY)) {
			this.drawHoveringText("Set coordinates to player position", mouseX, mouseY);
		} else if (isOnSaveButton(mouseX, mouseY)) {
			this.drawHoveringText("Save coordinates", mouseX, mouseY);
		} else if (isOnDistanceField(mouseX, mouseY)) {
			this.drawHoveringText("Distance from player to coordinates", mouseX, mouseY);
		}
	}

	protected void loadSavedCoords() {
		if (player == null) {
			return;
		}
		ItemStack stack = player.getHeldItem(EnumHand.MAIN_HAND);

		if (stack.isEmpty() || stack.getItem() != ModItems.designator_manual) {
			stack = player.getHeldItem(EnumHand.OFF_HAND);
			if (stack.isEmpty() || stack.getItem() != ModItems.designator_manual) {
				return;
			}
		}
		if (stack.hasTagCompound()) {
			this.xField.setText(Integer.toString(stack.getTagCompound().getInteger("xCoord")));
			this.zField.setText(Integer.toString(stack.getTagCompound().getInteger("zCoord")));
		} else {
			this.xField.setText("0");
			this.zField.setText("0");
		}
	}

	@Override
	public void initGui() {
		super.initGui();
		this.guiLeft = (this.width - this.xSize) / 2;
		this.guiTop = (this.height - this.ySize) / 2;

		Keyboard.enableRepeatEvents(true);
		this.xField = new GuiTextField(0, this.fontRenderer, guiLeft + 38, guiTop + 38, 115, 10);
		this.xField.setTextColor(0xCC24B5);
		this.xField.setDisabledTextColour(0x991B88);
		this.xField.setEnableBackgroundDrawing(false);
		this.xField.setMaxStringLength(10);

		this.zField = new GuiTextField(1, this.fontRenderer, guiLeft + 38, guiTop + 60, 115, 10);
		this.zField.setTextColor(0xCC24B5);
		this.zField.setDisabledTextColour(0x991B88);
		this.zField.setEnableBackgroundDrawing(false);
		this.zField.setMaxStringLength(10);
		loadSavedCoords();
	}

	protected boolean isOnHereButton(int i, int j) {
		return this.guiLeft + 112 <= i && this.guiLeft + 112 + 18 > i && this.guiTop + 87 <= j && this.guiTop + 87 + 18 > j;
	}

	protected boolean isOnSaveButton(int i, int j) {
		return this.guiLeft + 139 <= i && this.guiLeft + 139 + 18 > i && this.guiTop + 87 <= j && this.guiTop + 87 + 18 > j;
	}

	protected boolean isOnXButton(int i, int j) {
		return this.guiLeft + 14 <= i && this.guiLeft + 14 + 18 > i && this.guiTop + 33 <= j && this.guiTop + 33 + 18 > j;
	}

	protected boolean isOnZButton(int i, int j) {
		return this.guiLeft + 14 <= i && this.guiLeft + 14 + 18 > i && this.guiTop + 55 <= j && this.guiTop + 55 + 18 > j;
	}

	protected boolean isOnDistanceField(int i, int j) {
		return this.guiLeft + 34 <= i && this.guiLeft + 34 + 67 > i && this.guiTop + 89 <= j && this.guiTop + 89 + 14 > j;
	}

	@Override
	protected void mouseClicked(int i, int j, int k) throws IOException {
		super.mouseClicked(i, j, k);

		this.xField.mouseClicked(i, j, k);
		this.zField.mouseClicked(i, j, k);

		if (k == 0 && player != null) {
			if (this.isOnXButton(i, j)) {
				this.xField.setText(Integer.toString(-NumberUtils.toInt(this.xField.getText())));
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(HBMSoundHandler.buttonYes, 1.0F));
			} else if (this.isOnZButton(i, j)) {
				this.zField.setText(Integer.toString(-NumberUtils.toInt(this.zField.getText())));
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(HBMSoundHandler.buttonYes, 1.0F));
			} else if (this.isOnHereButton(i, j)) {
				hereButtonCoolDown = 20;
				this.xField.setText(Integer.toString((int) player.posX));
				this.zField.setText(Integer.toString((int) player.posZ));
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(HBMSoundHandler.buttonYes, 1.0F));
			} else if (this.isOnSaveButton(i, j) && saveButtonCoolDown == 0) {
				saveButtonCoolDown = 20;
				this.formatInput();
				mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(HBMSoundHandler.techBleep, 1.0F));
				PacketDispatcher.wrapper.sendToServer(new ItemDesignatorPacket(NumberUtils.toInt(xField.getText()), NumberUtils.toInt(zField.getText())));
			}
		}
	}

	protected void formatInput() {
		this.xField.setText(Integer.toString(NumberUtils.toInt(this.xField.getText())));
		this.zField.setText(Integer.toString(NumberUtils.toInt(this.zField.getText())));
	}

	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = "Manual Designator";
		this.fontRenderer.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, this.guiTop + 12, 0xCCCCCC);

		this.xField.drawTextBox();
		this.zField.drawTextBox();

		if (player != null) {
			int posx = NumberUtils.toInt(this.xField.getText());
			int posz = NumberUtils.toInt(this.zField.getText());
			double dx = posx - player.posX;
			double dz = posz - player.posZ;
			String distance = Math.min((int) Math.sqrt(dx * dx + dz * dz), 99999999) + " m";

			this.fontRenderer.drawString(distance, this.guiLeft + 97 - this.fontRenderer.getStringWidth(distance), this.guiTop + 93, 0x0091FF);
		}
	}

	protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (xField.isFocused()) {
			drawTexturedModalRect(guiLeft + 32, guiTop + 33, 0, 126, 125, 18);
		}

		if (zField.isFocused()) {
			drawTexturedModalRect(guiLeft + 32, guiTop + 55, 0, 126, 125, 18);
		}

		if (hereButtonCoolDown > 0) {
			drawTexturedModalRect(guiLeft + 112, guiTop + 87, 176, 0, 18, 18);
			hereButtonCoolDown--;
		}

		if (saveButtonCoolDown > 0) {
			drawTexturedModalRect(guiLeft + 139, guiTop + 87, 194, 0, 18, 18);
			saveButtonCoolDown--;
		}
	}

	@Override
	protected void keyTyped(char p_73869_1_, int p_73869_2_) throws IOException {
		if (this.xField.textboxKeyTyped(p_73869_1_, p_73869_2_) || this.zField.textboxKeyTyped(p_73869_1_, p_73869_2_)) {
			return;
		}

		if (p_73869_2_ == 1 || p_73869_2_ == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.player.closeScreen();
			return;
		}

		super.keyTyped(p_73869_1_, p_73869_2_);
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
}
