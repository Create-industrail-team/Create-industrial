package net.createindustrialteam.createindustrial.ponder;

import net.createindustrialteam.createindustrial.ponder.util.PonderScene;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;


public class MechSpoutPonderScenes extends PonderScene {
    public static void customShowTextAbove(
            SceneBuilder scene,
            SceneBuildingUtil util,
            String text,
            BlockPos pos,
            int duration
    ) {
        scene.overlay().showText(duration)
                .text(text)
                .pointAt(util.vector().topOf(pos))
                .placeNearTarget();
    }
    public static void intro(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mech_spout_intro", "Mechanical spout");
        zoom(scene, 0.7f);
        setupScene(7,scene);

        int maxY = scene.getScene().getWorld().getBounds().maxY();

        for (int y = 1; y <= maxY; y++) {
            reveal(scene, util.select().layer(y), Direction.DOWN);
            scene.idle(2); // pause between layers
        }

        var mechSpoutPos = new BlockPos(3,3,3);
        customShowTextAbove(scene,util,"blank 1", mechSpoutPos, 10);


    };
};
