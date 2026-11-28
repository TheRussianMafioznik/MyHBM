package com.hbm.inventory.control_panel;

import static com.hbm.inventory.control_panel.DataValue.DataType.ENUM;
import static com.hbm.inventory.control_panel.DataValue.DataType.NUMBER;

import java.util.HashMap;
import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.hbm.lib.RefStrings;
import com.hbm.render.RenderHelper;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class SubElementVariables extends SubElement {
    public static final ResourceLocation list_bg = new ResourceLocation(RefStrings.MODID + ":textures/gui/control_panel/gui_variable_list_front.png");

    GuiButton btn_clearAll;
    GuiButton btn_back;
    GuiButton btn_newNumber;
    GuiButton btn_newString;
    GuiButton btn_local;
    GuiButton btn_global;
    GuiButton btn_confirmNewVar;
    GuiButton btn_nextPage;
    GuiButton btn_prevPage;

    GuiTextField txt_newVarName;
    GuiTextField txt_newVarData;

    DataValue newVarData;

    public int numPages = 1;
    public int currentPage = 1;

    int list_offset = 0;
    boolean isGlobalScope = true;
    boolean isCreatingNewVar = false;

    Map<String, GuiButton> btns_var_delete = new HashMap<>();
    Map<String, GuiTextField> txts_var_data = new HashMap<>();

    public SubElementVariables(GuiControlEdit gui) {
        super(gui);
        newVarData = new DataValueFloat(0);
    }

    private static float parseSafeFloat(String text) {
        if (text == null || text.isEmpty() || "-".equals(text) || ".".equals(text) || "-.".equals(text)) {
            return 0.0F;
        }
        try {
            return Float.parseFloat(text);
        } catch (NumberFormatException e) {
            return 0.0F;
        }
    }

    @Override
    protected void initGui() {
        int cY = gui.height / 2;
        int gLeft = gui.getGuiLeft();
        int gTop = gui.getGuiTop();

        btns_var_delete.clear();
        txts_var_data.clear();

        btn_back = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 7, gTop + 13, 30, 20, "Back"));
        btn_newString = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 7, gTop + 68, 43, 20, "String"));
        btn_newNumber = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 7, gTop + 91, 43, 20, "Number"));
        btn_local = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 59, gTop + 17, 65, 20, "Local"));
        btn_global = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 59, gTop + 17, 65, 20, "Global"));
        btn_clearAll = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 132, gTop + 17, 43, 20, "Clear"));
        btn_prevPage = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 186, gTop + 17, 15, 20, "<"));
        btn_nextPage = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 231, gTop + 17, 15, 20, ">"));
        btn_confirmNewVar = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 223, cY - 80, 20, 20, "+"));
        btn_confirmNewVar.packedFGColour = 0x5dac5d;
        Keyboard.enableRepeatEvents(true);
        txt_newVarName = new GuiTextField(gui.currentButtonId(), gui.getFontRenderer(), gLeft + 77, cY - 80, 60, 20);
        txt_newVarName.setText("name");
        txt_newVarData = new GuiTextField(gui.currentButtonId(), gui.getFontRenderer(), gLeft + 152, cY - 80, 65, 20);

        super.initGui();
    }

    @Override
    protected void renderBackground() {
        gui.mc.getTextureManager().bindTexture(list_bg);
        gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize(), gui.getYSize());
    }

    @Override
    protected void update() {
        super.update();
        for (GuiTextField field : txts_var_data.values()) {
            field.updateCursorCounter();
        }
    }

    @Override
    protected void drawScreen() {
        int cY = gui.height / 2;
        FontRenderer font = gui.getFontRenderer();

        String text = currentPage + "/" + numPages;
        font.drawString(text, (gui.getGuiLeft() + 216) - font.getStringWidth(text) / 2F, cY - 103, 0xFF777777, false);

        if (isGlobalScope || gui.currentEditControl == null) {
            drawVarList(gui.control.panel.globalVars);
        } else {
            drawVarList(gui.currentEditControl.vars);
        }

        if (isCreatingNewVar) {
            drawCreateVar();
        }

        btn_confirmNewVar.enabled = isCreatingNewVar;

        if (gui.currentEditControl != null) {
            btn_global.enabled = isGlobalScope;
            btn_global.visible = isGlobalScope;
            btn_local.enabled = !isGlobalScope;
            btn_local.visible = !isGlobalScope;
        } else {
            btn_global.enabled = false;
            btn_global.visible = true;
            btn_local.enabled = false;
            btn_local.visible = false;
        }
    }

    protected void drawVarList(Map<String, DataValue> varList) {
        int cY = gui.height / 2 + this.list_offset;
        int gLeft = gui.getGuiLeft();
        FontRenderer font = gui.getFontRenderer();

        numPages = (int) Math.ceil(Math.max(1, varList.size()) / 6F);
        currentPage = MathHelper.clamp(currentPage, 1, numPages);

        if (btns_var_delete.size() != varList.size()) {
            gui.getButtons().removeAll(btns_var_delete.values());
            btns_var_delete.clear();
            for (String key : varList.keySet()) {
                GuiButton btn = gui.addButton(new GuiButton(gui.currentButtonId(), gLeft + 60, cY - 52, 20, 20, "X"));
                btns_var_delete.put(key, btn);
            }
        }

        int pageStart = (currentPage - 1) * 6;
        int pageEnd = pageStart + 6;
        int i = 0;

        for (Map.Entry<String, DataValue> e : varList.entrySet()) {
            String key = e.getKey();
            DataValue val = e.getValue();
            int j = i % 6;

            GuiButton btn_del = btns_var_delete.get(key);
            if (btn_del != null) {
                btn_del.enabled = false;
                btn_del.visible = false;
            }

            if (i >= pageStart && pageEnd > i) {
                GlStateManager.disableTexture2D();
                GlStateManager.color(.15F, .19F, .14F, .2F);
                RenderHelper.drawGuiRect(gLeft + 55, (cY - 54.5F) + (j * 28), 0, 0, 193, 25, 0, 0);
                GlStateManager.color(1, 1, 1, 1);
                GlStateManager.enableTexture2D();

                if (btn_del != null) {
                    btn_del.y = (cY - 52) + (j * 28);
                    if (isGlobalScope || (gui.currentEditControl != null && gui.currentEditControl.customVarNames.contains(key))) {
                        btn_del.enabled = true;
                    }
                    btn_del.visible = true;
                }

                String displayKey = (font.getStringWidth(key) > 70) ? key.substring(0, Math.min(10, key.length())) + "..." : key;
                font.drawString(displayKey, gLeft + 87, (cY - 46) + (j * 28), 0xFFFFFFFF, false);
                font.drawString(" = ", gLeft + 154, (cY - 46) + (j * 28), 0xFFFFFFFF, false);

                GuiTextField txt = txts_var_data.get(key);
                if (txt != null) {
                    if (txt.isFocused()) {
                        DataValue.DataType type = val.getType();
                        switch (type) {
                            case NUMBER:
                                varList.put(key, new DataValueFloat(parseSafeFloat(txt.getText())));
                                break;
                            case STRING:
                                varList.put(key, new DataValueString(txt.getText()));
                                break;
                            default:
                                break;
                        }
                    }
                } else {
                    txt = new GuiTextField(3000 + i, font, gLeft + 167, (cY - 52) + (j * 28), 75, 20);
                    txt.setText(val.toString());
                    txt.setTextColor((val.getType() == NUMBER) ? 0x99CCFF : 0xFFFF99);
                    txts_var_data.put(key, txt);
                }
            }

            i++;
        }

        for (GuiTextField txt : txts_var_data.values()) {
            txt.drawTextBox();
        }
    }
    protected void drawCreateVar() {
        int cY = gui.height / 2;
        FontRenderer font = gui.getFontRenderer();

        String text = "";
        switch (newVarData.getType()) {
            case NUMBER:
                text = "N : ";
                break;
            case STRING:
                text = "S : ";
                break;
            default:
                break;
        }
        font.drawString(text, gui.getGuiLeft() + 60, cY - 74, 0xFFFFFFFF, false);
        txt_newVarName.drawTextBox();
        font.drawString(" = ", gui.getGuiLeft() + 138, cY - 74, 0xFFFFFFFF, false);
        txt_newVarData.drawTextBox();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        this.txt_newVarName.mouseClicked(mouseX, mouseY, button);
        this.txt_newVarData.mouseClicked(mouseX, mouseY, button);

        for (Map.Entry<String, GuiTextField> field : txts_var_data.entrySet()) {
            DataValue val = isGlobalScope ? gui.control.panel.globalVars.get(field.getKey())
                    : (gui.currentEditControl != null ? gui.currentEditControl.vars.get(field.getKey()) : null);
            if (val != null && val.getType() != ENUM) {
                field.getValue().mouseClicked(mouseX, mouseY, button);
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        super.keyTyped(typedChar, keyCode);
        this.txt_newVarName.textboxKeyTyped(typedChar, keyCode);
        this.txt_newVarData.textboxKeyTyped(typedChar, keyCode);

        final boolean isNumericChar = Character.isDigit(typedChar) || typedChar == '.' || typedChar == '-'
                || Character.getType(typedChar) == Character.CONTROL;

        for (Map.Entry<String, GuiTextField> field : txts_var_data.entrySet()) {
            DataValue val = isGlobalScope ? gui.control.panel.globalVars.get(field.getKey())
                    : (gui.currentEditControl != null ? gui.currentEditControl.vars.get(field.getKey()) : null);
            if (val == null) {
                continue;
            }
            if (val.getType() != NUMBER || isNumericChar) {
                field.getValue().textboxKeyTyped(typedChar, keyCode);
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == btn_newNumber) {
            newVarData = new DataValueFloat(0);
            txt_newVarData.setText(newVarData.toString());
            isCreatingNewVar = true;
        } else if (button == btn_newString) {
            newVarData = new DataValueString("");
            txt_newVarData.setText(newVarData.toString());
            isCreatingNewVar = true;
        } else if (button == btn_prevPage) {
            currentPage = Math.max(1, currentPage - 1);
            txts_var_data.clear();
        } else if (button == btn_nextPage) {
            currentPage = Math.min(numPages, currentPage + 1);
            txts_var_data.clear();
        } else if (button == btn_clearAll) {
            if (isGlobalScope) {
                gui.control.panel.globalVars.clear();
            } else if (gui.currentEditControl != null) {
                for (String s : gui.currentEditControl.customVarNames) {
                    gui.currentEditControl.vars.remove(s);
                }
            }
            txts_var_data.clear();
        } else if (button == btn_local || button == btn_global) {
            isGlobalScope = !isGlobalScope;
            txts_var_data.clear();
        } else if (button == btn_back) {
            if (!gui.subElementStack.contains(gui.linker)) {
                gui.currentEditControl = null;
            }
            gui.popElement();
        } else if (button == btn_confirmNewVar) {
            if (txt_newVarName.getText().isEmpty() || txt_newVarData.getText().isEmpty()) {
                return;
            }
            isCreatingNewVar = false;
            String varName = txt_newVarName.getText();
            String varText = txt_newVarData.getText();
            if (isGlobalScope) {
                switch (newVarData.getType()) {
                    case NUMBER:
                        gui.control.panel.globalVars.put(varName, new DataValueFloat(parseSafeFloat(varText)));
                        break;
                    case STRING:
                        gui.control.panel.globalVars.put(varName, new DataValueString(varText));
                        break;
                    default:
                        break;
                }
            } else if (gui.currentEditControl != null) {
                switch (newVarData.getType()) {
                    case NUMBER:
                        gui.currentEditControl.vars.put(varName, new DataValueFloat(parseSafeFloat(varText)));
                        gui.currentEditControl.customVarNames.add(varName);
                        break;
                    case STRING:
                        gui.currentEditControl.vars.put(varName, new DataValueString(varText));
                        gui.currentEditControl.customVarNames.add(varName);
                        break;
                    default:
                        break;
                }
            }
            txt_newVarName.setText("name");
            txts_var_data.clear();
        } else if (btns_var_delete.containsValue(button)) {
            for (Map.Entry<String, GuiButton> e : btns_var_delete.entrySet()) {
                if (e.getValue().equals(button)) {
                    if (isGlobalScope) {
                        gui.control.panel.globalVars.remove(e.getKey());
                    } else if (gui.currentEditControl != null) {
                        gui.currentEditControl.vars.remove(e.getKey());
                        gui.currentEditControl.customVarNames.remove(e.getKey());
                    }
                    txts_var_data.clear();
                    break;
                }
            }
        }
    }

    @Override
    protected void enableButtons(boolean enable) {
        btn_clearAll.enabled = enable;
        btn_clearAll.visible = enable;
        btn_back.enabled = enable;
        btn_back.visible = enable;
        btn_nextPage.enabled = enable;
        btn_nextPage.visible = enable;
        btn_prevPage.enabled = enable;
        btn_prevPage.visible = enable;
        btn_newNumber.enabled = enable;
        btn_newNumber.visible = enable;
        btn_newString.enabled = enable;
        btn_newString.visible = enable;
        btn_local.enabled = enable;
        btn_local.visible = enable;
        btn_global.enabled = enable;
        btn_global.visible = enable;
        btn_confirmNewVar.enabled = enable;
        btn_confirmNewVar.visible = enable;

        txt_newVarName.setEnabled(enable);
        txt_newVarName.setVisible(enable);
        txt_newVarData.setEnabled(enable);
        txt_newVarData.setVisible(enable);

        for (GuiTextField field : txts_var_data.values()) {
            field.setEnabled(enable);
            field.setVisible(enable);
        }

        for (GuiButton btn : btns_var_delete.values()) {
            btn.enabled = enable;
            btn.visible = enable;
        }
    }
}
