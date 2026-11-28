package com.hbm.inventory.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.hbm.forgefluid.FFUtils;
import com.hbm.inventory.ChemplantRecipes;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.container.ContainerMachineChemical;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemChemistryTemplate;
import com.hbm.lib.RefStrings;
import com.hbm.tileentity.machine.TileEntityMachineChemical;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

public class GUIMachineChemical extends GuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/gui_chemical.png");
	private static final String[] NO_TEMPLATE_INFO = new String[] { "Error: This machine requires a chemistry template!" };
	private static final int[] TANK_X = new int[] { 8, 26, 100, 118 };

	private final TileEntityMachineChemical chemplant;
	private final List<GhostItem> currentGhosts = new ArrayList<>();
	private final List<GhostSlot> ghostSlots = new ArrayList<>();

	public GUIMachineChemical(InventoryPlayer invPlayer, TileEntityMachineChemical tedf) {
		super(new ContainerMachineChemical(invPlayer, tedf));
		chemplant = tedf;

		this.xSize = 176;
		this.ySize = 237;

		for (int i = 0; i < 4; i++) {
			int col = i % 2;
			int row = i / 2;
			int slotX = 8 + col * 18;
			int slotY = 90 + row * 18;
			GhostSlot ghostSlot = new GhostSlot(slotX, slotY);
			ghostSlot.slotNumber = this.inventorySlots.inventorySlots.size();
			this.inventorySlots.inventorySlots.add(ghostSlot);
			this.inventorySlots.inventoryItemStacks.add(ItemStack.EMPTY);
			ghostSlots.add(ghostSlot);
		}

		GhostSlot outputGhost = new GhostSlot(100, 90);
		outputGhost.slotNumber = this.inventorySlots.inventorySlots.size();
		this.inventorySlots.inventorySlots.add(outputGhost);
		this.inventorySlots.inventoryItemStacks.add(ItemStack.EMPTY);
		ghostSlots.add(outputGhost);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);
		this.renderHoveredToolTip(mouseX, mouseY);

		for (int t = 0; t < 4; t++) {
			FFUtils.renderTankInfo(this, mouseX, mouseY, guiLeft + TANK_X[t], guiTop + 18, 16, 34, chemplant.tanks[t], chemplant.tankTypes[t]);
		}

		this.drawElectricityInfo(this, mouseX, mouseY, guiLeft + 152, guiTop + 18, 16, 70, chemplant.power, TileEntityMachineChemical.maxPower);

		ItemStack templateSlot = chemplant.getStackInSlot(4);
		if (templateSlot == null || templateSlot.isEmpty() || templateSlot.getItem() != ModItems.chemistry_template) {
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36, 16, 16, guiLeft - 8, guiTop + 36 + 16, NO_TEMPLATE_INFO);
		}

		for (int i = 0; i < currentGhosts.size(); i++) {
			GhostItem ghost = currentGhosts.get(i);
			if (mouseX >= ghost.x && mouseX < ghost.x + ghost.width && mouseY >= ghost.y && mouseY < ghost.y + ghost.height) {
				if (i < ghostSlots.size()) {
					this.hoveredSlot = ghostSlots.get(i);
				}
				this.renderToolTip(ghost.stack, mouseX, mouseY);
				break;
			}
		}
	}

	@Override
	protected void mouseClicked(int x, int y, int button) throws IOException {
		if (button == 0) {
			for (GhostItem ghost : currentGhosts) {
				if (x >= ghost.x && x < ghost.x + ghost.width && y >= ghost.y && y < ghost.y + ghost.height) {
					openJeiRecipe(ghost.stack);
					return;
				}
			}
		}
		super.mouseClicked(x, y, button);
		if (this.checkClick(x, y, 62, 43, 18, 18)) {
			GUIScreenAssemblerTemplate.openSelector(chemplant, this, 4);
		}
	}

	private void openJeiRecipe(ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		try {
			Class<?> focusModeClass = Class.forName("mezz.jei.api.recipe.IFocus$Mode");
			Object outputMode = focusModeClass.getField("OUTPUT").get(null);
			Class<?> focusClass = Class.forName("mezz.jei.api.recipe.Focus");
			Object focus = focusClass.getConstructor(focusModeClass, Object.class).newInstance(outputMode, stack);

			Class<?> jeiRuntimeClass = Class.forName("mezz.jei.startup.JeiRuntime");
			java.lang.reflect.Method getRuntimeMethod = jeiRuntimeClass.getMethod("getRuntime");
			Object runtime = getRuntimeMethod.invoke(null);

			if (runtime != null) {
				java.lang.reflect.Method getRecipesGuiMethod = runtime.getClass().getMethod("getRecipesGui");
				Object recipesGui = getRecipesGuiMethod.invoke(runtime);
				java.lang.reflect.Method showMethod = recipesGui.getClass().getMethod("show", Class.forName("mezz.jei.api.recipe.IFocus"));
				showMethod.invoke(recipesGui, focus);
			}
		} catch (Exception ignored) {
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.chemplant.hasCustomInventoryName() ? this.chemplant.getInventoryName() : I18n.format(this.chemplant.getInventoryName());
		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2 - 11, 6, 4210752);
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}
	private void renderGhostItem(ItemStack stack, int x, int y) {
		RenderHelper.enableGUIStandardItemLighting();
		GlStateManager.enableDepth();
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
		this.itemRender.renderItemAndEffectIntoGUI(stack, x, y);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.disableBlend();
		RenderHelper.disableStandardItemLighting();
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
		this.drawDefaultBackground();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int i = (int) chemplant.getPowerScaled(70);
		drawTexturedModalRect(guiLeft + 152, guiTop + 88 - i, 176, 70 - i, 16, i);

		if (chemplant.power >= 100) {
			drawTexturedModalRect(guiLeft + 156, guiTop + 4, 176, 70, 9, 12);
		}

		int j = chemplant.isProgressing ? chemplant.getProgressScaled(53) : 0;
		drawTexturedModalRect(guiLeft + 45, guiTop + 71, 176, 82, j, 36);

		ItemStack templateStack = chemplant.getStackInSlot(4);
		if (templateStack == null || templateStack.getItem() != ModItems.chemistry_template) {
			this.drawInfoPanel(guiLeft - 16, guiTop + 36, 16, 16, 6);
		}

		this.mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		for (int t = 0; t < 4; t++) {
			FFUtils.drawLiquid(chemplant.tanks[t], guiLeft, guiTop, zLevel, 16, 34, TANK_X[t], 80);
		}

		for (GhostSlot gs : ghostSlots) {
			gs.setGhostStack(ItemStack.EMPTY);
		}
		currentGhosts.clear();

		if (templateStack != null && !templateStack.isEmpty() && templateStack.getItem() instanceof ItemChemistryTemplate) {
			List<AStack> itemInputs = ChemplantRecipes.getChemInputFromTempate(templateStack);
			FluidStack[] fluidInputs = ChemplantRecipes.getFluidInputFromTempate(templateStack);
			ItemStack[] itemOutputs = ChemplantRecipes.getChemOutputFromTempate(templateStack);
			boolean allIngredientsMet = true;

			if (itemInputs != null) {
				List<IngredientStatus> statuses = new ArrayList<>(itemInputs.size());
				for (AStack req : itemInputs) {
					int needed = req.count();
					int have = 0;
					AStack sing = req.copy();
					sing.singulize();
					for (int k = 13; k <= 16; k++) {
						ItemStack slotStack = chemplant.getStackInSlot(k);
						if (slotStack != null && !slotStack.isEmpty() && sing.isApplicable(slotStack)) {
							have += slotStack.getCount();
						}
					}
					if (have < needed) {
						allIngredientsMet = false;
					}
					statuses.add(new IngredientStatus(req, sing, needed, have));
				}

				for (int k = 13; k <= 16; k++) {
					ItemStack slotStack = chemplant.getStackInSlot(k);
					if (slotStack != null && !slotStack.isEmpty()) {
						IngredientStatus matchedStatus = null;
						for (IngredientStatus status : statuses) {
							if (status.sing.isApplicable(slotStack)) {
								matchedStatus = status;
								break;
							}
						}

						if (matchedStatus != null) {
							int col = (k - 13) % 2;
							int row = (k - 13) / 2;
							int slotX = 8 + col * 18;
							int slotY = 90 + row * 18;

							GlStateManager.disableLighting();
							GlStateManager.disableDepth();
							drawRect(guiLeft + slotX, guiTop + slotY, guiLeft + slotX + 16, guiTop + slotY + 16, matchedStatus.have >= matchedStatus.needed ? 0x7F00FF00 : 0x7FFF0000);
							GlStateManager.enableDepth();
							GlStateManager.enableLighting();
						}
					}
				}

				List<Integer> emptySlots = new ArrayList<>(4);
				for (int k = 13; k <= 16; k++) {
					ItemStack s = chemplant.getStackInSlot(k);
					if (s == null || s.isEmpty()) {
						emptySlots.add(k);
					}
				}

				int emptySlotIndex = 0;
				for (IngredientStatus status : statuses) {
					if (status.have == 0 && emptySlotIndex < emptySlots.size()) {
						int k = emptySlots.get(emptySlotIndex++);
						int col = (k - 13) % 2;
						int row = (k - 13) / 2;
						int slotX = 8 + col * 18;
						int slotY = 90 + row * 18;

						ItemStack ghostStack = status.getDisplayStack();
						if (!ghostStack.isEmpty()) {
							ghostStack.setCount(1);
							currentGhosts.add(new GhostItem(guiLeft + slotX, guiTop + slotY, 16, 16, ghostStack.copy()));

							int ghostSlotIndex = k - 13;
							if (ghostSlotIndex >= 0 && ghostSlotIndex < ghostSlots.size()) {
								ghostSlots.get(ghostSlotIndex).setGhostStack(ghostStack.copy());
							}

							renderGhostItem(ghostStack, guiLeft + slotX, guiTop + slotY);
						}

						GlStateManager.disableLighting();
						GlStateManager.disableDepth();
						drawRect(guiLeft + slotX, guiTop + slotY, guiLeft + slotX + 16, guiTop + slotY + 16, 0x7FFF0000);

						if (status.needed > 1) {
							String countStr = String.valueOf(status.needed);
							fontRenderer.drawStringWithShadow(countStr, guiLeft + slotX + 17 - fontRenderer.getStringWidth(countStr), guiTop + slotY + 9, 0xFFFFFF);
						}
						GlStateManager.enableDepth();
						GlStateManager.enableLighting();
					}
				}
			}

			if (fluidInputs != null) {
				for (FluidStack req : fluidInputs) {
					int needed = req.amount;
					int have = 0;
					for (int t = 0; t < 2; t++) {
						if (chemplant.tanks[t] != null && chemplant.tanks[t].getFluid() != null && chemplant.tanks[t].getFluid().isFluidEqual(req)) {
							have += chemplant.tanks[t].getFluid().amount;
						}
					}
					if (have < needed) {
						allIngredientsMet = false;
					}
				}
			}

			if (itemOutputs != null && itemOutputs.length > 0) {
				ItemStack outSlotStack = chemplant.getStackInSlot(5);
				if (!itemOutputs[0].isEmpty() && (outSlotStack == null || outSlotStack.isEmpty())) {
					int outX = 100;
					int outY = 90;

					ItemStack displayOut = itemOutputs[0].copy();
					displayOut.setCount(1);
					currentGhosts.add(new GhostItem(guiLeft + outX, guiTop + outY, 16, 16, displayOut.copy()));

					int outputGhostIndex = 4;
					if (outputGhostIndex < ghostSlots.size()) {
						ghostSlots.get(outputGhostIndex).setGhostStack(displayOut.copy());
					}

					renderGhostItem(displayOut, guiLeft + outX, guiTop + outY);

					GlStateManager.disableLighting();
					GlStateManager.disableDepth();
					int outputOverlayColor = allIngredientsMet ? 0x7F00FF00 : 0x7FFF0000;
					drawRect(guiLeft + outX, guiTop + outY, guiLeft + outX + 16, guiTop + outY + 16, outputOverlayColor);

					if (itemOutputs[0].getCount() > 1) {
						String countStr = String.valueOf(itemOutputs[0].getCount());
						fontRenderer.drawStringWithShadow(countStr, guiLeft + outX + 17 - fontRenderer.getStringWidth(countStr), guiTop + outY + 9, 0xFFFFFF);
					}
					GlStateManager.enableDepth();
					GlStateManager.enableLighting();
				}
			}
		}
	}

	private static class IngredientStatus {
		final AStack req;
		final AStack sing;
		final int needed;
		final int have;

		public IngredientStatus(AStack req, AStack sing, int needed, int have) {
			this.req = req;
			this.sing = sing;
			this.needed = needed;
			this.have = have;
		}

		public ItemStack getDisplayStack() {
			if (req instanceof OreDictStack) {
				OreDictStack ods = (OreDictStack) req;
				NonNullList<ItemStack> ores = OreDictionary.getOres(ods.name);
				if (!ores.isEmpty()) {
					int index = (int) (Math.abs(System.currentTimeMillis() / 1000) % ores.size());
					for (int i = 0; i < ores.size(); i++) {
						int checkIndex = (index + i) % ores.size();
						ItemStack stack = ores.get(checkIndex);
						if (!stack.isEmpty() && stack.getItem() != Items.AIR) {
							return stack.copy();
						}
					}
				}
				return ItemStack.EMPTY;
			} else if (req instanceof ComparableStack) {
				ItemStack stack = ((ComparableStack) req).toStack();
				return stack != null ? stack : ItemStack.EMPTY;
			}
			return ItemStack.EMPTY;
		}
	}

	private static class GhostItem {
		final int x, y, width, height;
		final ItemStack stack;

		public GhostItem(int x, int y, int w, int h, ItemStack stack) {
			this.x = x;
			this.y = y;
			this.width = w;
			this.height = h;
			this.stack = stack;
		}
	}

	private static class GhostSlot extends Slot {
		private ItemStack ghostStack = ItemStack.EMPTY;

		public GhostSlot(int xPosition, int yPosition) {
			super(new InventoryBasic("ghost", false, 1), 0, xPosition, yPosition);
		}

		@Override
		public ItemStack getStack() {
			return ghostStack;
		}

		@Override
		public boolean getHasStack() {
			return !ghostStack.isEmpty();
		}

		public void setGhostStack(ItemStack stack) {
			this.ghostStack = stack;
		}

		@Override
		public void putStack(ItemStack stack) {
		}

		@Override
		public ItemStack decrStackSize(int amount) {
			return ItemStack.EMPTY;
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}

		@Override
		public boolean canTakeStack(EntityPlayer playerIn) {
			return false;
		}

		@Override
		public boolean isEnabled() {
			return false;
		}
	}
}
