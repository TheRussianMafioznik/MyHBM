package com.hbm.render.amlfrom1710;

import java.util.PriorityQueue;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class Tessellator {

	public static boolean renderingWorldRenderer = false;
	public boolean defaultTexture = false;
	private int rawBufferSize = 0;
	public int textureID = 0;

	/** Raw integer array (legacy compatibility). */
	private int[] rawBuffer;
	private int vertexCount;
	public boolean hasColor;
	private boolean hasTexture;
	private boolean hasBrightness;
	public boolean hasNormals;
	private int rawBufferIndex;
	private boolean isColorDisabled;
	private double xOffset;
	private double yOffset;
	private double zOffset;

	private int r, g, b, a;
	private float normalTestX, normalTestY, normalTestZ;

	/** The static instance of the Tessellator. */
	public static final Tessellator instance = new Tessellator(2097152);

	private Tessellator(int size) {
	}

	public Tessellator() {
	}

	static {
		instance.defaultTexture = true;
	}

	/**
	 * Draws the data set up in this tessellator and resets the state to prepare for new drawing.
	 */
	public int draw() {
		hasColor = false;
		hasNormals = false;
		this.xOffset = 0;
		this.yOffset = 0;
		this.zOffset = 0;
		net.minecraft.client.renderer.Tessellator.getInstance().draw();
		return 1;
	}

	public TesselatorVertexState getVertexState(float x, float y, float z) {
		if (this.rawBuffer == null || this.rawBufferIndex <= 0) {
			return new TesselatorVertexState(new int[0], 0, this.vertexCount, this.hasTexture, this.hasBrightness, this.hasNormals, this.hasColor);
		}
		int[] aint = new int[this.rawBufferIndex];
		PriorityQueue<Integer> priorityqueue = new PriorityQueue<>(this.rawBufferIndex,
				new QuadComparator(this.rawBuffer, x + (float) this.xOffset, y + (float) this.yOffset, z + (float) this.zOffset));
		byte b0 = 32;
		int i;

		for (i = 0; i < this.rawBufferIndex; i += b0) {
			priorityqueue.add(i);
		}

		for (i = 0; !priorityqueue.isEmpty(); i += b0) {
			int j = priorityqueue.remove();
			System.arraycopy(this.rawBuffer, j, aint, i, b0);
		}

		System.arraycopy(aint, 0, this.rawBuffer, 0, aint.length);
		return new TesselatorVertexState(aint, this.rawBufferIndex, this.vertexCount, this.hasTexture, this.hasBrightness, this.hasNormals, this.hasColor);
	}

	public void setVertexState(TesselatorVertexState state) {
		int[] stateBuf = state.getRawBuffer();
		while (stateBuf.length > rawBufferSize && rawBufferSize > 0) {
			rawBufferSize <<= 1;
		}
		if (rawBuffer == null || rawBufferSize > rawBuffer.length) {
			rawBuffer = new int[Math.max(rawBufferSize, stateBuf.length)];
		}
		System.arraycopy(stateBuf, 0, this.rawBuffer, 0, stateBuf.length);
		this.rawBufferIndex = state.getRawBufferIndex();
		this.vertexCount = state.getVertexCount();
		this.hasTexture = state.getHasTexture();
		this.hasBrightness = state.getHasBrightness();
		this.hasColor = state.getHasColor();
		this.hasNormals = state.getHasNormals();
	}
	/**
	 * Sets draw mode in the tessellator to draw quads.
	 */
	public void startDrawingQuads() {
		this.startDrawing(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
	}

	public void startDrawingQuadsColor() {
		startDrawing(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
	}

	public void startDrawing(int mode) {
		startDrawing(mode, DefaultVertexFormats.POSITION_TEX_NORMAL);
	}

	/**
	 * Resets tessellator state and prepares for drawing (with the specified draw mode).
	 */
	public void startDrawing(int glMode, VertexFormat format) {
		this.isColorDisabled = false;
		net.minecraft.client.renderer.Tessellator.getInstance().getBuffer().begin(glMode, format);
	}

	/**
	 * Sets the texture coordinates.
	 */
	public void setTextureUV(double u, double v) {
		this.hasTexture = true;
	}

	public void setBrightness(int brightness) {
		this.hasBrightness = true;
	}

	/**
	 * Sets the RGB values as specified, converting from floats between 0 and 1 to integers from 0-255.
	 */
	public void setColorOpaque_F(float r, float g, float b) {
		this.setColorOpaque((int) (r * 255.0F), (int) (g * 255.0F), (int) (b * 255.0F));
	}

	/**
	 * Sets the RGBA values for the color, converting from floats between 0 and 1 to integers from 0-255.
	 */
	public void setColorRGBA_F(float r, float g, float b, float a) {
		this.setColorRGBA((int) (r * 255.0F), (int) (g * 255.0F), (int) (b * 255.0F), (int) (a * 255.0F));
	}

	/**
	 * Sets the RGB values as specified, and sets alpha to opaque.
	 */
	public void setColorOpaque(int r, int g, int b) {
		this.setColorRGBA(r, g, b, 255);
	}

	/**
	 * Sets the RGBA values for the color. Also clamps them to 0-255.
	 */
	public void setColorRGBA(int red, int green, int blue, int alpha) {
		if (!this.isColorDisabled) {
			if (red > 255) red = 255;
			if (green > 255) green = 255;
			if (blue > 255) blue = 255;
			if (alpha > 255) alpha = 255;

			if (red < 0) red = 0;
			if (green < 0) green = 0;
			if (blue < 0) blue = 0;
			if (alpha < 0) alpha = 0;

			this.hasColor = true;

			this.r = red;
			this.g = green;
			this.b = blue;
			this.a = alpha;
		}
	}

	public void func_154352_a(byte r, byte g, byte b) {
		this.setColorOpaque(r & 255, g & 255, b & 255);
	}

	/**
	 * Adds a vertex specifying both x,y,z and the texture u,v for it.
	 */
	public void addVertexWithUV(double x, double y, double z, double u, double v) {
		BufferBuilder buf = net.minecraft.client.renderer.Tessellator.getInstance().getBuffer();
		buf.pos(x + xOffset, y + yOffset, z + zOffset).tex(u, v);
		if (hasColor) {
			buf.color(r, g, b, a);
		}
		if (hasNormals) {
			buf.normal(normalTestX, normalTestY, normalTestZ);
		}
		buf.endVertex();
	}

	/**
	 * Adds a vertex with the specified x,y,z to the current draw call.
	 */
	public void addVertex(double x, double y, double z) {
		BufferBuilder buf = net.minecraft.client.renderer.Tessellator.getInstance().getBuffer();
		buf.pos(x + xOffset, y + yOffset, z + zOffset);
		if (hasColor) {
			buf.color(r, g, b, a);
		}
		if (hasNormals) {
			buf.normal(normalTestX, normalTestY, normalTestZ);
		}
		buf.endVertex();
	}

	/**
	 * Sets the color to the given opaque value (stored as byte values packed in an integer).
	 */
	public void setColorOpaque_I(int color) {
		int j = color >> 16 & 255;
		int k = color >> 8 & 255;
		int l = color & 255;
		this.setColorOpaque(j, k, l);
	}

	/**
	 * Sets the color to the given color (packed as bytes in integer) and alpha values.
	 */
	public void setColorRGBA_I(int color, int alpha) {
		int k = color >> 16 & 255;
		int l = color >> 8 & 255;
		int i1 = color & 255;
		this.setColorRGBA(k, l, i1, alpha);
	}

	/**
	 * Disables colors for the current draw call.
	 */
	public void disableColor() {
		this.isColorDisabled = true;
	}

	/**
	 * Sets the normal for the current draw call.
	 */
	public void setNormal(float x, float y, float z) {
		this.hasNormals = true;
		this.normalTestX = x;
		this.normalTestY = y;
		this.normalTestZ = z;
	}

	/**
	 * Sets the translation for all vertices in the current draw call.
	 */
	public void setTranslation(double x, double y, double z) {
		this.xOffset = x;
		this.yOffset = y;
		this.zOffset = z;
	}

	/**
	 * Offsets the translation for all vertices in the current draw call.
	 */
	public void addTranslation(float x, float y, float z) {
		this.xOffset += x;
		this.yOffset += y;
		this.zOffset += z;
	}
}
