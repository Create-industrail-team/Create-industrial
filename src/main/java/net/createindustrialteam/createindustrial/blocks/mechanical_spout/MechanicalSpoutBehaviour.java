package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.content.fluids.FluidFX;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlockEntity.SelectionMode;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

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
    boolean running;

    public static final int FILLING_TIME = 40;
    public static final int PRESSURE_CUTTING_TIME = 60;
    public static final int SUPER_PRESSURE_CUTTING_TIME = 80;
    public MechanicalSpoutSpecifics specifics;

    public int processingTicks;
    public boolean sendSplash;
    public BlockSpoutingBehaviour customProcess;

    Mode mode;

    public <T extends SmartBlockEntity & MechanicalSpoutSpecifics> MechanicalSpoutBehaviour(T be) {
        super(be);
        this.specifics = be;
        whenItemEnters((s, i) -> BeltMechanicalSpoutCallbacks.onItemReceived(s, i, this));
        whileItemHeld((s, i) -> BeltMechanicalSpoutCallbacks.whenItemHeld(s, i, this));
    }

    public interface MechanicalSpoutSpecifics {
        boolean tryProcessFilling(TransportedItemStack input, List<ItemStack> outputList, boolean simulate);
        boolean tryProcessPressureCutting(TransportedItemStack input, List<ItemStack> outputList, boolean simulate);
        boolean tryProcessSuperPressureCutting(TransportedItemStack input, List<ItemStack> outputList, boolean simulate);
        public default boolean tryProcess(TransportedItemStack input, List<ItemStack> outputList, boolean simulate, Mode mode) {
            return switch (mode) {
                case null -> false;
                case FILLING -> tryProcessFilling(input, outputList, simulate);
                case HIGH_PRESSURE_CUTTING -> tryProcessPressureCutting(input, outputList, simulate);
                case SUPER_HIGH_PRESSURE_CUTTING -> tryProcessSuperPressureCutting(input, outputList, simulate);
            };
        }

        public FluidStack getCurrentFluidInTank();
        public SmartFluidTank getTankHandler();
        public TankSegment getTank();

        public SelectionMode getMode();

        public float getKineticSpeed();
        public boolean isFastEnough();
    }

    @Override
    public void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);

        processingTicks = compound.getInt("ProcessingTicks");
        if (compound.contains("Mode"))
            mode = MechanicalSpoutBehaviour.Mode.values()[compound.getInt("Mode")];

        if (!clientPacket)
            return;
        if (compound.contains("Splash"))
            spawnSplash(specifics.getTank()
                    .getRenderedFluid());
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);

        compound.putInt("ProcessingTicks", processingTicks);
        if (mode != null)
            compound.putInt("Mode", mode.ordinal());

        if (sendSplash && clientPacket) {
            compound.putBoolean("Splash", true);
            sendSplash = false;
        }
    }

    public void start(Mode mode) {
        this.mode = mode;
        running = true;
        processingTicks = 0;
        blockEntity.sendData();
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        blockEntity.sendData();
    }

    @Override
    public void tick() {
        super.tick();

        // Update the current mode based on the mode selector
        setMode(Mode.getMode(specifics.getMode()));

        Level level = getWorld();
        BlockPos worldPosition = getPos();

        if (running && specifics.getKineticSpeed() == 0) {
            running = false;
            blockEntity.notifyUpdate();
            return;
        }

        FluidStack currentFluidInTank = specifics.getCurrentFluidInTank();
        if (mode == Mode.FILLING && processingTicks == -1 && (blockEntity.isVirtual() || !level.isClientSide()) && !currentFluidInTank.isEmpty()) {
            BlockPos filling = worldPosition.below(2);
            BlockSpoutingBehaviour behaviour = BlockSpoutingBehaviour.get(level, filling);
            if (behaviour != null && behaviour.fillBlock(level, filling, null, currentFluidInTank.copy(), true) > 0) {
                processingTicks = FILLING_TIME - (int)Math.ceil(Math.abs(specifics.getKineticSpeed()) * 0.1f);
                customProcess = behaviour;
                blockEntity.notifyUpdate();
            }
        }

        if (processingTicks >= 0) {
            processingTicks--;
            if (processingTicks == 5 && customProcess != null) {
                int fillBlock = customProcess.fillBlock(level, worldPosition.below(2), null, currentFluidInTank.copy(), false);
                customProcess = null;
                if (fillBlock > 0) {
                    specifics.getTankHandler()
                            .setFluid(FluidHelper.copyStackWithAmount(currentFluidInTank,
                                    currentFluidInTank.getAmount() - fillBlock));
                    sendSplash = true;
                    blockEntity.notifyUpdate();
                }
            }
        }

        if (processingTicks >= 8 && level.isClientSide) {
            specifics.getTankHandler();
            spawnProcessingParticles(specifics.getTank()
                    .getRenderedFluid());
        }
    }

    protected void spawnProcessingParticles(FluidStack fluid) {
        if (blockEntity.isVirtual() || fluid.isEmpty())
            return;
        Vec3 vec = VecHelper.getCenterOf(getPos());
        vec = vec.subtract(0, 8/16f, 0);
        ParticleOptions particle = FluidFX.getFluidParticle(fluid);
        getWorld().addAlwaysVisibleParticle(particle, vec.x, vec.y, vec.z, 0, -.1f, 0);
    }

    protected static int SPLASH_PARTICLE_COUNT = 20;

    protected void spawnSplash(FluidStack fluid) {
        if (blockEntity.isVirtual() || fluid.isEmpty())
            return;
        Vec3 vec = VecHelper.getCenterOf(getPos());
        vec = vec.subtract(0, 2 - 5 / 16f, 0);
        ParticleOptions particle = FluidFX.getFluidParticle(fluid);
        for (int i = 0; i < SPLASH_PARTICLE_COUNT; i++) {
            Vec3 m = VecHelper.offsetRandomly(Vec3.ZERO, getWorld().random, 0.125f);
            m = new Vec3(m.x, Math.abs(m.y), m.z);
            getWorld().addAlwaysVisibleParticle(particle, vec.x, vec.y, vec.z, m.x, m.y, m.z);
        }
    }

    public enum Mode implements StringRepresentable {
        FILLING("filling", SelectionMode.FILLING),
        HIGH_PRESSURE_CUTTING("pressure_cutting", SelectionMode.PRESSURE_CUTTING),
        SUPER_HIGH_PRESSURE_CUTTING("super_pressure_cutting", SelectionMode.SUPER_PRESSURE_CUTTING);

        final SelectionMode iconMode;

        private final String name;

        Mode(String name, SelectionMode iconMode) {
            this.name = name;
            this.iconMode = iconMode;
        }

        public static Mode getMode(SelectionMode iconMode) {
            for (Mode mode : Mode.values()) {
                if (mode.iconMode == iconMode) {
                    return mode;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return switch(this) {
                case FILLING -> "filling";
                case HIGH_PRESSURE_CUTTING -> "pressure_cutting";
                case SUPER_HIGH_PRESSURE_CUTTING -> "super_pressure_cutting";
            };
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
