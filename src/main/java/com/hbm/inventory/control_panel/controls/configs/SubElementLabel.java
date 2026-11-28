package com.hbm.inventory.control_panel.controls.configs;

import java.util.HashMap;
import java.util.Map;

import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueFloat;
import com.hbm.inventory.control_panel.DataValueString;
import com.hbm.inventory.control_panel.GuiControlEdit;
import com.hbm.main.ResourceManager;
import com.hbm.render.RenderHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.client.config.GuiSlider;

public class SubElementLabel extends SubElementBaseConfig {

    private float colorR;
    private float colorG;
    private float colorB;
    private String text;
    private int scale;

    private GuiSlider slideColorR;
    private GuiSlider slideColorG;
    private GuiSlider slideColorB;
    private GuiTextField textField;
    private GuiSlider slideScale;

    public SubElementLabel(GuiControlEdit gui, Map<String, DataValue> map) {
        super(gui);
        this.colorR = getFloatOrDefault(map, "colorR", 1.0F);
        this.colorG = getFloatOrDefault(map, "colorG", 1.0F);
        this.colorB = getFloatOrDefault(map, "colorB", 1.0F);
        DataValue textVal = map.get("text");
        this.text = textVal != null ? textVal.toString() : "";
        this.scale = (int) getFloatOrDefault(map, "scale", 10.0F);
    }

    private static float getFloatOrDefault(Map<String, DataValue> map, String key, float def) {
        DataValue val = map.get(key);
        return val != null ? val.getNumber() : def;
    }

    @Override
    public Map<String, DataValue> getConfigs() {
        Map<String, DataValue> m = new HashMap<>(8);
        m.put("colorR", new DataValueFloat(colorR));
        m.put("colorG", new DataValueFloat(colorG));
        m.put("colorB", new DataValueFloat(colorB));
        m.put("text", new DataValueString(text));
        m.put("scale", new DataValueFloat(scale));
        return m;
    }

    @Override
    public void initGui() {
        int cX = gui.width / 2;

        slideColorR = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 70, 80, 15, TextFormatting.RED + "R ", "", 0, 100, colorR * 100, false, true));
        slideColorG = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 90, 80, 15, TextFormatting.GREEN + "G ", "", 0, 100, colorG * 100, false, true));
        slideColorB = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 110, 80, 15, TextFormatting.BLUE + "B ", "", 0, 100, colorB * 100, false, true));
        slideScale = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 140, 80, 15, "Scale ", "", 10, 100, scale, false, true));
        textField = new GuiTextField(gui.currentButtonId(), Minecraft.getMinecraft().fontRenderer, cX + 10, gui.getGuiTop() + 70, 100, 30);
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
        GlStateManager.disableLighting();
        gui.mc.getTextureManager().bindTexture(ResourceManager.white);
        RenderHelper.drawGuiRectColor(gui.getGuiLeft() + 20, gui.getGuiTop() + 70, 0, 0, 15, 15, 1, 1, colorR, colorG, colorB, 1F);
        GlStateManager.enableLighting();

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
    public void mouseReleased(int mouseX, int mouseY, int state) {
        if (slideColorR == null) return;
        colorR = (float) slideColorR.sliderValue;
        colorG = (float) slideColorG.sliderValue;
        colorB = (float) slideColorB.sliderValue;
        scale = slideScale.getValueInt();
    }

    @Override
    public void enableButtons(boolean enable) {
        if (slideColorR == null) return;
        slideColorR.visible = enable;
        slideColorR.enabled = enable;
        slideColorG.visible = enable;
        slideColorG.enabled = enable;
        slideColorB.visible = enable;
        slideColorB.enabled = enable;
        textField.setEnabled(enable);
        textField.setVisible(enable);
        slideScale.visible = enable;
        slideScale.enabled = enable;
    }
}
