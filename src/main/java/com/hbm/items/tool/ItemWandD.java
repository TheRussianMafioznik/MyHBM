package com.hbm.items.tool;

import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.PacketSpecialDeath;
import com.hbm.particle.bullet_hit.ParticleDecalFlow;
import com.hbm.render.util.BakedModelUtil;
import com.hbm.render.util.BakedModelUtil.DecalType;
import com.hbm.tileentity.conductor.TileEntityFFDuctBaseMk2;
import com.hbm.tileentity.network.energy.TileEntityPylonBase;
import com.hbm.util.I18nUtil;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemWandD extends Item {

	public ItemWandD(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		Block b = world.getBlockState(pos).getBlock();

		if (!world.isRemote) {
			if (b == ModBlocks.ore_aluminium) MainRegistry.x++;
			if (b == ModBlocks.block_aluminium) MainRegistry.x--;
			if (b == ModBlocks.ore_beryllium) MainRegistry.y++;
			if (b == ModBlocks.block_beryllium) MainRegistry.y--;
			if (b == ModBlocks.ore_copper) MainRegistry.z++;
			if (b == ModBlocks.block_copper) MainRegistry.z--;

			if (b == ModBlocks.red_pylon || b == ModBlocks.red_connector) {
				TileEntity tile = world.getTileEntity(pos);
				if (tile instanceof TileEntityPylonBase) {
					TileEntityPylonBase te = (TileEntityPylonBase) tile;
					for (BlockPos conn : te.connected) {
						player.sendMessage(new TextComponentString(conn.getX() + " " + conn.getY() + " " + conn.getZ()));
					}
				}
			}

			if (player.isSneaking()) {
				RayTraceResult pos1 = Library.rayTrace(player, 500, 1);
				if (pos1 != null && pos1.typeOfHit == RayTraceResult.Type.BLOCK) {
					int x = pos1.getBlockPos().getX();
					int z = pos1.getBlockPos().getZ();
					int y = world.getHeight(x, z);
					BlockPos chestPos = new BlockPos(x, y, z);
					world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
					TileEntity chestTe = world.getTileEntity(chestPos);
					if (chestTe instanceof TileEntityChest) {
						((TileEntityChest) chestTe).setLootTable(LootTableList.CHESTS_SIMPLE_DUNGEON, world.rand.nextLong());
					}
				}
			}
		} else {
			clickClient(world, player, pos, hitX, hitY, hitZ);
		}

		if (b == ModBlocks.fluid_duct_mk2) {
			TileEntity tile = world.getTileEntity(pos);
			if (tile instanceof TileEntityFFDuctBaseMk2) {
				TileEntityFFDuctBaseMk2 duct = (TileEntityFFDuctBaseMk2) tile;
				int netSize = duct.getNetwork() != null ? duct.getNetwork().size() : -1;
				System.out.println("client: " + world.isRemote + " " + duct.getNetwork() + " " + netSize);
			}
		}

		MainRegistry.time = System.currentTimeMillis();

		return EnumActionResult.SUCCESS;
	}

	@SideOnly(Side.CLIENT)
	public void clickClient(World world, EntityPlayer player, BlockPos pos, float hitX, float hitY, float hitZ) {
		Vec3d look = player.getLookVec();
		int[] data = BakedModelUtil.generateDecalMesh(world, look, 1, pos.getX() + hitX, pos.getY() + hitY, pos.getZ() + hitZ, DecalType.FLOW, ResourceManager.blood_particles, world.rand.nextInt(9), 4);
		look = look.scale(0.001F);
		Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleDecalFlow(world, data, 120, pos.getX() + hitX - look.x, pos.getY() + hitY - look.y, pos.getZ() + hitZ - look.z).shader(ResourceManager.blood_dissolve));
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		if (player.isSneaking()) {
			if (world.isRemote) {
				player.sendMessage(new TextComponentString(MainRegistry.x + " " + MainRegistry.y + " " + MainRegistry.z));
			}
		} else if (!world.isRemote) {
			RayTraceResult r = Library.rayTraceIncludeEntities(player, 50, 1);
			if (r != null && r.entityHit instanceof EntityLivingBase) {
				EntityLivingBase ent = (EntityLivingBase) r.entityHit;
				ent.setHealth(0);
				if (0 >= ent.getHealth()) {
					Vec3d norm = new Vec3d(world.rand.nextFloat() * 2 - 1, world.rand.nextFloat() * 2 - 1, world.rand.nextFloat() * 2 - 1).normalize();
					float[] planeEquation = new float[] { (float) norm.x, (float) norm.y, (float) norm.z, -ent.getEyeHeight() * 0.5F * (float) norm.y };
					ent.setDead();
					PacketDispatcher.wrapper.sendToAllTracking(new PacketSpecialDeath(ent, 3, planeEquation), ent);
					if (ent instanceof EntityPlayerMP) {
						PacketDispatcher.wrapper.sendTo(new PacketSpecialDeath(ent, 3, planeEquation), (EntityPlayerMP) ent);
					}
				}
			}
		}

		return ActionResult.newResult(EnumActionResult.PASS, player.getHeldItem(hand));
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		tooltip.add(I18nUtil.resolveKey("desc.debugwand"));
	}
}
