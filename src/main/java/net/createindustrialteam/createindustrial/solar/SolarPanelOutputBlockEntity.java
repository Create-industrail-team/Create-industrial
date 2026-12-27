package net.createindustrialteam.createindustrial.solar;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import java.util.List;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Create multiplies capacity-per-RPM by generated speed exactly once. */
public final class SolarPanelOutputBlockEntity extends GeneratingKineticBlockEntity {
    private int generatedCapacity, selected, owned, exposed;
    private double effective;

    public SolarPanelOutputBlockEntity(BlockPos pos, BlockState state) {
        super(CIBlockEntities.SOLAR_OUTPUT.get(), pos, state);
    }

    @Override
    public float getGeneratedSpeed() {
        return generatedCapacity > 0 ? SolarRules.RPM : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = SolarRules.capacityPerRpm(generatedCapacity);
        return lastCapacityProvided;
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied = 0;
        return 0;
    }

    public int totalCapacity() {
        return generatedCapacity;
    }

    public int ownedPanels() {
        return owned;
    }

    public int exposedPanels() {
        return exposed;
    }

    public int selectedPanels() {
        return selected;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide()) {
            // Let Create reconcile its saved network contribution, then discard old environmental output.
            generatedCapacity = 0;
            selected = 0;
            owned = 0;
            exposed = 0;
            effective = 0;
            if (hasNetwork()) notifyStressCapacityChange(0);
            updateGeneratedRotation();
        }
    }

    @Override
    public void tick() {
        super.tick();
        // All outputs sample the same world tick; new controllers wait at most one second.
        if (level == null || level.isClientSide() || level.getGameTime() % SolarRules.CHECK_INTERVAL != 0) return;
        refreshGeneration();
    }
    /** Also used by GameTests; ordinary gameplay samples only once per second. */
    public void refreshGeneration() {
        if (level == null || level.isClientSide()) return;
        SolarArrayResolver.Result result = SolarArrayResolver.inspect(level, worldPosition);
        boolean changed = generatedCapacity != result.capacity() || selected != result.selectedPanels() || owned != result.ownedPanels()
                || exposed != result.exposedPanels() || effective != result.effectivePanels();
        generatedCapacity = result.capacity();
        selected = result.selectedPanels();
        owned = result.ownedPanels();
        exposed = result.exposedPanels();
        effective = result.effectivePanels();
        if (getBlockState().getValue(SolarPanelOutputBlock.ACTIVE) != (generatedCapacity > 0))
            level.setBlock(worldPosition, getBlockState().setValue(SolarPanelOutputBlock.ACTIVE, generatedCapacity > 0), 3);
        if (changed) {
            setChanged();
            updateGeneratedRotation();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        // Kept on disk only for Create's unloaded-network accounting, cleared in initialize().
        tag.putInt("SolarCapacity", generatedCapacity);
        tag.putInt("SolarSelected", selected);
        tag.putInt("SolarOwned", owned);
        tag.putInt("SolarExposed", exposed);
        tag.putDouble("SolarEffective", effective);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        generatedCapacity = Math.clamp(tag.getInt("SolarCapacity"), 0, SolarRules.MAX_CAPACITY);
        selected = Math.clamp(tag.getInt("SolarSelected"), 0, SolarRules.MAX_PANELS);
        owned = Math.clamp(tag.getInt("SolarOwned"), 0, selected);
        exposed = Math.clamp(tag.getInt("SolarExposed"), 0, owned);
        effective = Math.clamp(tag.getDouble("SolarEffective"), 0, exposed);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        tooltip.add(Component.translatable("goggle.createindustrial.solar.panels", owned, SolarRules.MAX_PANELS));
        tooltip.add(Component.translatable("goggle.createindustrial.solar.exposure", exposed, owned));
        tooltip.add(Component.translatable("goggle.createindustrial.solar.capacity", generatedCapacity, SolarRules.MAX_CAPACITY));
        if (owned == 0) tooltip.add(Component.translatable("goggle.createindustrial.solar.no_panels"));
        else if (generatedCapacity == 0) tooltip.add(Component.translatable("goggle.createindustrial.solar.no_sun"));
        return true;
    }
}
