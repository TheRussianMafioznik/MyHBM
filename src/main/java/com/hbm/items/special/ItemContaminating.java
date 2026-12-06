package com.hbm.items.special;

import java.util.List;

import com.hbm.blocks.generic.BlockClean;
import com.hbm.config.CompatibilityConfig;
import com.hbm.entity.effect.EntityFalloutUnderGround;
import com.hbm.util.I18nUtil;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@SuppressWarnings("deprecation")
public class ItemContaminating extends ItemHazard {

	private int burntime;
	private final int falloutBallRadius;

	public ItemContaminating(float radiation, String s) {
		super(radiation, s);
		this.falloutBallRadius = (int) Math.min(Math.sqrt(radiation) + 0.5D, 500);
	}

	public ItemContaminating(float radiation, boolean fire, String s) {
		super(radiation, fire, s);
		this.falloutBallRadius = (int) Math.min(Math.sqrt(radiation) + 0.5D, 500);
	}

	public ItemContaminating(float radiation, boolean fire, boolean blinding, String s) {
		super(radiation, fire, blinding, s);
		this.falloutBallRadius = (int) Math.min(Math.sqrt(radiation) + 0.5D, 500);
	}

	public ItemContaminating setBurnTime(int burntime) {
		this.burntime = burntime;
		return this;
	}

	@Override
	public boolean onEntityItemUpdate(EntityItem entityItem) {
		if (entityItem == null) {
			return false;
		}
		boolean m = this.module.onEntityItemUpdate(entityItem);
		if (!entityItem.world.isRemote && (entityItem.onGround || entityItem.isBurning()) && CompatibilityConfig.isWarDim(entityItem.world)) {
			if (isCleanGround(new BlockPos(entityItem.posX, entityItem.posY, entityItem.posZ), entityItem.world)) {
				return false;
			}
			if (falloutBallRadius > 1) {
				EntityFalloutUnderGround falloutBall = new EntityFalloutUnderGround(entityItem.world);
				falloutBall.posX = entityItem.posX;
				falloutBall.posY = entityItem.posY + 0.5F;
				falloutBall.posZ = entityItem.posZ;
				falloutBall.setScale(falloutBallRadius);
				entityItem.world.spawnEntity(falloutBall);
			}
			entityItem.setDead();
			return true;
		}
		return m;
	}

	public static boolean isCleanGround(BlockPos pos, World world) {
		BlockPos below = pos.down();
		Block b = world.getBlockState(below).getBlock();
		boolean isClean = b instanceof BlockClean;
		if (isClean) {
			BlockClean.getUsed(b, below, world);
		}
		return isClean;
	}

	@Override
	public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flagIn) {
		super.addInformation(stack, world, list, flagIn);
		if (falloutBallRadius > 1) {
			list.add("§2[" + I18nUtil.resolveKey("trait.contaminating") + "§2]");
			list.add(" §a" + I18nUtil.resolveKey("trait.contaminating.radius", falloutBallRadius));
		}
	}

	@Override
	public int getItemBurnTime(ItemStack itemStack) {
		return burntime;
	}
}
