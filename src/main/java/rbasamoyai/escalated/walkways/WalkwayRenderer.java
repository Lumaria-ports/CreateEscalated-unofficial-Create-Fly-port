package rbasamoyai.escalated.walkways;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.base.KineticBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import rbasamoyai.escalated.index.EscalatedBlockPartials;
import rbasamoyai.escalated.index.EscalatedBlocks;

import java.util.ArrayList;
import java.util.List;

/** Draws the shafts and moving steps. There is no Flywheel visual in this port, so this always renders. */
public class WalkwayRenderer extends KineticBlockEntityRenderer<WalkwayBlockEntity, WalkwayRenderer.WalkwayRenderState> {

    public WalkwayRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public WalkwayRenderState createRenderState() {
        return new WalkwayRenderState();
    }

    @Override
    public void extractRenderState(WalkwayBlockEntity be, WalkwayRenderState state, float tickProgress, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        Level level = be.getLevel();
        updateBaseRenderState(be, state, level, crumblingOverlay);
        state.parts.clear();

        BlockState blockState = be.getBlockState();
        BlockPos pos = state.blockPos;
        KineticBlock kinetic = (KineticBlock) blockState.getBlock();
        WalkwayBlock walkway = (WalkwayBlock) blockState.getBlock();
        Direction facing = walkway.getFacing(blockState);

        Direction left = Direction.fromAxisAndDirection(kinetic.getRotationAxis(blockState), Direction.AxisDirection.POSITIVE);
        for (Direction side : new Direction[] { left, left.getOpposite(), Direction.DOWN }) {
            if (!kinetic.hasShaftTowards(level, pos, blockState, side))
                continue;
            float angle = getDegrees(side.getAxis(), be, state, level);
            state.parts.add(new Part(CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, blockState, side)
                    .cardinalLighting(state.cardinalLighting).light(state.lightCoords).color(state.color)
                    .extractRenderState(), side.getAxis(), angle));
        }

        boolean isTerminal = walkway.getWalkwaySlope(blockState) == WalkwaySlope.TERMINAL;
        boolean flag = facing == Direction.NORTH || facing == Direction.EAST;
        Direction stepFacing = isTerminal && be.isController() ? facing.getOpposite() : facing;
        PartialModel stepModel = this.getStepModel(be);
        for (boolean front : new boolean[] { false, true }) {
            if (isTerminal && front == flag)
                continue;
            Vector3f offset = getStepOffset(be, stepFacing, BlockPos.ZERO, front);
            state.parts.add(new Part(CachedBuffers.partialFacing(stepModel, blockState, stepFacing)
                    .translate(offset.x, offset.y, offset.z)
                    .cardinalLighting(state.cardinalLighting).light(state.lightCoords)
                    .extractRenderState(), Direction.Axis.Y, 0));
        }
    }

    @Override
    public void submit(WalkwayRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
        for (Part part : state.parts) {
            matrices.pushPose();
            if (part.angle() != 0)
                matrices.rotateCentered(part.axis(), Mth.DEG_TO_RAD * part.angle());
            part.model().submit(matrices, queue);
            matrices.popPose();
        }
    }

    /**
     * Override for your own mod's implementation of the walkway block entity.
     */
    protected PartialModel getStepModel(WalkwayBlockEntity be) {
        return baseGetStepModel(be);
    }

    public static Vector3f getStepOffset(WalkwayBlockEntity be, Direction facing, BlockPos pos, boolean frontStep) {
        Direction originalFacing = facing;
        Direction.AxisDirection axisDir = facing.getAxis() == Direction.Axis.X ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE;
        facing = Direction.fromAxisAndDirection(facing.getAxis(), axisDir);
        BlockState state = be.getBlockState();
        WalkwayBlock walkway = (WalkwayBlock) state.getBlock();
        WalkwaySlope slope = walkway.getWalkwaySlope(state);

        Vector3f offset = new Vector3f(pos.getX(), pos.getY() + 15.5f / 16f, pos.getZ());

        float partialTick = be.getSpeed() == 0 ? 0 : AnimationTickHolder.getPartialTicks(be.getLevel());
        float stepOffset = be.getVisualProgress() + (partialTick - 1) * be.getWalkwayMovementSpeed();
        if (Math.abs(stepOffset) > 0.5f)
            stepOffset = Math.signum(stepOffset) * (Math.abs(stepOffset) - 0.5f);
        if (frontStep)
            stepOffset += 0.5f;
        stepOffset -= 0.25f;
        offset.add(new Vector3f(facing.step()).mul(stepOffset));

        if (slope == WalkwaySlope.TOP || slope == WalkwaySlope.MIDDLE || slope == WalkwaySlope.BOTTOM) {
            float f = stepOffset - 0.25f;
            if (originalFacing == Direction.NORTH || originalFacing == Direction.EAST) {
                f *= -1;
                f -= 0.5f;
            }
            if (slope == WalkwaySlope.TOP)
                f = Math.min(f, 0);
            if (slope == WalkwaySlope.BOTTOM)
                f = Math.max(f, 0);
            offset.add(0, f, 0);
        }
        return offset;
    }

    public static PartialModel baseGetStepModel(WalkwayBlockEntity be) {
        DyeColor color = be.getColor();
        BlockState state = be.getBlockState();
        Level level = be.getLevel();
        BlockPos pos = be.getBlockPos();

        boolean terminal = false;
        
        // Metal
        if (state.is(EscalatedBlocks.METAL_WALKWAY_TERMINAL)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            state = level.getBlockState(pos.relative(facing));
            terminal = true;
        }
        if (state.is(EscalatedBlocks.METAL_NARROW_WALKWAY))
            return EscalatedBlockPartials.DYED_METAL_WALKWAY_STEPS.getOrDefault(color, EscalatedBlockPartials.METAL_WALKWAY_STEP);
        if (state.is(EscalatedBlocks.METAL_WIDE_WALKWAY_SIDE)) {
            boolean left = state.getValue(WideWalkwaySideBlock.LEFT);
            return left ? EscalatedBlockPartials.DYED_METAL_WALKWAY_STEPS_RIGHT.getOrDefault(color, EscalatedBlockPartials.METAL_WALKWAY_STEP_RIGHT)
                    : EscalatedBlockPartials.DYED_METAL_WALKWAY_STEPS_LEFT.getOrDefault(color, EscalatedBlockPartials.METAL_WALKWAY_STEP_LEFT);
        }
        if (state.is(EscalatedBlocks.METAL_WIDE_WALKWAY_CENTER))
            return EscalatedBlockPartials.DYED_METAL_WALKWAY_STEPS_CENTER.getOrDefault(color, EscalatedBlockPartials.METAL_WALKWAY_STEP_CENTER);

        if (state.is(EscalatedBlocks.METAL_NARROW_ESCALATOR))
            return EscalatedBlockPartials.DYED_METAL_ESCALATOR_STEPS.getOrDefault(color, EscalatedBlockPartials.METAL_ESCALATOR_STEP);
        if (state.is(EscalatedBlocks.METAL_WIDE_ESCALATOR_SIDE)) {
            boolean left = state.getValue(WideEscalatorSideBlock.LEFT);
            return left ? EscalatedBlockPartials.DYED_METAL_ESCALATOR_STEPS_RIGHT.getOrDefault(color, EscalatedBlockPartials.METAL_ESCALATOR_STEP_RIGHT)
                    : EscalatedBlockPartials.DYED_METAL_ESCALATOR_STEPS_LEFT.getOrDefault(color, EscalatedBlockPartials.METAL_ESCALATOR_STEP_LEFT);
        }
        if (state.is(EscalatedBlocks.METAL_WIDE_ESCALATOR_CENTER))
            return EscalatedBlockPartials.DYED_METAL_ESCALATOR_STEPS_CENTER.getOrDefault(color, EscalatedBlockPartials.METAL_ESCALATOR_STEP_CENTER);

        // Wooden
        if (state.is(EscalatedBlocks.WOODEN_WALKWAY_TERMINAL)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            state = level.getBlockState(pos.relative(facing));
            terminal = true;
        }
        if (state.is(EscalatedBlocks.WOODEN_NARROW_WALKWAY))
            return EscalatedBlockPartials.DYED_WOODEN_WALKWAY_STEPS.getOrDefault(color, EscalatedBlockPartials.WOODEN_WALKWAY_STEP);
        if (state.is(EscalatedBlocks.WOODEN_WIDE_WALKWAY_SIDE)) {
            boolean left = state.getValue(WideWalkwaySideBlock.LEFT);
            return left ? EscalatedBlockPartials.DYED_WOODEN_WALKWAY_STEPS_RIGHT.getOrDefault(color, EscalatedBlockPartials.WOODEN_WALKWAY_STEP_RIGHT)
                    : EscalatedBlockPartials.DYED_WOODEN_WALKWAY_STEPS_LEFT.getOrDefault(color, EscalatedBlockPartials.WOODEN_WALKWAY_STEP_LEFT);
        }
        if (state.is(EscalatedBlocks.WOODEN_WIDE_WALKWAY_CENTER))
            return EscalatedBlockPartials.DYED_WOODEN_WALKWAY_STEPS_CENTER.getOrDefault(color, EscalatedBlockPartials.WOODEN_WALKWAY_STEP_CENTER);

        if (state.is(EscalatedBlocks.WOODEN_NARROW_ESCALATOR))
            return EscalatedBlockPartials.DYED_WOODEN_ESCALATOR_STEPS.getOrDefault(color, EscalatedBlockPartials.WOODEN_ESCALATOR_STEP);
        if (state.is(EscalatedBlocks.WOODEN_WIDE_ESCALATOR_SIDE)) {
            boolean left = state.getValue(WideEscalatorSideBlock.LEFT);
            return left ? EscalatedBlockPartials.DYED_WOODEN_ESCALATOR_STEPS_RIGHT.getOrDefault(color, EscalatedBlockPartials.WOODEN_ESCALATOR_STEP_RIGHT)
                    : EscalatedBlockPartials.DYED_WOODEN_ESCALATOR_STEPS_LEFT.getOrDefault(color, EscalatedBlockPartials.WOODEN_ESCALATOR_STEP_LEFT);
        }
        if (state.is(EscalatedBlocks.WOODEN_WIDE_ESCALATOR_CENTER))
            return EscalatedBlockPartials.DYED_WOODEN_ESCALATOR_STEPS_CENTER.getOrDefault(color, EscalatedBlockPartials.WOODEN_ESCALATOR_STEP_CENTER);

        return EscalatedBlockPartials.DYED_METAL_WALKWAY_STEPS.get(DyeColor.RED); // Troubleshooting
    }


    public static class WalkwayRenderState extends KineticRenderState {
        public final List<Part> parts = new ArrayList<>();
    }

    public record Part(SuperByteBufferRenderState model, Direction.Axis axis, float angle) {}

}
