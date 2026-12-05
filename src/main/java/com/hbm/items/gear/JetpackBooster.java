package com.hbm.items.gear;

import java.util.List;

import com.hbm.capability.HbmCapability;
import com.hbm.capability.HbmCapability.IHBMData;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.armor.JetpackBase;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.packet.AuxParticlePacketNT;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;

public class JetpackBooster extends JetpackBase {

	public JetpackBooster(ArmorMaterial materialIn, int renderIndexIn, EntityEquipmentSlot equipmentSlotIn, Fluid fuel, int maxFuel, String s) {
		super(materialIn, renderIndexIn, equipmentSlotIn, fuel, maxFuel, s);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		tooltip.add("High-powered vectorized jetpack.");
		tooltip.add("Highly increased fuel consumption.");
		super.addInformation(stack, worldIn, tooltip, flagIn);
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
		return "hbm:textures/armor/JetPack.png";
	}

	@Override
	public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
		IHBMData props = HbmCapability.getData(player);

		if (props.isJetpackActive() && getFuel(stack) > 0) {
			if (!world.isRemote) {
				NBTTagCompound data = new NBTTagCompound();
				data.setString("type", "jetpack");
				data.setInteger("player", player.getEntityId());
				data.setInteger("mode", 1);
				PacketThreading.createAllAroundThreadedPacket(
						new AuxParticlePacketNT(data, player.posX, player.posY, player.posZ),
						new TargetPoint(world.provider.getDimension(), player.posX, player.posY, player.posZ, 100));
			}

			if (player.motionY < 0.6D) {
				player.motionY += 0.1D;
			}

			Vec3d look = player.getLookVec();
			double speedSq = player.motionX * player.motionX + player.motionY * player.motionY + player.motionZ * player.motionZ;

			if (speedSq < 25.0D) {
				player.motionX += look.x * 0.25D;
				player.motionY += look.y * 0.25D;
				player.motionZ += look.z * 0.25D;
			}

			player.fallDistance = 0F;

			if (world.getTotalWorldTime() % 4 == 0) {
				world.playSound(null, player.posX, player.posY, player.posZ, HBMSoundHandler.flamethrowerShoot, SoundCategory.PLAYERS, 0.25F, 1.0F);
			}
			this.useUpFuel(player, stack, 1);
		}
	}
}
