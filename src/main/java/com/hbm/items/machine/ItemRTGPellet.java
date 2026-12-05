package com.hbm.items.machine;

import java.util.List;

import javax.annotation.CheckForNull;

import com.hbm.items.special.ItemHazard;
import com.hbm.util.BobMathUtil;
import com.hbm.util.I18nUtil;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

@SuppressWarnings("deprecation")
public class ItemRTGPellet extends ItemHazard {

	private static final int FACT_COUNT = 16;
	private static final Style FACT_STYLE = new Style().setColor(TextFormatting.YELLOW);

	private final short heat;
	private boolean doesDecay = false;
	private Item decayItem = null;
	private long halflife = 0;
	private long lifespan = 0;

	public ItemRTGPellet(int heatIn, float radiation, String s) {
		super(radiation, s);
		this.heat = (short) heatIn;
		this.setMaxStackSize(1);
	}

	public ItemRTGPellet setDecays(Item depleted, long halflife, int halflifes) {
		this.doesDecay = true;
		this.decayItem = depleted;
		this.halflife = halflife;
		this.lifespan = halflife * halflifes;
		return this;
	}

	public long getMaxLifespan() {
		return this.lifespan;
	}

	public long getHalfLife() {
		return this.halflife;
	}

	public short getHeat() {
		return this.heat;
	}

	@CheckForNull
	public Item getDecayItem() {
		return this.decayItem;
	}

	public boolean getDoesDecay() {
		return this.doesDecay;
	}

	public static ItemStack handleDecay(ItemStack stack, ItemRTGPellet instance) {
		if (instance.getDoesDecay()) {
			if (instance.getLifespan(stack) <= 0L) {
				return instance.getDecayItem() != null ? new ItemStack(instance.getDecayItem()) : ItemStack.EMPTY;
			}
			instance.decay(stack);
		}
		return stack;
	}

	public void decay(ItemStack stack) {
		if (stack != null && stack.getItem() instanceof ItemRTGPellet) {
			if (!((ItemRTGPellet) stack.getItem()).getDoesDecay()) {
				return;
			}
			long current = getLifespan(stack);
			if (!stack.hasTagCompound()) {
				stack.setTagCompound(new NBTTagCompound());
			}
			stack.getTagCompound().setLong("PELLET_DEPLETION", Math.max(current - 1L, 0L));
		}
	}

	public long getLifespan(ItemStack stack) {
		if (stack != null && stack.getItem() instanceof ItemRTGPellet) {
			NBTTagCompound nbt = stack.getTagCompound();
			if (nbt != null && nbt.hasKey("PELLET_DEPLETION")) {
				return nbt.getLong("PELLET_DEPLETION");
			}
			return getMaxLifespan();
		}
		return 0L;
	}

	public static double getDecay(ItemRTGPellet fuel, ItemStack stack) {
		if (fuel.getHalfLife() <= 0L) {
			return 1D;
		}
		return Math.pow(0.5, (double) (fuel.getMaxLifespan() - fuel.getLifespan(stack)) / (double) fuel.getHalfLife());
	}

	public static short getScaledPower(ItemRTGPellet fuel, ItemStack stack) {
		return (short) Math.ceil(fuel.getHeat() * getDecay(fuel, stack));
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand handIn) {
		if (!world.isRemote) {
			int factIndex = world.rand.nextInt(FACT_COUNT);
			player.sendMessage(new TextComponentTranslation("item.rtg_pellet.fact." + factIndex).setStyle(FACT_STYLE));
		}
		return super.onItemRightClick(world, player, handIn);
	}

	@Override
	public boolean showDurabilityBar(ItemStack stack) {
		return getDoesDecay() && getLifespan(stack) != getMaxLifespan();
	}

	@Override
	public double getDurabilityForDisplay(ItemStack stack) {
		return 1D - getDecay(this, stack);
	}

	@Override
	public void addInformation(ItemStack stack, World world, List<String> list, ITooltipFlag flagIn) {
		super.addInformation(stack, world, list, flagIn);
		list.add("§c" + I18nUtil.resolveKey("desc.item.rtgHeat", getScaledPower(this, stack)) + "§r");
		if (this.getDoesDecay()) {
			list.add("§aFuel left: " + ((long) (getDecay(this, stack) * 100000000D)) / 1000000D + "%§r");
			if (this.getDecayItem() != null) {
				list.add(I18nUtil.resolveKey("desc.item.rtgDecay", new ItemStack(this.getDecayItem()).getDisplayName()));
			}
			list.add("");
			list.add(String.format("%s / %s ticks", this.getLifespan(stack), this.getMaxLifespan()));
			final String[] halfLife = BobMathUtil.ticksToDate(this.getHalfLife());
			final String[] timeLeft = BobMathUtil.ticksToDate(this.getLifespan(stack));
			final String[] maxLife = BobMathUtil.ticksToDate(this.getMaxLifespan());
			list.add(String.format("§aHalf life:      %sy %sd %sh %sm %ss§r", (Object[]) halfLife));
			list.add(String.format("Time remaining: %sy %sd %sh %sm %ss", (Object[]) timeLeft));
			list.add(String.format("Decay Time:     %sy %sd %sh %sm %ss", (Object[]) maxLife));
		}
	}

	public String getData() {
		return String.format("%s (%s HE/t) %s", I18nUtil.resolveKey(getTranslationKey().concat(".name")), getHeat() * 5, (getDoesDecay() ? " (decays)" : ""));
	}
}
