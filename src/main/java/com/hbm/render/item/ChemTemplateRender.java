package com.hbm.render.item;

import org.lwjgl.input.Keyboard;

import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemChemistryTemplate;
import com.hbm.items.machine.ItemFluidIcon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;

public class ChemTemplateRender extends TileEntityItemStackRenderer {

	public static final ChemTemplateRender INSTANCE = new ChemTemplateRender();
	public IBakedModel itemModel;
	public TransformType type;

	@Override
	public void renderByItem(ItemStack stack) {
		if (stack.getItem() instanceof ItemChemistryTemplate && type == TransformType.GUI) {
			if (!Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
				GlStateManager.translate(0.5, 0.5, 0);
				ItemStack renderStack = stack.getItemDamage() == 1010
						? ItemFluidIcon.getStackWithQuantity(ModForgeFluids.carbondioxide, 1000)
						: new ItemStack(ModItems.chemistry_icon, 1, stack.getItemDamage());
				Minecraft mc = Minecraft.getMinecraft();
				mc.getRenderItem().renderItem(renderStack, mc.getRenderItem().getItemModelWithOverrides(renderStack, mc.world, mc.player));
			} else {
				GlStateManager.translate(0.5, 0.5, 0);
				Minecraft.getMinecraft().getRenderItem().renderItem(stack, itemModel);
			}
		} else {
			Minecraft.getMinecraft().getRenderItem().renderItem(stack, itemModel);
		}
		super.renderByItem(stack);
	}
}
