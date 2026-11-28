package com.hbm.inventory.control_panel.controls;

import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.control_panel.Control;
import com.hbm.inventory.control_panel.ControlEvent;
import com.hbm.inventory.control_panel.ControlPanel;
import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueEnum;
import com.hbm.inventory.control_panel.DataValueFloat;
import com.hbm.inventory.control_panel.DataValueString;
import com.hbm.main.ResourceManager;
import com.hbm.render.amlfrom1710.IModelCustom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class DisplayText extends Control {

    private static final float[] SIZE = new float[] { 0, 0, 0 };

    private int scale = 25;
    private float width = 20;
    private float height = 0;

    public DisplayText(String name, ControlPanel panel) {
        super(name, panel);
        vars.put("isLit", new DataValueFloat(0));
        vars.put("text", new DataValueString("text"));
        vars.put("color", new DataValueEnum<>(EnumDyeColor.WHITE));
        configMap.put("scale", new DataValueFloat(scale));
        configMap.put("width", new DataValueFloat(width));
    }

    @Override
    public ControlType getControlType() {
        return ControlType.DISPLAY;
    }

    @Override
    public float[] getSize() {
        return SIZE;
    }

    @Override
    public float[] getBox() {
        float d = 0.1F;
        return new float[] { posX - d, posY - d, posX + (width * 1.5F * scale / 500F) + d, posY + (height * scale / 500F) + d };
    }

    @Override
    public void applyConfigs(Map<String, DataValue> configs) {
        super.applyConfigs(configs);
        DataValue scaleVal = configMap.get("scale");
        if (scaleVal != null) {
            scale = (int) scaleVal.getNumber();
        }
        DataValue widthVal = configMap.get("width");
        if (widthVal != null) {
            width = (int) widthVal.getNumber();
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render() {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;

        String rawText = getVar("text").toString();
        String text = font.trimStringToWidth(rawText, Math.max(1, (int) (width * 1.5F)));
        boolean isLit = getVar("isLit").getBoolean();
        EnumDyeColor dyeColor = getVar("color").getEnum(EnumDyeColor.class);
        int color = dyeColor != null ? dyeColor.getColorValue() : 0xFFFFFF;

        height = font.FONT_HEIGHT;
        float s = scale / 500F;

        float lX = OpenGlHelper.lastBrightnessX;
        float lY = OpenGlHelper.lastBrightnessY;

        GlStateManager.pushMatrix();
        GlStateManager.translate(posX, 0.03F, posY);
        GlStateManager.scale(s, -s, s);
        GlStateManager.glNormal3f(0.0F, 0.0F, -1.0F);
        GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);

        if (isLit) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        }

        GlStateManager.disableLighting();
        font.drawString(text, 0, 0, color, false);
        GlStateManager.enableLighting();

        if (isLit) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
        }

        GlStateManager.popMatrix();

        float dBox = 0.1F;
        float minX = posX - dBox;
        float minY = posY - dBox;
        float maxX = posX + (width * 1.5F * s) + dBox;
        float maxY = posY + (height * s) + dBox;

        GlStateManager.pushMatrix();
        GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.0F, -0.01F);

        GlStateManager.disableTexture2D();
        Tessellator tes = Tessellator.getInstance();
        BufferBuilder buf = tes.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        buf.pos(minX, minY, -0.01).color(0.0F, 0.0F, 0.0F, 1.0F).endVertex();
        buf.pos(minX, maxY, -0.01).color(0.0F, 0.0F, 0.0F, 1.0F).endVertex();
        buf.pos(maxX, maxY, -0.01).color(0.0F, 0.0F, 0.0F, 1.0F).endVertex();
        buf.pos(maxX, minY, -0.01).color(0.0F, 0.0F, 0.0F, 1.0F).endVertex();

        float pad = 0.05F;
        buf.pos(minX - pad, minY - pad, 0.0).color(0.3F, 0.3F, 0.3F, 1.0F).endVertex();
        buf.pos(minX - pad, maxY + pad, 0.0).color(0.3F, 0.3F, 0.3F, 1.0F).endVertex();
        buf.pos(maxX + pad, maxY + pad, 0.0).color(0.3F, 0.3F, 0.3F, 1.0F).endVertex();
        buf.pos(maxX + pad, minY - pad, 0.0).color(0.3F, 0.3F, 0.3F, 1.0F).endVertex();

        tes.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    @Override
    public IModelCustom getModel() {
        return ResourceManager.ctrl_display_seven_seg;
    }

    @Override
    public ResourceLocation getGuiTexture() {
        return ResourceManager.ctrl_display_seven_seg_gui_tex;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return null;
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new DisplayText(name, panel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
    }
}
