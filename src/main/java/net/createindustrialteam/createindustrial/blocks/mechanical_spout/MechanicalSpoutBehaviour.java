package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CKinetics;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.BeltEngravingCallbacks;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.EngravingBehaviour;

/* Info about how the mechanical spout's recipes work:

// Speed changes what recipe the block can do:
//  1-32 rpm: normal spout recipes
//  33-128 rpm: high pressure
//    - cutting chips from wafers (makes 8 chips rather than 4 with a saw)
//    - deoxidizing copper
//  129-256 rpm: pressurized water cutter
//    - cutting metals into sheets (1 ingot for 2 sheets)
//    - block of iron into 9 ingots

 */

public class MechanicalSpoutBehaviour extends BeltProcessingBehaviour {

    public <T extends SmartBlockEntity & EngravingBehaviour.EngraverBehaviourSpecifics> MechanicalSpoutBehaviour(T be) {
        super(be);
        whenItemEnters((s, i) -> null);
        whileItemHeld((s, i) -> null);
    }

    public enum Mode {
        SPOUT(1, 32),
        HIGH_PRESSURE_CUTTING(32, 128),
        SUPER_HIGH_PRESSURE_CUTTING(128, AllConfigs.server().kinetics.maxRotationSpeed.get());

        // Restriction is minSpeed <= speed < maxSpeed
        private final float minSpeed, maxSpeed;

        Mode(float minSpeed, float maxSpeed) {
            this.minSpeed = minSpeed;
            this.maxSpeed = maxSpeed;
        }

        public float getMinSpeed() {
            return minSpeed;
        }
        public float getMaxSpeed() {
            return maxSpeed;
        }

        public static Mode getMode(float speed) {
            for (Mode mode : Mode.values()) {
                if (speed >= mode.getMinSpeed() && speed < mode.getMaxSpeed()) {
                    return mode;
                }
            }
            return null;
        }
    }
}
