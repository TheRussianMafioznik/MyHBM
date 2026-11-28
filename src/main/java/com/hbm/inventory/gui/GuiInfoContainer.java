package com.hbm.inventory.gui;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.hbm.lib.Library;
import com.hbm.lib.RefStrings;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public abstract class GuiInfoContainer extends GuiContainer {

	private static final ResourceLocation guiUtil = new ResourceLocation(RefStrings.MODID + ":textures/gui/gui_utility.png");

	public GuiInfoContainer(Container container) {
		super(container);
	}

	public void drawFluidInfo(String[] text, int x, int y) {
		this.drawHoveringText(Arrays.asList(text), x, y);
	}

	public void drawFluidInfo(List<String> text, int x, int y) {
		this.drawHoveringText(text, x, y);
	}

	public boolean isMouseOverSlot(Slot slotIn, int mouseX, int mouseY) {
		return this.isPointInRegion(slotIn.xPos, slotIn.yPos, 16, 16, mouseX, mouseY);
	}

	public void drawElectricityInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, long power, long maxPower) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			gui.drawFluidInfo(Collections.singletonList(Library.getShortNumber(power) + "/" + Library.getShortNumber(maxPower) + "HE"), mouseX, mouseY);
		}
	}

	public void drawCustomInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, String[] text) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			this.drawHoveringText(Arrays.asList(text), mouseX, mouseY);
		}
	}

	public void drawCustomInfoStat(int mouseX, int mouseY, int x, int y, int width, int height, int tPosX, int tPosY, String[] text) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			this.drawHoveringText(Arrays.asList(text), tPosX, tPosY);
		}
	}

	public void drawInfoPanel(int x, int y, int width, int height, int type) {
		this.mc.getTextureManager().bindTexture(guiUtil);

		switch (type) {
		case 0:
			drawTexturedModalRect(x, y, 0, 0, 8, 8);
			break;
		case 1:
			drawTexturedModalRect(x, y, 0, 8, 8, 8);
			break;
		case 2:
			drawTexturedModalRect(x, y, 8, 0, 16, 16);
			break;
		case 3:
			drawTexturedModalRect(x, y, 24, 0, 16, 16);
			break;
		case 4:
			drawTexturedModalRect(x, y, 0, 16, 8, 8);
			break;
		case 5:
			drawTexturedModalRect(x, y, 0, 24, 8, 8);
			break;
		case 6:
			drawTexturedModalRect(x, y, 8, 16, 16, 16);
			break;
		case 7:
			drawTexturedModalRect(x, y, 24, 16, 16, 16);
			break;
		case 8:
			drawTexturedModalRect(x, y, 0, 32, 8, 8);
			break;
		case 9:
			drawTexturedModalRect(x, y, 0, 40, 8, 8);
			break;
		case 10:
			drawTexturedModalRect(x, y, 8, 32, 16, 16);
			break;
		case 11:
			drawTexturedModalRect(x, y, 24, 32, 16, 16);
			break;
		default:
			break;
		}
	}

	protected boolean checkClick(int x, int y, int left, int top, int sizeX, int sizeY) {
		return guiLeft + left <= x
				&& guiLeft + left + sizeX > x
				&& guiTop + top < y
				&& guiTop + top + sizeY >= y;
	}

	protected void drawStackText(List<Object[]> lines, int x, int y, FontRenderer font, int highLightIndex) {
		if (lines == null || lines.isEmpty()) {
			return;
		}

		GlStateManager.disableRescaleNormal();
		RenderHelper.disableStandardItemLighting();
		GlStateManager.disableLighting();
		GlStateManager.disableDepth();

		int height = 0;
		int longestline = 0;

		for (Object[] line : lines) {
			int lineWidth = 0;
			boolean hasStack = false;

			for (Object o : line) {
				if (o instanceof String) {
					lineWidth += font.getStringWidth((String) o);
				} else {
					lineWidth += 18;
					hasStack = true;
				}
			}

			height += hasStack ? 18 : 10;
			if (lineWidth > longestline) {
				longestline = lineWidth;
			}
		}

		int minX = x + 12;
		int minY = y - 12;

		if (minX + longestline > this.width) {
			minX -= 28 + longestline;
		}

		if (minY + height + 6 > this.height) {
			minY = this.height - height - 6;
		}

		this.zLevel = 400.0F;
		itemRender.zLevel = 400.0F;
		int colorBg = 0xF0100010;
		this.drawGradientRect(minX - 3, minY - 4, minX + longestline + 3, minY - 3, colorBg, colorBg);
		this.drawGradientRect(minX - 3, minY + height + 3, minX + longestline + 3, minY + height + 4, colorBg, colorBg);
		this.drawGradientRect(minX - 3, minY - 3, minX + longestline + 3, minY + height + 3, colorBg, colorBg);
		this.drawGradientRect(minX - 4, minY - 3, minX - 3, minY + height + 3, colorBg, colorBg);
		this.drawGradientRect(minX + longestline + 3, minY - 3, minX + longestline + 4, minY + height + 3, colorBg, colorBg);

		int color0 = 0x505000FF;
		int color1 = (color0 & 0xFEFEFE) >> 1 | color0 & 0xFF000000;
		this.drawGradientRect(minX - 3, minY - 3 + 1, minX - 3 + 1, minY + height + 3 - 1, color0, color1);
		this.drawGradientRect(minX + longestline + 2, minY - 3 + 1, minX + longestline + 3, minY + height + 3 - 1, color0, color1);
		this.drawGradientRect(minX - 3, minY - 3, minX + longestline + 3, minY - 3 + 1, color0, color0);
		this.drawGradientRect(minX - 3, minY + height + 2, minX + longestline + 3, minY + height + 3, color1, color1);

		int totalLen = 0;
		for (int index = 0; index < lines.size(); index++) {
			Object[] line = lines.get(index);
			int indent = 0;
			boolean hasStack = false;

			for (Object o : line) {
				if (!(o instanceof String)) {
					hasStack = true;
					break;
				}
			}

			for (int i = 0; i < line.length; i++) {
				Object o = line[i];
				if (o instanceof String) {
					font.drawStringWithShadow((String) o, minX + indent, minY + (hasStack ? 4 : 0), -1);
					indent += font.getStringWidth((String) o) + 2;
				} else {
					ItemStack stack = (ItemStack) o;
					GlStateManager.color(1F, 1F, 1F, 1F);

					if (totalLen + i == highLightIndex) {
						this.drawGradientRect(minX + indent - 1, minY - 1, minX + indent + 17, minY + 17, 0xffff0000, 0xffff0000);
						this.drawGradientRect(minX + indent, minY, minX + indent + 16, minY + 16, 0xff808080, 0xff808080);
					}
					GlStateManager.enableDepth();
					itemRender.renderItemAndEffectIntoGUI(stack, minX + indent, minY);
					itemRender.renderItemOverlayIntoGUI(this.fontRenderer, stack, minX + indent, minY, "");
					RenderHelper.disableStandardItemLighting();
					GlStateManager.disableDepth();
					indent += 18;
				}
			}

			if (index == 0) {
				minY += 2;
			}
			totalLen += line.length;
			minY += hasStack ? 18 : 10;
		}

		this.zLevel = 0.0F;
		itemRender.zLevel = 0.0F;
		GlStateManager.enableLighting();
		GlStateManager.enableDepth();
		RenderHelper.enableStandardItemLighting();
		GlStateManager.enableRescaleNormal();
	}
}
