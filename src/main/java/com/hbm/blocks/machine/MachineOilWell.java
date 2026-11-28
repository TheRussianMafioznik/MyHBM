package com.hbm.blocks.machine;

import java.util.Random;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.dummy.DummyBlockBase;
import com.hbm.handler.MultiblockHandler;
import com.hbm.interfaces.IMultiBlock;
import com.hbm.lib.InventoryHelper;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.dummy.TileEntityDummy;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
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
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class MachineOilWell extends BlockContainer implements IMultiBlock {

	public MachineOilWell(Material materialIn, String s) {
		super(materialIn);
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModBlocks.ALL_BLOCKS.add(this);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new TileEntityMachineOilWell();
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune) {
		return Item.getItemFromBlock(ModBlocks.machine_well);
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		return new ItemStack(ModBlocks.machine_well);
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
			if (te instanceof TileEntityMachineOilWell) {
				player.openGui(MainRegistry.instance, ModBlocks.guiID_machine_well, world, pos.getX(), pos.getY(), pos.getZ());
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
			int[] dim = MultiblockHandler.wellDimension;
			MutableBlockPos mPos = new MutableBlockPos();
			for (int dx = -dim[4]; dx <= dim[5]; dx++) {
				for (int dy = -dim[1]; dy <= dim[0]; dy++) {
					for (int dz = -dim[2]; dz <= dim[3]; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) continue;
						mPos.setPos(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
						Block b = worldIn.getBlockState(mPos).getBlock();
						if (b == ModBlocks.dummy_block_well || b == ModBlocks.dummy_port_well) {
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
		world.setBlockState(portPos, ModBlocks.dummy_port_well.getDefaultState());
		TileEntity te = world.getTileEntity(portPos);
		if (te instanceof TileEntityDummy) {
			((TileEntityDummy) te).setTarget(corePos);
		}
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
		if (MultiblockHandler.checkSpace(world, pos, MultiblockHandler.wellDimension)) {
			MultiblockHandler.fillUp(world, pos, MultiblockHandler.wellDimension, ModBlocks.dummy_block_well);

			DummyBlockBase.safeBreak = true;
			placePort(world, pos, pos.add(0, 0, 1));
			placePort(world, pos, pos.add(0, 0, -1));
			placePort(world, pos, pos.add(1, 0, 0));
			placePort(world, pos, pos.add(-1, 0, 0));
			DummyBlockBase.safeBreak = false;
		} else {
			world.destroyBlock(pos, true);
		}
	}
}
