package com.hbm.inventory.control_panel.controls;

import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.control_panel.Control;
import com.hbm.inventory.control_panel.ControlEvent;
import com.hbm.inventory.control_panel.ControlPanel;
import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueFloat;
import com.hbm.inventory.control_panel.DataValueString;
import com.hbm.main.ResourceManager;
import com.hbm.render.amlfrom1710.IModelCustom;
import com.hbm.render.amlfrom1710.Tessellator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class DialLarge extends Control {

    private static final float[] SIZE = new float[] { 4.5F, 2.25F, 0.4F };
    private static final String[] SCALE_LABELS = new String[11];
    private static final float[] SCALE_X = new float[11];
    private static final float[] SCALE_Y = new float[11];

    static {
        for (int i = 0; 11 > i; i++) {
            double angle = (Math.PI * 1.1F) / 11F * i;
            float r = 68.0F;
            double x = r * Math.cos(angle - Math.PI) + i;
            double y = r * Math.sin(angle - Math.PI);
            SCALE_LABELS[i] = Integer.toString(i * 10);
            SCALE_X[i] = (float) (x - ((i == 10) ? 14 : 10));
            SCALE_Y[i] = (float) (29.5F + y);
        }
    }

    private String label = "    POWER            (RS)";

    public DialLarge(String name, ControlPanel panel) {
        super(name, panel);
        vars.put("value", new DataValueFloat(0));
        configMap.put("label", new DataValueString(label));
    }

    @Override
    public ControlType getControlType() {
        return ControlType.DIAL;
    }

    @Override
    public float[] getSize() {
        return SIZE;
    }

    @Override
    public void applyConfigs(Map<String, DataValue> configs) {
        super.applyConfigs(configs);
        DataValue labelVal = configMap.get("label");
        if (labelVal != null) {
            label = labelVal.toString();
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render() {
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.ctrl_dial_large_tex);
        Tessellator tes = Tessellator.instance;
        IModelCustom model = getModel();

        int value = (int) getVar("value").getNumber();

        tes.startDrawing(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        tes.setTranslation(posX, 0, posY);
        tes.setColorRGBA_F(1, 1, 1, 1);
        model.tessellatePart(tes, "base");
        tes.draw();

        GlStateManager.pushMatrix();
        GlStateManager.translate(posX, 0, posY + 0.77F);
        GlStateManager.rotate(-MathHelper.clamp(value * 1.8F, 0.0F, 180.0F), 0.0F, 1.0F, 0.0F);
        tes.startDrawing(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        tes.setColorRGBA_F(1, 1, 1, 1);
        model.tessellatePart(tes, "dial");
        tes.draw();
        GlStateManager.popMatrix();

        GlStateManager.pushMatrix();
        GlStateManager.translate(posX, 0.07F, posY);
        GlStateManager.scale(0.023F, 0.023F, 0.023F);
        GlStateManager.glNormal3f(0.0F, 0.0F, -1.0F);
        GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        for (int i = 0; 11 > i; i++) {
            font.drawString(SCALE_LABELS[i], SCALE_X[i], SCALE_Y[i], 0x303030, false);
        }

        font.drawSplitString(label, -31, -10, 70, 0x303030);
        GlStateManager.popMatrix();
    }

    @Override
    public IModelCustom getModel() {
        return ResourceManager.ctrl_dial_large;
    }

    @Override
    public ResourceLocation getGuiTexture() {
        return ResourceManager.ctrl_dial_large_gui_tex;
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new DialLarge(name, panel);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return null;
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
    }
}
