package net.createindustrialteam.createindustrial.compat.jei.sequencedAssembly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.createindustrialteam.createindustrial.compat.jei.animations.AnimatedMechanicalSpout;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Arrays;

public class AssemblySuperPressureCutting extends SequencedAssemblySubCategory {

    AnimatedMechanicalSpout mechanicalSpout;

    public AssemblySuperPressureCutting() {
        super(25);
        mechanicalSpout = new AnimatedMechanicalSpout();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SequencedRecipe<?> recipe, IFocusGroup focuses, int x) {
        SizedFluidIngredient fluidIngredient = recipe.getRecipe()
                .getFluidIngredients()
                .get(0);

        CreateRecipeCategory.addFluidSlot(builder, x + 4, 15, fluidIngredient);
    }

    @Override
    public void draw(SequencedRecipe<?> recipe, GuiGraphics graphics, double mouseX, double mouseY, int index) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(-7, 50, 0);
        ms.scale(.75f, .75f, .75f);
        mechanicalSpout.withFluids(Arrays.asList(recipe.getRecipe()
                        .getFluidIngredients()
                        .get(0)
                        .getFluids()))
                .draw(graphics, getWidth() / 2, 0);
        ms.popPose();
    }
}
