package com.hbm.packet;

import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemForgeFluidIdentifier;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ItemFluidIDPacket implements IMessage {

	private ItemStack stack = ItemStack.EMPTY;

	public ItemFluidIDPacket() {
	}

	public ItemFluidIDPacket(ItemStack stack) {
		this.stack = stack != null ? stack : ItemStack.EMPTY;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.stack = ByteBufUtils.readItemStack(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		ByteBufUtils.writeItemStack(buf, this.stack);
	}

	public static class Handler implements IMessageHandler<ItemFluidIDPacket, IMessage> {

		@Override
		public IMessage onMessage(ItemFluidIDPacket m, MessageContext ctx) {
			EntityPlayerMP p = ctx.getServerHandler().player;
			if (m.stack == null || m.stack.isEmpty() || !(m.stack.getItem() instanceof ItemForgeFluidIdentifier)) {
				return null;
			}

			p.getServerWorld().addScheduledTask(() -> {
				ItemStack main = p.getHeldItemMainhand();
				ItemStack off = p.getHeldItemOffhand();
				boolean hasMain = main.getItem() == ModItems.forge_fluid_identifier;
				boolean hasOff = off.getItem() == ModItems.forge_fluid_identifier;

				if (!hasMain && !hasOff) {
					return;
				}

				if (hasMain && hasOff) {
					p.closeScreen();
					p.sendMessage(new TextComponentTranslation("chat.fluid_id.both_hands").setStyle(new Style().setColor(TextFormatting.RED)));
					return;
				}

				EnumHand hand = hasMain ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND;
				ItemStack target = hasMain ? main : off;
				NBTTagCompound incomingTag = m.stack.getTagCompound();
				if (incomingTag != null && incomingTag.hasKey("fluidtype")) {
					NBTTagCompound targetTag = target.getTagCompound();
					if (targetTag == null) {
						targetTag = new NBTTagCompound();
						target.setTagCompound(targetTag);
					}
					targetTag.setString("fluidtype", incomingTag.getString("fluidtype"));
					p.setHeldItem(hand, target);
				}
			});

			return null;
		}
	}
}
