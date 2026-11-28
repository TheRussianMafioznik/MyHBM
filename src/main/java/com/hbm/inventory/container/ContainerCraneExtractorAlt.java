package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.inventory.SlotUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.network.TileEntityCraneExtractorAlt;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerCraneExtractorAlt extends Container {
    protected TileEntityCraneExtractorAlt extractor;

    public ContainerCraneExtractorAlt(InventoryPlayer invPlayer, TileEntityCraneExtractorAlt extractor) {
        this.extractor = extractor;

        // filter
        for (int i = 0; 3 > i; i++) {
            for (int j = 0; 3 > j; j++) {
                this.addSlotToContainer(new SlotPattern(extractor.inventory, j + i * 3, 71 + j * 18, 17 + i * 18));
            }
        }

        // buffer
        for (int i = 0; 3 > i; i++) {
            for (int j = 0; 3 > j; j++) {
                this.addSlotToContainer(new SlotItemHandler(extractor.inventory, 9 + j + i * 3, 8 + j * 18, 17 + i * 18));
            }
        }

        // upgrades
        this.addSlotToContainer(new SlotUpgrade(extractor.inventory, 18, 152, 23));
        this.addSlotToContainer(new SlotUpgrade(extractor.inventory, 19, 152, 47));

        for (int i = 0; 3 > i; i++) {
            for (int j = 0; 9 > j; j++) {
                this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 103 + i * 18));
            }
        }

        for (int i = 0; 9 > i; i++) {
            this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 161));
        }
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
        if (slotId < 0 || slotId >= 9) {
            return super.slotClick(slotId, dragType, clickTypeIn, player);
        }

        Slot slot = this.inventorySlots.get(slotId);
        ItemStack ret = slot.getHasStack() ? slot.getStack().copy() : ItemStack.EMPTY;
        ItemStack held = player.inventory.getItemStack();

        if (clickTypeIn == ClickType.PICKUP && dragType == 1 && slot.getHasStack()) {
            extractor.nextMode(slotId);
            return ret;
        }

        slot.putStack(held.isEmpty() ? ItemStack.EMPTY : held.copy());
        if (slot.getHasStack()) {
            slot.getStack().setCount(1);
        }

        slot.onSlotChanged();
        extractor.initPattern(slot.getStack(), slotId);

        return ret;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index < 9) { // filters
            return ItemStack.EMPTY;
        }

        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();

            if (index <= 19) { // buffer + upgrades -> player inventory
                if (!this.mergeItemStack(stack, 20, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.getItem() instanceof ItemMachineUpgrade) { // player -> upgrades
                if (!this.mergeItemStack(stack, 18, 20, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(stack, 9, 18, false)) { // player -> buffer
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }

            if (stack.getCount() == copy.getCount()) {
                return ItemStack.EMPTY;
            }
        }

        return copy;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return extractor.isUseableByPlayer(player);
    }
}
