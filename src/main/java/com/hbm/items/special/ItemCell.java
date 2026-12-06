package com.hbm.items.special;

import java.util.List;

import com.hbm.config.BombConfig;
import com.hbm.config.WeaponConfig;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.forgefluid.HbmFluidContainer;
import com.hbm.forgefluid.HbmFluidHandlerCell;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.items.ModItems;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemCell extends Item {

	public ItemCell(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setMaxDamage(1000);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public boolean hasContainerItem(ItemStack stack) {
		return !isEmptyCell(stack);
	}

	@Override
	public ItemStack getContainerItem(ItemStack itemStack) {
		if (isEmptyCell(itemStack)) {
			return ItemStack.EMPTY;
		}
		ItemStack empty = new ItemStack(ModItems.cell, 1, 0);
		empty.setTagCompound(new NBTTagCompound());
		return empty;
	}

	@Override
	public boolean onEntityItemUpdate(EntityItem entityItem) {
		if ((entityItem.onGround || entityItem.isBurning()) && WeaponConfig.dropCell) {
			ItemStack stack = entityItem.getItem();
			if (stack.getItem() != ModItems.cell) {
				return false;
			}
			FluidStack fluidStack = FluidUtil.getFluidContained(stack);
			if (fluidStack == null || fluidStack.amount <= 0) {
				return false;
			}
			Fluid fluid = fluidStack.getFluid();
			float ratio = fluidStack.amount / 1000.0F;

			if (fluid == ModForgeFluids.aschrab) {
				if (!entityItem.world.isRemote) {
					entityItem.setDead();
					entityItem.world.playSound(null, entityItem.posX, entityItem.posY, entityItem.posZ, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.AMBIENT, 100.0F, entityItem.world.rand.nextFloat() * 0.1F + 0.9F);
					EntityNukeExplosionMK3 entity = new EntityNukeExplosionMK3(entityItem.world);
					entity.posX = entityItem.posX;
					entity.posY = entityItem.posY;
					entity.posZ = entityItem.posZ;
					if (!EntityNukeExplosionMK3.isJammed(entityItem.world, entity)) {
						int radius = (int) (BombConfig.aSchrabRadius * ratio);
						entity.destructionRange = radius;
						entity.speed = 25;
						entity.coefficient = 1.0F;
						entity.waste = false;

						entityItem.world.spawnEntity(entity);

						EntityCloudFleija cloud = new EntityCloudFleija(entityItem.world, radius);
						cloud.posX = entityItem.posX;
						cloud.posY = entityItem.posY;
						cloud.posZ = entityItem.posZ;
						entityItem.world.spawnEntity(cloud);
					}
				}
				return true;
			}
			if (fluid == ModForgeFluids.amat) {
				if (!entityItem.world.isRemote) {
					entityItem.setDead();
					entityItem.world.createExplosion(entityItem, entityItem.posX, entityItem.posY, entityItem.posZ, (float) BombConfig.amat * ratio, true);
				}
				return true;
			}
		}
		return false;
	}
	@Override
	public int getItemStackLimit(ItemStack stack) {
		return isFullOrEmpty(stack) ? 64 : 1;
	}

		@Override
	public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
		if (!(entityIn instanceof EntityLivingBase)) {
			return;
		}
		super.onUpdate(stack, worldIn, entityIn, itemSlot, isSelected);
		FluidStack fs = FluidUtil.getFluidContained(stack);
		if (fs == null || 0 >= fs.amount) {
			return;
		}
		Fluid f = fs.getFluid();
		EntityLivingBase living = (EntityLivingBase) entityIn;

		if (f == ModForgeFluids.tritium) {
			ContaminationUtil.contaminate(living, HazardType.RADIATION, ContaminationType.CREATIVE, 0.5F / 20F);
		} else if (f == ModForgeFluids.sas3) {
			ContaminationUtil.contaminate(living, HazardType.RADIATION, ContaminationType.CREATIVE, 20F / 20F);
			living.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 100, 0));
		} else if (f == ModForgeFluids.uf6) {
			ContaminationUtil.contaminate(living, HazardType.RADIATION, ContaminationType.CREATIVE, 2F / 20F);
		} else if (f == ModForgeFluids.puf6) {
			ContaminationUtil.contaminate(living, HazardType.RADIATION, ContaminationType.CREATIVE, 10F / 20F);
		} else if (f == ModForgeFluids.balefire) {
			ContaminationUtil.contaminate(living, HazardType.RADIATION, ContaminationType.CREATIVE, 100F / 20F);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemStackDisplayName(ItemStack stack) {
		FluidStack f = FluidUtil.getFluidContained(stack);
		if (f != null && f.getFluid() != null) {
			HbmFluidContainer.Entry entry = HbmFluidContainer.CELL.getEntry(f.getFluid());
			if (entry != null) {
				return I18n.format(entry.translateKey);
			}
		}
		return I18n.format("item.cell_empty.name");
	}

	@Override
	public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
		if (tab == this.getCreativeTab() || tab == CreativeTabs.SEARCH) {
			for (Fluid f : HbmFluidContainer.CELL.getFluids()) {
				ItemStack stack = new ItemStack(this, 1, 0);
				stack.setTagCompound(new NBTTagCompound());
				if (f != null) {
					stack.getTagCompound().setTag(HbmFluidHandlerCell.FLUID_NBT_KEY, new FluidStack(f, 1000).writeToNBT(new NBTTagCompound()));
				}
				items.add(stack);
			}
		}
	}

	@Override
	public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flagIn) {
		FluidStack fs = FluidUtil.getFluidContained(stack);
		if (fs == null || fs.amount <= 0) {
			return;
		}
		Fluid f = fs.getFluid();

		if (f == ModForgeFluids.amat) {
			tooltip.add("§eExposure to matter will lead to violent annihilation!§r");
			tooltip.add("§c[Dangerous Drop]§r");
		} else if (f == ModForgeFluids.aschrab) {
			tooltip.add("§eExposure to matter will create a fólkvangr field!§r");
			tooltip.add("§c[Dangerous Drop]§r");
		} else if (f == ModForgeFluids.tritium) {
			tooltip.add("§a[Radioactive]§r");
			tooltip.add("§e0.5 RAD/s§r");
		} else if (f == ModForgeFluids.uf6) {
			tooltip.add("§a[Radioactive]§r");
			tooltip.add("§e2.0 RAD/s§r");
		} else if (f == ModForgeFluids.puf6) {
			tooltip.add("§a[Radioactive]§r");
			tooltip.add("§e10.0 RAD/s§r");
		} else if (f == ModForgeFluids.sas3) {
			tooltip.add("§a[Radioactive]§r");
			tooltip.add("§e20.0 RAD/s§r");
			tooltip.add("§3[Blinding]§r");
		} else if (f == ModForgeFluids.balefire) {
			tooltip.add("§a[Radioactive]§r");
			tooltip.add("§e100.0 RAD/s§r");
		}
	}

	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, NBTTagCompound nbt) {
		if (stack.getTagCompound() == null) {
			stack.setTagCompound(new NBTTagCompound());
		}
		return new HbmFluidHandlerCell(stack, 1000);
	}

	public static boolean isFullCell(ItemStack stack, Fluid fluid) {
		if (stack != null && stack.getItem() instanceof ItemCell) {
			FluidStack fs = FluidUtil.getFluidContained(stack);
			return fs != null && fs.getFluid() == fluid && fs.amount == 1000;
		}
		return false;
	}

	public static boolean isEmptyCell(ItemStack stack) {
		if (stack != null && stack.getItem() == ModItems.cell) {
			NBTTagCompound tag = stack.getTagCompound();
			if (tag == null) {
				return true;
			}
			FluidStack s = FluidStack.loadFluidStackFromNBT(tag.getCompoundTag(HbmFluidHandlerCell.FLUID_NBT_KEY));
			return s == null || s.amount <= 0;
		}
		return false;
	}

	public static boolean hasFluid(ItemStack stack, Fluid f) {
		if (stack != null && stack.getItem() == ModItems.cell) {
			FluidStack fs = FluidUtil.getFluidContained(stack);
			return fs != null && fs.getFluid() == f && fs.amount > 0;
		}
		return false;
	}

	public static ItemStack getFullCell(Fluid fluid, int amount) {
		if (HbmFluidContainer.CELL.contains(fluid)) {
			ItemStack stack = new ItemStack(ModItems.cell, amount, 0);
			stack.setTagCompound(new NBTTagCompound());
			stack.getTagCompound().setTag(HbmFluidHandlerCell.FLUID_NBT_KEY, new FluidStack(fluid, 1000).writeToNBT(new NBTTagCompound()));
			return stack;
		}
		return ItemStack.EMPTY;
	}

	public static ItemStack getFullCell(Fluid fluid) {
		return getFullCell(fluid, 1);
	}

	public static boolean isFullOrEmpty(ItemStack stack) {
		if (stack.getItem() == ModItems.cell) {
			NBTTagCompound tag = stack.getTagCompound();
			if (tag == null) {
				return true;
			}
			FluidStack f = FluidStack.loadFluidStackFromNBT(tag.getCompoundTag(HbmFluidHandlerCell.FLUID_NBT_KEY));
			return f == null || f.amount == 1000 || f.amount == 0;
		}
		return false;
	}

	public static boolean hasEmptyCell(EntityPlayer player) {
		InventoryPlayer inv = player.inventory;
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			if (isEmptyCell(inv.getStackInSlot(i))) {
				return true;
			}
		}
		return false;
	}

	public static void consumeEmptyCell(EntityPlayer player) {
		InventoryPlayer inv = player.inventory;
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			if (isEmptyCell(inv.getStackInSlot(i))) {
				inv.getStackInSlot(i).shrink(1);
				return;
			}
		}
	}
}
