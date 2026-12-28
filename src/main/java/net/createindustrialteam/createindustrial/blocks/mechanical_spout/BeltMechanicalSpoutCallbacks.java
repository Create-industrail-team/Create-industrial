package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.*;
import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.HOLD;
import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.PASS;
import static net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.*;

public class BeltMechanicalSpoutCallbacks {

    static ProcessingResult onItemReceived(TransportedItemStack transported,
                                                                      TransportedItemStackHandlerBehaviour handler, MechanicalSpoutBehaviour behaviour) {
        if (handler.blockEntity.isVirtual())
            return PASS;
        if (behaviour.specifics.getKineticSpeed() == 0)
            return PASS;
        if (!behaviour.specifics.isFastEnough())
            return HOLD;
        if (behaviour.running)
            return HOLD;
        if (behaviour.specifics.getCurrentFluidInTank().isEmpty()) {
            return HOLD;
        }

        Mode mode = Mode.getMode(behaviour.specifics.getMode());
        if (!behaviour.specifics.tryProcess(transported, null, true, mode))
            return PASS;

        behaviour.start(mode);
        return HOLD;
    }

    static ProcessingResult whenItemHeld(TransportedItemStack transported,
                                                                    TransportedItemStackHandlerBehaviour handler, MechanicalSpoutBehaviour behaviour) {
        if (behaviour.specifics.getKineticSpeed() == 0)
            return PASS;
        if (!behaviour.specifics.isFastEnough())
            return HOLD;
        if (!behaviour.running)
            return PASS;

        // Check that the tank is empty
        if (behaviour.specifics.getCurrentFluidInTank().isEmpty())
            return HOLD;

        FluidStack fluid = behaviour.specifics.getCurrentFluidInTank();
        int requiredAmountForItem = MechanicalSpoutProcessingMethods.getRequiredAmountForItem(behaviour.getWorld(), transported.stack, fluid.copy(), behaviour.mode);
        /*int requiredAmountForItem = switch(behaviour.mode) {
            case FILLING -> MechanicalSpoutProcessingMethods.getRequiredAmountForItem(behaviour.getWorld(), transported.stack, fluid.copy(), Mode.FILLING);
            case HIGH_PRESSURE_CUTTING -> MechanicalSpoutProcessingMethods.getRequiredAmountForItem(behaviour.getWorld(), transported.stack, fluid.copy(), Mode.HIGH_PRESSURE_CUTTING);
            case SUPER_HIGH_PRESSURE_CUTTING -> 0;
        };*/
        if (requiredAmountForItem > fluid.getAmount())
            return HOLD;

        if (behaviour.processingTicks != -1 && behaviour.processingTicks != 5)
            return HOLD;

        if (!behaviour.specifics.tryProcess(transported, null, true, behaviour.mode))
            return PASS;

        if (behaviour.processingTicks == -1) {
            behaviour.processingTicks = MechanicalSpoutProcessingMethods.getProcessingTime(behaviour.specifics.getKineticSpeed(), behaviour.mode);
            behaviour.blockEntity.notifyUpdate();
            // TODO: Play sound
            return HOLD;
        }

        // Process finished
        switch(behaviour.mode) {
            case FILLING -> {
                ItemStack out = MechanicalSpoutProcessingMethods.processItem(behaviour.getWorld(), requiredAmountForItem, transported.stack, fluid, Mode.FILLING);
                if (!out.isEmpty()) {
                    transported.clearFanProcessingData();
                    List<TransportedItemStack> outList = new ArrayList<>();
                    TransportedItemStack held = null;
                    TransportedItemStack result = transported.copy();
                    result.stack = out;
                    if (!transported.stack.isEmpty())
                        held = transported.copy();
                    outList.add(result);
                    handler.handleProcessingOnItem(transported, TransportedItemStackHandlerBehaviour.TransportedResult.convertToAndLeaveHeld(outList, held));
                }
            }
            case HIGH_PRESSURE_CUTTING -> {
                ItemStack out = MechanicalSpoutProcessingMethods.processItem(behaviour.getWorld(), requiredAmountForItem, transported.stack, fluid, Mode.HIGH_PRESSURE_CUTTING);
                if (!out.isEmpty()) {
                    transported.clearFanProcessingData();
                    List<TransportedItemStack> outList = new ArrayList<>();
                    TransportedItemStack held = null;
                    TransportedItemStack result = transported.copy();
                    result.stack = out;
                    if (!transported.stack.isEmpty())
                        held = transported.copy();
                    outList.add(result);
                    handler.handleProcessingOnItem(transported, TransportedItemStackHandlerBehaviour.TransportedResult.convertToAndLeaveHeld(outList, held));
                }
            }
            case SUPER_HIGH_PRESSURE_CUTTING -> {
                ItemStack out = MechanicalSpoutProcessingMethods.processItem(behaviour.getWorld(), requiredAmountForItem, transported.stack, fluid, Mode.SUPER_HIGH_PRESSURE_CUTTING);
                if (!out.isEmpty()) {
                    transported.clearFanProcessingData();
                    List<TransportedItemStack> outList = new ArrayList<>();
                    TransportedItemStack held = null;
                    TransportedItemStack result = transported.copy();
                    result.stack = out;
                    if (!transported.stack.isEmpty())
                        held = transported.copy();
                    outList.add(result);
                    handler.handleProcessingOnItem(transported, TransportedItemStackHandlerBehaviour.TransportedResult.convertToAndLeaveHeld(outList, held));
                }
            }
        }

        behaviour.specifics.getTankHandler()
                .setFluid(fluid);
        behaviour.sendSplash = true;
        behaviour.blockEntity.notifyUpdate();
        behaviour.running = false;
        return HOLD;
    }
}
