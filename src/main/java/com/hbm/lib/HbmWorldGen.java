package com.hbm.lib;

import java.util.Random;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBedrockOreTE.TileEntityBedrockOre;
import com.hbm.blocks.generic.BlockStorageCrate;
import com.hbm.blocks.machine.PinkCloudBroadcaster;
import com.hbm.blocks.machine.SoyuzCapsule;
import com.hbm.config.BedrockOreJsonConfig;
import com.hbm.config.CompatibilityConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.config.WorldConfig;
import com.hbm.handler.WeightedRandomChestContentFrom1710;
import com.hbm.inventory.BedrockOreRegistry;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.TileEntitySafe;
import com.hbm.tileentity.machine.TileEntitySoyuzCapsule;
import com.hbm.world.Antenna;
import com.hbm.world.Barrel;
import com.hbm.world.Bunker;
import com.hbm.world.CrashedVertibird;
import com.hbm.world.DesertAtom001;
import com.hbm.world.Dud;
import com.hbm.world.Factory;
import com.hbm.world.Geyser;
import com.hbm.world.GeyserLarge;
import com.hbm.world.LibraryDungeon;
import com.hbm.world.NtmAddonStructures;
import com.hbm.world.OilBubble;
import com.hbm.world.OilSandBubble;
import com.hbm.world.Radio01;
import com.hbm.world.Relay;
import com.hbm.world.Satellite;
import com.hbm.world.Sellafield;
import com.hbm.world.Silo;
import com.hbm.world.Spaceship;
import com.hbm.world.Vertibird;
import com.hbm.world.dungeon.AncientTomb;
import com.hbm.world.dungeon.ArcticVault;
import com.hbm.world.feature.DepthDeposit;
import com.hbm.world.feature.OilSpot;
import com.hbm.world.generator.CellularDungeonFactory;
import com.hbm.world.generator.DungeonToolbox;

import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockMatcher;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

public class HbmWorldGen implements IWorldGenerator {

	private static final ThreadLocal<Boolean> IS_GENERATING = ThreadLocal.withInitial(() -> false);

	private int parseInt(Object e) {
		if(e == null)
			return 0;
		return (int) e;
	}

	private int fallbackInt(Object value, int fallback) {
		int result = parseInt(value);
		return result > 0 ? result : fallback;
	}

	@Override
	public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
		if(IS_GENERATING.get()) {
			return;
		}
		IS_GENERATING.set(true);
		try {
			generateOres(world, rand, chunkX * 16, chunkZ * 16);
			if(world.getWorldInfo().isMapFeaturesEnabled())
				generateStructures(world, rand, chunkX * 16, chunkZ * 16);
		} catch(final Throwable t) {
			System.out.println("NTM Worldgen Error " + t);
			t.printStackTrace();
		} finally {
			IS_GENERATING.set(false);
		}
	}

	public void generateOres(World world, Random rand, int i, int j) {
		int dimID = world.provider.getDimension();

		int dimOilcoalSpawn = parseInt(CompatibilityConfig.oilcoalSpawn.get(dimID));
		if(dimOilcoalSpawn > 0 && rand.nextInt(dimOilcoalSpawn) == 0) {
			DungeonToolbox.generateOre(world, rand, i, j, 1, 64, 32, 32, ModBlocks.ore_coal_oil);
		}

		int dimGasbubbleSpawn = parseInt(CompatibilityConfig.gasbubbleSpawn.get(dimID));
		if(dimGasbubbleSpawn > 0 && rand.nextInt(dimGasbubbleSpawn) == 0) {
			DungeonToolbox.generateOre(world, rand, i, j, 4, 64, 20, 10, ModBlocks.gas_flammable, Blocks.AIR);
		}

		int dimExplosivebubbleSpawn = parseInt(CompatibilityConfig.explosivebubbleSpawn.get(dimID));
		if(dimExplosivebubbleSpawn > 0 && rand.nextInt(dimExplosivebubbleSpawn) == 0) {
			DungeonToolbox.generateOre(world, rand, i, j, 4, 64, 20, 10, ModBlocks.gas_explosive, Blocks.AIR);
		}

		// Depth ore
		if(dimID == 0) {
			DepthDeposit.generateConditionOverworld(world, i, 0, 3, j, 5, 0.6D, ModBlocks.cluster_depth_iron, rand, 24);
			DepthDeposit.generateConditionOverworld(world, i, 0, 3, j, 5, 0.6D, ModBlocks.cluster_depth_titanium, rand, 32);
			DepthDeposit.generateConditionOverworld(world, i, 0, 3, j, 5, 0.6D, ModBlocks.cluster_depth_tungsten, rand, 32);
			DepthDeposit.generateConditionOverworld(world, i, 0, 3, j, 5, 0.8D, ModBlocks.ore_depth_cinnebar, rand, 16);
			DepthDeposit.generateConditionOverworld(world, i, 0, 3, j, 5, 0.8D, ModBlocks.ore_depth_zirconium, rand, 16);
			DepthDeposit.generateConditionOverworld(world, i, 0, 3, j, 5, 0.8D, ModBlocks.ore_depth_borax, rand, 16);
		}
		if(dimID == -1) {
			DepthDeposit.generateConditionNether(world, i, 0, 3, j, 7, 0.6D, ModBlocks.ore_depth_nether_neodymium, rand, 16);
			DepthDeposit.generateConditionNether(world, i, 125, 3, j, 7, 0.6D, ModBlocks.ore_depth_nether_neodymium, rand, 16);
			DepthDeposit.generateConditionNether(world, i, 0, 3, j, 7, 0.6D, ModBlocks.ore_depth_nether_nitan, rand, 16);
			DepthDeposit.generateConditionNether(world, i, 125, 3, j, 7, 0.6D, ModBlocks.ore_depth_nether_nitan, rand, 16);
			// Smoldering Rock
			for(int k = 0; k < 30; k++) {
				int x = i + rand.nextInt(16);
				int z = j + rand.nextInt(16);
				int d = 16 + rand.nextInt(96);

				for(int y = d - 5; y <= d; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if(world.getBlockState(pos.up()).getBlock() == Blocks.AIR && world.getBlockState(pos).getBlock() == Blocks.NETHERRACK)
						world.setBlockState(pos, ModBlocks.ore_nether_smoldering.getDefaultState());
				}
			}
		}

		// Gneiss
		DungeonToolbox.generateOre(world, rand, i, j, dimID == 0 ? 25 : 0, 6, 30, 10, ModBlocks.ore_gneiss_iron, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, dimID == 0 ? 10 : 0, 6, 30, 10, ModBlocks.ore_gneiss_gold, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.uraniumSpawn.get(dimID)) * 3, 6, 30, 10, ModBlocks.ore_gneiss_uranium, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.copperSpawn.get(dimID)) * 3, 6, 30, 10, ModBlocks.ore_gneiss_copper, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.asbestosSpawn.get(dimID)) * 3, 6, 30, 10, ModBlocks.ore_gneiss_asbestos, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.lithiumSpawn.get(dimID)), 6, 30, 10, ModBlocks.ore_gneiss_lithium, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.rareSpawn.get(dimID)), 6, 30, 10, ModBlocks.ore_gneiss_asbestos, ModBlocks.stone_gneiss);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.gassshaleSpawn.get(dimID)) * 3, 10, 30, 10, ModBlocks.ore_gneiss_gas, ModBlocks.stone_gneiss);

		// Normal ores
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.uraniumSpawn.get(dimID)), 5, 5, 20, ModBlocks.ore_uranium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.thoriumSpawn.get(dimID)), 5, 5, 25, ModBlocks.ore_thorium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.titaniumSpawn.get(dimID)), 6, 5, 30, ModBlocks.ore_titanium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.sulfurSpawn.get(dimID)), 8, 5, 30, ModBlocks.ore_sulfur);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.aluminiumSpawn.get(dimID)), 6, 5, 40, ModBlocks.ore_aluminium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.copperSpawn.get(dimID)), 6, 5, 45, ModBlocks.ore_copper);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.fluoriteSpawn.get(dimID)), 4, 5, 45, ModBlocks.ore_fluorite);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.niterSpawn.get(dimID)), 6, 5, 30, ModBlocks.ore_niter);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.tungstenSpawn.get(dimID)), 8, 5, 30, ModBlocks.ore_tungsten);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.leadSpawn.get(dimID)), 9, 5, 30, ModBlocks.ore_lead);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.berylliumSpawn.get(dimID)), 4, 5, 30, ModBlocks.ore_beryllium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.rareSpawn.get(dimID)), 5, 5, 20, ModBlocks.ore_rare);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.ligniteSpawn.get(dimID)), 24, 35, 25, ModBlocks.ore_lignite);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.asbestosSpawn.get(dimID)), 4, 16, 16, ModBlocks.ore_asbestos);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.cinnebarSpawn.get(dimID)), 4, 8, 16, ModBlocks.ore_cinnebar);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.cobaltSpawn.get(dimID)), 4, 4, 8, ModBlocks.ore_cobalt);

		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.ironClusterSpawn.get(dimID)), 6, 15, 45, ModBlocks.cluster_iron);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.titaniumClusterSpawn.get(dimID)), 6, 15, 30, ModBlocks.cluster_titanium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.aluminiumClusterSpawn.get(dimID)), 6, 15, 35, ModBlocks.cluster_aluminium);
		DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.copperClusterSpawn.get(dimID)), 6, 15, 20, ModBlocks.cluster_copper);

		// Special ores
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.reiiumSpawn.get(dimID)), 3, 14, 18, ModBlocks.ore_reiium);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.weidaniumSpawn.get(dimID)), 3, 14, 18, ModBlocks.ore_weidanium);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.australiumSpawn.get(dimID)), 3, 14, 18, ModBlocks.ore_australium);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.verticiumSpawn.get(dimID)), 3, 14, 18, ModBlocks.ore_verticium);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.unobtainiumSpawn.get(dimID)), 3, 14, 18, ModBlocks.ore_unobtainium);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.daffergonSpawn.get(dimID)), 3, 14, 18, ModBlocks.ore_daffergon);
        // Nether ores
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherUraniumSpawn.get(dimID)), 6, 0, 127, ModBlocks.ore_nether_uranium, Blocks.NETHERRACK);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherTungstenSpawn.get(dimID)), 10, 0, 127, ModBlocks.ore_nether_tungsten, Blocks.NETHERRACK);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherSulfurSpawn.get(dimID)), 12, 0, 127, ModBlocks.ore_nether_sulfur, Blocks.NETHERRACK);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherPhosphorusSpawn.get(dimID)), 6, 0, 127, ModBlocks.ore_nether_fire, Blocks.NETHERRACK);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherCoalSpawn.get(dimID)), 32, 16, 96, ModBlocks.ore_nether_coal, Blocks.NETHERRACK);
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherCobaltSpawn.get(dimID)), 6, 100, 26, ModBlocks.ore_nether_cobalt, Blocks.NETHERRACK);
        if(GeneralConfig.enablePlutoniumOre)
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.netherPlutoniumSpawn.get(dimID)), 4, 0, 127, ModBlocks.ore_nether_plutonium, Blocks.NETHERRACK);
        // End ores
        DungeonToolbox.generateOre(world, rand, i, j, parseInt(CompatibilityConfig.endTixiteSpawn.get(dimID)), 6, 0, 127, ModBlocks.ore_tikite, Blocks.END_STONE);
        if(dimID == 0 && GeneralConfig.enable528) {
        Random colRand = new Random(world.getSeed() + 5);
        int colX = (int) (colRand.nextGaussian() * 1500);
        int colZ = (int) (colRand.nextGaussian() * 1500);
        int colRange = 750;
        if(GeneralConfig.enable528ColtanDeposit) {
        for(int k = 0; k < 2; k++) {
        for(int r = 1; r <= 5; r++) {
        int randPosX = i + 8 + rand.nextInt(16);
        int randPosY = rand.nextInt(25) + 15;
        int randPosZ = j + 8 + rand.nextInt(16);
        int range = colRange / r;
												if(randPosX <= colX + range && randPosX >= colX - range && randPosZ <= colZ + range && randPosZ >= colZ - range) {
							DungeonToolbox.generateVein(world, rand, new BlockPos(randPosX, randPosY, randPosZ), ModBlocks.ore_coltan.getDefaultState(), 4, Blocks.STONE);
						}
					}
				}
			}
		}

		generateBedrockOil(world, rand, i, j, dimID);
		generateBedrockOre(world, rand, i, j, dimID);
	}

	private void generateAStructure(World world, Random rand, int i, int j, WorldGenerator structure, int chance) {
		if(chance > 0 && rand.nextInt(chance) == 0) {
			if(!areChunksGenerated(world, i, i + 31, j, j + 31)) {
				return;
			}
			int x = i + 8 + rand.nextInt(16);
			int z = j + 8 + rand.nextInt(16);
			int y = world.getHeight(x, z);
			structure.generate(world, rand, new BlockPos(x, y, z));
		}
	}


	private void generateBedrockOre(World world, Random rand, int i, int j, int dimID) {
		int dimBedrockOreFreq = parseInt(BedrockOreJsonConfig.dimOreRarity.get(dimID));
		if(dimBedrockOreFreq > 0 && rand.nextInt(dimBedrockOreFreq) == 0) {

			String oreName = BedrockOreRegistry.rollOreName(dimID, rand);
			if(oreName == null)
				return;
			int sqrsize = 2;
			for(int v = sqrsize; v >= -sqrsize; v--) {
				for(int w = sqrsize; w >= -sqrsize; w--) {
					for(int y = 6; y >= 0; y--) {
						if(rand.nextInt(4) == 0)
							continue;
						placeBedrockOre(world, new BlockPos(i + 8 + w, y, j + 8 + v), oreName);
					}
				}
			}
		}
	}

	private void placeBedrockOre(World world, BlockPos orePos, String oreName) {
		if(!isBedrock(world, orePos))
			return;
		world.setBlockState(orePos, ModBlocks.ore_bedrock_block.getDefaultState());
		TileEntity te = world.getTileEntity(orePos);
		if(te instanceof TileEntityBedrockOre) {
			((TileEntityBedrockOre) te).setOre(oreName);
		}
	}

	private boolean isBedrock(World world, BlockPos bPos) {
		IBlockState state = world.getBlockState(bPos);
		return state.getBlock().isReplaceableOreGen(state, world, bPos, BlockMatcher.forBlock(Blocks.BEDROCK));
	}

	private void generateBedrockOil(World world, Random rand, int i, int j, int dimID) {
		int dimBedrockOilFreq = parseInt(CompatibilityConfig.bedrockOilSpawn.get(dimID));
		if(dimBedrockOilFreq > 0 && rand.nextInt(dimBedrockOilFreq) == 0) {
			int randPosX = i + 5 + rand.nextInt(6);
			int randPosZ = j + 5 + rand.nextInt(6);

			for(int v = 5; v >= -5; v--) {
				for(int w = 5; w >= -5; w--) {
					for(int y = 6; y >= 0; y--) {
						BlockPos pos = new BlockPos(randPosX + w, y, randPosZ + v);
						if(isBedrock(world, pos)) {
							world.setBlockState(pos, ModBlocks.ore_bedrock_oil.getDefaultState());
						}
					}
				}
			}

			DungeonToolbox.generateOre(world, rand, i, j, 16, 8, 10, 50, ModBlocks.stone_porous);
			OilSpot.generateOilSpot(world, randPosX, randPosZ, 5, 50);
		}
	}

	private void generateSellafieldPool(World world, Random rand, int i, int j, int dimID) {
		int dimRadFreq = fallbackInt(CompatibilityConfig.radfreq.get(dimID), WorldConfig.radfreq);
		if(dimRadFreq > 0 && rand.nextInt(dimRadFreq) == 0) {
			int x = i + rand.nextInt(16);
			int z = j + rand.nextInt(16);

			double r = rand.nextInt(15) + 10;

			if(rand.nextInt(50) == 0)
				r = 50;

			int chunkRadius = ((int) Math.ceil(r) + 5);
			if(areChunksGenerated(world, x - chunkRadius, x + chunkRadius, z - chunkRadius, z + chunkRadius)) {
				new Sellafield().generate(world, rand, x, z, r, r * 0.35D);

				if(GeneralConfig.enableDebugMode)
					MainRegistry.logger.info("[Debug] Successfully spawned radiation hotspot at x=" + x + " z=" + z);
			}
		}
	}

	private void generateStructures(World world, Random rand, int i, int j) {
		int dimID = world.provider.getDimension();

		if(GeneralConfig.enableDungeons) {
			Biome biome = world.getBiome(new BlockPos(i + 8, 64, j + 8));
			float temp = biome.getDefaultTemperature();
			float rainfall = biome.getRainfall();
			boolean canRain = biome.canRain();

			if(temp >= 1F && rainfall > 1F) {
				generateAStructure(world, rand, i, j, new Radio01(), fallbackInt(CompatibilityConfig.radioStructure.get(dimID), WorldConfig.radioStructure));
			}
			if(dimID == 0) {
				// Антенна — в любом биоме, в 2.5 раза чаще
				int antennaChance = Math.max(100, fallbackInt(CompatibilityConfig.antennaStructure.get(dimID), WorldConfig.antennaStructure) * 2 / 5);
				generateAStructure(world, rand, i, j, new Antenna(), antennaChance);

				// Пустынный атом — в любом биоме (не только в пустыне), в 2 раза чаще
				int atomChance = Math.max(150, fallbackInt(CompatibilityConfig.atomStructure.get(dimID), WorldConfig.atomStructure) / 2);
				generateAStructure(world, rand, i, j, new DesertAtom001(), atomChance);
			}

			if(temp < 2F || temp > 1.0F) {
				generateAStructure(world, rand, i, j, new Relay(), fallbackInt(CompatibilityConfig.relayStructure.get(dimID), WorldConfig.relayStructure));
			}
			if(temp > 1.8F) {
				generateAStructure(world, rand, i, j, new Barrel(), fallbackInt(CompatibilityConfig.barrelStructure.get(dimID), WorldConfig.barrelStructure));
			}
			if(!canRain && temp >= 2F) {
				if(rand.nextInt(2) == 0) {
					generateAStructure(world, rand, i, j, new Vertibird(), fallbackInt(CompatibilityConfig.vertibirdStructure.get(dimID), WorldConfig.vertibirdStructure));
				} else {
					generateAStructure(world, rand, i, j, new CrashedVertibird(), fallbackInt(CompatibilityConfig.vertibirdStructure.get(dimID), WorldConfig.vertibirdStructure));
				}
			}
			if(temp < 1F || temp > 1.8F) {
				generateAStructure(world, rand, i, j, new Satellite(), fallbackInt(CompatibilityConfig.satelliteStructure.get(dimID), WorldConfig.satelliteStructure));
			}
			generateAStructure(world, rand, i, j, new Spaceship(), fallbackInt(CompatibilityConfig.spaceshipStructure.get(dimID), WorldConfig.spaceshipStructure));

			int dimBunker = fallbackInt(CompatibilityConfig.bunkerStructure.get(dimID), WorldConfig.bunkerStructure);
						if(dimBunker > 0 && rand.nextInt(dimBunker) == 0) {
				int x = i + 8 + rand.nextInt(6);
				int z = j + 8 + rand.nextInt(2);
				if(areChunksGenerated(world, i, i + 31, j, j + 31)) {
					int y = world.getHeight(x, z);
					new Bunker().generate(world, rand, new BlockPos(x, y, z));
				}
			}

			generateAStructure(world, rand, i, j, new Silo(), fallbackInt(CompatibilityConfig.siloStructure.get(dimID), WorldConfig.siloStructure));

			int dimFactory = fallbackInt(CompatibilityConfig.factoryStructure.get(dimID), WorldConfig.factoryStructure) *4;
			if(dimFactory > 0 && rand.nextInt(dimFactory) == 0) {
				int x = i + rand.nextInt(2);
				int z = j + rand.nextInt(4);

				if(areChunksGenerated(world, x, x + 14, z, z + 28)) {
					int y = world.getHeight(x, z);
					new Factory().generate(world, rand, new BlockPos(x, y, z));
				}
			}

			generateAStructure(world, rand, i, j, new Dud(), fallbackInt(CompatibilityConfig.dudStructure.get(dimID), WorldConfig.dudStructure));

			if(biome.getTempCategory() == Biome.TempCategory.WARM)
				generateSellafieldPool(world, rand, i, j, dimID);

			if(GeneralConfig.enableMines) {
				int dimMineFreq = fallbackInt(CompatibilityConfig.minefreq.get(dimID), WorldConfig.minefreq);
				if(dimMineFreq > 0 && rand.nextInt(dimMineFreq) == 0) {
					int x = i + rand.nextInt(16);
					int z = j + rand.nextInt(16);
					int y = world.getHeight(x, z);
					BlockPos pos = new BlockPos(x, y, z);

					if(world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) {
						world.setBlockState(pos, ModBlocks.mine_ap.getDefaultState());

						if(GeneralConfig.enableDebugMode)
							MainRegistry.logger.info("[Debug] Successfully spawned landmine at x=" + x + " y=" + y + " z=" + z);
					}
				}
			}

			int dimBroadcaster = fallbackInt(CompatibilityConfig.broadcaster.get(dimID), WorldConfig.broadcaster);
			if(dimBroadcaster > 0 && rand.nextInt(dimBroadcaster) == 0) {
				int x = i + rand.nextInt(16);
				int z = j + rand.nextInt(16);
				int y = world.getHeight(x, z);
				BlockPos pos = new BlockPos(x, y, z);

				if(world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) {
					world.setBlockState(pos, ModBlocks.broadcaster_pc.getDefaultState().withProperty(PinkCloudBroadcaster.FACING, EnumFacing.byIndex(rand.nextInt(4) + 2)), 2);

					if(GeneralConfig.enableDebugMode)
						MainRegistry.logger.info("[Debug] Successfully spawned corrupted broadcaster at x=" + x + " y=" + y + " z=" + z);
				}
			}
			int dimDungeonStructure = fallbackInt(CompatibilityConfig.dungeonStructure.get(dimID), WorldConfig.dungeonStructure);
			if(dimDungeonStructure > 0 && rand.nextInt(dimDungeonStructure) == 0) {
				int x = i + 8 + rand.nextInt(16);
				int y = rand.nextInt(256);
				int z = j + 8 + rand.nextInt(16);
				if(areChunksGenerated(world, i, i + 31, j, j + 31)) {
					new LibraryDungeon().generate(world, rand, new BlockPos(x, y, z));
				}
			}

			if(rainfall > 2F) {
				int dimGeyserWater = fallbackInt(CompatibilityConfig.geyserWater.get(dimID), WorldConfig.geyserWater);
				if(dimGeyserWater > 0 && rand.nextInt(dimGeyserWater) == 0) {
					int x = i + rand.nextInt(16);
					int z = j + rand.nextInt(16);
					int y = world.getHeight(x, z);
					BlockPos pos = new BlockPos(x, y, z);

					if(world.getBlockState(pos.down()).getBlock() == Blocks.GRASS)
						new Geyser().generate(world, rand, pos);
				}
			}

			if(temp > 1.8F && rainfall < 1F) {
				int dimGeyserChlorine = fallbackInt(CompatibilityConfig.geyserChlorine.get(dimID), WorldConfig.geyserChlorine);
				if(dimGeyserChlorine > 0 && rand.nextInt(dimGeyserChlorine) == 0) {
					int x = i + rand.nextInt(16);
					int z = j + rand.nextInt(16);
					int y = world.getHeight(x, z);
					BlockPos pos = new BlockPos(x, y, z);

					if(world.getBlockState(pos.down()).getBlock() == Blocks.SAND)
						new GeyserLarge().generate(world, rand, pos);
				}
			}

			int dimGeyserVapor = fallbackInt(CompatibilityConfig.geyserVapor.get(dimID), WorldConfig.geyserVapor);
			if(dimGeyserVapor > 0 && rand.nextInt(dimGeyserVapor) == 0) {
				int x = i + rand.nextInt(16);
				int z = j + rand.nextInt(16);
				int y = world.getHeight(x, z);
				BlockPos pos = new BlockPos(x, y - 1, z);

				if(world.getBlockState(pos).getBlock() == Blocks.STONE)
					world.setBlockState(pos, ModBlocks.geysir_vapor.getDefaultState());
			}

			int dimGeyserNether = fallbackInt(CompatibilityConfig.geyserNether.get(dimID), 2);
			if(dimGeyserNether > 0 && rand.nextInt(dimGeyserNether) == 0) {
				int x = i + rand.nextInt(16);
				int z = j + rand.nextInt(16);
				int d = 16 + rand.nextInt(96);

				for(int y = d - 5; y <= d; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if(world.getBlockState(pos.up()).getBlock() == Blocks.AIR && world.getBlockState(pos).getBlock() == Blocks.NETHERRACK)
						world.setBlockState(pos, ModBlocks.geysir_nether.getDefaultState());
				}
			}

			if(temp <= 1F) {
				int dimCapsuleStructure = fallbackInt(CompatibilityConfig.capsuleStructure.get(dimID), WorldConfig.capsuleStructure);
				if(dimCapsuleStructure > 0 && rand.nextInt(dimCapsuleStructure) == 0) {
					int x = i + rand.nextInt(16);
					int z = j + rand.nextInt(16);
					int y = world.getHeight(x, z) - 4;
					BlockPos pos = new BlockPos(x, y, z);

					if(world.getBlockState(pos.up()).isSideSolid(world, pos.up(), EnumFacing.UP)) {
						world.setBlockState(pos, ModBlocks.soyuz_capsule.getDefaultState().withProperty(SoyuzCapsule.RUSTY, true), 2);
						TileEntity te = world.getTileEntity(pos);

						if(te instanceof TileEntitySoyuzCapsule) {
							TileEntitySoyuzCapsule cap = (TileEntitySoyuzCapsule) te;
							cap.inventory.setStackInSlot(rand.nextInt(cap.inventory.getSlots()), new ItemStack(ModItems.record_glass));
						}

						if(GeneralConfig.enableDebugMode)
							MainRegistry.logger.info("[Debug] Successfully spawned capsule at x=" + x + " z=" + z);
					}
				}
			}

			if(rand.nextInt(1000) == 0) {
				int x = i + rand.nextInt(16);
				int z = j + rand.nextInt(16);

				boolean done = false;
				for(int k = 0; k < 256; k++) {
					BlockPos pos = new BlockPos(x, k, z);
					IBlockState state = world.getBlockState(pos);
					if(state.getBlock() == Blocks.LOG && state.getValue(BlockOldLog.VARIANT) == BlockPlanks.EnumType.OAK) {
						world.setBlockState(pos, ModBlocks.pink_log.getDefaultState());
						done = true;
					}
				}
				if(GeneralConfig.enableDebugMode && done)
					MainRegistry.logger.info("[Debug] Successfully spawned pink tree at x=" + x + " z=" + z);
			}

			if(GeneralConfig.enableVaults) {
				int dimVaultFreq = fallbackInt(CompatibilityConfig.vaultfreq.get(dimID), WorldConfig.vaultfreq);
				if(dimVaultFreq > 0 && rand.nextInt(dimVaultFreq) == 0) {
					int x = i + rand.nextInt(16);
					int z = j + rand.nextInt(16);
					int y = world.getHeight(x, z);
					BlockPos pos = new BlockPos(x, y, z);

					if(world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) {
						boolean set = world.setBlockState(pos, ModBlocks.safe.getDefaultState().withProperty(BlockStorageCrate.FACING, EnumFacing.byIndex(rand.nextInt(4) + 2)), 2);

						if(set) {
							TileEntity te = world.getTileEntity(pos);
							if(te instanceof TileEntitySafe) {
								TileEntitySafe safe = (TileEntitySafe) te;
								switch(rand.nextInt(10)) {
								case 0:
								case 1:
								case 2:
								case 3:
									WeightedRandomChestContentFrom1710.generateChestContents(rand, HbmChestContents.getLoot(10), safe, rand.nextInt(4) + 3);
									safe.setPins(rand.nextInt(999) + 1);
									safe.setMod(1);
									safe.lock();
									break;
								case 4:
								case 5:
								case 6:
									WeightedRandomChestContentFrom1710.generateChestContents(rand, HbmChestContents.getLoot(11), safe, rand.nextInt(3) + 2);
									safe.setPins(rand.nextInt(999) + 1);
									safe.setMod(0.1);
									safe.lock();
									break;
								case 7:
								case 8:
									WeightedRandomChestContentFrom1710.generateChestContents(rand, HbmChestContents.getLoot(12), safe, rand.nextInt(3) + 1);
									safe.setPins(rand.nextInt(999) + 1);
									safe.setMod(0.02);
									safe.lock();
									break;
								case 9:
									WeightedRandomChestContentFrom1710.generateChestContents(rand, HbmChestContents.getLoot(13), safe, rand.nextInt(2) + 1);
									safe.setPins(rand.nextInt(999) + 1);
									safe.setMod(0.0);
									safe.lock();
									break;
								}

								if(GeneralConfig.enableDebugMode)
									MainRegistry.logger.info("[Debug] Successfully spawned safe at x=" + x + " y=" + (y + 1) + " z=" + z);
							}
						}
					}
				}
			}

			int dimMeteorStructure = fallbackInt(CompatibilityConfig.meteorStructure.get(dimID), WorldConfig.meteorStructure);
			if(dimMeteorStructure > 0 && rand.nextInt(dimMeteorStructure) == 0) {
				int x = i + 8 + rand.nextInt(16);
				int z = j + 8 + rand.nextInt(16);
				if(areChunksGenerated(world, i, i + 31, j, j + 31)) {
					CellularDungeonFactory.meteor.generate(world, x, 12, z, rand);

					if(GeneralConfig.enableDebugMode)
						MainRegistry.logger.info("[Debug] Successfully spawned meteor dungeon at x=" + x + " y=10 z=" + z);

					int y = world.getHeight(x, z);
					int columnY = y;
					for(int y1 = y + 1; y1 > 1; y1--) {
						BlockPos checkPos = new BlockPos(x, y1, z);
						IBlockState checkState = world.getBlockState(checkPos);
						if(!checkState.getBlock().isReplaceable(world, checkPos) && checkState.isOpaqueCube()) {
							columnY = y1 + 1;
							break;
						}
					}

					for(int f = 0; f < 3; f++)
						world.setBlockState(new BlockPos(x, columnY + f, z), ModBlocks.meteor_pillar.getDefaultState().withProperty(BlockRotatedPillar.AXIS, EnumFacing.Axis.Y));
					world.setBlockState(new BlockPos(x, columnY + 3, z), ModBlocks.meteor_brick_chiseled.getDefaultState());

					for(int f = 0; f < 10; f++) {
						int sx = x + (int) (rand.nextGaussian() * 4);
						int sz = z + (int) (rand.nextGaussian() * 4);
						if(x == sx && sz == z)
							continue;
						y = world.getHeight(sx, sz);
						BlockPos skullPos = new BlockPos(sx, y, sz);

						if(world.getBlockState(skullPos.down()).isSideSolid(world, skullPos.down(), EnumFacing.UP)) {
							world.setBlockState(skullPos, Blocks.SKULL.getDefaultState().withProperty(BlockSkull.FACING, EnumFacing.UP));
							TileEntity te = world.getTileEntity(skullPos);

							if(te instanceof TileEntitySkull)
								((TileEntitySkull) te).setSkullRotation(rand.nextInt(16));
						}
					}
				}
			}

			if(biome.isHighHumidity() && biome.getDefaultTemperature() < 1.2 && biome.getDefaultTemperature() > 0.8) {
				int dimJungleStructure = fallbackInt(CompatibilityConfig.jungleStructure.get(dimID), WorldConfig.jungleStructure);
				if(dimJungleStructure > 0 && rand.nextInt(dimJungleStructure) == 0) {
					int x = i + 8 + rand.nextInt(16);
					int z = j + 8 + rand.nextInt(16);
					if(areChunksGenerated(world, i, i + 31, j, j + 31)) {
						CellularDungeonFactory.jungle.generate(world, x, 20, z, world.rand);
						CellularDungeonFactory.jungle.generate(world, x, 24, z, world.rand);
						CellularDungeonFactory.jungle.generate(world, x, 28, z, world.rand);

						if(GeneralConfig.enableDebugMode)
							MainRegistry.logger.info("[Debug] Successfully spawned jungle dungeon at x=" + x + " y=10 z=" + z);

						int y = world.getHeight(x, z);
						int columnY = y;
						for(int y1 = y + 1; y1 > 1; y1--) {
							BlockPos checkPos = new BlockPos(x, y1, z);
							IBlockState checkState = world.getBlockState(checkPos);
							if(!checkState.getBlock().isReplaceable(world, checkPos) && checkState.isOpaqueCube()) {
								columnY = y1 + 1;
								break;
							}
						}

						for(int f = 0; f < 3; f++)
							world.setBlockState(new BlockPos(x, columnY + f, z), ModBlocks.deco_titanium.getDefaultState());
						world.setBlockState(new BlockPos(x, columnY + 3, z), Blocks.REDSTONE_BLOCK.getDefaultState());
					}
				}
			}

			if(biome.getTempCategory() == Biome.TempCategory.COLD) {
				int dimArcticStructure = fallbackInt(CompatibilityConfig.arcticStructure.get(dimID), WorldConfig.arcticStructure);
				if(dimArcticStructure > 0 && rand.nextInt(dimArcticStructure) == 0) {
					int x = i + 8 + rand.nextInt(16);
					int z = j + 8 + rand.nextInt(16);
					if(areChunksGenerated(world, i, i + 31, j, j + 31)) {
int y = 16 + rand.nextInt(32);
new ArcticVault().trySpawn(world, x, y, z);
}
}
}
if(biome.getDefaultTemperature() >= 1.8F) {
int dimPyramidStructure = fallbackInt(CompatibilityConfig.pyramidStructure.get(dimID), WorldConfig.pyramidStructure);
if(dimPyramidStructure > 0 && rand.nextInt(dimPyramidStructure) == 0) {
int x = i + 8 + rand.nextInt(16);
int z = j + 8 + rand.nextInt(16);
if(areChunksGenerated(world, i, i + 31, j, j + 31)) {
int y = world.getHeight(x, z);
new AncientTomb().build(world, rand, x, y, z);
}
}
}
if(!biome.canRain() && biome.getDefaultTemperature() >= 1.8F) {
if(rand.nextInt(600) == 0) {
int x = i + rand.nextInt(16);
int z = j + rand.nextInt(16);
int y = world.getHeight(x, z);
int radius = 15 + rand.nextInt(31);
if(areChunksGenerated(world, x - radius, x + radius - 1, z - radius, z + radius - 1)) {
OilSandBubble.spawnOil(world, rand, x, y, z, radius);
}
}
}
NtmAddonStructures.generateAll(world, rand, i, j, dimID, biome);

}
if(rand.nextInt(25) == 0) {
int randPosX = i + rand.nextInt(16);
int randPosY = rand.nextInt(25);
int randPosZ = j + rand.nextInt(16);
int radius = 7 + rand.nextInt(9);
if(areChunksGenerated(world, randPosX - radius, randPosX + radius - 1, randPosZ - radius, randPosZ + radius - 1)) {
OilBubble.spawnOil(world, randPosX, randPosY, randPosZ, radius);
}
}
if(GeneralConfig.enableNITAN) {
int[] coords = new int[] { -10000, 0, 10000 };
for(int cx : coords) {
for(int cz : coords) {
if(cx == 0 && cz == 0)
continue;
if(i <= cx && i + 16 >= cx && j <= cz && j + 16 >= cz) {
BlockPos pos = new BlockPos(cx, 250, cz);
if(world.getBlockState(pos).getBlock() == Blocks.AIR) {
world.setBlockState(pos, Blocks.CHEST.getDefaultState());
TileEntity te = world.getTileEntity(pos);
if(te instanceof TileEntityChest) {
WeightedRandomChestContentFrom1710.generateChestContents(rand, HbmChestContents.getLoot(9), (TileEntityChest) te, 29);
}
}
}
}
}
}
}
private boolean areChunksGenerated(World world, int minX, int maxX, int minZ, int maxZ) {
int minChunkX = minX >> 4;
int maxChunkX = maxX >> 4;
int minChunkZ = minZ >> 4;
int maxChunkZ = maxZ >> 4;
for(int cx = minChunkX; cx <= maxChunkX; cx++) {
for(int cz = minChunkZ; cz <= maxChunkZ; cz++) {
if(!world.isChunkGeneratedAt(cx, cz)) {
return false;
}
}
}
return true;
}
}