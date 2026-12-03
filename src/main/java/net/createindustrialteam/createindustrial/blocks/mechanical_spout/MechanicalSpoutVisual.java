package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.LaserEngraverBlockEntity;

import java.util.function.Consumer;

public class MechanicalSpoutVisual extends SingleAxisRotatingVisual<MechanicalSpoutBlockEntity> implements SimpleDynamicVisual {


    public MechanicalSpoutVisual(VisualizationContext context, MechanicalSpoutBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(CIPartialModels.MECHANICAL_SPOUT_LARGE_COGWHEEL));
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
    }

    @Override
    protected void _delete() {
        super._delete();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {

    }
}
