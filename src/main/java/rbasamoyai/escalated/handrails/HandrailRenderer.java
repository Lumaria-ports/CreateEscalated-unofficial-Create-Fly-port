package rbasamoyai.escalated.handrails;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SpriteShiftEntry;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.escalated.index.EscalatedBlockPartials;
import rbasamoyai.escalated.index.EscalatedSpriteShiftEntries;
import rbasamoyai.escalated.walkways.WalkwaySlope;

import java.util.ArrayList;
import java.util.List;

public class HandrailRenderer implements BlockEntityRenderer<HandrailBlockEntity, HandrailRenderer.HandrailRenderState> {

    public HandrailRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public HandrailRenderState createRenderState() {
        return new HandrailRenderState();
    }

    @Override
    public void extractRenderState(HandrailBlockEntity be, HandrailRenderState state, float tickProgress, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        SmartBlockEntityRenderer.extractBase(be.getLevel(), be, state, crumblingOverlay);
        state.parts.clear();
        BlockState blockState = be.getBlockState();
        if (!(blockState.getBlock() instanceof AbstractHandrailBlock handrailBlock))
            return;

        WalkwaySlope slope = handrailBlock.getHandrailSlope(blockState);
        boolean end = handrailBlock.isEndHandrail(blockState);
        AbstractHandrailBlock.Side side = blockState.getValue(AbstractHandrailBlock.SIDE);
        Direction facing = blockState.getValue(AbstractHandrailBlock.FACING);

        PartialModel model = getHandrailModel(slope, end);
        SpriteShiftEntry spriteShift = getSpriteShift(be.getHandrailColor());
        float scroll = getScrollOffset(be, tickProgress, facing, spriteShift.getTarget().getV0(), spriteShift.getTarget().getV1());

        if (side == AbstractHandrailBlock.Side.LEFT || side == AbstractHandrailBlock.Side.BOTH)
            state.parts.add(part(model, blockState, facing, facing.getCounterClockWise(), spriteShift, scroll, state));
        if (side == AbstractHandrailBlock.Side.RIGHT || side == AbstractHandrailBlock.Side.BOTH)
            state.parts.add(part(model, blockState, facing, facing.getClockWise(), spriteShift, scroll, state));
    }

    private static SuperByteBufferRenderState part(PartialModel model, BlockState blockState, Direction facing, Direction offset,
                                                   SpriteShiftEntry spriteShift, float scroll, HandrailRenderState state) {
        return CachedBuffers.partialFacing(model, blockState, facing.getOpposite())
                .translate(offset.getStepX() * 7 / 16f, 0, offset.getStepZ() * 7 / 16f)
                .shiftUVScrolling(spriteShift, scroll)
                .light(state.lightCoords)
                .extractRenderState();
    }

    @Override
    public void submit(HandrailRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
        for (SuperByteBufferRenderState part : state.parts)
            part.submit(matrices, queue);
    }

    public static PartialModel getHandrailModel(WalkwaySlope slope, boolean end) {
        return switch (slope) {
            case HORIZONTAL -> EscalatedBlockPartials.HANDRAIL_HORIZONTAL;
            case BOTTOM -> EscalatedBlockPartials.HANDRAIL_BOTTOM;
            case MIDDLE -> EscalatedBlockPartials.HANDRAIL_MIDDLE;
            case TOP -> EscalatedBlockPartials.HANDRAIL_TOP;
            case TERMINAL -> end ? EscalatedBlockPartials.HANDRAIL_END : EscalatedBlockPartials.HANDRAIL_START;
        };
    }

    public static SpriteShiftEntry getSpriteShift(@Nullable DyeColor color) {
        return color == null ? EscalatedSpriteShiftEntries.HANDRAIL :
                EscalatedSpriteShiftEntries.DYED_HANDRAILS.getOrDefault(color, EscalatedSpriteShiftEntries.HANDRAIL);
    }

    public static float getScrollOffset(HandrailBlockEntity be, float partialTicks, Direction facing, float v0, float v1) {
        float speed = be.getSpeed();
        float stepOffset = be.getVisualProgress() + partialTicks * speed;
        if (facing == Direction.NORTH || facing == Direction.EAST)
            stepOffset *= -1;
        stepOffset += 1;
        return (v1 - v0) * stepOffset / 3f;
    }

    public static class HandrailRenderState extends BlockEntityRenderState {
        public final List<SuperByteBufferRenderState> parts = new ArrayList<>();
    }

}
