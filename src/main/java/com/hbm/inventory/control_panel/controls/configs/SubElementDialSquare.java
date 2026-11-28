package com.hbm.inventory.control_panel.controls.configs;

import java.util.Collections;
import java.util.Map;

import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueString;
import com.hbm.inventory.control_panel.GuiControlEdit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;

public class SubElementDialSquare extends SubElementBaseConfig {

    private String text;
    private GuiTextField textField;

    public SubElementDialSquare(GuiControlEdit gui, Map<String, DataValue> map) {
        super(gui);
        DataValue label = map.get("label");
        this.text = label != null ? label.toString() : "";
    }

    @Override
    public Map<String, DataValue> getConfigs() {
        return Collections.singletonMap("label", new DataValueString(text));
    }

    @Override
    public void initGui() {
        int cX = gui.width / 2;

        textField = new GuiTextField(gui.currentButtonId(), Minecraft.getMinecraft().fontRenderer, cX - 10, gui.getGuiTop() + 70, 120, 20);
        textField.setText(text);

        super.initGui();
    }

    @Override
    protected void update() {
        super.update();
        if (textField != null) {
            textField.updateCursorCounter();
            text = textField.getText();
        }
    }

    @Override
    protected void drawScreen() {
        if (textField != null) {
            textField.drawTextBox();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (textField != null) {
            this.textField.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        super.keyTyped(typedChar, keyCode);
        if (textField != null) {
            this.textField.textboxKeyTyped(typedChar, keyCode);
        }
    }

    @Override
    public void enableButtons(boolean enable) {
        if (textField != null) {
            textField.setEnabled(enable);
            textField.setVisible(enable);
        }
    }
}
