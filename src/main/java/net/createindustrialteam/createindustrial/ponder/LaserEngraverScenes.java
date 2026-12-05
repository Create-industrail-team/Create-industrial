package net.createindustrialteam.createindustrial.ponder;

import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.createindustrialteam.createindustrial.CIItems;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createindustrialteam.createindustrial.ponder.util.PonderScene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LaserEngraverScenes extends PonderScene {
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
    public static void first(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("laser_engraver_intro", "Engraving with lasers");
        scene.configureBasePlate(5,0,5);
        setupScene(5,scene);

        ItemStack item = new ItemStack(CIItems.SILICON_WAFER.get());

        var DepotPos = util.grid().at(2, 1, 2);
        var laserEngraverPos = util.grid().at(2, 3, 2);



        // showing laser engraver and depot


        var ShaftAreaSel = util.select().fromTo(util.grid().at(2, 1, 4), util.grid().at(2, 3, 3));
        var laserEngraverSel = util.select().position(laserEngraverPos);
        var DepotSel = util.select().position(DepotPos);

        //reveal the laser engraver
        reveal(scene, laserEngraverSel, Direction.DOWN);
        scene.idle(5);
        //reveal the depot
        reveal(scene, DepotSel, Direction.UP);
        scene.idle(5);

        customShowTextAbove(scene, util, "The Mechanical laser can be carve out microscopic shapes", laserEngraverPos, 40);
        scene.idle(45);
        // showing shafts
        reveal(scene, ShaftAreaSel, Direction.NORTH);
        scene.idle(25);

        customShowTextAbove(scene, util, "When powered, the machine creates a powerful laser beam", laserEngraverPos, 40);
        scene.idle(35);

        // put the item on the depot
        scene.world().modifyBlockEntity(DepotPos, DepotBlockEntity.class, depot->{depot.setHeldItem(item);});
        scene.idle(40);


        scene.markAsFinished();
    };
};
