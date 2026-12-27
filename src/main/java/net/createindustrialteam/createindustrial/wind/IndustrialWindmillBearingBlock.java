package net.createindustrialteam.createindustrial.wind;

import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlock;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The normal Create windmill interaction, wrench behavior, shaft, and contraption controller. */
public final class IndustrialWindmillBearingBlock extends WindmillBearingBlock {
    public IndustrialWindmillBearingBlock(Properties properties) { super(properties); }

    @Override
    public BlockEntityType<? extends WindmillBearingBlockEntity> getBlockEntityType() {
        return CIBlockEntities.INDUSTRIAL_WINDMILL.get();
    }
}
