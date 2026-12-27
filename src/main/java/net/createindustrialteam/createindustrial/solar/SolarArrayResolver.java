package net.createindustrialteam.createindustrial.solar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;

/** Loaded chunks only. Each globally aligned sample shares panel ownership queries. */
public final class SolarArrayResolver {
    public record Result(int selectedPanels, int ownedPanels, int exposedPanels, double effectivePanels, int capacity) {}

    private record PanelKey(int x, int y, int z) {}

    private static final Map<Level, Sample> SAMPLES = new WeakHashMap<>();

    private static final class Sample {
        final long tick;
        final Map<PanelKey, SolarTopology.Output> owners = new HashMap<>();
        Sample(long tick) {
            this.tick = tick;
        }
    }

    private SolarArrayResolver() {}

    private static boolean panel(Level level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).is(CIBlocks.SOLAR_PANEL.get());
    }

    private static boolean hasDirectSunlight(Level level, PanelKey panel) {
        if (!level.dimensionType().hasSkyLight()) return false;
        var chunk = level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(panel.x()), SectionPos.blockToSectionCoord(panel.z()));
        if (chunk == null) return false;

        // The column updates when a roof changes. Propagated light can lag behind by several ticks.
        int lowestSky = chunk.getSkyLightSources().getLowestSourceY(
                SectionPos.sectionRelative(panel.x()), SectionPos.sectionRelative(panel.z()));
        return panel.y() + 1 >= lowestSky;
    }

    /** Top connection wins when present, so one output never mixes panel elevations. */
    public static int plane(Level level, BlockPos output) {
        return panel(level, output.above()) ? output.getY() + 1 : output.getY();
    }

    public static boolean eligible(Level level, BlockPos output, BlockPos panel) {
        if (!level.hasChunkAt(output)) return false;
        var state = level.getBlockState(output);
        if (!state.is(CIBlocks.SOLAR_PANEL_OUTPUT.get()) || plane(level, output) != panel.getY()) return false;
        if (output.above().equals(panel)) return true;
        for (Direction side : Direction.Plane.HORIZONTAL)
            if (side != state.getValue(SolarPanelOutputBlock.HORIZONTAL_FACING) && output.relative(side).equals(panel)) return true;
        return false;
    }

    public static Result inspect(Level level, BlockPos output) {
        Sample sample = SAMPLES.compute(level, (key, old) -> old != null && old.tick == level.getGameTime() ? old : new Sample(level.getGameTime()));
        int y = plane(level, output);
        SolarTopology.Output identity = new SolarTopology.Output(output.getX(), output.getY(), output.getZ());
        SolarTopology.Access access = new SolarTopology.Access() {
            @Override
            public boolean panel(SolarTopology.Cell cell) {
                return SolarArrayResolver.panel(level, new BlockPos(cell.x(), y, cell.z()));
            }

            @Override
            public List<SolarTopology.Output> outputsTouching(SolarTopology.Cell cell) {
                BlockPos pos = new BlockPos(cell.x(), y, cell.z());
                List<SolarTopology.Output> outputs = new ArrayList<>();
                for (Direction side : Direction.values()) {
                    if (side == Direction.UP) continue;
                    BlockPos candidate = pos.relative(side);
                    if (eligible(level, candidate, pos)) outputs.add(new SolarTopology.Output(candidate.getX(), candidate.getY(), candidate.getZ()));
                }
                return outputs;
            }
        };
        List<SolarTopology.Cell> seeds = new ArrayList<>();
        if (y == output.getY() + 1) seeds.add(new SolarTopology.Cell(output.getX(), output.getZ()));
        else for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = output.relative(side);
            if (eligible(level, output, neighbor)) seeds.add(new SolarTopology.Cell(neighbor.getX(), neighbor.getZ()));
        }
        List<SolarTopology.Cell> selected = SolarTopology.selected(access, seeds);
        int owned = 0, exposed = 0;
        for (SolarTopology.Cell cell : selected) {
            PanelKey key = new PanelKey(cell.x(), y, cell.z());
            SolarTopology.Output owner;
            if (sample.owners.containsKey(key)) owner = sample.owners.get(key);
            else {
                owner = SolarTopology.owner(access, cell);
                sample.owners.put(key, owner);
            }
            if (!identity.equals(owner)) continue;
            owned++;
            if (hasDirectSunlight(level, key)) exposed++;
        }
        double angle = level.getSunAngle(1);
        // Weather also darkens Level.isDay(), so use the sun angle to avoid counting it twice.
        double sunlight = SolarRules.sunlight(level.dimensionType().hasSkyLight(), Math.cos(angle) > 0, angle,
                level.getRainLevel(1), level.getThunderLevel(1));
        double effective = exposed * sunlight;
        return new Result(selected.size(), owned, exposed, effective, SolarRules.capacity(effective));
    }
}
