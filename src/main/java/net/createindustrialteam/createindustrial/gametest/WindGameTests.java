package net.createindustrialteam.createindustrial.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.contraptions.bearing.SailBlock;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.wind.IndustrialWindmillBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateIndustrial.MODID)
@PrefixGameTestTemplate(false)
public final class WindGameTests {
    private static BlockPos pos(GameTestHelper helper) { return helper.absolutePos(new BlockPos(4, 4, 4)); }

    private static IndustrialWindmillBearingBlockEntity bearing(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = pos(helper);
        level.setBlock(pos, CIBlocks.INDUSTRIAL_WINDMILL_BEARING.get().defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.NORTH), 3);
        level.setBlock(pos.south(), AllBlocks.SHAFT.getDefaultState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 3);
        return (IndustrialWindmillBearingBlockEntity) level.getBlockEntity(pos);
    }

    private static void rotor(GameTestHelper helper, int industrial) {
        int index = 0;
        for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) {
            BlockState state = index++ < industrial ? CIBlocks.INDUSTRIAL_SAIL.get().defaultBlockState()
                    : AllBlocks.SAIL.getDefaultState();
            helper.getLevel().setBlock(pos(helper).north().offset(x, y, 0),
                    state.setValue(BlockStateProperties.FACING, Direction.NORTH), 3);
        }
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void industrialSailsDriveStandardBearing(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = pos(helper);
        level.setBlock(pos, AllBlocks.WINDMILL_BEARING.getDefaultState()
                .setValue(BlockStateProperties.FACING, Direction.NORTH), 3);
        level.setBlock(pos.south(), AllBlocks.SHAFT.getDefaultState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 3);
        rotor(helper, 9);
        var bearing = (WindmillBearingBlockEntity) level.getBlockEntity(pos);
        bearing.assemble();
        helper.runAfterDelay(25, () -> {
            var shaft = (KineticBlockEntity) level.getBlockEntity(pos.south());
            helper.assertTrue(bearing.isRunning() && shaft.getSpeed() != 0,
                    "Create's windmill bearing did not turn the shaft with nine industrial sails");
            bearing.disassemble();
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void realRotorTurnsAndDrivesCreateShaft(GameTestHelper helper) {
        var be = bearing(helper);
        rotor(helper, 9);
        be.assemble();
        helper.assertTrue(be.isRunning() && be.getMovedContraption() != null,
                "industrial rotor did not assemble as a real Create contraption");
        helper.assertTrue(be.totalSails() == 9 && be.industrialSails() == 9, "assembled sail count is incorrect");
        float initialAngle = be.getInterpolatedAngle(0);
        helper.runAfterDelay(25, () -> {
            var shaft = (KineticBlockEntity) helper.getLevel().getBlockEntity(pos(helper).south());
            helper.assertTrue(be.getGeneratedSpeed() != 0 && Math.abs(shaft.getSpeed()) == Math.abs(be.getGeneratedSpeed()),
                    "rear shaft did not receive real Create rotational power");
            helper.assertTrue(be.getInterpolatedAngle(0) != initialAngle, "contraption does not rotate");
            helper.assertTrue(be.calculateAddedStressCapacity() == (float) BlockStressValues.getCapacity(AllBlocks.WINDMILL_BEARING.get()),
                    "per-RPM capacity was doubled as well as speed");
            var saved = be.saveWithoutMetadata(helper.getLevel().registryAccess());
            var restored = new IndustrialWindmillBearingBlockEntity(pos(helper), be.getBlockState());
            restored.loadWithComponents(saved, helper.getLevel().registryAccess());
            helper.assertTrue(restored.getGeneratedSpeed() == be.getGeneratedSpeed(),
                    "reload without attached entity multiplied already-final speed");
            helper.assertTrue(restored.totalSails() == 9 && restored.industrialSails() == 9, "saved rotor metadata lost");
            be.disassemble();
            helper.assertTrue(!be.isRunning() && be.getGeneratedSpeed() == 0, "disassembly still generates power");
            for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++)
                helper.assertTrue(helper.getLevel().getBlockState(pos(helper).north().offset(x, y, 0))
                        .is(CIBlocks.INDUSTRIAL_SAIL.get()), "disassembly lost an industrial panel");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void industrialAndMixedRotorsUseOneCapacityMultiplier(GameTestHelper helper) {
        var be = bearing(helper);
        rotor(helper, 0);
        be.assemble();
        float cloth = be.getGeneratedSpeed();
        helper.assertTrue(be.isRunning() && cloth != 0, "cloth baseline failed to assemble");
        be.disassemble();
        rotor(helper, 9);
        be.assemble();
        float industrial = be.getGeneratedSpeed();
        helper.assertTrue(Math.abs(industrial - cloth * 2) < .00001F,
                "all-industrial rotor must give twice the speed in the same environment");
        float capacity = be.calculateAddedStressCapacity();
        helper.assertTrue(Math.abs(industrial * capacity - 2 * cloth * capacity) < .001F,
                "total industrial stress capacity must double once");
        be.disassemble();
        rotor(helper, 4);
        be.assemble();
        helper.assertTrue(be.totalSails() == 9 && be.industrialSails() == 4, "mixed rotor attachment/count failed");
        helper.assertTrue(Math.abs(be.getGeneratedSpeed() - cloth * (1 + 4F / 9)) < .00001F,
                "mixed rotor material share was not interpolated");
        be.disassemble();
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void removingBearingStopsPowerAndReturnsRotor(GameTestHelper helper) {
        var be = bearing(helper);
        rotor(helper, 9);
        be.assemble();
        helper.runAfterDelay(20, () -> helper.getLevel().destroyBlock(pos(helper), false));
        helper.runAfterDelay(35, () -> {
            var shaft = (KineticBlockEntity) helper.getLevel().getBlockEntity(pos(helper).south());
            helper.assertTrue(shaft.getSpeed() == 0, "destroyed windmill left a powered kinetic network");
            for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++)
                helper.assertTrue(helper.getLevel().getBlockState(pos(helper).north().offset(x, y, 0))
                        .is(CIBlocks.INDUSTRIAL_SAIL.get()), "bearing destruction lost rotor panels");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 80)
    public static void rigidSailsKeepShapeAndSurviveAdjacentDyeAndShears(GameTestHelper helper) {
        var level = helper.getLevel();
        var panel = pos(helper);
        var clothPos = panel.west();
        var northPanel = CIBlocks.INDUSTRIAL_SAIL.get().defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.NORTH);
        level.setBlock(panel, northPanel, 3);
        helper.assertTrue(BlockMovementChecks.isBlockAttachedTowards(northPanel, level, panel, Direction.WEST),
                "metal panel must attach to in-plane rotor neighbors");
        helper.assertTrue(!BlockMovementChecks.isBlockAttachedTowards(northPanel, level, panel, Direction.NORTH),
                "metal panel must not collect blocks through its face");
        helper.assertTrue(BlockMovementChecks.isNotSupportive(northPanel, Direction.NORTH)
                        && !BlockMovementChecks.isNotSupportive(northPanel, Direction.WEST),
                "panel support rules differ from native Create sails");
        for (Direction facing : Direction.values()) {
            var state = northPanel.setValue(BlockStateProperties.FACING, facing);
            var shape = state.getCollisionShape(level, panel, CollisionContext.empty()).bounds();
            double size = switch (facing.getAxis()) {
                case X -> shape.getXsize();
                case Y -> shape.getYsize();
                case Z -> shape.getZsize();
            };
            helper.assertTrue(Math.abs(size - .25) < .00001, "panel collision does not match the four-pixel blade for " + facing);
        }
        level.setBlock(clothPos, AllBlocks.SAIL.getDefaultState().setValue(BlockStateProperties.FACING, Direction.NORTH), 3);
        // The second application invokes Create's adjacent/flood-fill branch.
        for (int i = 0; i < 2; i++) {
            var state = level.getBlockState(clothPos);
            ((SailBlock) state.getBlock()).applyDye(state, level, clothPos, Vec3.atCenterOf(clothPos), DyeColor.RED);
        }
        helper.assertTrue(level.getBlockState(panel).is(CIBlocks.INDUSTRIAL_SAIL.get()), "adjacent dye converted metal into cloth");
        for (int i = 0; i < 2; i++) {
            var state = level.getBlockState(clothPos);
            ((SailBlock) state.getBlock()).applyDye(state, level, clothPos, Vec3.atCenterOf(clothPos), null);
        }
        helper.assertTrue(level.getBlockState(panel).is(CIBlocks.INDUSTRIAL_SAIL.get()), "adjacent shears converted metal into a frame");
        level.setBlock(panel, Blocks.AIR.defaultBlockState(), 3);
        helper.succeed();
    }

    private WindGameTests() {}
}
