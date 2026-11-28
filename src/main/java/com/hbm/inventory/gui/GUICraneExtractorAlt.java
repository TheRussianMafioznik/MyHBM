package com.hbm.inventory.gui;

import java.io.IOException;
import java.util.Arrays;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerCraneExtractorAlt;
import com.hbm.lib.RefStrings;
import com.hbm.packet.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityCraneExtractorAlt;
import com.hbm.util.I18nUtil;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

public class GUICraneExtractorAlt extends GuiInfoContainer {

    private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/storage/gui_crane_ejector.png");
    public final TileEntityCraneExtractorAlt ejector;

    public GUICraneExtractorAlt(InventoryPlayer invPlayer, TileEntityCraneExtractorAlt tedf) {
        super(new ContainerCraneExtractorAlt(invPlayer, tedf));
        ejector = tedf;

        this.xSize = 176;
        this.ySize = 185;
    }

    @Override
    public void drawScreen(int x, int y, float interp) {
        super.drawScreen(x, y, interp);

        if (this.mc.player.inventory.getItemStack().isEmpty()) {
            for (int i = 0; 9 > i; ++i) {
                Slot slot = this.inventorySlots.inventorySlots.get(i);

                if (this.isMouseOverSlot(slot, x, y) && ejector.matcher.modes[i] != null) {
                    String label;
                    switch (ejector.matcher.modes[i]) {
                        case "exact":
                            label = TextFormatting.YELLOW + I18nUtil.resolveKey("desc.exact");
                            break;
                        case "wildcard":
                            label = TextFormatting.YELLOW + I18nUtil.resolveKey("desc.wildcard");
                            break;
                        default:
                            label = TextFormatting.YELLOW + I18nUtil.resolveKey("desc.oredictmatch") + " " + ejector.matcher.modes[i];
                            break;
                    }

                    this.drawHoveringText(Arrays.asList(TextFormatting.RED + I18nUtil.resolveKey("desc.rcchange"), label), x, y - 30);
                    break;
                }
            }
        }
        this.renderHoveredToolTip(x, y);
    }

    @Override
    protected void mouseClicked(int x, int y, int i) throws IOException {
        super.mouseClicked(x, y, i);

        if (i == 0 && isPointInRegion(128, 30, 14, 26, x, y)) {
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            NBTTagCompound data = new NBTTagCompound();
            data.setBoolean("isWhitelist", true);
            PacketThreading.createSendToServerThreadedPacket(new NBTControlPacket(data, ejector.getPos()));
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int i, int j) {
        String name = this.ejector.hasCustomInventoryName() ? this.ejector.getInventoryName() : I18n.format(this.ejector.getInventoryName());
        this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
        this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
        super.drawDefaultBackground();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(texture);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

        if (ejector.isWhitelist) {
            drawTexturedModalRect(guiLeft + 139, guiTop + 33, 176, 0, 3, 6);
        } else {
            drawTexturedModalRect(guiLeft + 139, guiTop + 47, 176, 0, 3, 6);
        }
    }
}
