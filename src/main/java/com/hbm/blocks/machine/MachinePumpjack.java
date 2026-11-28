package com.hbm.blocks.machine;

import java.util.Random;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.dummy.DummyBlockBase;
import com.hbm.handler.MultiblockHandler;
import com.hbm.interfaces.IMultiBlock;
import com.hbm.lib.InventoryHelper;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.dummy.TileEntityDummy;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class MachinePumpjack extends BlockContainer implements IMultiBlock {

	public static final PropertyDirection FACING = BlockHorizontal.FACING;

	public MachinePumpjack(Material materialIn, String s) {
		super(materialIn);
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModBlocks.ALL_BLOCKS.add(this);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new TileEntityMachinePumpjack();
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune) {
		return Item.getItemFromBlock(ModBlocks.machine_pumpjack);
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		return new ItemStack(ModBlocks.machine_pumpjack);
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state) {
		return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isBlockNormalCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isNormalCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isNormalCube(IBlockState state, IBlockAccess world, BlockPos pos) {
		return false;
	}

	@Override
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess blockAccess, BlockPos pos, EnumFacing side) {
		return false;
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		} else if (!player.isSneaking()) {
			TileEntity te = world.getTileEntity(pos);
			if (te instanceof TileEntityMachinePumpjack) {
				player.openGui(MainRegistry.instance, ModBlocks.guiID_machine_pumpjack, world, pos.getX(), pos.getY(), pos.getZ());
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
		if (!worldIn.isRemote) {
			DummyBlockBase.safeBreak = true;
			MutableBlockPos mPos = new MutableBlockPos();
			for (int dx = -6; dx <= 6; dx++) {
				for (int dy = -1; dy <= 6; dy++) {
					for (int dz = -6; dz <= 6; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) continue;
						mPos.setPos(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
						Block b = worldIn.getBlockState(mPos).getBlock();
						if (b == ModBlocks.dummy_block_pumpjack || b == ModBlocks.dummy_port_pumpjack) {
							worldIn.setBlockToAir(mPos);
						}
					}
				}
			}
			DummyBlockBase.safeBreak = false;
		}
		InventoryHelper.dropInventoryItems(worldIn, pos, worldIn.getTileEntity(pos));
		super.breakBlock(worldIn, pos, state);
	}

	private static void placePort(World world, BlockPos corePos, BlockPos portPos) {
		world.setBlockState(portPos, ModBlocks.dummy_port_pumpjack.getDefaultState());
		TileEntity te = world.getTileEntity(portPos);
		if (te instanceof TileEntityDummy) {
			((TileEntityDummy) te).setTarget(corePos);
		}
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
		int i = MathHelper.floor(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		EnumFacing e = placer.getHorizontalFacing().getOpposite();
		world.setBlockState(pos, state.withProperty(FACING, e));

		int[] dim;
		int[][] ports;
		if (i == 0) {
			dim = MultiblockHandler.pumpjackDimensionEast;
			ports = new int[][] { { -2, 1 }, { -2, -1 }, { -4, 1 }, { -4, -1 } };
		} else if (i == 1) {
			dim = MultiblockHandler.pumpjackDimensionSouth;
			ports = new int[][] { { 1, -2 }, { -1, -2 }, { 1, -4 }, { -1, -4 } };
		} else if (i == 2) {
			dim = MultiblockHandler.pumpjackDimensionWest;
			ports = new int[][] { { 2, 1 }, { 2, -1 }, { 4, 1 }, { 4, -1 } };
		} else {
			dim = MultiblockHandler.pumpjackDimensionNorth;
			ports = new int[][] { { 1, 2 }, { -1, 2 }, { 1, 4 }, { -1, 4 } };
		}

		if (MultiblockHandler.checkSpace(world, pos, dim)) {
			MultiblockHandler.fillUp(world, pos, dim, ModBlocks.dummy_block_pumpjack);
			DummyBlockBase.safeBreak = true;
			for (int[] p : ports) {
				placePort(world, pos, pos.add(p[0], 0, p[1]));
			}
			DummyBlockBase.safeBreak = false;
		} else {
			world.destroyBlock(pos, true);
		}
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, new IProperty[] { FACING });
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING).getIndex();
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		EnumFacing enumfacing = EnumFacing.byIndex(meta);
		if (enumfacing.getAxis() == EnumFacing.Axis.Y) {
			enumfacing = EnumFacing.NORTH;
		}
		return this.getDefaultState().withProperty(FACING, enumfacing);
	}
}
