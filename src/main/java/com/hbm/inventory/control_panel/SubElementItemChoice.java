package com.hbm.inventory.control_panel;

import java.util.ArrayList;
import java.util.List;

import com.hbm.lib.RefStrings;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class SubElementItemChoice extends SubElement {
	public static final ResourceLocation bg_tex = new ResourceLocation(RefStrings.MODID + ":textures/gui/control_panel/gui_base.png");

	private static final String[] BUTTON_LABELS = { "Button", "Switch", "Display", "Indicator", "Knob", "Dial", "Label", "Slider" };
	private static final String[] CONTROL_IDS = { "button_push", "switch_toggle", "display_7seg", "indicator_lamp", "knob_control", "dial_square", "label", "slider_vertical" };

	public GuiButton pageLeft;
	public GuiButton pageRight;
	public int currentPage = 1;
	public int numPages = 1;
	public List<GuiButton> buttons = new ArrayList<>();

	public SubElementItemChoice(GuiControlEdit gui) {
		super(gui);
	}

	@Override
	protected void initGui() {
		buttons.clear();
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		pageLeft = gui.addButton(new GuiButton(gui.currentButtonId(), cX - 80, cY + 92, 15, 20, "<"));
		pageRight = gui.addButton(new GuiButton(gui.currentButtonId(), cX + 65, cY + 92, 15, 20, ">"));

		for (int i = 0; BUTTON_LABELS.length > i; i++) {
			buttons.add(gui.addButton(new GuiButton(1000 + i, cX - 80, (cY - 90) + (i % 7) * 25, 160, 20, BUTTON_LABELS[i])));
		}

		numPages = Math.max(1, (buttons.size() + 6) / 7);
		currentPage = MathHelper.clamp(currentPage, 1, numPages);
		super.initGui();
	}

	@Override
	protected void drawScreen() {
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		FontRenderer font = gui.getFontRenderer();
		String text = currentPage + "/" + numPages;
		font.drawString(text, cX - font.getStringWidth(text) / 2F, cY + 98, 0xFF777777, false);
		text = "Select Control Type";
		font.drawString(text, cX - font.getStringWidth(text) / 2F, cY - 110, 0xFF777777, false);
	}

	@Override
	protected void renderBackground() {
		gui.mc.getTextureManager().bindTexture(bg_tex);
		gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize(), gui.getYSize());
	}

	private void recalculateVisibleButtons() {
		for (GuiButton b : buttons) {
			b.visible = false;
			b.enabled = false;
		}
		int idx = (currentPage - 1) * 7;
		for (int i = idx; idx + 7 > i; i++) {
			if (i >= buttons.size()) {
				break;
			}
			buttons.get(i).visible = true;
			buttons.get(i).enabled = true;
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == pageLeft) {
			currentPage = Math.max(1, currentPage - 1);
			recalculateVisibleButtons();
		} else if (button == pageRight) {
			currentPage = Math.min(numPages, currentPage + 1);
			recalculateVisibleButtons();
		} else if (button.id >= 1000 && 1000 + CONTROL_IDS.length > button.id) {
			int idx = button.id - 1000;
			gui.currentEditControl = ControlRegistry.getNew(CONTROL_IDS[idx], gui.control.panel);
			if (idx == 3 || idx == 7) {
				gui.pushElement(gui.linker);
			} else {
				gui.itemConfig.variants = ControlRegistry.getAllControlsOfType(gui.currentEditControl.getControlType());
				gui.pushElement(gui.itemConfig);
			}
		}
	}

	@Override
	protected void enableButtons(boolean enable) {
		if (enable) {
			recalculateVisibleButtons();
		} else {
			for (GuiButton b : buttons) {
				b.visible = false;
				b.enabled = false;
			}
		}
		pageLeft.visible = enable;
		pageLeft.enabled = enable;
		pageRight.visible = enable;
		pageRight.enabled = enable;
	}
}
