package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CKinetics;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.BeltEngravingCallbacks;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.EngravingBehaviour;

public class MechanicalSpoutBehaviour extends BeltProcessingBehaviour {

    public <T extends SmartBlockEntity & EngravingBehaviour.EngraverBehaviourSpecifics> MechanicalSpoutBehaviour(T be) {
        super(be);
        whenItemEnters((s, i) -> null);
        whileItemHeld((s, i) -> null);
    }

    public enum Mode {
        REGULAR(1, 32),
        ENGRAVING(33, 128),
        CUTTING(129, AllConfigs.server().kinetics.maxRotationSpeed.get());

        float minSpeed, maxSpeed;

        Mode(float minSpeed, float maxSpeed) {
            this.minSpeed = minSpeed;
            this.maxSpeed = maxSpeed;
        }
    }
}
