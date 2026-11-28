package com.hbm.inventory.control_panel;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.hbm.inventory.control_panel.controls.configs.SubElementBaseConfig;
import com.hbm.inventory.control_panel.controls.configs.SubElementDialSquare;
import com.hbm.inventory.control_panel.controls.configs.SubElementDisplaySevenSeg;
import com.hbm.inventory.control_panel.controls.configs.SubElementDisplayText;
import com.hbm.inventory.control_panel.controls.configs.SubElementKnobControl;
import com.hbm.inventory.control_panel.controls.configs.SubElementLabel;
import com.hbm.lib.RefStrings;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SubElementItemConfig extends SubElement {
    public static final ResourceLocation bg_tex = new ResourceLocation(RefStrings.MODID + ":textures/gui/control_panel/gui_base.png");

    public GuiButton btn_done;
    public GuiButton btn_next;
    public GuiButton btn_prev;

    public List<String> variants = Collections.emptyList();
    private int curr_variant = 0;
    private int num_variants = 0;

    private SubElementBaseConfig config_gui;
    private int baseButtonCount = 0;
    public String last_variant_name = null;

    public SubElementItemConfig(GuiControlEdit gui) {
        super(gui);
    }

    @Override
    protected void initGui() {
        int cX = gui.width / 2;
        int cY = gui.height / 2;
        btn_prev = gui.addButton(new GuiButton(gui.currentButtonId(), cX - 30, gui.getGuiTop() + 24, 15, 20, "<"));
        btn_next = gui.addButton(new GuiButton(gui.currentButtonId(), cX + 15, gui.getGuiTop() + 24, 15, 20, ">"));
        btn_done = gui.addButton(new GuiButton(gui.currentButtonId(), cX - 85, cY + 92, 170, 20, "Done"));

        this.baseButtonCount = gui.getButtons().size();
        this.last_variant_name = null;
        this.config_gui = new SubElementBaseConfig(gui);
        this.config_gui.initGui();
        super.initGui();
    }

    @Override
    protected void drawScreen() {
        if (variants == null || variants.isEmpty()) {
            return;
        }

        int cX = gui.width / 2;
        num_variants = variants.size() - 1;

        Map<String, DataValue> existing_configs = null;
        if (gui.isEditMode && gui.currentEditControl != null) {
            existing_configs = gui.currentEditControl.getConfigs();
            int idx = variants.indexOf(ControlRegistry.getName(gui.currentEditControl.getClass()));
            if (idx >= 0) {
                curr_variant = idx;
            }
        }
        btn_prev.enabled = !gui.isEditMode;
        btn_next.enabled = !gui.isEditMode;

        if (curr_variant < 0 || curr_variant > num_variants) {
            curr_variant = 0;
        }

        String variantName = variants.get(curr_variant);
        FontRenderer font = gui.getFontRenderer();

        int text_width = font.getStringWidth(variantName);
        font.drawString(variantName, cX - (text_width / 2F), gui.getGuiTop() + 11, 0xFF777777, false);

        String pageText = (curr_variant + 1) + "/" + (num_variants + 1);
        text_width = font.getStringWidth(pageText);
        font.drawString(pageText, cX - (text_width / 2F), gui.getGuiTop() + 30, 0xFF777777, false);

        if (!variantName.equals(last_variant_name)) {
            this.config_gui.enableButtons(false);
            if (gui.getButtons().size() > baseButtonCount) {
                gui.getButtons().subList(baseButtonCount, gui.getButtons().size()).clear();
            }

            Control variant = gui.isEditMode
                    ? gui.currentEditControl
                    : ControlRegistry.getNew(variantName, gui.control.panel);
            Map<String, DataValue> activeConfigs = gui.isEditMode ? existing_configs : variant.getConfigs();

            switch (variantName) {
                case "display_7seg":
                    this.config_gui = new SubElementDisplaySevenSeg(gui, activeConfigs);
                    break;
                case "display_text":
                    this.config_gui = new SubElementDisplayText(gui, activeConfigs);
                    break;
                case "knob_control":
                    this.config_gui = new SubElementKnobControl(gui, activeConfigs);
                    break;
                case "label":
                    this.config_gui = new SubElementLabel(gui, activeConfigs);
                    break;
                case "dial_square":
                case "dial_large":
                    this.config_gui = new SubElementDialSquare(gui, activeConfigs);
                    break;
                default:
                    this.config_gui = new SubElementBaseConfig(gui);
                    break;
            }

            if (!gui.isEditMode) {
                gui.currentEditControl = variant;
            }

            this.config_gui.initGui();
            this.config_gui.enableButtons(true);
            this.last_variant_name = variantName;
            variants = ControlRegistry.getAllControlsOfType(gui.currentEditControl.getControlType());
        }

        this.config_gui.drawScreen();
    }

    @Override
    protected void renderBackground() {
        gui.mc.getTextureManager().bindTexture(bg_tex);
        gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize(), gui.getYSize());
    }

    @Override
    protected void update() {
        if (config_gui != null) {
            config_gui.update();
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (config_gui != null) {
            config_gui.mouseReleased(mouseX, mouseY, state);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (config_gui != null) {
            config_gui.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (config_gui != null) {
            config_gui.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == btn_done) {
            gui.currentEditControl.applyConfigs(config_gui.getConfigs());

            if (gui.isEditMode) {
                gui.linker.linked.clear();
                World world = gui.control.getWorld();
                for (BlockPos p : gui.currentEditControl.connectedSet) {
                    TileEntity te = world.getTileEntity(p);
                    if (te instanceof IControllable) {
                        gui.linker.linked.add((IControllable) te);
                    }
                }
                gui.linker.refreshButtons();
            }

            config_gui.enableButtons(false);
            last_variant_name = null;
            gui.pushElement(gui.linker);
        } else if (button == btn_next) {
            curr_variant = Math.min(num_variants, curr_variant + 1);
        } else if (button == btn_prev) {
            curr_variant = Math.max(0, curr_variant - 1);
        }
    }

    @Override
    protected void enableButtons(boolean enable) {
        btn_done.visible = enable;
        btn_done.enabled = enable;
        btn_next.visible = enable;
        btn_next.enabled = enable;
        btn_prev.visible = enable;
        btn_prev.enabled = enable;
    }
}
