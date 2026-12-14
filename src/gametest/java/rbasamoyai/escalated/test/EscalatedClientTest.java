package rbasamoyai.escalated.test;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.kinetics.base.DirectionalKineticBlock;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.escalated.handrails.AbstractHandrailBlock;
import rbasamoyai.escalated.index.EscalatedBlocks;
import rbasamoyai.escalated.index.EscalatedItems;
import rbasamoyai.escalated.walkways.WalkwayBlock;
import rbasamoyai.escalated.walkways.WalkwayBlockEntity;
import rbasamoyai.escalated.walkways.WalkwayConnectorItem;

/** Builds a powered walkway with handrails and an escalator, and takes pictures of them. */
public class EscalatedClientTest implements FabricClientGameTest {

    private static final int Y = -60;

    private static void shaft(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, AllBlocks.SHAFT.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
    }

    private static void connect(ServerLevel level, WalkwayConnectorItem item, BlockPos a, BlockPos b) {
        shaft(level, a);
        shaft(level, b);
        item.createSteps(level, a, b);
        level.setBlockAndUpdate(a.west(), AllBlocks.CREATIVE_MOTOR.defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.EAST));
    }

    /** Puts a narrow handrail on every block of the walkway starting at pos, as the belt item does. */
    private static void handrails(ServerLevel level, BlockPos start, int length, boolean glass) {
        for (int i = 0; i < length; ++i) {
            BlockPos pos = start.south(i);
            BlockState base = level.getBlockState(pos);
            if (!(base.getBlock() instanceof WalkwayBlock walkway))
                continue;
            AbstractHandrailBlock handrail = glass ? EscalatedBlocks.GLASS_WALKWAY_HANDRAIL : EscalatedBlocks.METAL_WALKWAY_HANDRAIL;
            level.setBlockAndUpdate(pos.above(), handrail.getStateForSlope(level, pos, base, pos.above(),
                    Direction.SOUTH, walkway.getWalkwaySlope(base), AbstractHandrailBlock.Side.BOTH));
        }
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            context.waitTicks(40);
            server.runCommand("gamemode spectator @p");
            server.runCommand("time set day");
            server.runOnServer(s -> {
                ServerLevel level = s.overworld();
                connect(level, EscalatedItems.METAL_WALKWAY_STEPS, new BlockPos(0, Y, 0), new BlockPos(0, Y, 6));
                connect(level, EscalatedItems.WOODEN_WALKWAY_STEPS, new BlockPos(3, Y, 0), new BlockPos(3, Y, 6));
                connect(level, EscalatedItems.METAL_WALKWAY_STEPS, new BlockPos(6, Y, 0), new BlockPos(6, Y + 3, 6));
            });
            context.waitTicks(10);
            server.runOnServer(s -> {
                ServerLevel level = s.overworld();
                handrails(level, new BlockPos(0, Y, 0), 7, false);
                handrails(level, new BlockPos(3, Y, 0), 7, true);
                if (level.getBlockEntity(new BlockPos(3, Y, 3)) instanceof WalkwayBlockEntity be)
                    be.applyColor(DyeColor.LIGHT_BLUE);
            });
            context.waitTicks(20);
            server.runCommand("tp @p 3.5 -55 12 180 35");
            context.waitTicks(40);
            context.takeScreenshot("escalated_overview");
            server.runCommand("tp @p 1.5 -58 4 90 30");
            context.waitTicks(30);
            context.takeScreenshot("escalated_steps_close");
            server.runCommand("tp @p 9.5 -57 3 90 20");
            context.waitTicks(30);
            context.takeScreenshot("escalated_escalator");
            server.runCommand("gamemode creative @p");
            server.runCommand("tp @p 3 -59 14 180 0");
            server.runCommand("give @p escalated:metal_walkway_steps");
            server.runCommand("give @p escalated:wooden_walkway_steps");
            context.waitTicks(20);
            context.takeScreenshot("escalated_items");
        }
    }
}
