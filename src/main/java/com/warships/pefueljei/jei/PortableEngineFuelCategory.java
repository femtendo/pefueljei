package com.warships.pefueljei.jei;

import com.warships.pefueljei.FuelEntry;
import com.warships.pefueljei.FuelMath;
import com.warships.pefueljei.PeFuelJei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * One row per accepted fuel: the fuel, how long a bucket (or one item) burns, and whether it
 * runs the engine superheated.
 */
public class PortableEngineFuelCategory implements IRecipeCategory<FuelEntry> {

    public static final RecipeType<FuelEntry> TYPE =
            RecipeType.create(PeFuelJei.MODID, "portable_engine_fuel", FuelEntry.class);

    /** Any of the sixteen dyed engines would do; white is the plain one. */
    private static final ResourceLocation ICON_ITEM =
            ResourceLocation.fromNamespaceAndPath("simulated", "white_portable_engine");

    private static final int WIDTH = 160;
    private static final int HEIGHT = 26;
    private static final int TEXT_X = 24;
    private static final int TEXT_COLOUR = 0xFF404040;
    private static final int SUPERHEATED_COLOUR = 0xFFB84A00;

    private final IDrawable icon;

    public PortableEngineFuelCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BuiltInRegistries.ITEM.get(ICON_ITEM)));
    }

    @Override
    public RecipeType<FuelEntry> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gui.pefueljei.category.portable_engine_fuel");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FuelEntry entry, IFocusGroup focuses) {
        IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, 1, 4)
                .setStandardSlotBackground();

        if (entry.fluid()) {
            // The tank holds exactly one bucket and drains it whole, so a bucket is the unit.
            slot.addFluidStack(entry.asFluid(), FuelMath.BUCKET);
        } else {
            slot.addItemStack(new ItemStack(entry.asItem()));
        }
    }

    @Override
    public void draw(FuelEntry entry, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;

        Component burn = Component.translatable(
                entry.fluid() ? "gui.pefueljei.burn_time.bucket" : "gui.pefueljei.burn_time.item",
                FuelMath.formatTicks(entry.ticks()),
                entry.ticks());
        graphics.drawString(font, burn, TEXT_X, 4, TEXT_COLOUR, false);

        if (entry.superheated()) {
            graphics.drawString(font, Component.translatable("gui.pefueljei.superheated"),
                    TEXT_X, 15, SUPERHEATED_COLOUR, false);
        }
    }

    @Override
    public ResourceLocation getRegistryName(FuelEntry entry) {
        return entry.uid();
    }
}
