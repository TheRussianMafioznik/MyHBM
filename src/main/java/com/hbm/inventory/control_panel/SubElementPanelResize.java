package com.hbm.inventory.control_panel;

import org.lwjgl.opengl.GL11;

import com.hbm.lib.RefStrings;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiSlider;

public class SubElementPanelResize extends SubElement {

    public static final ResourceLocation bg_tex = new ResourceLocation(RefStrings.MODID + ":textures/gui/control_panel/gui_base.png");
    public static final ResourceLocation black_shit = new ResourceLocation(RefStrings.MODID + ":textures/gui/control_panel/gui_resize_grid.png");
    public static final ResourceLocation smol_gridz = new ResourceLocation(RefStrings.MODID + ":textures/gui/control_panel/resize_grids.png");

    GuiButton back;
    GuiSlider a_offset;
    GuiSlider b_offset;
    GuiSlider c_offset;
    GuiSlider d_offset;
    GuiSlider panel_height;
    GuiSlider panel_angle;

    public SubElementPanelResize(GuiControlEdit gui) {
        super(gui);
    }

    @Override
    protected void initGui() {
        int cX = gui.width / 2;
        int top = gui.getGuiTop();

        back = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 7, top + 13, 30, 20, "Back"));
        a_offset = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 18, top + 47, 80, 15, "A ", "", 0, 100, gui.control.panel.a_off * 100, false, true));
        b_offset = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 18, top + 67, 80, 15, "B ", "", 0, 100, gui.control.panel.b_off * 100, false, true));
        c_offset = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 18, top + 87, 80, 15, "C ", "", 0, 100, gui.control.panel.c_off * 100, false, true));
        d_offset = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 18, top + 107, 80, 15, "D ", "", 0, 100, gui.control.panel.d_off * 100, false, true));
        panel_height = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 18, top + 146, 80, 15, "Height ", "", 0, 100, gui.control.panel.height * 100, false, true));
        panel_angle = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 18, top + 166, 80, 15, "Angle ", "", -45, 45, Math.toDegrees(gui.control.panel.angle), false, true));

        super.initGui();
    }

    private static void addQuad(BufferBuilder buf, float x, float y, float w, float h, float r, float g, float b) {
        buf.pos(x, y + h, 0).color(r, g, b, 1.0F).endVertex();
        buf.pos(x + w, y + h, 0).color(r, g, b, 1.0F).endVertex();
        buf.pos(x + w, y, 0).color(r, g, b, 1.0F).endVertex();
        buf.pos(x, y, 0).color(r, g, b, 1.0F).endVertex();
    }

    @Override
    protected void drawScreen() {
        ControlPanel panel = gui.control.panel;
        int minX = gui.getGuiLeft() + 38;
        int maxX = gui.getGuiLeft() + 111;
        int minY = gui.getGuiTop() + 56;
        int maxY = gui.getGuiTop() + 129;
        int minY_2 = gui.getGuiTop() + 145;
        int maxY_2 = gui.getGuiTop() + 219;

        int box_len = maxX - minX;
        int height0 = (int) (box_len * ControlPanel.getSlopeHeightFromZ(panel.a_off, panel.height, -panel.angle) - 1);
        int height1 = (int) (box_len * ControlPanel.getSlopeHeightFromZ(1 - panel.c_off, panel.height, -panel.angle) - 1);

        float topLeftX = minX + panel.d_off * box_len;
        float topRightX = maxX - panel.b_off * box_len;
        float topTopY = minY + panel.a_off * box_len;
        float topBotY = maxY - panel.c_off * box_len;

        float sideLeftX = minX + panel.a_off * box_len;
        float sideRightX = maxX - panel.c_off * box_len;

        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();

        Tessellator tes = Tessellator.getInstance();
        BufferBuilder buf = tes.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        // top view
        addQuad(buf, topLeftX, topTopY, topRightX - topLeftX, 1, 1.0F, 0.2F, 0.2F);
        addQuad(buf, topRightX - 1, topTopY, 1, topBotY - topTopY, 1.0F, 1.0F, 1.0F);
        addQuad(buf, topLeftX, topBotY - 1, topRightX - topLeftX, 1, 0.2F, 1.0F, 0.2F);
        addQuad(buf, topLeftX, topTopY, 1, topBotY - topTopY, 1.0F, 1.0F, 1.0F);

        // side view
        addQuad(buf, sideRightX - 1, minY_2 + (box_len - height1), 1, height1, 0.2F, 1.0F, 0.2F);
        addQuad(buf, sideLeftX, maxY_2 - 1, sideRightX - sideLeftX, 1, 1.0F, 1.0F, 1.0F);
        addQuad(buf, sideLeftX, minY_2 + (box_len - height0), 1, height0, 1.0F, 0.2F, 0.2F);

        tes.draw();

        // side view slope
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.glLineWidth(3);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        buf.pos(sideLeftX, minY_2 + (box_len - height0), 0).endVertex();
        buf.pos(sideRightX, minY_2 + (box_len - height1), 0).endVertex();
        tes.draw();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.glLineWidth(2);

        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == back) {
            gui.popElement();
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        float a_off = (float) a_offset.sliderValue;
        float b_off = (float) b_offset.sliderValue;
        float c_off = (float) c_offset.sliderValue;
        float d_off = (float) d_offset.sliderValue;
        float height = (float) panel_height.sliderValue;
        float angle = (float) Math.toRadians(panel_angle.getValueInt());

        float height0 = ControlPanel.getSlopeHeightFromZ(a_off, height, -angle);
        float height1 = ControlPanel.getSlopeHeightFromZ(1 - c_off, height, -angle);

        if (((1 - c_off) > a_off) && ((1 - b_off) > d_off) && (Math.max(height0, height1) <= 1) && (Math.min(height0, height1) >= -0.01)) {
            gui.control.panel.a_off = a_off;
            gui.control.panel.b_off = b_off;
            gui.control.panel.c_off = c_off;
            gui.control.panel.d_off = d_off;
            gui.control.panel.height = height;
            gui.control.panel.angle = angle;
        } else {
            a_offset.sliderValue = gui.control.panel.a_off;
            b_offset.sliderValue = gui.control.panel.b_off;
            c_offset.sliderValue = gui.control.panel.c_off;
            d_offset.sliderValue = gui.control.panel.d_off;
            panel_height.sliderValue = gui.control.panel.height;
            panel_angle.setValue(Math.toDegrees(gui.control.panel.angle));

            a_offset.updateSlider();
            b_offset.updateSlider();
            c_offset.updateSlider();
            d_offset.updateSlider();
            panel_height.updateSlider();
            panel_angle.updateSlider();
        }
    }

    @Override
    protected void renderBackground() {
        gui.mc.getTextureManager().bindTexture(bg_tex);
        gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize(), gui.getYSize());
        gui.mc.getTextureManager().bindTexture(black_shit);
        gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, 120, gui.getYSize());
        gui.mc.getTextureManager().bindTexture(smol_gridz);
        gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize(), gui.getYSize());
    }

    @Override
    protected void enableButtons(boolean enable) {
        back.visible = enable;
        back.enabled = enable;
        a_offset.visible = enable;
        a_offset.enabled = enable;
        b_offset.visible = enable;
        b_offset.enabled = enable;
        c_offset.visible = enable;
        c_offset.enabled = enable;
        d_offset.visible = enable;
        d_offset.enabled = enable;
        panel_height.visible = enable;
        panel_height.enabled = enable;
        panel_angle.visible = enable;
        panel_angle.enabled = enable;
    }
}
