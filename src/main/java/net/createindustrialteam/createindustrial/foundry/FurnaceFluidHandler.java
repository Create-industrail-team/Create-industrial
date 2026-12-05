package net.createindustrialteam.createindustrial.foundry;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** The same molten-metal tank and slag tank on all sides, with safe simulation. */
public final class FurnaceFluidHandler implements IFluidHandler {
    private final BlastFurnaceBlockEntity machine;
    FurnaceFluidHandler(BlastFurnaceBlockEntity machine) { this.machine = machine; }

    @Override public int getTanks() { return 2; }
    @Override public FluidStack getFluidInTank(int tank) {
        if (!machine.automationAvailable()) return FluidStack.EMPTY;
        return switch (tank) {
            case 0 -> machine.moltenFluid();
            case 1 -> machine.slagFluid();
            default -> FluidStack.EMPTY;
        };
    }
    @Override public int getTankCapacity(int tank) { return tank == 0 || tank == 1 ? machine.capacity() : 0; }
    @Override public boolean isFluidValid(int tank, FluidStack fluid) {
        return machine.automationAvailable() && tank == 0 && !fluid.isEmpty()
                && ModMoltenFluids.metalOf(fluid.getFluid()) != MoltenMetal.NONE;
    }
    @Override public int fill(FluidStack fluid, FluidAction action) {
        if (fluid.isEmpty() || !machine.automationAvailable()
                || (action.execute() && !machine.automationCanWrite())) return 0;
        // Molten tanks store only a fluid type and quantity. Reject extra data
        // components that would otherwise be silently discarded by insertion.
        if (!FluidStack.isSameFluidSameComponents(fluid,
                new FluidStack(fluid.getFluid(),fluid.getAmount()))) return 0;
        return machine.acceptMolten(fluid, action.execute());
    }
    @Override public FluidStack drain(FluidStack requested, FluidAction action) {
        if (!machine.automationAvailable() || requested.isEmpty()
                || (action.execute() && !machine.automationCanWrite())) return FluidStack.EMPTY;
        FluidStack stored = requested.is(ModMoltenFluids.SLAG.get())
                ? machine.slagFluid() : machine.moltenFluid();
        // Filtered Create drains must get exactly the fluid they requested,
        // including component identity, not merely a matching registry ID.
        if (stored.isEmpty() || !FluidStack.isSameFluidSameComponents(stored,requested))
            return FluidStack.EMPTY;
        return requested.is(ModMoltenFluids.SLAG.get())
                ? machine.drainSlag(requested.getAmount(),action.execute())
                : machine.drainMolten(requested.getAmount(),action.execute());
    }
    @Override public FluidStack drain(int maxDrain, FluidAction action) {
        if (!machine.automationAvailable() || maxDrain <= 0
                || (action.execute() && !machine.automationCanWrite())) return FluidStack.EMPTY;
        FluidStack metal = machine.drainMolten(maxDrain, action.execute());
        return metal.isEmpty() ? machine.drainSlag(maxDrain, action.execute()) : metal;
    }
}
