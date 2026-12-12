package com.hbm.physics;

import java.util.ArrayList;

import org.lwjgl.opengl.GL11;

import com.hbm.render.amlfrom1710.Vec3;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ParticlePhysicsBlocks extends Particle {

	public RigidBody body;
	public AxisAlignedBB[] boxes;
	public BlockPos[] blocks;
	public BlockPos createPos;
	public boolean didInit = false;
	private int callListId;

	public ParticlePhysicsBlocks(World world, double posXIn, double posYIn, double posZIn, BlockPos createPos, BlockPos[] blocks) {
		super(world, posXIn, posYIn, posZIn);
		this.blocks = blocks;
		this.createPos = createPos;
		init();
	}

	public void init() {
		int offsetY = 0;
		body = new RigidBody(world, posX, posY, posZ);
		ArrayList<AABBCollider> boxs = new ArrayList<>();
		for (BlockPos pos : blocks) {
			ArrayList<AxisAlignedBB> boxes2 = new ArrayList<>();
			IBlockState state = world.getBlockState(pos);
			state.addCollisionBoxToList(world, pos, TileEntity.INFINITE_EXTENT_AABB, boxes2, null, false);
			boolean light = state.getBlock() == Blocks.LEAVES || state.getBlock() == Blocks.LEAVES2;
			float mass = light ? 0.25F : 1.0F;
			for (AxisAlignedBB box : boxes2) {
				boxs.add(new AABBCollider(box.offset(-posX, -posY + offsetY, -posZ), mass));
			}
		}
		boxes = new AxisAlignedBB[boxs.size()];
		for (int i = 0; boxes.length > i; i++) {
			boxes[i] = boxs.get(i).box;
		}
		body.addColliders(boxs.toArray(new AABBCollider[0]));
		EntityPlayerSP player = Minecraft.getMinecraft().player;
		if (player != null) {
			Vec3d impulse = player.getLookVec().scale(0.6 * body.mass);
			body.impulseVelocity(new Vec3(impulse.x, 0, impulse.z), new Vec3(posX + 0.5, posY, posZ + 0.5));
		}
		body.friction = 0.8F;
		particleMaxAge = 1000;

		callListId = GL11.glGenLists(1);
		GL11.glNewList(callListId, GL11.GL_COMPILE);
		Tessellator tes = Tessellator.getInstance();
		BufferBuilder buf = tes.getBuffer();
		buf.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
		for (BlockPos pos : blocks) {
			IBlockState state = world.getBlockState(pos);
			IBakedModel model = Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(state);
			Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelRenderer().renderModelSmooth(world, model, state, pos.add(0, offsetY, 0), buf, true, MathHelper.getPositionRandom(pos));
		}
		tes.draw();
		GL11.glEndList();
	}

	@Override
	public void setExpired() {
		super.setExpired();
		if (callListId != 0) {
			GL11.glDeleteLists(callListId, 1);
			callListId = 0;
		}
	}

	@Override
	public void onUpdate() {
		body.minecraftTimestep();
		this.particleAge++;
		if (particleAge >= particleMaxAge) {
			setExpired();
		}
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		if (callListId == 0) {
			return;
		}
		GL11.glPushMatrix();
		double entPosX = entityIn.lastTickPosX + (entityIn.posX - entityIn.lastTickPosX) * partialTicks;
		double entPosY = entityIn.lastTickPosY + (entityIn.posY - entityIn.lastTickPosY) * partialTicks;
		double entPosZ = entityIn.lastTickPosZ + (entityIn.posZ - entityIn.lastTickPosZ) * partialTicks;

		interpPosX = entPosX;
		interpPosY = entPosY;
		interpPosZ = entPosZ;

		body.doGlTransform(new Vec3(interpPosX, interpPosY, interpPosZ), partialTicks);
		GL11.glTranslated(-createPos.getX(), -createPos.getY(), -createPos.getZ());

		Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GlStateManager.enableCull();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GL11.glCallList(callListId);
		GlStateManager.shadeModel(GL11.GL_FLAT);

		GL11.glPopMatrix();
	}
}
