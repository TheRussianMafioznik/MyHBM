package com.hbm.handler;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.IOUtils;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.RefStrings;
import com.hbm.main.MainRegistry;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class MultiblockBBHandler {

	public static final MultiblockBounds FENSU_BOUNDS = load(new ResourceLocation(RefStrings.MODID, "multiblock_bounds/bb_fensu0.mbb"));

	public static final Map<Block, MultiblockBounds> REGISTRY = new HashMap<>();

	public static MultiblockBounds load(ResourceLocation loc) {
		String path = "/assets/" + loc.getNamespace() + "/" + loc.getPath();
		try (InputStream s = MainRegistry.class.getResourceAsStream(path)) {
			if (s == null) {
				MainRegistry.logger.warn("Multiblock bounds resource not found: {}", path);
				return null;
			}
			byte[] bytes = IOUtils.toByteArray(s);
			if (bytes.length < 8) {
				MainRegistry.logger.warn("Multiblock bounds file is empty or truncated ({} bytes): {}", bytes.length, path);
				return null;
			}
			return parse(ByteBuffer.wrap(bytes), path);
		} catch (Exception e) {
			MainRegistry.logger.warn("Failed to parse multiblock bounds {}: {}", path, e.toString());
		}
		return null;
	}

	private static MultiblockBounds parse(ByteBuffer buf, String path) {
		buf.order(ByteOrder.LITTLE_ENDIAN);
		int boxCount = buf.getInt();
		int numBlocks = buf.getInt();

		if (boxCount < 0 || numBlocks < 0 || boxCount > 10000 || numBlocks > 10000) {
			MainRegistry.logger.warn("Invalid header in multiblock bounds {} (boxes={}, blocks={})", path, boxCount, numBlocks);
			return null;
		}

		AxisAlignedBB[] boundingBoxes = new AxisAlignedBB[boxCount];
		Map<BlockPos, AxisAlignedBB[]> blocks = new HashMap<>();

		for (int i = 0; i < boundingBoxes.length; i++) {
			if (buf.remaining() < 24) {
				MainRegistry.logger.warn("Truncated bounding boxes in {}", path);
				return null;
			}
			boundingBoxes[i] = new AxisAlignedBB(buf.getFloat(), buf.getFloat(), buf.getFloat(), buf.getFloat(), buf.getFloat(), buf.getFloat());
		}
		for (int i = 0; i < numBlocks; i++) {
			if (buf.remaining() < 16) {
				MainRegistry.logger.warn("Truncated block entry in {}", path);
				return null;
			}
			BlockPos pos = new BlockPos(buf.getFloat(), buf.getFloat(), buf.getFloat());
			int subCount = buf.getInt();
			if (subCount < 0 || buf.remaining() < subCount * 24) {
				MainRegistry.logger.warn("Truncated sub-boxes in {}", path);
				return null;
			}
			AxisAlignedBB[] blockBoxes = new AxisAlignedBB[subCount];
			for (int j = 0; j < blockBoxes.length; j++) {
				blockBoxes[j] = new AxisAlignedBB(buf.getFloat(), buf.getFloat(), buf.getFloat(), buf.getFloat(), buf.getFloat(), buf.getFloat());
			}
			blocks.put(pos, blockBoxes);
		}

		return new MultiblockBounds(boundingBoxes, blocks);
	}

	public static void init() {
		if (FENSU_BOUNDS != null) {
			REGISTRY.put(ModBlocks.machine_fensu, FENSU_BOUNDS);
		}
	}

	public static class MultiblockBounds {
		public AxisAlignedBB[] boxes;
		public Map<BlockPos, AxisAlignedBB[]> blocks;

		public MultiblockBounds(AxisAlignedBB[] boxes, Map<BlockPos, AxisAlignedBB[]> blocks) {
			this.boxes = boxes;
			this.blocks = blocks;
		}
	}
}
