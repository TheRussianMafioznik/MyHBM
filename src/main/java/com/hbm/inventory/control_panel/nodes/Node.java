package com.hbm.inventory.control_panel.nodes;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;
import com.hbm.inventory.control_panel.NodeType;

import com.hbm.inventory.control_panel.Control;
import com.hbm.inventory.control_panel.ControlEvent;
import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueFloat;
import com.hbm.inventory.control_panel.NodeConnection;
import com.hbm.inventory.control_panel.NodeElement;
import com.hbm.inventory.control_panel.NodeSystem;
import com.hbm.render.RenderHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public abstract class Node {

	public float posX;
	public float posY;
	public float size;

	public List<NodeElement> otherElements = new ArrayList<>();
	public List<NodeConnection> inputs = new ArrayList<>();
	public List<NodeConnection> outputs = new ArrayList<>();

	public boolean cacheValid = false;
	public DataValue[] evalCache = null;

	public abstract DataValue evaluate(int idx);
	public abstract NodeType getType();
	public abstract String getDisplayName();

	public Node(float x, float y) {
		setPosition(x, y);
	}

	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		NBTTagCompound inputsTag = new NBTTagCompound();
		for (int i = 0; this.inputs.size() > i; i++) {
			inputsTag.setTag("con" + i, this.inputs.get(i).writeToNBT(new NBTTagCompound(), sys));
		}
		tag.setTag("in", inputsTag);

		NBTTagCompound outputsTag = new NBTTagCompound();
		for (int i = 0; this.outputs.size() > i; i++) {
			outputsTag.setTag("con" + i, this.outputs.get(i).writeToNBT(new NBTTagCompound(), sys));
		}
		tag.setTag("out", outputsTag);

		tag.setInteger("T", getType().ordinal());
		tag.setFloat("X", posX);
		tag.setFloat("Y", posY);
		tag.setFloat("S", size);
		return tag;
	}

	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		this.inputs.clear();
		this.outputs.clear();
		NBTTagCompound inputsTag = tag.getCompoundTag("in");
		int inCount = inputsTag.getKeySet().size();
		for (int i = 0; inCount > i; i++) {
			NodeConnection c = new NodeConnection(null, this, 0, false, null, new DataValueFloat(0));
			c.readFromNBT(inputsTag.getCompoundTag("con" + i), sys);
			this.inputs.add(c);
		}

		NBTTagCompound outputsTag = tag.getCompoundTag("out");
		int outCount = outputsTag.getKeySet().size();
		for (int i = 0; outCount > i; i++) {
			NodeConnection c = new NodeConnection(null, this, 0, false, null, new DataValueFloat(0));
			c.readFromNBT(outputsTag.getCompoundTag("con" + i), sys);
			this.outputs.add(c);
		}

		this.posX = tag.getFloat("X");
		this.posY = tag.getFloat("Y");
		this.size = tag.getFloat("S");
		cacheValid = false;
	}

	public static Node nodeFromNBT(NBTTagCompound tag, NodeSystem sys) {
		Node node = null;
		List<Control> controls = sys.parent.panel.controls;
		switch (tag.getString("nodeType")) {
		case "cancelEvent":
			node = new NodeCancelEvent(0, 0);
			break;
		case "eventBroadcast":
			NBTTagCompound list = tag.getCompoundTag("itemList");
			int itemCount = list.getKeySet().size();
			List<ControlEvent> l = new ArrayList<>(itemCount);
			for (int i = 0; itemCount > i; i++) {
				l.add(ControlEvent.getRegisteredEvent(list.getString("item" + i)));
			}
			node = new NodeEventBroadcast(0, 0, l);
			break;
		case "getVar": {
			int ctrlIdx = tag.getInteger("controlIdx");
			Control ctrl = (ctrlIdx >= 0 && controls.size() > ctrlIdx) ? controls.get(ctrlIdx) : null;
			node = new NodeGetVar(0, 0, ctrl);
			break;
		}
		case "queryBlock": {
			int ctrlIdx = tag.getInteger("controlIdx");
			Control ctrl = (ctrlIdx >= 0 && controls.size() > ctrlIdx) ? controls.get(ctrlIdx) : null;
			node = new NodeQueryBlock(0, 0, ctrl);
			break;
		}
		case "math":
			node = new NodeMath(0, 0);
			break;
		case "boolean":
			node = new NodeBoolean(0, 0);
			break;
		case "function":
			node = new NodeFunction(0, 0);
			break;
		case "buffer":
			node = new NodeBuffer(0, 0);
			break;
		case "conditional":
			node = new NodeConditional(0, 0);
			break;
		case "setVar": {
			int ctrlIdx = tag.getInteger("controlIdx");
			Control ctrl = (ctrlIdx >= 0 && controls.size() > ctrlIdx) ? controls.get(ctrlIdx) : null;
			node = new NodeSetVar(0, 0, ctrl);
			break;
		}
		case "input":
			node = new NodeInput(0, 0, null);
			break;
		}
		return node;
	}

	public void setPosition(float x, float y) {
		this.posX = x;
		this.posY = y;
		for (NodeElement c : otherElements) {
			c.resetOffset();
		}
		for (NodeConnection c : inputs) {
			c.resetOffset();
		}
		for (NodeConnection c : outputs) {
			c.resetOffset();
		}
	}

	@SideOnly(Side.CLIENT)
	public void render(float mX, float mY, boolean isActive, boolean isSelected) {
		Minecraft mc = Minecraft.getMinecraft();
		Tessellator tes = Tessellator.getInstance();

		mc.getTextureManager().bindTexture(NodeSystem.node_tex);
		if (isActive || isSelected) {
			float r = isActive ? 0.7F : 1.0F;
			float g = isActive ? 0.7F : 0.5F;
			float b = isActive ? 0.7F : 0.1F;
			float edge = 0.5F;
			tes.getBuffer().begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
			RenderHelper.drawGuiRectBatchedColor(posX - edge, posY - edge, 0, 0.875F, 40 + edge * 2, 6 + edge * 2, 0.625F, 0.96875F, r, g, b, 1);
			RenderHelper.drawGuiRectBatchedColor(posX - edge, posY + 6, 0, 0.96875F, 40 + edge * 2, size + edge, 0.625F, 0.984375F, r, g, b, 1);
			RenderHelper.drawGuiRectBatchedColor(posX - edge, posY + 6 + size, 0, 0.984375F, 40 + edge * 2, 1 + edge, 0.625F, 1, r, g, b, 1);
			tes.draw();
		}
		float[] color = getType().getColor();
		tes.getBuffer().begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
		RenderHelper.drawGuiRectBatchedColor(posX, posY, 0, 0, 40, 6, 0.625F, 0.09375F, 1, 1, 1, 1);
		RenderHelper.drawGuiRectBatchedColor(posX, posY + 6, 0, 0.09375F, 40, size, 0.625F, 0.109375F, 1, 1, 1, 1);
		RenderHelper.drawGuiRectBatchedColor(posX, posY + 6 + size, 0, 0.109375F, 40, 1, 0.625F, 0.125F, 1, 1, 1, 1);
		RenderHelper.drawGuiRectBatchedColor(posX, posY + 1, 0, 0.125F, 40, 5, 0.625F, 0.203125F, color[0], color[1], color[2], 1);
		tes.draw();

		for (int i = inputs.size() - 1; i >= 0; i--) {
			inputs.get(i).render(mX, mY);
		}
		for (int i = outputs.size() - 1; i >= 0; i--) {
			outputs.get(i).render(mX, mY);
		}
		for (int i = otherElements.size() - 1; i >= 0; i--) {
			otherElements.get(i).render(mX, mY);
		}

		FontRenderer font = mc.fontRenderer;
		GlStateManager.pushMatrix();
		GlStateManager.translate(posX, posY, 0);
		GlStateManager.scale(0.5F, 0.5F, 0.5F);
		GlStateManager.translate(-posX, -posY, 0);
		font.drawString(getDisplayName(), posX + 4, posY + 3, 0xFF2F2F2F, false);
		GlStateManager.popMatrix();
	}

	@SideOnly(Side.CLIENT)
	public void drawConnections(float mX, float mY) {
		for (NodeConnection n : inputs) {
			n.drawLine(mX, mY);
		}
		for (NodeConnection n : outputs) {
			n.drawLine(mX, mY);
		}
	}

	public void recalcSize() {
		this.size = (otherElements.size() + inputs.size() + outputs.size()) * 8 + 2;
		this.setPosition(posX, posY);
	}

	public boolean onClick(float x, float y) {
		for (NodeElement n : otherElements) {
			if (n.onClick(x, y)) {
				return true;
			}
		}
		return false;
	}

	public float[] getBoundingBox() {
		return new float[] { posX, posY, posX + 40, posY + 6 + size };
	}

	public float[] getExtendedBoundingBox() {
		return new float[] { posX - 2, posY, posX + 42, posY + 6 + size };
	}
}
