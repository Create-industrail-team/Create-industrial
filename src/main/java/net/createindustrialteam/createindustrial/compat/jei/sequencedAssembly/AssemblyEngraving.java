package net.createindustrialteam.createindustrial.compat.jei.sequencedAssembly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.createindustrialteam.createindustrial.compat.jei.animations.AnimatedLaserEngraver;
import net.minecraft.client.gui.GuiGraphics;

public class AssemblyEngraving extends SequencedAssemblySubCategory {

    AnimatedLaserEngraver engraver;

    public AssemblyEngraving() {
        super(25);
        engraver = new AnimatedLaserEngraver();
    }

    // TODO implement
    @Override
    public void draw(SequencedRecipe<?> recipe, GuiGraphics graphics, double mouseX, double mouseY, int index) {
        PoseStack ms = graphics.pose();
        //engraver.offset = index;
        ms.pushPose();
        ms.translate(-7, 50, 0);
        ms.scale(.75f, .75f, .75f);
        engraver.draw(graphics, getWidth() / 2, 0);
        ms.popPose();
    }
}
