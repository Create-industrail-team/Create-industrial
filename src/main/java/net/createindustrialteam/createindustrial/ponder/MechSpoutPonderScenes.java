package net.createindustrialteam.createindustrial.ponder;

import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.EngravingBehaviour;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlockEntity;
import net.createindustrialteam.createindustrial.ponder.util.PonderScene;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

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
                .placeNearTarget()
                .attachKeyFrame();
    }

    public static void intro(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mech_spout_intro", "Mechanical spout");
        setupScene(7, scene);

        int maxY = scene.getScene().getWorld().getBounds().maxY();

        for (int y = 1; y <= maxY; y++) {
            reveal(scene, util.select().layer(y), Direction.DOWN);
            scene.idle(2);
        }

        var mechSpoutPos = new BlockPos(2, 3, 2);
        var DepotPos = new BlockPos(2, 1, 2);
        var item = new ItemStack(Items.DIAMOND);

        customShowTextAbove(scene, util, "The mechanical spout can spray water so much faster than a normal spout", mechSpoutPos, 40);
        scene.idle(50);
        customShowTextAbove(scene, util, "When you power it, water pressure rises inside", mechSpoutPos, 30);
        scene.idle(40);
        customShowTextAbove(scene, util, "The mechanical spout is useful for: \n - cutting an ingot into 2 sheets\n - unpacking blocks\n - deoxidizing copper\n - cutting silicon wafers into 8 chips", mechSpoutPos, 60);
        scene.idle(70);

        scene.world().modifyBlockEntity(DepotPos, DepotBlockEntity.class, depot->{depot.setHeldItem(item);});
        scene.idle(1);

        scene.world().modifyBlockEntity(mechSpoutPos, MechanicalSpoutBlockEntity.class, be -> {
            be.mechanicalSpoutBehaviour.processingTicks = 50;
            be.notifyUpdate();
        });
        scene.idle(40);
    }
}
