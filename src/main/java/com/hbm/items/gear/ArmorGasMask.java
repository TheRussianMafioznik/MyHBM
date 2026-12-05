package com.hbm.items.gear;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.hbm.handler.ArmorUtil;
import com.hbm.items.ModItems;
import com.hbm.lib.RefStrings;
import com.hbm.render.RenderHelper;
import com.hbm.render.model.ModelGasMask;
import com.hbm.render.model.ModelM65;
import com.hbm.util.ArmorRegistry.HazardClass;
import com.hbm.util.I18nUtil;

import api.hbm.item.IGasMask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ArmorGasMask extends ItemArmor implements IGasMask {

	@SideOnly(Side.CLIENT)
	private ModelGasMask modelGas;
	@SideOnly(Side.CLIENT)
	private ModelM65 modelM65;

	private static final ResourceLocation[] GOGGLE_BLURS = {
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_goggles_0.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_goggles_1.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_goggles_2.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_goggles_3.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_goggles_4.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_goggles_5.png")
	};

	private static final ResourceLocation[] GASMASK_BLURS = {
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_gasmask_0.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_gasmask_1.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_gasmask_2.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_gasmask_3.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_gasmask_4.png"),
			new ResourceLocation(RefStrings.MODID + ":textures/misc/overlay_gasmask_5.png")
	};

	public ArmorGasMask(ArmorMaterial materialIn, int renderIndexIn, EntityEquipmentSlot equipmentSlotIn, String s) {
		super(materialIn, renderIndexIn, equipmentSlotIn);
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setCreativeTab(CreativeTabs.COMBAT);

		ModItems.ALL_ITEMS.add(this);
	}

	@Override
	public EntityEquipmentSlot getEquipmentSlot(ItemStack stack) {
		return EntityEquipmentSlot.HEAD;
	}

	@Override
	public boolean isValidArmor(ItemStack stack, EntityEquipmentSlot armorType, Entity entity) {
		return armorType == EntityEquipmentSlot.HEAD;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, EntityEquipmentSlot armorSlot, ModelBiped _default) {
		if (armorSlot != EntityEquipmentSlot.HEAD) {
			return null;
		}

		if (this == ModItems.gas_mask) {
			if (this.modelGas == null) {
				this.modelGas = new ModelGasMask();
			}
			return this.modelGas;
		}
		if (this == ModItems.gas_mask_m65 || this == ModItems.hazmat_helmet_red || this == ModItems.hazmat_helmet_grey || this == ModItems.gas_mask_mono || this == ModItems.hazmat_paa_helmet) {
			if (this.modelM65 == null) {
				this.modelM65 = new ModelM65();
			}
			return this.modelM65;
		}
		return null;
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
		if (stack.getItem() == ModItems.gas_mask) {
			return RefStrings.MODID + ":textures/armor/GasMask.png";
		}
		if (stack.getItem() == ModItems.gas_mask_m65) {
			return RefStrings.MODID + ":textures/armor/ModelM65.png";
		}
		if (stack.getItem() == ModItems.gas_mask_mono) {
			return RefStrings.MODID + ":textures/armor/ModelM65Mono.png";
		}
		if (stack.getItem() == ModItems.hazmat_helmet) {
			return RefStrings.MODID + ":textures/armor/hazmat_1.png";
		}
		if (stack.getItem() == ModItems.hazmat_helmet_red) {
			return RefStrings.MODID + ":textures/armor/ModelHazRed.png";
		}
		if (stack.getItem() == ModItems.hazmat_helmet_grey) {
			return RefStrings.MODID + ":textures/armor/ModelHazGrey.png";
		}
		if (stack.getItem() == ModItems.hazmat_paa_helmet) {
			return RefStrings.MODID + ":textures/armor/ModelHazPaa.png";
		}
		return "hbm:textures/models/capes/CapeUnknown.png";
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void renderHelmetOverlay(ItemStack stack, EntityPlayer player, ScaledResolution resolution, float partialTicks) {
		if (this != ModItems.gas_mask && this != ModItems.gas_mask_m65 && this != ModItems.hazmat_helmet_red && this != ModItems.hazmat_helmet_grey) {
			return;
		}

		GlStateManager.disableDepth();
		GlStateManager.depthMask(false);
		GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.disableAlpha();

		int maxDamage = Math.max(stack.getMaxDamage(), 1);
		int stage = MathHelper.clamp((int) ((double) stack.getItemDamage() / (double) maxDamage * 6D), 0, 5);

		if (this == ModItems.gas_mask) {
			Minecraft.getMinecraft().getTextureManager().bindTexture(GASMASK_BLURS[stage]);
		} else {
			Minecraft.getMinecraft().getTextureManager().bindTexture(GOGGLE_BLURS[stage]);
		}

		RenderHelper.startDrawingTexturedQuads();
		RenderHelper.addVertexWithUV(0.0D, resolution.getScaledHeight(), -90.0D, 0.0D, 1.0D);
		RenderHelper.addVertexWithUV(resolution.getScaledWidth(), resolution.getScaledHeight(), -90.0D, 1.0D, 1.0D);
		RenderHelper.addVertexWithUV(resolution.getScaledWidth(), 0.0D, -90.0D, 1.0D, 0.0D);
		RenderHelper.addVertexWithUV(0.0D, 0.0D, -90.0D, 0.0D, 0.0D);
		RenderHelper.draw();
		GlStateManager.depthMask(true);
		GlStateManager.enableDepth();
		GlStateManager.enableAlpha();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
		super.addInformation(stack, worldIn, list, flagIn);
		ArmorUtil.addGasMaskTooltip(stack, worldIn, list, flagIn);
		List<HazardClass> haz = getBlacklist(stack);

		if (!haz.isEmpty()) {
			list.add("§c" + I18nUtil.resolveKey("hazard.neverProtects"));

			for (HazardClass clazz : haz) {
				list.add("§4 -" + I18nUtil.resolveKey(clazz.lang));
			}
		}
	}

	@Override
	public ArrayList<HazardClass> getBlacklist(ItemStack stack) {
		if (stack.getItem() == ModItems.gas_mask_mono) {
			return new ArrayList<>(Arrays.asList(HazardClass.GAS_CHLORINE, HazardClass.GAS_CORROSIVE, HazardClass.NERVE_AGENT, HazardClass.BACTERIA));
		} else if (stack.getItem() == ModItems.gas_mask || stack.getItem() == ModItems.gas_mask_m65) {
			return new ArrayList<>(Arrays.asList(HazardClass.GAS_CORROSIVE, HazardClass.NERVE_AGENT));
		} else {
			return new ArrayList<>();
		}
	}

	@Override
	public ItemStack getFilter(ItemStack stack) {
		return ArmorUtil.getGasMaskFilter(stack);
	}

	@Override
	public void installFilter(ItemStack stack, ItemStack filter) {
		ArmorUtil.installGasMaskFilter(stack, filter);
	}

	@Override
	public void damageFilter(ItemStack stack, int damage) {
		ArmorUtil.damageGasMaskFilter(stack, damage);
	}

	@Override
	public boolean isFilterApplicable(ItemStack stack, ItemStack filter) {
		return true;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		if (player.isSneaking()) {
			ItemStack stack = player.getHeldItem(hand);
			ItemStack filter = this.getFilter(stack);

			if (filter != null && !filter.isEmpty()) {
				ArmorUtil.removeFilter(stack);

				if (!player.inventory.addItemStackToInventory(filter)) {
					player.dropItem(filter, true, false);
				}
				return new ActionResult<>(EnumActionResult.SUCCESS, stack);
			}
		}
		return super.onItemRightClick(world, player, hand);
	}
}
