package net.createindustrialteam.createindustrial.ponder;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.fluids.FluidFX;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlock;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlockEntity;
import net.createindustrialteam.createindustrial.ponder.util.PonderScene;
import net.createmod.catnip.math.Pointing;
import net.createmod.catnip.math.VecHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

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
        setupScene(5, scene);

        int maxY = scene.getScene().getWorld().getBounds().maxY();

        for (int y = 1; y <= maxY; y++) {
            reveal(scene, util.select().layer(y), Direction.DOWN);
            scene.idle(2);
        }



        var mechSpoutPos = new BlockPos(2, 3, 2);
        var DepotPos = new BlockPos(2, 1, 2);

        scene.world().modifyBlockEntity(mechSpoutPos, MechanicalSpoutBlockEntity.class, be->{be.setSpeed(128);});
        ItemStack DepotItemStack = new ItemStack(CIItems.PRINTED_SILICON_WAFER.get());
        Item inputFluidBucketItem = Items.WATER_BUCKET;
        FluidStack inputFluidStack = new FluidStack(Fluids.WATER, 1000);
        RandomSource random = RandomSource.create();
        var inputFluidParticle = FluidFX.getFluidParticle(inputFluidStack);

        var SpoutProcessingMode = MechanicalSpoutBlockEntity.SelectionMode.PRESSURE_CUTTING;

        customShowTextAbove(scene, util, "The mechanical spout can spray water so much faster than a normal spout", mechSpoutPos, 40);
        scene.idle(50);
        customShowTextAbove(scene, util, "When you power it, water pressure rises inside", mechSpoutPos, 30);
        scene.idle(40);
        customShowTextAbove(scene, util, "The mechanical spout is useful for: \n - cutting an ingot into 2 sheets\n - unpacking blocks\n - deoxidizing copper\n - cutting silicon wafers into 8 chips", mechSpoutPos, 60);
        scene.idle(70);



        // show the bucket
        scene.overlay().showControls(
                util.vector().topOf(mechSpoutPos), // Position where the icon points (e.g., topOf, blockSurface, centerOf)
                Pointing.DOWN,                     // Arrow direction pointing at the block
                40                                 // Duration in ticks
        ).withItem(new ItemStack(inputFluidBucketItem));

        //fill the tank?? idk how to call it
        // with the fluid (for now water)
        scene.world().modifyBlockEntity(mechSpoutPos, MechanicalSpoutBlockEntity.class, be -> {
            be.getTankHandler().fill(inputFluidStack, IFluidHandler.FluidAction.EXECUTE);

        });

        // set the item on the depot
        scene.world().modifyBlockEntity(DepotPos, DepotBlockEntity.class, depot->{depot.setHeldItem(DepotItemStack);});
        scene.idle(1);

        //change mode to pressure cutting
        scene.world().modifyBlockEntity(mechSpoutPos, MechanicalSpoutBlockEntity.class, be -> {
            be.setMode(SpoutProcessingMode);
            //Start the spout
            be.getMechanicalSpoutBehaviour().start(MechanicalSpoutBehaviour.Mode.getMode(SpoutProcessingMode));
            be.getMechanicalSpoutBehaviour().spawnProcessingParticles(inputFluidStack);

            be.getMechanicalSpoutBehaviour().spawnSplash(inputFluidStack);

        });

        Vec3 particlePos = util.vector().centerOf(mechSpoutPos).subtract(0, 8 / 16f, 0);

        scene.effects().emitParticles(
                particlePos,
                scene.effects().simpleParticleEmitter(
                        inputFluidParticle,
                        new Vec3(0, -0.1f, 0)
                ),
                1,
                20
        );



        scene.idle(10);
        // :((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((

        scene.world().modifyBlockEntity(DepotPos, DepotBlockEntity.class, depot -> {
            depot.setHeldItem(new ItemStack(CIItems.SILICON_CHIP.get(), 8));
        });

        scene.idleSeconds(2);
    }
}
