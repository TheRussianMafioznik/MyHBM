package com.hbm.world.feature;

import java.util.Random;

import com.hbm.blocks.ModBlocks;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class SchistStratum {

	NoiseGeneratorPerlin noise;

	@SubscribeEvent
	public void onDecorate(DecorateBiomeEvent.Pre event) {
		World world = event.getWorld();

		if(world.provider.getDimension() != 0)
			return;

		if(this.noise == null) {
			this.noise = new NoiseGeneratorPerlin(new Random(world.getSeed()), 4);
		}

		int cX = event.getChunkPos().x * 16 + 8;
		int cZ = event.getChunkPos().z * 16 + 8;
		MutableBlockPos pos = new MutableBlockPos();

		double scale = 0.01D;
		int threshold = 5;

		for(int x = cX; x < cX + 16; x++) {
			for(int z = cZ; z < cZ + 16; z++) {
				double n = noise.getValue(x * scale, z * scale);
				if(n > threshold) {
					int range = (int) ((n - threshold) * 3);

					if(range > 4)
						range = 8 - range;

					if(range < 0)
						continue;

					for(int y = 30 - range; y <= 30 + range; y++) {
						pos.setPos(x, y, z);
						IBlockState target = world.getBlockState(pos);

						if(target.isNormalCube() && target.getMaterial() == Material.ROCK) {
							world.setBlockState(pos, ModBlocks.stone_gneiss.getDefaultState(), 2);
						}
					}
				}
			}
		}
	}
}
