package com.hbm.packet;

import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemAssemblyTemplate;
import com.hbm.items.machine.ItemCassette;
import com.hbm.items.machine.ItemChemistryTemplate;
import com.hbm.items.machine.ItemForgeFluidIdentifier;
import com.hbm.lib.Library;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ItemFolderPacket implements IMessage {

	private ItemStack stack = ItemStack.EMPTY;

	public ItemFolderPacket() {
	}

	public ItemFolderPacket(ItemStack stack) {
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

	public static class Handler implements IMessageHandler<ItemFolderPacket, IMessage> {

		@Override
		public IMessage onMessage(ItemFolderPacket m, MessageContext ctx) {
			EntityPlayerMP p = ctx.getServerHandler().player;
			if (m.stack == null || m.stack.isEmpty()) {
				return null;
			}

			p.getServerWorld().addScheduledTask(() -> {
				if (p.getHeldItemMainhand().getItem() != ModItems.template_folder && p.getHeldItemOffhand().getItem() != ModItems.template_folder) {
					return;
				}

				ItemStack requested = m.stack.copy();
				requested.setCount(1);
				Item item = requested.getItem();

				if (p.capabilities.isCreativeMode) {
					if (isAllowedFolderItem(item)) {
						giveOrDrop(p, requested);
					}
					return;
				}

				if (item instanceof ItemCassette) {
					if (Library.hasInventoryItem(p.inventory, ModItems.plate_polymer) && Library.hasInventoryOreDict(p.inventory, "plateSteel")) {
						Library.consumeInventoryItem(p.inventory, ModItems.plate_polymer);
						Library.consumeInventoryOreDict(p.inventory, "plateSteel");
						giveOrDrop(p, requested);
					}
				} else if (isStampOfTier(item, ModItems.stamp_stone_plate, ModItems.stamp_stone_wire, ModItems.stamp_stone_circuit)) {
					tryCraftStamp(p, ModItems.stamp_stone_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_iron_plate, ModItems.stamp_iron_wire, ModItems.stamp_iron_circuit)) {
					tryCraftStamp(p, ModItems.stamp_iron_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_steel_plate, ModItems.stamp_steel_wire, ModItems.stamp_steel_circuit)) {
					tryCraftStamp(p, ModItems.stamp_steel_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_titanium_plate, ModItems.stamp_titanium_wire, ModItems.stamp_titanium_circuit)) {
					tryCraftStamp(p, ModItems.stamp_titanium_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_obsidian_plate, ModItems.stamp_obsidian_wire, ModItems.stamp_obsidian_circuit)) {
					tryCraftStamp(p, ModItems.stamp_obsidian_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_schrabidium_plate, ModItems.stamp_schrabidium_wire, ModItems.stamp_schrabidium_circuit)) {
					tryCraftStamp(p, ModItems.stamp_schrabidium_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_desh_plate, ModItems.stamp_desh_wire, ModItems.stamp_desh_circuit)) {
					tryCraftStamp(p, ModItems.stamp_desh_flat, requested);
				} else if (isStampOfTier(item, ModItems.stamp_advanced_plate, ModItems.stamp_advanced_wire, ModItems.stamp_advanced_circuit)) {
					tryCraftStamp(p, ModItems.stamp_advanced_flat, requested);
				}
			});

			return null;
		}

		private static boolean isStampOfTier(Item item, Item plate, Item wire, Item circuit) {
			return item == plate || item == wire || item == circuit;
		}

		private static boolean isAllowedFolderItem(Item item) {
			return item instanceof ItemCassette
					|| item instanceof ItemAssemblyTemplate
					|| item instanceof ItemChemistryTemplate
					|| item instanceof ItemForgeFluidIdentifier
					|| isStampOfTier(item, ModItems.stamp_stone_plate, ModItems.stamp_stone_wire, ModItems.stamp_stone_circuit)
					|| isStampOfTier(item, ModItems.stamp_iron_plate, ModItems.stamp_iron_wire, ModItems.stamp_iron_circuit)
					|| isStampOfTier(item, ModItems.stamp_steel_plate, ModItems.stamp_steel_wire, ModItems.stamp_steel_circuit)
					|| isStampOfTier(item, ModItems.stamp_titanium_plate, ModItems.stamp_titanium_wire, ModItems.stamp_titanium_circuit)
					|| isStampOfTier(item, ModItems.stamp_obsidian_plate, ModItems.stamp_obsidian_wire, ModItems.stamp_obsidian_circuit)
					|| isStampOfTier(item, ModItems.stamp_schrabidium_plate, ModItems.stamp_schrabidium_wire, ModItems.stamp_schrabidium_circuit)
					|| isStampOfTier(item, ModItems.stamp_desh_plate, ModItems.stamp_desh_wire, ModItems.stamp_desh_circuit)
					|| isStampOfTier(item, ModItems.stamp_advanced_plate, ModItems.stamp_advanced_wire, ModItems.stamp_advanced_circuit);
		}

		private static void tryCraftStamp(EntityPlayerMP player, Item flatStamp, ItemStack result) {
			if (Library.hasInventoryItem(player.inventory, flatStamp)) {
				Library.consumeInventoryItem(player.inventory, flatStamp);
				giveOrDrop(player, result);
			}
		}

		private static void giveOrDrop(EntityPlayerMP player, ItemStack stack) {
			if (!player.inventory.addItemStackToInventory(stack)) {
				player.dropItem(stack, true);
			}
			player.inventoryContainer.detectAndSendChanges();
		}
	}
}
