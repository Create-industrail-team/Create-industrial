package net.createindustrialteam.createindustrial.compat.jei;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.PressureCuttingRecipe;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.SuperPressureCuttingRecipe;
import net.createindustrialteam.createindustrial.compat.jei.animations.AnimatedMechanicalSpout;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Arrays;

public class SuperPressureCuttingCategory extends CreateRecipeCategory<SuperPressureCuttingRecipe> {

    private AnimatedMechanicalSpout mechanicalSpout = new AnimatedMechanicalSpout();

    public SuperPressureCuttingCategory(Info<SuperPressureCuttingRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SuperPressureCuttingRecipe recipe, IFocusGroup focuses) {
        builder
                .addSlot(RecipeIngredientRole.INPUT, 27, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.getIngredients().get(0));

        addFluidSlot(builder, 27, 32, recipe.getRequiredFluid());

        builder
                .addSlot(RecipeIngredientRole.OUTPUT, 132, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(getResultItem(recipe));
    }

    @Override
    public void draw(SuperPressureCuttingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 62, 57);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 126, 29);

        mechanicalSpout.withFluids(Arrays.asList(recipe.getRequiredFluid()
                        .getFluids()))
                .draw(graphics, getBackground().getWidth() / 2 - 13, 22);
    }
}
