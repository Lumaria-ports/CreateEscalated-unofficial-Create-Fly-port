package rbasamoyai.escalated.test;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.kinetics.base.DirectionalKineticBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.escalated.CreateEscalated;
import rbasamoyai.escalated.index.EscalatedItems;
import rbasamoyai.escalated.walkways.*;

/** Checks on a headless server. Each test builds in its own empty 8x8x8 area. */
public class EscalatedTests {

    private static void shaft(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, AllBlocks.SHAFT.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 8; ++x)
            for (int z = 0; z < 8; ++z)
                helper.setBlock(x, 0, z, Blocks.STONE);
    }

    /** Builds a straight walkway as the steps item does, between shafts at z=1 and z=6. */
    private static void buildWalkway(GameTestHelper helper) {
        floor(helper);
        BlockPos a = new BlockPos(2, 1, 1), b = new BlockPos(2, 1, 6);
        shaft(helper, a);
        shaft(helper, b);
        WalkwayConnectorItem item = EscalatedItems.METAL_WALKWAY_STEPS;
        BlockPos absA = helper.absolutePos(a), absB = helper.absolutePos(b);
        helper.assertTrue(item.canConnect(helper.getLevel(), absA, absB), "shafts 5 apart should connect");
        item.createSteps(helper.getLevel(), absA, absB);
    }

    @GameTest(maxTicks = 100)
    public void walkwayForms(GameTestHelper helper) {
        buildWalkway(helper);
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, 1)).getBlock() instanceof WalkwayTerminalBlock, "start is not a terminal");
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, 6)).getBlock() instanceof WalkwayTerminalBlock, "end is not a terminal");
        for (int z = 2; z <= 5; ++z)
            helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, z)).getBlock() instanceof NarrowWalkwayBlock, "z=" + z + " is not a walkway");
        helper.runAfterDelay(5, () -> {
            WalkwayBlockEntity be = helper.getBlockEntity(new BlockPos(2, 1, 3), WalkwayBlockEntity.class);
            helper.assertTrue(be.getControllerBE() != null, "walkway has no controller after a few ticks");
            helper.assertTrue(be.getControllerBE().walkwayLength == 6, "length is " + be.getControllerBE().walkwayLength + ", expected 6");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void escalatorForms(GameTestHelper helper) {
        floor(helper);
        // An escalator needs the horizontal distance to be the height plus 3
        BlockPos a = new BlockPos(2, 1, 1), b = new BlockPos(2, 3, 6);
        shaft(helper, a);
        shaft(helper, b);
        WalkwayConnectorItem item = EscalatedItems.METAL_WALKWAY_STEPS;
        BlockPos absA = helper.absolutePos(a), absB = helper.absolutePos(b);
        helper.assertTrue(item.canConnect(helper.getLevel(), absA, absB), "escalator shafts should connect");
        item.createSteps(helper.getLevel(), absA, absB);
        int sloped = 0;
        for (int y = 1; y <= 3; ++y)
            for (int z = 1; z <= 6; ++z) {
                BlockState state = helper.getBlockState(new BlockPos(2, y, z));
                if (state.getBlock() instanceof NarrowEscalatorBlock esc && esc.getWalkwaySlope(state) != WalkwaySlope.HORIZONTAL)
                    ++sloped;
            }
        CreateEscalated.LOGGER.info("TEST: escalator has {} sloped blocks", sloped);
        helper.assertTrue(sloped >= 2, "escalator has only " + sloped + " sloped blocks");
        helper.runAfterDelay(5, () -> {
            WalkwayBlockEntity be = helper.getBlockEntity(new BlockPos(2, 1, 1), WalkwayBlockEntity.class);
            helper.assertTrue(be.getControllerBE() != null, "escalator has no controller after a few ticks");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 200)
    public void poweredWalkwayCarries(GameTestHelper helper) {
        buildWalkway(helper);
        // Creative motor beside the start terminal, pointing into it
        helper.setBlock(new BlockPos(1, 1, 1), AllBlocks.CREATIVE_MOTOR.defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.EAST));
        helper.runAfterDelay(10, () -> {
            WalkwayBlockEntity be = helper.getBlockEntity(new BlockPos(2, 1, 3), WalkwayBlockEntity.class);
            CreateEscalated.LOGGER.info("TEST: walkway speed {}", be.getSpeed());
            helper.assertTrue(be.getSpeed() != 0, "walkway is not turning");
            ArmorStand stand = helper.spawn(EntityTypes.ARMOR_STAND, new Vec3(2.5, 2.0, 3.5));
            double startZ = stand.getZ();
            helper.runAfterDelay(60, () -> {
                double moved = stand.getZ() - startZ;
                CreateEscalated.LOGGER.info("TEST: armor stand moved {} blocks along the walkway", moved);
                helper.assertTrue(Math.abs(moved) > 0.5, "armor stand only moved " + moved);
                helper.succeed();
            });
        });
    }

    @GameTest(maxTicks = 100)
    public void breakingRemovesWalkway(GameTestHelper helper) {
        buildWalkway(helper);
        helper.runAfterDelay(5, () -> {
            helper.destroyBlock(new BlockPos(2, 1, 3));
            helper.runAfterDelay(2, () -> {
                for (int z = 2; z <= 5; ++z)
                    helper.assertTrue(!(helper.getBlockState(new BlockPos(2, 1, z)).getBlock() instanceof WalkwayBlock), "z=" + z + " still a walkway");
                // Terminals carry a shaft, so they turn back into shafts
                helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, 1)).is(AllBlocks.SHAFT), "start terminal did not become a shaft");
                helper.succeed();
            });
        });
    }

}
