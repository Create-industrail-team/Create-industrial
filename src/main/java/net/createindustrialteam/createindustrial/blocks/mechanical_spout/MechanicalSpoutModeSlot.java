package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import net.minecraft.core.Direction;

public class MechanicalSpoutModeSlot extends CenteredSideValueBoxTransform {

    public MechanicalSpoutModeSlot() {
        super((state, d) -> d == Direction.UP);
    }

    @Override
    public int getOverrideColor() {
        return 0xc2cfc6;
    }
}
