package net.createindustrialteam.createindustrial.gametest;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateIndustrial.MODID)
@PrefixGameTestTemplate(false)
public final class LogicGateGameTests {
    private LogicGateGameTests() {}

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void andGateRequiresBothInputsAndSolidSupport(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
        var gate = CIBlocks.LOGIC_GATE_AND.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, gate, 3);
        level.setBlock(pos.south(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);

        helper.runAfterDelay(4, () -> {
            helper.assertTrue(level.getSignal(pos, Direction.SOUTH) == 0, "One input powered the AND gate");
            level.setBlock(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        });
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(level.getSignal(pos, Direction.SOUTH) == 15, "Missing front output");
            helper.assertTrue(level.getSignal(pos, Direction.NORTH) == 0, "Gate powered its rear input");
            level.removeBlock(pos.east(), false);
        });
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(level.getSignal(pos, Direction.SOUTH) == 0, "Output stayed on after input removal");
            level.removeBlock(pos.below(), false);
            helper.assertTrue(level.getBlockState(pos).isAir(), "Gate stayed in place without support");
            helper.succeed();
        });
    }
}
