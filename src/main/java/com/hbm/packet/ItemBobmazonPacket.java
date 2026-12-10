package com.hbm.packet;

import java.util.List;
import java.util.Random;

import com.hbm.entity.missile.EntityBobmazon;
import com.hbm.handler.BobmazonOfferFactory;
import com.hbm.inventory.gui.GUIScreenBobmazon.Offer;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;

import io.netty.buffer.ByteBuf;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ItemBobmazonPacket implements IMessage {

	private int offer = -1;

	public ItemBobmazonPacket() {
	}

	public ItemBobmazonPacket(EntityPlayer player, Offer offer) {
		List<Offer> list = getCatalogOffers(player.getHeldItemMainhand().getItem(), player.getHeldItemOffhand().getItem());
		if (list != null) {
			this.offer = list.indexOf(offer);
		}
	}

	private static List<Offer> getCatalogOffers(Item mainHand, Item offHand) {
		if (mainHand == ModItems.bobmazon_materials || offHand == ModItems.bobmazon_materials) {
			return BobmazonOfferFactory.materials;
		}
		if (mainHand == ModItems.bobmazon_machines || offHand == ModItems.bobmazon_machines) {
			return BobmazonOfferFactory.machines;
		}
		if (mainHand == ModItems.bobmazon_weapons || offHand == ModItems.bobmazon_weapons) {
			return BobmazonOfferFactory.weapons;
		}
		if (mainHand == ModItems.bobmazon_tools || offHand == ModItems.bobmazon_tools) {
			return BobmazonOfferFactory.tools;
		}
		if (mainHand == ModItems.bobmazon_hidden || offHand == ModItems.bobmazon_hidden) {
			return BobmazonOfferFactory.special;
		}
		return null;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.offer = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(this.offer);
	}

	public static class Handler implements IMessageHandler<ItemBobmazonPacket, IMessage> {

		@Override
		public IMessage onMessage(ItemBobmazonPacket m, MessageContext ctx) {
			EntityPlayerMP p = ctx.getServerHandler().player;

			p.getServerWorld().addScheduledTask(() -> {
				World world = p.world;

				List<Offer> list = getCatalogOffers(p.getHeldItemMainhand().getItem(), p.getHeldItemOffhand().getItem());
				Offer offer = (list != null && m.offer >= 0 && list.size() > m.offer) ? list.get(m.offer) : null;

				if (offer == null) {
					p.sendMessage(new TextComponentTranslation("chat.bobmazon.failsafe.1"));
					p.sendMessage(new TextComponentTranslation("chat.bobmazon.failsafe.2"));
					p.attackEntityFrom(ModDamageSource.nuclearBlast, 1000);
					p.motionY = 2.0D;
					return;
				}

				ItemStack stack = offer.offer.copy();
				Advancement req = offer.requirement.getAchievement();

				if ((req != null && p.getAdvancements().getProgress(req).isDone()) || p.capabilities.isCreativeMode) {
					if (countCaps(p) >= offer.cost || p.capabilities.isCreativeMode) {
						if (!p.capabilities.isCreativeMode) {
							payCaps(p, offer.cost);
							p.inventoryContainer.detectAndSendChanges();
						}

						Random rand = world.rand;
						EntityBobmazon bob = new EntityBobmazon(world);
						bob.posX = p.posX + rand.nextGaussian() * 10;
						bob.posY = 300;
						bob.posZ = p.posZ + rand.nextGaussian() * 10;
						bob.payload = stack;

						world.spawnEntity(bob);
					} else {
						p.sendMessage(new TextComponentTranslation("chat.bobmazon.broke"));
					}
				} else {
					p.sendMessage(new TextComponentTranslation("chat.bobmazon.noob"));
				}
			});

			return null;
		}

		private static boolean isCapItem(Item item) {
			return item == ModItems.cap_fritz ||
					item == ModItems.cap_korl ||
					item == ModItems.cap_nuka ||
					item == ModItems.cap_quantum ||
					item == ModItems.cap_rad ||
					item == ModItems.cap_sparkle ||
					item == ModItems.cap_star ||
					item == ModItems.cap_sunset;
		}

		private static int countCaps(EntityPlayer player) {
			int count = 0;
			for (int i = 0; player.inventory.getSizeInventory() > i; i++) {
				ItemStack stack = player.inventory.getStackInSlot(i);
				if (!stack.isEmpty() && isCapItem(stack.getItem())) {
					count += stack.getCount();
				}
			}
			return count;
		}

		private static void payCaps(EntityPlayer player, int price) {
			if (0 >= price) {
				return;
			}
			for (int i = 0; player.inventory.getSizeInventory() > i; i++) {
				ItemStack stack = player.inventory.getStackInSlot(i);
				if (!stack.isEmpty() && isCapItem(stack.getItem())) {
					int take = Math.min(stack.getCount(), price);
					player.inventory.decrStackSize(i, take);
					price -= take;
					if (0 >= price) {
						return;
					}
				}
			}
		}
	}
}
