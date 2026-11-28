package com.hbm.inventory.control_panel;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.control_panel.nodes.Node;
import com.hbm.render.RenderHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class NodeButton extends NodeElement {

    public NodeButton(String name, Node parent, int idx) {
        super(parent, idx);
        this.name = name;
        resetOffset();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render(float mX, float mY) {
        Minecraft mc = Minecraft.getMinecraft();
        Tessellator tes = Tessellator.getInstance();

        mc.getTextureManager().bindTexture(NodeSystem.node_tex);
        tes.getBuffer().begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        float x = offsetX + 4;
        float y = offsetY + 8;
        RenderHelper.drawGuiRectBatchedColor(x, y, 0F, 0.890625F, 32, 6, 0.609375F, 0.984375F, 1, 1, 1, 1);
        tes.draw();

        FontRenderer font = mc.fontRenderer;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(0.35F, 0.35F, 0.35F);
        GlStateManager.translate(-x, -y, 0);
        font.drawString(name, x + 43 - font.getStringWidth(name) / 2F, y + 5, 0xFF5F5F5F, false);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean onClick(float x, float y) {
        return x >= 3 + offsetX && 37 + offsetX >= x
                && y >= 7 + offsetY && 13 + offsetY >= y;
    }

    public float[] getBox() {
        return new float[] { 3 + offsetX, 7 + offsetY, 37 + offsetX, 13 + offsetY };
    }
}
