package com.hbm.inventory.control_panel.controls;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.control_panel.Control;
import com.hbm.inventory.control_panel.ControlEvent;
import com.hbm.inventory.control_panel.ControlPanel;
import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueFloat;
import com.hbm.inventory.control_panel.nodes.NodeConditional;
import com.hbm.inventory.control_panel.nodes.NodeGetVar;
import com.hbm.inventory.control_panel.nodes.NodeInput;
import com.hbm.inventory.control_panel.nodes.NodeMath;
import com.hbm.inventory.control_panel.nodes.NodeSetVar;
import com.hbm.inventory.control_panel.NodeSystem;

import com.hbm.main.ResourceManager;
import com.hbm.render.amlfrom1710.IModelCustom;
import com.hbm.render.amlfrom1710.Tessellator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class KnobControl extends Control {

    private static final float[] SIZE = new float[] { 2.0F, 2.0F, 0.4F };
    private static final List<String> OUT_EVENTS = Collections.singletonList("ctrl_press");
    private static final int MAX_POSITIONS = 11;
    private static final String[] POS_LABELS = new String[MAX_POSITIONS];
    private static final float[] POS_X = new float[MAX_POSITIONS];
    private static final float[] POS_Y = new float[MAX_POSITIONS];

    static {
        for (int i = 0; MAX_POSITIONS > i; i++) {
            double angle = (Math.PI * 2) / 11F * i;
            float r = 28.0F;
            double x = r * Math.cos(angle - Math.PI / 2);
            double y = r * Math.sin(angle - Math.PI / 2);
            POS_LABELS[i] = Integer.toString(i);
            POS_X[i] = (float) (((i == 10) ? -6.5 : -2.5F) + x);
            POS_Y[i] = (float) (-3.0F + y);
        }
    }

    private int positions = 2;

    public KnobControl(String name, ControlPanel panel) {
        super(name, panel);
        vars.put("value", new DataValueFloat(0));
        configMap.put("positions", new DataValueFloat(positions));
    }

    @Override
    public ControlType getControlType() {
        return ControlType.KNOB;
    }

    @Override
    public float[] getSize() {
        return SIZE;
    }

    @Override
    public void applyConfigs(Map<String, DataValue> configs) {
        super.applyConfigs(configs);
        DataValue posVal = configMap.get("positions");
        if (posVal != null) {
            positions = MathHelper.clamp((int) posVal.getNumber(), 1, MAX_POSITIONS);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render() {
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.ctrl_knob_control_tex);
        Tessellator tes = Tessellator.instance;
        IModelCustom model = getModel();

        int value = (int) getVar("value").getNumber();

        tes.startDrawing(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        tes.setTranslation(posX, 0, posY);
        tes.setColorRGBA_F(1, 1, 1, 1);
        model.tessellatePart(tes, "base");
        tes.draw();

        GlStateManager.pushMatrix();
        GlStateManager.translate(posX, -0.04F, posY);
        GlStateManager.rotate(-(value * (360.0F / 11.0F)), 0.0F, 1.0F, 0.0F);
        tes.startDrawing(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        tes.setColorRGBA_F(1, 1, 1, 1);
        model.tessellatePart(tes, "knob");
        tes.draw();
        GlStateManager.popMatrix();

        GlStateManager.pushMatrix();
        GlStateManager.translate(posX, 0.07F, posY);
        GlStateManager.scale(0.028F, 0.028F, 0.028F);
        GlStateManager.glNormal3f(0.0F, 0.0F, -1.0F);
        GL11.glRotatef(90, 1, 0, 0);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int limit = Math.min(positions, MAX_POSITIONS);
        for (int i = 0; limit > i; i++) {
            font.drawString(POS_LABELS[i], POS_X[i], POS_Y[i], 0x282828, false);
        }
        GlStateManager.popMatrix();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IModelCustom getModel() {
        return ResourceManager.ctrl_knob_control;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ResourceLocation getGuiTexture() {
        return ResourceManager.ctrl_knob_control_gui_tex;
    }

    @Override
    public List<String> getOutEvents() {
        return OUT_EVENTS;
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
        NodeSystem ctrl_press = new NodeSystem(this);
        {
            Map<String, DataValue> vars = new HashMap<>(receiveEvents.get(0).vars);
            vars.put("from index", new DataValueFloat(0));
            NodeInput node0 = new NodeInput(170, 100, "Event Data").setVars(vars);
            ctrl_press.addNode(node0);
            NodeConditional node1 = new NodeConditional(230, 120);
            node1.inputs.get(0).setData(node0, 1, true);
            node1.inputs.get(1).setDefault(new DataValueFloat(-1));
            node1.inputs.get(2).setDefault(new DataValueFloat(1));
            ctrl_press.addNode(node1);
            NodeGetVar node2 = new NodeGetVar(170, 160, this).setData("value", false);
            ctrl_press.addNode(node2);
            NodeMath node3 = new NodeMath(290, 140).setData(NodeMath.Operation.ADD);
            node3.inputs.get(0).setData(node1, 0, true);
            node3.inputs.get(1).setData(node2, 0, true);
            ctrl_press.addNode(node3);
            NodeMath node4 = new NodeMath(350, 140).setData(NodeMath.Operation.CLAMP);
            node4.inputs.get(0).setData(node3, 0, true);
            node4.inputs.get(1).setDefault(new DataValueFloat(0));
            node4.inputs.get(2).setDefault(new DataValueFloat(10));
            ctrl_press.addNode(node4);
            NodeSetVar node5 = new NodeSetVar(410, 145, this).setData("value", false);
            node5.inputs.get(0).setData(node4, 0, true);
            ctrl_press.addNode(node5);
        }
        receiveNodeMap.put("ctrl_press", ctrl_press);
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new KnobControl(name, panel);
    }
}
