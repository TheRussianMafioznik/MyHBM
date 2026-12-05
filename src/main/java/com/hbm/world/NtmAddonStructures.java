package com.hbm.world;

import java.util.Random;

import com.hbm.world.NbtStructureGenerator.SurfaceType;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

public class NtmAddonStructures {

	private static final String[] PODZEM_BRON = {
		"podzembron1", "podzembron2", "podzembron3", "podzembron4", "podzembron5",
		"podzembron6", "podzembron7", "podzembron8", "podzembron9", "podzembron10",
		"podzembron11", "podzembron12", "podzembron13", "podzembron14", "podzembron15",
		"podzembron16", "podzembron17", "podzembron18", "podzembron19"
	};

	private static final String[] PODZEM_DANJ = {
		"podzemdanj1", "podzemdanj2", "podzemdanj3", "podzemdanj4", "podzemdanj5",
		"podzemdanj6", "podzemdanj7", "podzemdanj8", "podzemdanj9", "podzemdanj10",
		"podzemdanj11"
	};

	private static final String[] NETHER_STRUCTS = {
		"adaltar", "adportal1", "adportal2", "adportal3",
		"adpost1", "adpost2", "adpost3", "adtank1", "adzdan_1"
	};

	private static final String[] END_ISLAND_STRUCTS = {
		"endlo1", "endlo2", "endlo3", "endlo4",
		"endm1", "endm2", "endm3", "endm4", "endm5", "endm6", "endm7", "endm8", "endm9",
		"endo1", "endo2", "endo3", "endo4", "endo5", "endo6", "endo7",
		"endostrovamnogo1", "chernayadira"
	};

	public static void generateAll(World world, Random rand, int i, int j, int dimID, Biome biome) {
		if (!areChunksSafe(world, i, j)) {
			return;
		}

		// 1. ВЕРХНИЙ МИР (dimID == 0)
		if (dimID == 0) {
			boolean isOcean = BiomeDictionary.hasType(biome, Type.OCEAN);
			boolean isSwamp = BiomeDictionary.hasType(biome, Type.SWAMP);
			boolean isDesertOrMesa = BiomeDictionary.hasType(biome, Type.SANDY) || BiomeDictionary.hasType(biome, Type.MESA);
			boolean isCold = BiomeDictionary.hasType(biome, Type.COLD) || BiomeDictionary.hasType(biome, Type.SNOWY);
			boolean isJungle = BiomeDictionary.hasType(biome, Type.JUNGLE);
			boolean isRoofedForest = isBiome(biome, "roofed_forest");
			boolean isTemperateLand = !isOcean && !isDesertOrMesa && !isCold;

			// ВОДНЫЕ СТРУКТУРЫ
			if (isOcean) {
				trySpawnSurface(world, rand, i, j, "boevkater", -1, SurfaceType.WATER, 2500);
				trySpawnSurface(world, rand, i, j, "lodka1", -2, SurfaceType.WATER, 1000);
			}

			// БОЛОТНЫЕ СТРУКТУРЫ
			if (isSwamp) {
				trySpawnSurface(world, rand, i, j, "boloto1", -3, SurfaceType.ANY, 2000);
				trySpawnSurface(world, rand, i, j, "sau3", -1, SurfaceType.GROUND, 6500);
			}

			// ПУСТЫНЯ И МЕСА
			if (isDesertOrMesa) {
				trySpawnSurface(world, rand, i, j, "radio", -2, SurfaceType.GROUND, 2000);
				trySpawnSurface(world, rand, i, j, "voda", -2, SurfaceType.GROUND, 2000);
				trySpawnSurface(world, rand, i, j, "radio2", -1, SurfaceType.GROUND, 1200);
				trySpawnSurface(world, rand, i, j, "neft", -1, SurfaceType.GROUND, 6500);
				trySpawnSurface(world, rand, i, j, "lyamda_pust", 0, SurfaceType.GROUND, 10000);
				trySpawnSurface(world, rand, i, j, "meteor1p", -3, SurfaceType.GROUND, 11000);
				trySpawnSurface(world, rand, i, j, "vert1", -1, SurfaceType.GROUND, 31000);
			}

			// ЗИМНИЕ И ТАЁЖНЫЕ БИОМЫ
			if (isCold) {
				trySpawnSurface(world, rand, i, j, "zima1", -2, SurfaceType.GROUND, 1200);
				trySpawnSurface(world, rand, i, j, "dot-bunker1", -13, SurfaceType.GROUND, 6500);
				trySpawnSurface(world, rand, i, j, "taiga1", -2, SurfaceType.GROUND, 2400);
			}

			// ДЖУНГЛИ
			if (isJungle) {
				trySpawnSurface(world, rand, i, j, "vertjungli", -1, SurfaceType.GROUND, 2400);
			}

			// ТЁМНЫЙ ЛЕС
			if (isRoofedForest) {
				trySpawnSurface(world, rand, i, j, "bazatemnles", -1, SurfaceType.GROUND, 1000);
				trySpawnSurface(world, rand, i, j, "temnles", -1, SurfaceType.GROUND, 1000);
			}

			// УМЕРЕННЫЕ БИОМЫ (Равнины, леса, берёзовые рощи, саванна, холмы)
			if (isTemperateLand) {
				trySpawnSurface(world, rand, i, j, "blokpost", -3, SurfaceType.GROUND, 4000);
				trySpawnSurface(world, rand, i, j, "stab", -3, SurfaceType.GROUND, 4000);
				trySpawnSurface(world, rand, i, j, "tolchok", -1, SurfaceType.GROUND, 4000);
				trySpawnSurface(world, rand, i, j, "dot1", -7, SurfaceType.GROUND, 2500);
				trySpawnSurface(world, rand, i, j, "ofic", -6, SurfaceType.GROUND, 2500);
				trySpawnSurface(world, rand, i, j, "blokrad", -6, SurfaceType.GROUND, 1200);
				trySpawnSurface(world, rand, i, j, "radio4", -6, SurfaceType.GROUND, 1200);
				trySpawnSurface(world, rand, i, j, "stroyka", -5, SurfaceType.GROUND, 1200);
				trySpawnSurface(world, rand, i, j, "tank", -2, SurfaceType.GROUND, 1200);
				trySpawnSurface(world, rand, i, j, "meteor1", -2, SurfaceType.GROUND, 1400);
				trySpawnSurface(world, rand, i, j, "meteor2", -2, SurfaceType.GROUND, 1400);
				trySpawnSurface(world, rand, i, j, "pech1", -2, SurfaceType.GROUND, 3000);
				trySpawnSurface(world, rand, i, j, "lovus1", -6, SurfaceType.GROUND, 1000);
				trySpawnSurface(world, rand, i, j, "nach1", -2, SurfaceType.GROUND, 1000);
				trySpawnSurface(world, rand, i, j, "kuhnya", -3, SurfaceType.GROUND, 1000);
				trySpawnSurface(world, rand, i, j, "sau", -3, SurfaceType.GROUND, 1000);
				trySpawnSurface(world, rand, i, j, "gruzovik1", -3, SurfaceType.GROUND, 6500);
				trySpawnSurface(world, rand, i, j, "gruzovik2", -3, SurfaceType.GROUND, 6500);
				trySpawnSurface(world, rand, i, j, "sarai", -3, SurfaceType.GROUND, 6500);
				trySpawnSurface(world, rand, i, j, "kosmkorabl", -9, SurfaceType.GROUND, 5000);
				// Редкие постройки (расширены на все умеренные биомы)
				trySpawnSurface(world, rand, i, j, "aes1", -5, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "angar", -8, SurfaceType.GROUND, 4000);
				trySpawnSurface(world, rand, i, j, "angar2", -3, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "biblioteka", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "bitva", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "bolnichka", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "bunkerbravo", -21, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "bunkersovet", -23, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "bur", -1, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "cerkov", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "dotdom", -3, SurfaceType.GROUND, 6000);
				trySpawnSurface(world, rand, i, j, "fonar", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "gorntarelka", -2, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "jarbomba", -4, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "kotelnia", -2, SurfaceType.GROUND, 6000);
				trySpawnSurface(world, rand, i, j, "kpp", -4, SurfaceType.GROUND, 5000);
				trySpawnSurface(world, rand, i, j, "lep1", -2, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "lep2", -2, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "lep3", -2, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "muzey", -4, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "nach2", -2, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "palatka2", -19, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "plavilnia", -2, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "prigorod", -5, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "pro", -4, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "ptrk", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "radio3", -5, SurfaceType.GROUND, 6000);
				trySpawnSurface(world, rand, i, j, "ruini", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "sklad", -3, SurfaceType.GROUND, 3000);
				trySpawnSurface(world, rand, i, j, "tank2", -3, SurfaceType.GROUND, 5000);
				trySpawnSurface(world, rand, i, j, "tank3", -4, SurfaceType.GROUND, 5000);
				trySpawnSurface(world, rand, i, j, "traktor", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "transformator", -2, SurfaceType.GROUND, 5000);
				trySpawnSurface(world, rand, i, j, "tv", -2, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "tv2", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "zdanie1", -4, SurfaceType.GROUND, 5000);
				trySpawnSurface(world, rand, i, j, "zenitka", -3, SurfaceType.GROUND, 2400);
				trySpawnSurface(world, rand, i, j, "zapravka", -3, SurfaceType.GROUND, 15000);
				trySpawnSurface(world, rand, i, j, "zapravka1", -3, SurfaceType.GROUND, 15000);
				trySpawnSurface(world, rand, i, j, "zapravka2", -3, SurfaceType.GROUND, 15000);
			}

			// ОБЩИЕ НАЗЕМНЫЕ (любая суша)
			if (!isOcean) {
				trySpawnSurface(world, rand, i, j, "verst1", 0, SurfaceType.GROUND, 2000);
				trySpawnSurface(world, rand, i, j, "orbit", 0, SurfaceType.GROUND, 10000);
				trySpawnSurface(world, rand, i, j, "porcha", 0, SurfaceType.GROUND, 21000);
				trySpawnSurface(world, rand, i, j, "sirena", 0, SurfaceType.GROUND, 21000);
				trySpawnSurface(world, rand, i, j, "vulkan", 0, SurfaceType.GROUND, 10000);
			}

			// НЕБЕСНЫЕ СТРУКТУРЫ (Y + 110 над землёй)
			trySpawnSurface(world, rand, i, j, "derevo", 110, SurfaceType.ANY, 31000);
			trySpawnSurface(world, rand, i, j, "kosmkorabl", 110, SurfaceType.ANY, 10000);

			// ПОДЗЕМНЫЕ БРОНЕКОМНАТЫ И ДАНЖИ (исправлена высота: Y = 12..36)
			if (rand.nextInt(520) == 0) {
				String name = PODZEM_BRON[rand.nextInt(PODZEM_BRON.length)];
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				int y = 12 + rand.nextInt(25);
				new NbtStructureGenerator(name, 0, SurfaceType.ANY, true).generate(world, rand, new BlockPos(x, y, z));
			}

			if (rand.nextInt(900) == 0) {
				String name = PODZEM_DANJ[rand.nextInt(PODZEM_DANJ.length)];
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				int y = 12 + rand.nextInt(25);
				new NbtStructureGenerator(name, 0, SurfaceType.ANY, false).generate(world, rand, new BlockPos(x, y, z));
			}
						// ==========================================
			// 1.5. РУИНЫ ИЗ HBM RUINS PACK (средняя редкость, любые биомы суши)
			// ==========================================
			if (!isOcean) {
// Разрушенные посты и вышки с собаками (сделали в 5 раз реже, утопили слой травы на -3)
trySpawnSurface(world, rand, i, j, "aggressivedog1", -3, SurfaceType.GROUND, 15000);
trySpawnSurface(world, rand, i, j, "aggressivedog2", -3, SurfaceType.GROUND, 16000);
trySpawnSurface(world, rand, i, j, "aggressivedog3", -3, SurfaceType.GROUND, 16000);
trySpawnSurface(world, rand, i, j, "aggressivedog4", -3, SurfaceType.GROUND, 16000);
trySpawnSurface(world, rand, i, j, "aggressivedog5", -3, SurfaceType.GROUND, 18000);

// Довоенные и разрушенные радиоактивные дома (утопили на -3)
trySpawnSurface(world, rand, i, j, "atomichouse", -3, SurfaceType.GROUND, 6500);
trySpawnSurface(world, rand, i, j, "atomichousebroken1", -3, SurfaceType.GROUND, 6000);
trySpawnSurface(world, rand, i, j, "atomichousebroken2", -4, SurfaceType.GROUND, 5500);
trySpawnSurface(world, rand, i, j, "atomichousebroken3", -3, SurfaceType.GROUND, 6000);
trySpawnSurface(world, rand, i, j, "atomichouseradiation", -3, SurfaceType.GROUND, 6500);

				// Наблюдательные вышки (yOffset = -2)
				trySpawnSurface(world, rand, i, j, "observationtower1", -3, SurfaceType.GROUND, 3200);
				trySpawnSurface(world, rand, i, j, "observationtower2", -3, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "observationtower3", -3, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "observationtower4", -3, SurfaceType.GROUND, 4000);

				// Малые заброшенные дома с подвалом (yOffset = -3)
				trySpawnSurface(world, rand, i, j, "smallhouse1", -5, SurfaceType.GROUND, 3200);
				trySpawnSurface(world, rand, i, j, "smallhouse2", -5, SurfaceType.GROUND, 3200);
				trySpawnSurface(world, rand, i, j, "smallhouse3", -5, SurfaceType.GROUND, 3200);
				trySpawnSurface(world, rand, i, j, "smallhouse4", -5, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "smallhouse5", -5, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "smallhouse6", -5, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "smallhouse7", -5, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "smallhouse8", -5, SurfaceType.GROUND, 3800);
			}

			// Подземный радиоактивный бункер radiodanger (исправлена высота: Y = 14..38)
			if (rand.nextInt(3500) == 0) {
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				int y = 14 + rand.nextInt(25);
				new NbtStructureGenerator("radiodanger", 0, SurfaceType.ANY, true).generate(world, rand, new BlockPos(x, y, z));
			}
			// ==========================================
			// 1.6. ПОСТРОЙКИ ИЗ MORE STRUCTURES FOR HBM
			// ==========================================
			if (!isOcean) {
				trySpawnSurface(world, rand, i, j, "house_1", -1, SurfaceType.GROUND, 8000);
				trySpawnSurface(world, rand, i, j, "hospital", 0, SurfaceType.GROUND, 7000);
				trySpawnSurface(world, rand, i, j, "rad_tower", 0, SurfaceType.GROUND, 1500);
				trySpawnSurface(world, rand, i, j, "watch", 0, SurfaceType.GROUND, 4000);
				trySpawnSurface(world, rand, i, j, "well", -5, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "planes_atom", -1, SurfaceType.GROUND, 7000);
				trySpawnSurface(world, rand, i, j, "b2", 0, SurfaceType.GROUND, 6500);

				trySpawnSurface(world, rand, i, j, "lab", -11, SurfaceType.GROUND, 7500);
				trySpawnSurface(world, rand, i, j, "shelter", 0, SurfaceType.GROUND, 3500);
				trySpawnSurface(world, rand, i, j, "hidden_stasch", -4, SurfaceType.GROUND, 2400);
			}

			if (isCold) {
				trySpawnSurface(world, rand, i, j, "winter_shelter", -2, SurfaceType.GROUND, 450);
			}

			// Подземный бункер bunker (Y = 14..38)
			if (rand.nextInt(1000) == 0) {
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				int y = 14 + rand.nextInt(25);
				new NbtStructureGenerator("bunker", 0, SurfaceType.ANY, true).generate(world, rand, new BlockPos(x, y, z));
			}
		}

		
		// 2. АД (dimID == -1)
		if (dimID == -1 && rand.nextInt(15) == 0) {
			int x = i + 8 + rand.nextInt(16);
			int z = j + 8 + rand.nextInt(16);
			int y = findNetherFloor(world, x, z);
			if (y > 30 && y < 115) {
				String name = NETHER_STRUCTS[rand.nextInt(NETHER_STRUCTS.length)];
				int offset = name.equals("adzdan_1") ? -1 : 0;
				new NbtStructureGenerator(name, offset, SurfaceType.ANY, true).generate(world, rand, new BlockPos(x, y, z));
			}
		}

		// 3. ЭНД (dimID == 1)
		if (dimID == 1) {
			if (rand.nextInt(250) == 0) {
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				int y = 45 + rand.nextInt(55);
				String name = END_ISLAND_STRUCTS[rand.nextInt(END_ISLAND_STRUCTS.length)];
				new NbtStructureGenerator(name, 0, SurfaceType.ANY, false).generate(world, rand, new BlockPos(x, y, z));
			}
			if (rand.nextInt(1400) == 0) {
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				int y = 70 + rand.nextInt(40);
				new NbtStructureGenerator("endostrovmal1", 0, SurfaceType.ANY, false).generate(world, rand, new BlockPos(x, y, z));
			}
		}
	}

	private static void trySpawnSurface(World world, Random rand, int i, int j, String name, int yOffset, SurfaceType type, int chance) {
		if (chance > 0 && rand.nextInt(chance) == 0) {
			int x = i + 8 + rand.nextInt(16);
			int z = j + 8 + rand.nextInt(16);
			int y = world.getHeight(x, z);
			new NbtStructureGenerator(name, yOffset, type, true).generate(world, rand, new BlockPos(x, y, z));
		}
	}

	private static int findNetherFloor(World world, int x, int z) {
		for (int y = 110; y > 32; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			IBlockState state = world.getBlockState(pos);
			if (state.getBlock() == Blocks.NETHERRACK && world.isAirBlock(pos.up()) && world.isAirBlock(pos.up(2))) {
				return y + 1;
			}
		}
		return -1;
	}

	private static boolean isBiome(Biome biome, String name) {
		ResourceLocation loc = Biome.REGISTRY.getNameForObject(biome);
		return loc != null && loc.getPath().equals(name);
	}

	private static boolean areChunksSafe(World world, int i, int j) {
		for (int cx = i >> 4; cx <= (i + 31) >> 4; cx++) {
			for (int cz = j >> 4; cz <= (j + 31) >> 4; cz++) {
				if (!world.isChunkGeneratedAt(cx, cz)) {
					return false;
				}
			}
		}
		return true;
	}
}
