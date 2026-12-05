package com.hbm.world;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class NbtStructureGenerator extends WorldGenerator {

	public enum SurfaceType {
		GROUND,      // Только твёрдая земля/песок/камень (игнорирует деревья и траву)
		WATER,       // Поверхность воды (для кораблей и катеров)
		ANY          // Любое место (подземные данжи, воздух, Ад, Энд)
	}

	private final ResourceLocation structureLocation;
	private final int yOffset;
	private final SurfaceType surfaceType;
	private final boolean randomRotation;

	public NbtStructureGenerator(String structureName, int yOffset, boolean allowWaterSpawn) {
		this(structureName, yOffset, allowWaterSpawn ? SurfaceType.ANY : SurfaceType.GROUND, true);
	}

	public NbtStructureGenerator(String structureName, int yOffset, SurfaceType surfaceType, boolean randomRotation) {
		this.structureLocation = new ResourceLocation("hbm", structureName);
		this.yOffset = yOffset;
		this.surfaceType = surfaceType;
		this.randomRotation = randomRotation;
	}

	@Override
	public boolean generate(World world, Random rand, BlockPos pos) {
		if (!(world instanceof WorldServer)) {
			return false;
		}

		WorldServer worldServer = (WorldServer) world;
		MinecraftServer server = world.getMinecraftServer();
		TemplateManager manager = worldServer.getStructureTemplateManager();
		Template template = manager.getTemplate(server, structureLocation);

		if (template == null) {
			return false;
		}

		Rotation rotation = Rotation.NONE;
		if (randomRotation) {
			Rotation[] rotations = Rotation.values();
			rotation = rotations[rand.nextInt(rotations.length)];
		}

		BlockPos size = template.transformedSize(rotation);
		BlockPos targetPos = pos;

		if (surfaceType == SurfaceType.GROUND) {
			int minX = (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180) ? pos.getX() - size.getX() : pos.getX();
			int minZ = (rotation == Rotation.COUNTERCLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180) ? pos.getZ() - size.getZ() : pos.getZ();
			int maxX = minX + size.getX() - 1;
			int maxZ = minZ + size.getZ() - 1;

			int y1 = findGroundY(world, minX, minZ);
			int y2 = findGroundY(world, maxX, minZ);
			int y3 = findGroundY(world, minX, maxZ);
			int y4 = findGroundY(world, maxX, maxZ);
			int yCenter = findGroundY(world, (minX + maxX) / 2, (minZ + maxZ) / 2);

			if (y1 <= 1 || y2 <= 1 || y3 <= 1 || y4 <= 1 || yCenter <= 1) {
				return false;
			}

			int minY = Math.min(Math.min(y1, y2), Math.min(y3, y4));
			int maxY = Math.max(Math.max(y1, y2), Math.max(y3, y4));

			if (maxY - minY > 3) {
				return false;
			}

			// ЗАЩИТА: проверяем, нет ли в этой зоне уже стоящей постройки HBM или деревни
			if (hasExistingStructure(world, minX - 2, maxX + 2, yCenter - 2, yCenter + 12, minZ - 2, maxZ + 2)) {
				return false;
			}

			// Используем высоту центра постройки — ямка в одном углу больше не утащит здание под землю
			targetPos = new BlockPos(pos.getX(), yCenter, pos.getZ());
				} else if (surfaceType == SurfaceType.ANY && pos.getY() < 55) {
			int minX = (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180) ? pos.getX() - size.getX() : pos.getX();
			int minZ = (rotation == Rotation.COUNTERCLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180) ? pos.getZ() - size.getZ() : pos.getZ();
			if (hasFluidInBox(world, minX, minX + size.getX() - 1, pos.getY(), pos.getY() + size.getY(), minZ, minZ + size.getZ() - 1)) {
				return false;
			}
		} else if (surfaceType == SurfaceType.WATER) {


			IBlockState groundState = world.getBlockState(pos.down());
			if (!groundState.getMaterial().isLiquid()) {
				return false;
			}
		}

		PlacementSettings settings = new PlacementSettings()
				.setMirror(Mirror.NONE)
				.setRotation(rotation)
				.setReplacedBlock(Blocks.STRUCTURE_VOID)
				.setIgnoreEntities(false);

		BlockPos spawnPos = targetPos.add(0, yOffset, 0);
		template.addBlocksToWorld(world, spawnPos, settings, 2);


		if (surfaceType == SurfaceType.GROUND && yOffset >= -4) {
			buildFoundation(world, spawnPos, size, rotation);
		}

		return true;
	}

	// Проверяет область над землёй на наличие блоков HBM или построек деревень
	private static boolean hasExistingStructure(World world, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
		for (int x = minX; x <= maxX; x += 2) {
			for (int z = minZ; z <= maxZ; z += 2) {
				for (int y = Math.max(1, minY + 3); y <= Math.min(250, maxY); y += 2) {
					IBlockState state = world.getBlockState(new BlockPos(x, y, z));
					net.minecraft.block.Block block = state.getBlock();
					if (block == Blocks.AIR) {
						continue;
					}
					String domain = block.getRegistryName() != null ? block.getRegistryName().getNamespace() : "";
					// Если в зоне уже стоит любой блок из мода HBM — отменяем спавн, чтобы не съесть оригинал!
					if ("hbm".equals(domain)) {
						return true;
					}
					// Если это искусственные строительные блоки деревень/данжей
					Material mat = state.getMaterial();
					if (mat == Material.IRON || mat == Material.GLASS || mat == Material.ANVIL || mat == Material.CIRCUITS) {
						return true;
					}
				}
			}
		}
		return false;
	}



	private static void buildFoundation(World world, BlockPos spawnPos, BlockPos size, Rotation rotation) {
		int minX = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180 ? spawnPos.getX() - size.getX() : spawnPos.getX();
		int minZ = rotation == Rotation.COUNTERCLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180 ? spawnPos.getZ() - size.getZ() : spawnPos.getZ();
		int floorY = spawnPos.getY();

		for (int x = minX; x < minX + size.getX(); x++) {
			for (int z = minZ; z < minZ + size.getZ(); z++) {
				IBlockState floorState = world.getBlockState(new BlockPos(x, floorY, z));
				if (!floorState.isFullCube()) {
					continue;
				}
				// Заполняем пустоту под твёрдым полом до ближайшего грунта (до 6 блоков вниз)
				for (int dy = 1; dy <= 6; dy++) {
					BlockPos underPos = new BlockPos(x, floorY - dy, z);
					IBlockState underState = world.getBlockState(underPos);
					Material mat = underState.getMaterial();
					if (underState.isFullCube() && mat != Material.LEAVES && mat != Material.WOOD) {
						break;
					}
					IBlockState fill = (dy == 1 && floorState.getBlock() == Blocks.SAND) ? Blocks.SAND.getDefaultState()
							: (dy == 1 ? Blocks.DIRT.getDefaultState() : Blocks.STONE.getDefaultState());
					world.setBlockState(underPos, fill, 2);
				}
			}
		}
	}

	private static int findGroundY(World world, int x, int z) {
		int y = world.getHeight(x, z);
		while (y > 1) {
			BlockPos checkPos = new BlockPos(x, y - 1, z);
			IBlockState state = world.getBlockState(checkPos);
			Material mat = state.getMaterial();

			if (mat.isLiquid()) {
				return -1;
			}
			if (mat == Material.AIR || mat == Material.LEAVES || mat == Material.WOOD
					|| mat == Material.PLANTS || mat == Material.VINE || mat == Material.SNOW) {
				y--;
				continue;
			}
			if (state.isFullCube()) {
				return y;
			}
			y--;
		}
		return -1;
	}
	private static boolean hasFluidInBox(World world, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
		for (int x = minX; x <= maxX; x += 2) {
			for (int z = minZ; z <= maxZ; z += 2) {
				for (int y = Math.max(1, minY); y <= Math.min(250, maxY); y += 2) {
					IBlockState state = world.getBlockState(new BlockPos(x, y, z));
					if (state.getMaterial().isLiquid()) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
