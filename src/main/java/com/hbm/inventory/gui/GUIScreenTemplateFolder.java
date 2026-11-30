package com.hbm.inventory.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lwjgl.input.Keyboard;

import com.hbm.inventory.PressRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCassette;
import com.hbm.items.machine.ItemCassette.TrackType;
import com.hbm.lib.RefStrings;
import com.hbm.packet.ItemFolderPacket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.util.I18nUtil;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class GUIScreenTemplateFolder extends GuiScreen {

	protected static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/gui_planner.png");
	protected int xSize = 176;
	protected int ySize = 229;
	protected int guiLeft;
	protected int guiTop;
	int currentPage = 0;
	final List<ItemStack> stacks = new ArrayList<>();
	final List<FolderButton> buttons = new ArrayList<>();
	private final EntityPlayer player;
	private final List<ItemStack> allStacks;
	private GuiTextField search;

	public GUIScreenTemplateFolder(EntityPlayer player) {
		this.player = player;
		this.allStacks = new ArrayList<>();

		// Stamps
		for (Item i : PressRecipes.stamps_plate) {
			allStacks.add(new ItemStack(i));
		}
		for (Item i : PressRecipes.stamps_wire) {
			allStacks.add(new ItemStack(i));
		}
		for (Item i : PressRecipes.stamps_circuit) {
			allStacks.add(new ItemStack(i));
		}
		// Tracks
		for (int i = 1; i < ItemCassette.TrackType.values().length; i++) {
			allStacks.add(new ItemStack(ModItems.siren_track, 1, i));
		}
		search(null);
	}

	private void search(String sub) {
		stacks.clear();
		this.currentPage = 0;

		if (sub == null || sub.isEmpty()) {
			stacks.addAll(allStacks);
			updateButtons();
			return;
		}

		sub = sub.toLowerCase();

		for (ItemStack stack : allStacks) {
			if (stack.getDisplayName().toLowerCase().contains(sub)) {
				stacks.add(stack);
			} else if (stack.getItem() instanceof ItemCassette) {
				TrackType track = ItemCassette.getType(stack);
				if (track != null && I18nUtil.resolveKey(track.getTrackTitle()).toLowerCase().contains(sub)) {
					stacks.add(stack);
				}
			}
		}

		updateButtons();
	}

	int getPageCount() {
		return Math.max(0, (stacks.size() - 1) / 35);
	}

	@Override
	public void updateScreen() {
		if (currentPage < 0) {
			currentPage = 0;
		} else if (currentPage > getPageCount()) {
			currentPage = getPageCount();
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawDefaultBackground();
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
		GlStateManager.disableLighting();
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GlStateManager.enableLighting();
	}

	@Override
	public void initGui() {
		super.initGui();
		this.guiLeft = (this.width - this.xSize) / 2;
		this.guiTop = (this.height - this.ySize) / 2;

		updateButtons();

		Keyboard.enableRepeatEvents(true);
		this.search = new GuiTextField(0, this.fontRenderer, guiLeft + 61, guiTop + 213, 48, 12);
		this.search.setTextColor(0xffffff);
		this.search.setDisabledTextColour(0xffffff);
		this.search.setEnableBackgroundDrawing(false);
		this.search.setMaxStringLength(100);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}

	protected void updateButtons() {
		buttons.clear();

		int start = currentPage * 35;
		int end = Math.min(start + 35, stacks.size());
		for (int i = start; i < end; i++) {
			int rel = i - start;
			buttons.add(new FolderButton(guiLeft + 25 + (27 * (rel % 5)), guiTop + 26 + (27 * (rel / 5)), stacks.get(i)));
		}

		if (currentPage != 0) {
			buttons.add(new FolderButton(guiLeft + 25 - 18, guiTop + 26 + (27 * 3), 1, "Previous"));
		}
		if (currentPage != getPageCount()) {
			buttons.add(new FolderButton(guiLeft + 25 + (27 * 4) + 18, guiTop + 26 + (27 * 3), 2, "Next"));
		}
	}

	@Override
	protected void mouseClicked(int i, int j, int k) throws IOException {
		super.mouseClicked(i, j, k);

		if (i >= guiLeft + 45 && i < guiLeft + 117 && j >= guiTop + 211 && j < guiTop + 223) {
			this.search.setFocused(true);
		} else {
			this.search.setFocused(false);
		}

		if (k == 0) {
			for (FolderButton b : buttons) {
				if (b.isMouseOnButton(i, j)) {
					b.executeAction();
					return;
				}
			}
		}
	}

	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String pageText = I18n.format((currentPage + 1) + "/" + (getPageCount() + 1));
		this.fontRenderer.drawString(pageText, guiLeft + this.xSize / 2 - this.fontRenderer.getStringWidth(pageText) / 2, guiTop + 10, 4210752);

		for (FolderButton b : buttons) {
			if (b.isMouseOnButton(i, j)) {
				b.drawString(i, j);
				break;
			}
		}
	}

	protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (search.isFocused()) {
			drawTexturedModalRect(guiLeft + 45, guiTop + 211, 176, 54, 72, 12);
		}

		for (FolderButton b : buttons) {
			b.drawButton(b.isMouseOnButton(i, j));
		}

		RenderHelper.enableGUIStandardItemLighting();
		for (FolderButton b : buttons) {
			b.drawIcon();
		}
		RenderHelper.disableStandardItemLighting();

		search.drawTextBox();
	}

	@Override
	protected void keyTyped(char p_73869_1_, int p_73869_2_) {
		if (this.search.textboxKeyTyped(p_73869_1_, p_73869_2_)) {
			this.search(this.search.getText());
			return;
		}

		if (p_73869_2_ == 1 || p_73869_2_ == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.player.closeScreen();
		}
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	class FolderButton {
		final int xPos;
		final int yPos;
		final int type;
		final String info;
		final ItemStack stack;

		public FolderButton(int x, int y, int t, String i) {
			xPos = x;
			yPos = y;
			type = t;
			info = i;
			stack = ItemStack.EMPTY;
		}

		public FolderButton(int x, int y, ItemStack stack) {
			xPos = x;
			yPos = y;
			type = 0;
			info = stack.getDisplayName();
			this.stack = stack.copy();
		}

		public boolean isMouseOnButton(int mouseX, int mouseY) {
			return xPos <= mouseX && xPos + 18 > mouseX && yPos <= mouseY && yPos + 18 > mouseY;
		}

		public void drawButton(boolean hovered) {
			drawTexturedModalRect(xPos, yPos, hovered ? 176 + 18 : 176, type == 1 ? 18 : (type == 2 ? 36 : 0), 18, 18);
		}

		public void drawIcon() {
			if (!stack.isEmpty()) {
				itemRender.renderItemAndEffectIntoGUI(player, stack, xPos + 1, yPos + 1);
			}
		}

		public void drawString(int x, int y) {
			if (info == null || info.isEmpty()) {
				return;
			}

			String s = info;
			if (!stack.isEmpty() && stack.getItem() instanceof ItemCassette) {
				TrackType track = TrackType.getEnum(stack.getItemDamage());
				if (track != null) {
					s = I18nUtil.resolveKey(track.getTrackTitle());
				}
			}

			drawHoveringText(Collections.singletonList(s), x, y);
		}

		public void executeAction() {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			if (type == 0) {
				PacketDispatcher.wrapper.sendToServer(new ItemFolderPacket(stack.copy()));
			} else if (type == 1) {
				if (currentPage > 0) {
					currentPage--;
					updateButtons();
				}
			} else if (type == 2) {
				if (currentPage < getPageCount()) {
					currentPage++;
					updateButtons();
				}
			}
		}
	}
}
