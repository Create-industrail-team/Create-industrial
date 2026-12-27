package net.createindustrialteam.createindustrial.wind;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import java.util.List;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.createindustrialteam.createindustrial.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A real Create rotor; environmental sampling does not replace Create's assembly or kinetic network. */
public final class IndustrialWindmillBearingBlockEntity extends WindmillBearingBlockEntity {
    private ControlledContraptionEntity countedContraption;
    private int industrialSails, totalSails;
    private double environment = 1;
    private boolean environmentSampled;
    private long nextEnvironmentCheck;

    public IndustrialWindmillBearingBlockEntity(BlockPos pos, BlockState state) {
        super(CIBlockEntities.INDUSTRIAL_WINDMILL.get(), pos, state);
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide()) {
            boolean changed = movedContraption != countedContraption;
            if (changed) countAttachedRotor();
            long now = level.getGameTime();
            if (!environmentSampled || now >= nextEnvironmentCheck) {
                double previous = environment;
                sampleEnvironment();
                nextEnvironmentCheck = now + Config.WIND_CHECK_TICKS.get();
                changed |= previous != environment;
            }
            if (changed && running && movedContraption != null) {
                updateGeneratedRotation();
            }
        }
        super.tick();
    }

    @Override
    public void attach(ControlledContraptionEntity contraption) {
        super.attach(contraption);
        // Reconcile the restored kinetic source as soon as Create reconnects an unloaded entity.
        if (level != null && !level.isClientSide() && movedContraption == contraption && running) {
            sampleEnvironment();
            countAttachedRotor();
            updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (!running) return 0;
        // LastGenerated already contains both factors. During reload, multiplying it again compounds output.
        if (movedContraption == null) return lastGeneratedSpeed;
        if (!environmentSampled && level != null && !level.isClientSide()) sampleEnvironment();
        countAttachedRotor();
        return WindRules.generatedSpeed(super.getGeneratedSpeed(), industrialSails, totalSails,
                environment, Config.WIND_MAX_RPM.get());
    }

    private void countAttachedRotor() {
        if (movedContraption == countedContraption) return;
        countedContraption = movedContraption;
        industrialSails = 0;
        totalSails = 0;
        if (movedContraption == null || !(movedContraption.getContraption() instanceof BearingContraption rotor)) return;
        totalSails = rotor.getSailBlocks();
        for (var block : rotor.getBlocks().values())
            if (block.state().getBlock() instanceof IndustrialSailBlock) industrialSails++;
    }

    private void sampleEnvironment() {
        var biome = level.getBiome(worldPosition);
        double biomeFactor = biome.is(BiomeTags.IS_MOUNTAIN) ? Config.WIND_MOUNTAINS.get()
                : biome.is(BiomeTags.IS_OCEAN) ? Config.WIND_OCEAN.get()
                : biome.is(BiomeTags.IS_FOREST) ? Config.WIND_FOREST.get()
                : biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS) ? Config.WIND_PLAINS.get()
                : Config.WIND_OTHER.get();
        double altitude = WindRules.heightMultiplier(worldPosition.getY(), Config.WIND_LOW_HEIGHT.get(),
                Config.WIND_HIGH_HEIGHT.get(), Config.WIND_LOW_FACTOR.get(), Config.WIND_HIGH_FACTOR.get());
        environment = WindRules.environmentMultiplier(biomeFactor, altitude,
                Config.WIND_DISABLE_CEILING.get() && level.dimensionType().hasCeiling());
        environmentSampled = true;
    }

    @Override
    protected Block getStressConfigKey() {
        // Create multiplies the base capacity (normally 512 SU/RPM) by our actual RPM once.
        // Doubling this value as well as speed would accidentally produce four times the total SU.
        return AllBlocks.WINDMILL_BEARING.get();
    }

    @Override public boolean isWoodenTop() { return false; }
    public int industrialSails() { return industrialSails; }
    public int totalSails() { return totalSails; }
    public double environmentMultiplier() { return environment; }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("IndustrialSails", industrialSails);
        tag.putInt("TotalSails", totalSails);
        tag.putDouble("WindEnvironment", environment);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        totalSails = Math.max(0, tag.getInt("TotalSails"));
        industrialSails = Math.clamp(tag.getInt("IndustrialSails"), 0, totalSails);
        double stored = tag.getDouble("WindEnvironment");
        environment = Double.isFinite(stored) ? Math.clamp(stored, 0, 4) : 0;
        // The server resamples after loading; clients only display server-provided values.
        environmentSampled = false;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        tooltip.add(Component.translatable("goggle.createindustrial.wind.sails", industrialSails, totalSails));
        tooltip.add(Component.translatable("goggle.createindustrial.wind.environment", Math.round(environment * 100)));
        if (environment == 0) tooltip.add(Component.translatable("goggle.createindustrial.wind.no_wind"));
        return true;
    }
}
