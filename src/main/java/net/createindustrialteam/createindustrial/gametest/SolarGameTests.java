package net.createindustrialteam.createindustrial.gametest;

import com.simibubi.create.AllBlocks;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.solar.SolarArrayResolver;
import net.createindustrialteam.createindustrial.solar.SolarPanelBlock;
import net.createindustrialteam.createindustrial.solar.SolarPanelOutputBlock;
import net.createindustrialteam.createindustrial.solar.SolarPanelOutputBlockEntity;
import net.createindustrialteam.createindustrial.solar.SolarRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** One staged test owns time/weather changes, avoiding competing solar fixtures. */
@GameTestHolder(CreateIndustrial.MODID)
@PrefixGameTestTemplate(false)
public final class SolarGameTests {
    private SolarGameTests() {}

    private static BlockPos panel(BlockPos origin, int index) {
        return origin.offset(index % 11, 0, index / 11);
    }

    private static SolarPanelOutputBlockEntity output(GameTestHelper h, BlockPos pos) {
        var entity = h.getLevel().getBlockEntity(pos);
        h.assertTrue(entity instanceof SolarPanelOutputBlockEntity, "solar output block entity missing");
        return (SolarPanelOutputBlockEntity) entity;
    }

    private static void capacity(GameTestHelper h, SolarPanelOutputBlockEntity be, int panels, int expected) {
        be.refreshGeneration();
        h.assertTrue(be.ownedPanels() == panels, "owned panel count: " + be.ownedPanels() + " expected " + panels);
        h.assertTrue(be.totalCapacity() == expected, "solar SU: " + be.totalCapacity() + " expected " + expected);
        h.assertTrue(be.calculateAddedStressCapacity() * SolarRules.RPM == expected, "capacity/RPM conversion is wrong");
        if (expected > 0) h.assertTrue(be.getOrCreateNetwork().calculateCapacity() == expected, "Create network does not receive exact total SU");
    }

    @GameTest(template = "empty", timeoutTicks = 260, batch = "solar")
    public static void arraysSunlightOwnershipPlacementAndReload(GameTestHelper h) {
        var level = h.getLevel();
        long originalTime = level.getDayTime();
        boolean rain = level.isRaining(), thunder = level.isThundering();
        float originalRain = level.getRainLevel(1), originalThunder = level.getThunderLevel(1);
        level.setDayTime(6000);
        level.setWeatherParameters(100000, 0, false, false);
        BlockPos origin = h.absolutePos(new BlockPos(2, 3, 2)), generator = origin.below();
        level.setBlock(generator, CIBlocks.SOLAR_PANEL_OUTPUT.get().defaultBlockState(), 3);
        level.setBlock(generator.north(), AllBlocks.SHAFT.getDefaultState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 3);
        level.setBlock(origin, CIBlocks.SOLAR_PANEL.get().defaultBlockState(), 3);
        for (Direction face : Direction.Plane.HORIZONTAL) {
            var state = CIBlocks.SOLAR_PANEL_OUTPUT.get().defaultBlockState().setValue(SolarPanelOutputBlock.HORIZONTAL_FACING, face);
            h.assertTrue(CIBlocks.SOLAR_PANEL_OUTPUT.get().getRotationAxis(state) == face.getAxis(), "incorrect kinetic output axis");
            for (Direction side : Direction.values()) h.assertTrue(CIBlocks.SOLAR_PANEL_OUTPUT.get().hasShaftTowards(level, generator, state, side) == (side == face), "unexpected shaft face");
        }
        h.runAfterDelay(25, () -> {
            var be = output(h, generator);
            capacity(h, be, 1, 248);
            // A roof must take effect even when the light engine has not propagated it yet.
            level.setBlock(origin.above(), Blocks.STONE.defaultBlockState(), 3);
            capacity(h, be, 1, 0);
            level.setBlock(origin.above(), Blocks.GLASS.defaultBlockState(), 3);
            capacity(h, be, 1, 248);
            level.removeBlock(origin.above(), false);
            for (int count : new int[]{2, 16, 33}) {
                for (int i = 0; i < count; i++) level.setBlock(panel(origin, i), CIBlocks.SOLAR_PANEL.get().defaultBlockState(), 3);
                capacity(h, be, count, SolarRules.capacity(count));
            }
            BlockPos extra = origin.offset(11, 0, 0);
            level.setBlock(extra, CIBlocks.SOLAR_PANEL.get().defaultBlockState(), 3);
            capacity(h, be, 33, 8192);
            level.removeBlock(extra, false);
            h.assertTrue(level.getBlockEntity(origin) == null, "decorative panel unexpectedly has a generator entity");
            level.setDayTime(18000);
        });
        h.runAfterDelay(50, () -> {
            capacity(h, output(h, generator), 33, 0);
            level.setDayTime(6000);
            for (int i = 0; i < 11; i++) level.setBlock(panel(origin, i).above(2), Blocks.STONE.defaultBlockState(), 3);
            // Artificial block light cannot restore a covered panel's contribution.
            level.setBlock(origin.west().above(), Blocks.GLOWSTONE.defaultBlockState(), 3);
        });
        h.runAfterDelay(75, () -> {
            var be = output(h, generator);
            capacity(h, be, 33, SolarRules.capacity(22));
            h.assertTrue(be.exposedPanels() == 22, "roofed panels count as sunlit");
            for (int i = 0; i < 33; i++) level.setBlock(panel(origin, i).above(2), Blocks.STONE.defaultBlockState(), 3);
        });
        h.runAfterDelay(100, () -> {
            capacity(h, output(h, generator), 33, 0);
            for (int i = 0; i < 33; i++) level.removeBlock(panel(origin, i).above(2), false);
            BlockPos second = panel(origin, 32).below();
            level.setBlock(second, CIBlocks.SOLAR_PANEL_OUTPUT.get().defaultBlockState().setValue(SolarPanelOutputBlock.HORIZONTAL_FACING, Direction.SOUTH), 3);
        });
        h.runAfterDelay(125, () -> {
            var first = output(h, generator);
            var second = output(h, panel(origin, 32).below());
            first.refreshGeneration();
            second.refreshGeneration();
            h.assertTrue(first.ownedPanels() > 0 && second.ownedPanels() > 0, "both connected outputs should own panels");
            h.assertTrue(first.ownedPanels() + second.ownedPanels() == 33, "outputs double-counted or lost connected panels");
            h.assertTrue(first.totalCapacity() + second.totalCapacity() <= 8192, "shared array exceeds its physical panel capacity");
            level.removeBlock(panel(origin, 32).below(), false);
            testPlacement(h, origin.offset(0, 0, 8));
        });
        h.runAfterDelay(150, () -> {
            var be = output(h, generator);
            capacity(h, be, 33, 8192);
            var saved = be.saveWithFullMetadata(level.registryAccess());
            var restored = BlockEntity.loadStatic(generator, level.getBlockState(generator), saved, level.registryAccess());
            h.assertTrue(restored instanceof SolarPanelOutputBlockEntity, "saved output failed to load");
            // Replace the actual entity through normal removal; its old network is detached first.
            level.removeBlockEntity(generator);
            level.setBlockEntity(restored);
            level.setDayTime(18000);
        });
        h.runAfterDelay(175, () -> {
            capacity(h, output(h, generator), 33, 0);
            level.setDayTime(6000);
            // Break the sole connector to the remote row: disconnected decoration cannot contribute.
            for (int i = 1; i < 33; i++) level.removeBlock(panel(origin, i), false);
        });
        h.runAfterDelay(200, () -> {
            capacity(h, output(h, generator), 1, 248);
            level.setDayTime(6000);
            level.setWeatherParameters(0, 12000, true, true);
            level.setRainLevel(1);
            level.setThunderLevel(1);
        });
        h.runAfterDelay(225, () -> {
            capacity(h, output(h, generator), 1, SolarRules.capacity(.175));
            level.setDayTime(6000);
            level.setRainLevel(0);
            level.setThunderLevel(0);
            BlockPos decoration = origin.offset(0, 0, 8), edge = decoration.south();
            level.setBlock(edge, CIBlocks.SOLAR_PANEL_OUTPUT.get().defaultBlockState()
                    .setValue(SolarPanelOutputBlock.HORIZONTAL_FACING, Direction.SOUTH), 3);
            h.assertTrue(SolarArrayResolver.inspect(level, edge).capacity() == 248, "eligible edge output failed to attach");
            level.setBlock(edge, level.getBlockState(edge).setValue(SolarPanelOutputBlock.HORIZONTAL_FACING, Direction.NORTH), 3);
            h.assertTrue(SolarArrayResolver.inspect(level, edge).capacity() == 0, "shaft face incorrectly accepts a panel");
            level.setDayTime(originalTime);
            level.setWeatherParameters(12000, rain ? 12000 : 0, rain, thunder);
            level.setRainLevel(originalRain);
            level.setThunderLevel(originalThunder);
            h.succeed();
        });
    }

    private static void testPlacement(GameTestHelper h, BlockPos panel) {
        var level = h.getLevel();
        var state = CIBlocks.SOLAR_PANEL.get().defaultBlockState().setValue(SolarPanelBlock.FACING, Direction.EAST);
        level.setBlock(panel, state, 3);
        var player = FakePlayerFactory.getMinecraft(level);
        player.getAbilities().mayBuild = true;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CIItems.SOLAR_PANEL.get()));
        player.setPos(panel.getX() + .5, panel.getY() + 1, panel.getZ() - 3);
        var hit = new BlockHitResult(Vec3.atCenterOf(panel).add(.49, 0, 0), Direction.UP, panel, false);
        var preview = SolarPanelBlock.preview(player, level, state, panel, hit);
        h.assertTrue(preview != null && preview.valid(), "adjacent panel ghost missing");
        h.assertTrue(preview.pos().getY() == panel.getY() && preview.facing() == Direction.EAST, "panel ghost failed to snap/match orientation");
        h.assertTrue(level.getBlockState(preview.pos()).isAir(), "ghost created a real block");
        for (Direction side : Direction.Plane.HORIZONTAL) level.setBlock(panel.relative(side), Blocks.STONE.defaultBlockState(), 3);
        var blocked = SolarPanelBlock.preview(player, level, state, panel, hit);
        h.assertTrue(blocked != null && !blocked.valid(), "blocked target was considered valid");
    }
}
