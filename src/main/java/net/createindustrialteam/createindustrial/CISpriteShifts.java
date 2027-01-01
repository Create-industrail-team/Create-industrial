package net.createindustrialteam.createindustrial;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.resources.ResourceLocation;

public class CISpriteShifts {
    public static final CTSpriteShiftEntry INDUSTRIAL_CASING = CTSpriteShifter.getCT(
            AllCTTypes.OMNIDIRECTIONAL,
            ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, "block/industrial_casing"),
            ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, "block/industrial_casing_connected")
    );
}
