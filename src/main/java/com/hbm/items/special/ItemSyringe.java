package com.hbm.items.special;

import java.util.List;

import com.hbm.capability.HbmLivingProps;
import com.hbm.config.VersatileConfig;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.items.ModItems;
import com.hbm.items.armor.JetpackBase;
import com.hbm.items.weapon.ItemGunBase;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.potion.HbmPotion;
import com.hbm.util.I18nUtil;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemSyringe extends Item {

	public ItemSyringe(String s) {
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setCreativeTab(MainRegistry.controlTab);
		ModItems.ALL_ITEMS.add(this);
	}

	private static void giveOrDrop(EntityPlayer player, Item item) {
		ItemStack container = new ItemStack(item);
		if (!player.inventory.addItemStackToInventory(container)) {
			player.dropItem(container, false);
		}
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack held = player.getHeldItem(hand);

		if (this == ModItems.syringe_antidote && !VersatileConfig.hasPotionSickness(player)) {
			if (!world.isRemote) {
				player.clearActivePotions();
				VersatileConfig.applyPotionSickness(player, 5);

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_empty));
				}
				giveOrDrop(player, ModItems.syringe_empty);
			}
		} else if (this == ModItems.syringe_awesome) {
			if (!world.isRemote) {
				player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 50 * 20, 9));
				player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 50 * 20, 9));
				player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 50 * 20, 0));
				player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 50 * 20, 24));
				player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 50 * 20, 9));
				player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 50 * 20, 6));
				player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 50 * 20, 9));
				player.addPotionEffect(new PotionEffect(MobEffects.HEALTH_BOOST, 50 * 20, 9));
				player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 50 * 20, 4));
				player.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 5 * 20, 4));

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_empty));
				}
				giveOrDrop(player, ModItems.syringe_empty);
			}
		} else if (this == ModItems.syringe_poison) {
			if (!world.isRemote) {
				held.shrink(1);
				if (!held.isEmpty()) {
					giveOrDrop(player, ModItems.syringe_empty);
				}

				player.attackEntityFrom(world.rand.nextBoolean() ? ModDamageSource.euthanizedSelf : ModDamageSource.euthanizedSelf2, 30);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);

				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_empty));
				}
			}
		} else if (this == ModItems.syringe_metal_stimpak) {
			if (!world.isRemote) {
				player.heal(5);

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_metal_empty));
				}
				giveOrDrop(player, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_metal_medx) {
			if (!world.isRemote) {
				player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 4 * 60 * 20, 2));

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_metal_empty));
				}
				giveOrDrop(player, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_metal_psycho) {
			if (!world.isRemote) {
				player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 2 * 60 * 20, 0));
				player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 2 * 60 * 20, 0));

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_metal_empty));
				}
				giveOrDrop(player, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_metal_super) {
			if (!world.isRemote) {
				player.heal(25);
				player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 10 * 20, 0));

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				if (held.isEmpty()) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_metal_empty));
				}
				giveOrDrop(player, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.med_bag) {
			if (!world.isRemote) {
				player.setHealth(player.getMaxHealth());

				player.removePotionEffect(MobEffects.BLINDNESS);
				player.removePotionEffect(MobEffects.NAUSEA);
				player.removePotionEffect(MobEffects.MINING_FATIGUE);
				player.removePotionEffect(MobEffects.HUNGER);
				player.removePotionEffect(MobEffects.SLOWNESS);
				player.removePotionEffect(MobEffects.POISON);
				player.removePotionEffect(MobEffects.WEAKNESS);
				player.removePotionEffect(MobEffects.WITHER);
				player.removePotionEffect(HbmPotion.radiation);

				held.shrink(1);
				return ActionResult.newResult(EnumActionResult.SUCCESS, held);
			}
		} else if (this == ModItems.syringe_taint) {
			if (!world.isRemote) {
				player.addPotionEffect(new PotionEffect(HbmPotion.taint, 60 * 20, 0));
				player.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 5 * 20, 0));

				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				giveOrDrop(player, ModItems.syringe_metal_empty);
				giveOrDrop(player, ModItems.bottle2_empty);
			}
		} else if (this == ModItems.jetpack_tank && player.inventory.armorInventory.get(2).getItem() instanceof JetpackBase) {
			if (!world.isRemote) {
				ItemStack jetpack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
				JetpackBase jetItem = (JetpackBase) jetpack.getItem();

				if (jetItem.fuel != ModForgeFluids.kerosene) {
					return super.onItemRightClick(world, player, hand);
				}

				int fill = Math.min(JetpackBase.getFuel(jetpack) + 1000, jetItem.maxFuel);
				if (JetpackBase.getFuel(jetpack) == fill) {
					return ActionResult.newResult(EnumActionResult.SUCCESS, held);
				}

				JetpackBase.setFuel(jetpack, fill);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.jetpackTank, SoundCategory.PLAYERS, 1.0F, 1.0F);
				held.shrink(1);
				if (held.isEmpty()) {
					player.setHeldItem(hand, ItemStack.EMPTY);
				} else {
					ItemStack newStack = new ItemStack(held.getItem(), held.getCount(), held.getMetadata());
					newStack.setTagCompound(held.getTagCompound());
					player.setHeldItem(hand, newStack);
				}
			}
		} else if (this == ModItems.gun_kit_1 || this == ModItems.gun_kit_2) {
			if (!world.isRemote) {
				float repair = (this == ModItems.gun_kit_1) ? 0.1F : 0.5F;
				world.playSound(null, player.posX, player.posY, player.posZ, (this == ModItems.gun_kit_1) ? HBMSoundHandler.spray : HBMSoundHandler.repair, SoundCategory.PLAYERS, 1.0F, 1.0F);

				for (int i = 0; 10 > i; i++) {
					ItemStack gun = (i == 9) ? player.getHeldItemOffhand() : player.inventory.mainInventory.get(i);
					if (gun.getItem() instanceof ItemGunBase) {
						int full = ((ItemGunBase) gun.getItem()).mainConfig.durability;
						int wear = ItemGunBase.getItemWear(gun);
						int nWear = Math.max(0, (int) (wear - (full * repair)));
						ItemGunBase.setItemWear(gun, nWear);
					}
				}

				held.shrink(1);
			}
		} else if (this == ModItems.cbt_device) {
			if (!world.isRemote) {
				player.addPotionEffect(new PotionEffect(HbmPotion.bang, 30, 0));
				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.vice, SoundCategory.PLAYERS, 1.0F, 1.0F);
			}
		} else if (this == ModItems.syringe_mkunicorn) {
			if (!world.isRemote) {
				HbmLivingProps.setContagion(player, 3 * 60 * 60 * 20);
				held.shrink(1);
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.vice, SoundCategory.PLAYERS, 1.0F, 1.0F);
			}
		}

		return ActionResult.newResult(EnumActionResult.PASS, player.getHeldItem(hand));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean hasEffect(ItemStack stack) {
		return this == ModItems.syringe_awesome;
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		if (this == ModItems.syringe_awesome) {
			return EnumRarity.UNCOMMON;
		}
		if (this == ModItems.euphemium_stopper) {
			return EnumRarity.EPIC;
		}
		return EnumRarity.COMMON;
	}

	private static void returnToAttacker(EntityLivingBase attacker, Item emptyItem) {
		if (attacker instanceof EntityPlayer) {
			giveOrDrop((EntityPlayer) attacker, emptyItem);
		}
	}

	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase entity, EntityLivingBase attacker) {
		World world = entity.world;
		if (this == ModItems.syringe_antidote && !VersatileConfig.hasPotionSickness(entity)) {
			if (!world.isRemote) {
				entity.clearActivePotions();
				VersatileConfig.applyPotionSickness(entity, 5);
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_empty);
			}
		} else if (this == ModItems.syringe_awesome) {
			if (!world.isRemote) {
				entity.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 50 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 50 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 50 * 20, 0));
				entity.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 50 * 20, 24));
				entity.addPotionEffect(new PotionEffect(MobEffects.HASTE, 50 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.SPEED, 50 * 20, 6));
				entity.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 50 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.SATURATION, 50 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 50 * 20, 4));
				entity.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 5 * 20, 4));

				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_empty);
			}
		} else if (this == ModItems.syringe_poison) {
			if (!world.isRemote) {
				entity.attackEntityFrom(ModDamageSource.euthanized(attacker, attacker), 30);
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_empty);
			}
		} else if (this == ModItems.syringe_metal_stimpak) {
			if (!world.isRemote) {
				entity.heal(5);
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_metal_medx) {
			if (!world.isRemote) {
				entity.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 4 * 60 * 20, 2));
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_metal_psycho) {
			if (!world.isRemote) {
				entity.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 2 * 60 * 20, 0));
				entity.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 2 * 60 * 20, 0));
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_metal_super) {
			if (!world.isRemote) {
				entity.heal(25);
				entity.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 10 * 20, 0));
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_metal_empty);
			}
		} else if (this == ModItems.syringe_taint) {
			if (!world.isRemote) {
				entity.addPotionEffect(new PotionEffect(HbmPotion.taint, 60 * 20, 0));
				entity.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 5 * 20, 0));
				stack.shrink(1);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				returnToAttacker(attacker, ModItems.syringe_metal_empty);
				returnToAttacker(attacker, ModItems.bottle2_empty);
			}
		} else if (this == ModItems.euphemium_stopper) {
			if (!world.isRemote) {
				entity.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 30 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 30 * 20, 9));
				entity.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 30 * 20, 9));
			}
		} else if (this == ModItems.syringe_mkunicorn) {
			if (!world.isRemote) {
				HbmLivingProps.setContagion(entity, 3 * 60 * 60 * 20);
				world.playSound(null, entity.posX, entity.posY, entity.posZ, HBMSoundHandler.syringeUse, SoundCategory.PLAYERS, 1.0F, 1.0F);
				stack.shrink(1);
			}
		}

		return false;
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		if (this == ModItems.syringe_antidote) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.antidote"));
		} else if (this == ModItems.syringe_awesome) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.awesome"));
		} else if (this == ModItems.syringe_metal_stimpak) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.stimpak"));
		} else if (this == ModItems.syringe_metal_medx) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.medx"));
		} else if (this == ModItems.syringe_metal_psycho) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.psycho.1"));
			tooltip.add(I18nUtil.resolveKey("desc.syringe.psycho.2"));
		} else if (this == ModItems.syringe_metal_super) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.super.1"));
			tooltip.add(I18nUtil.resolveKey("desc.syringe.super.2"));
		} else if (this == ModItems.syringe_poison) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.poison"));
		} else if (this == ModItems.syringe_taint) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.taint.1"));
			tooltip.add(I18nUtil.resolveKey("desc.syringe.taint.2"));
			tooltip.add(I18nUtil.resolveKey("desc.syringe.taint.3"));
		} else if (this == ModItems.med_bag) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.med_bag.1"));
			tooltip.add(I18nUtil.resolveKey("desc.syringe.med_bag.2"));
		} else if (this == ModItems.gas_mask_filter_mono) {
			tooltip.add(I18nUtil.resolveKey("desc.syringe.filter_mono"));
		} else if (this == ModItems.syringe_mkunicorn) {
			tooltip.add(TextFormatting.RED + "?");
		}
	}
}
