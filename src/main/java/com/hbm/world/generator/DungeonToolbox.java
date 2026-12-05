package com.hbm.world.generator;

import java.util.List;
import java.util.Random;

import com.hbm.render.amlfrom1710.Vec3;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DungeonToolbox {

	public static void generateBox(World world, int x, int y, int z, int sx, int sy, int sz, List<IBlockState> blocks) {
		
		if(blocks.isEmpty())
			return;
		
		for(int i = x; i < x + sx; i++) {
			
			for(int j = y; j < y + sy; j++) {
				
				for(int k = z; k < z + sz; k++) {
					
					IBlockState b = getRandom(blocks, world.rand);
					if(b == null)
						b = Blocks.AIR.getDefaultState();
					world.setBlockState(new BlockPos(i, j, k), b, 2);
				}
			}
		}
	}

	//i know it's copy paste, but it's a better strat than using a wrapper and generating single-entry lists for no good reason
	public static void generateBox(World world, int x, int y, int z, int sx, int sy, int sz, IBlockState block) {
		
		for(int i = x; i < x + sx; i++) {
			
			for(int j = y; j < y + sy; j++) {
				
				for(int k = z; k < z + sz; k++) {
					
					world.setBlockState(new BlockPos(i, j, k), block, 2);
				}
			}
		}
	}
	
	//now with vectors to provide handy rotations
	public static void generateBox(World world, int x, int y, int z, Vec3 size, List<IBlockState> blocks) {
		generateBox(world, x, y, z, (int)size.xCoord, (int)size.yCoord, (int)size.zCoord, blocks);
	}
	
	public static <T> T getRandom(List<T> list, Random rand) {
		
		if(list.isEmpty())
			return null;

		return list.get(rand.nextInt(list.size()));
	}
	
	public static void generateOre(World world, Random rand, int chunkX, int chunkZ, int veinCount, int amount, int minHeight, int variance, Block ore) {
		generateOre(world, rand, chunkX, chunkZ, veinCount, amount, minHeight, variance, ore.getDefaultState(), Blocks.STONE);
	}

	public static void generateOre(World world, Random rand, int chunkX, int chunkZ, int veinCount, int amount, int minHeight, int variance, IBlockState ore) {
		generateOre(world, rand, chunkX, chunkZ, veinCount, amount, minHeight, variance, ore, Blocks.STONE);
	}

	public static void generateOre(World world, Random rand, int chunkX, int chunkZ, int veinCount, int amount, int minHeight, int variance, Block ore, Block target) {
		generateOre(world, rand, chunkX, chunkZ, veinCount, amount, minHeight, variance, ore.getDefaultState(), target);
	}

	public static void generateOre(World world, Random rand, int chunkX, int chunkZ, int veinCount, int amount, int minHeight, int variance, IBlockState ore, Block target) {
		if(veinCount > 0) {
			for(int i = 0; i < veinCount; i++) {
				int x = chunkX + 8 + rand.nextInt(16);
				int y = minHeight + (variance > 0 ? rand.nextInt(variance) : 0);
				int z = chunkZ + 8 + rand.nextInt(16);

				generateVein(world, rand, new BlockPos(x, y, z), ore, amount, target);
			}
		}
	}

	public static void generateVein(World world, Random rand, BlockPos pos, IBlockState oreState, int numberOfBlocks, Block target) {
		float f = rand.nextFloat() * (float) Math.PI;
		double d0 = (double) ((float) pos.getX() + Math.sin(f) * (float) numberOfBlocks / 8.0F);
		double d1 = (double) ((float) pos.getX() - Math.sin(f) * (float) numberOfBlocks / 8.0F);
		double d2 = (double) ((float) pos.getZ() + Math.cos(f) * (float) numberOfBlocks / 8.0F);
		double d3 = (double) ((float) pos.getZ() - Math.cos(f) * (float) numberOfBlocks / 8.0F);
		double d4 = (double) (pos.getY() + rand.nextInt(3) - 2);
		double d5 = (double) (pos.getY() + rand.nextInt(3) - 2);

		for(int i = 0; i < numberOfBlocks; ++i) {
			float f1 = (float) i / (float) numberOfBlocks;
			double d6 = d0 + (d1 - d0) * (double) f1;
			double d7 = d4 + (d5 - d4) * (double) f1;
			double d8 = d2 + (d3 - d2) * (double) f1;
			double d9 = rand.nextDouble() * (double) numberOfBlocks / 16.0D;
			double d10 = (double) (Math.sin((float) Math.PI * f1) + 1.0F) * d9 + 1.0D;
			double d11 = (double) (Math.sin((float) Math.PI * f1) + 1.0F) * d9 + 1.0D;
			int j = (int) Math.floor(d6 - d10 / 2.0D);
			int k = (int) Math.floor(d7 - d11 / 2.0D);
			int l = (int) Math.floor(d8 - d10 / 2.0D);
			int i1 = (int) Math.floor(d6 + d10 / 2.0D);
			int j1 = (int) Math.floor(d7 + d11 / 2.0D);
			int k1 = (int) Math.floor(d8 + d10 / 2.0D);

			for(int l1 = j; l1 <= i1; ++l1) {
				double d12 = ((double) l1 + 0.5D - d6) / (d10 / 2.0D);
				if(d12 * d12 < 1.0D) {
					for(int i2 = k; i2 <= j1; ++i2) {
						double d13 = ((double) i2 + 0.5D - d7) / (d11 / 2.0D);
						if(d12 * d12 + d13 * d13 < 1.0D) {
							for(int j2 = l; j2 <= k1; ++j2) {
								double d14 = ((double) j2 + 0.5D - d8) / (d10 / 2.0D);
								if(d12 * d12 + d13 * d13 + d14 * d14 < 1.0D) {
									BlockPos blockpos = new BlockPos(l1, i2, j2);
									IBlockState state = world.getBlockState(blockpos);
									if(state.getBlock().isReplaceableOreGen(state, world, blockpos, stateToCheck -> stateToCheck.getBlock() == target)) {
										world.setBlockState(blockpos, oreState, 2);
									}
								}
							}
						}
					}
				}
			}
		}
	}
}
