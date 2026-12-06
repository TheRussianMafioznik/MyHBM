package com.hbm.packet;

import com.hbm.items.machine.ItemAssemblyTemplate;
import com.hbm.items.machine.ItemChemistryTemplate;
import com.hbm.tileentity.machine.TileEntityMachineAssembler;
import com.hbm.tileentity.machine.TileEntityMachineAssembly;
import com.hbm.tileentity.machine.TileEntityMachineChemical;
import com.hbm.tileentity.machine.TileEntityMachineChemfac;
import com.hbm.tileentity.machine.TileEntityMachineChemplant;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.items.IItemHandlerModifiable;

public class ItemAssTemplatePacket implements IMessage {

	private int x;
	private int y;
	private int z;
	private ItemStack stack = ItemStack.EMPTY;
	private int slot;

	public ItemAssTemplatePacket() {
	}

	public ItemAssTemplatePacket(BlockPos pos, ItemStack stack, int slot) {
		this.x = pos.getX();
		this.y = pos.getY();
		this.z = pos.getZ();
		this.slot = slot;
		this.stack = stack != null ? stack : ItemStack.EMPTY;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.x = buf.readInt();
		this.y = buf.readInt();
		this.z = buf.readInt();
		this.slot = buf.readInt();
		this.stack = ByteBufUtils.readItemStack(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(this.x);
		buf.writeInt(this.y);
		buf.writeInt(this.z);
		buf.writeInt(this.slot);
		ByteBufUtils.writeItemStack(buf, this.stack);
	}

	public static class Handler implements IMessageHandler<ItemAssTemplatePacket, IMessage> {

		@Override
		public IMessage onMessage(ItemAssTemplatePacket m, MessageContext ctx) {
			EntityPlayerMP p = ctx.getServerHandler().player;
			if (m.stack == null || m.stack.isEmpty()) {
				return null;
			}

			p.getServerWorld().addScheduledTask(() -> {
				BlockPos pos = new BlockPos(m.x, m.y, m.z);
				if (p.getDistanceSq(pos) > 64.0D || !p.world.isBlockLoaded(pos)) {
					return;
				}

				TileEntity te = p.world.getTileEntity(pos);
				ItemStack template = m.stack;

				if (te instanceof TileEntityMachineAssembler && template.getItem() instanceof ItemAssemblyTemplate) {
					applyTemplate(p.world, pos, te, ((TileEntityMachineAssembler) te).inventory, m.slot, template);
				} else if (te instanceof TileEntityMachineAssembly && template.getItem() instanceof ItemAssemblyTemplate) {
					applyTemplate(p.world, pos, te, ((TileEntityMachineAssembly) te).inventory, m.slot, template);
				} else if (te instanceof TileEntityMachineChemplant && template.getItem() instanceof ItemChemistryTemplate) {
					applyTemplate(p.world, pos, te, ((TileEntityMachineChemplant) te).inventory, m.slot, template);
				} else if (te instanceof TileEntityMachineChemical && template.getItem() instanceof ItemChemistryTemplate) {
					applyTemplate(p.world, pos, te, ((TileEntityMachineChemical) te).inventory, m.slot, template);
				} else if (te instanceof TileEntityMachineChemfac && template.getItem() instanceof ItemChemistryTemplate) {
					applyTemplate(p.world, pos, te, ((TileEntityMachineChemfac) te).inventory, m.slot, template);
				}
			});

			return null;
		}

		private static void applyTemplate(World world, BlockPos pos, TileEntity te, IItemHandlerModifiable inv, int slot, ItemStack stack) {
			if (0 > slot || slot >= inv.getSlots()) {
				return;
			}
			ItemStack existing = inv.getStackInSlot(slot);
			if (!existing.isEmpty() && !(existing.getItem() instanceof ItemAssemblyTemplate || existing.getItem() instanceof ItemChemistryTemplate)) {
				return;
			}
			ItemStack copy = stack.copy();
			copy.setCount(1);
			inv.setStackInSlot(slot, copy);
			te.markDirty();
			IBlockState state = world.getBlockState(pos);
			world.notifyBlockUpdate(pos, state, state, 3);
		}
	}
}
