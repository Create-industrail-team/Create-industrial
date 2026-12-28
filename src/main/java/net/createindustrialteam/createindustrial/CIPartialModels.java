package net.createindustrialteam.createindustrial;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

public class CIPartialModels {

    public static final PartialModel

            LASER_ENGRAVER_LASER = block("laser_engraver/laser"),

            MECHANICAL_SPOUT_COGWHEEL = block("mechanical_spout_cogwheel"),

            MECHANICAL_SPOUT_TOP = block("mechanical_spout/top"), MECHANICAL_SPOUT_MIDDLE = block("mechanical_spout/middle"), MECHANICAL_SPOUT_BOTTOM = block("mechanical_spout/bottom");

    // Taken from AllPartialModels in Create mod
    private static PartialModel block(String path) {
        return PartialModel.of(CreateIndustrial.asResource("block/" + path));
    }

    public static void init() {
        // init static fields
    }

}
