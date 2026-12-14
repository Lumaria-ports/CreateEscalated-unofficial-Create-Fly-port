package rbasamoyai.escalated.handrails;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.escalated.index.EscalatedBlockEntities;
import com.zurrtum.create.foundation.block.ProperWaterloggedBlock;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.flywheel.lib.visualization.VisualizationHelper;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.escalated.walkways.WalkwayBlockEntity;

import org.jspecify.annotations.Nullable;
import java.util.List;

public class HandrailBlockEntity extends SmartBlockEntity {

    public int width = 1;
    public boolean propagateBreak = true;
    private DyeColor handrailColor = null;

    public HandrailBlockEntity(BlockPos pos, BlockState state) {
        super(EscalatedBlockEntities.HANDRAIL, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

    }

    public float getSpeed() {
        return this.level != null && this.level.getBlockEntity(this.worldPosition.below()) instanceof WalkwayBlockEntity walkway
                ? walkway.getWalkwayMovementSpeed() : 0;
    }

    public float getVisualProgress() {
        return this.level != null && this.level.getBlockEntity(this.worldPosition.below()) instanceof WalkwayBlockEntity walkway
                ? walkway.getVisualProgress() : 0;
    }

    public boolean setHandrailColor(@Nullable DyeColor colorIn) {
        if (colorIn == this.handrailColor)
            return false;
        if (this.level.isClientSide())
            return true;

        int MAX_ITER = 1100;

        Direction facing = this.getBlockState().getValue(AbstractHandrailBlock.FACING);
        Direction left = facing.getCounterClockWise();
        AbstractHandrailBlock.Side side = this.getBlockState().getValue(AbstractHandrailBlock.SIDE);

        this.handrailColor = colorIn;
        this.notifyUpdate();

        BlockPos offset = BlockPos.ZERO;
        if (this.width > 1) {
            Direction offsetDir = side == AbstractHandrailBlock.Side.LEFT ? left.getOpposite() : left;
            offset = BlockPos.ZERO.relative(offsetDir, this.width - 1);
            if (this.level.getBlockEntity(this.worldPosition.offset(offset)) instanceof HandrailBlockEntity other) {
                other.handrailColor = colorIn;
                other.notifyUpdate();
            }
        }

        for (boolean forward : Iterate.trueAndFalse) {
            BlockPos iterPos = this.worldPosition;
            BlockState iterState = this.getBlockState();

            for (int i = 0; i < MAX_ITER; ++i) {
                iterPos = AbstractHandrailBlock.nextSegmentPosition(iterState, iterPos, forward);
                if (iterPos == null)
                    break;
                iterState = this.level.getBlockState(iterPos);
                if (!(iterState.getBlock() instanceof AbstractHandrailBlock))
                    break;
                if (this.level.getBlockEntity(iterPos) instanceof HandrailBlockEntity other) {
                    other.handrailColor = colorIn;
                    other.notifyUpdate();
                }
                if (this.width > 1 && this.level.getBlockEntity(iterPos.offset(offset)) instanceof HandrailBlockEntity other) {
                    other.handrailColor = colorIn;
                    other.notifyUpdate();
                }
            }
        }
        return true;
    }

    @Nullable public DyeColor getHandrailColor() { return this.handrailColor; }

    /** Takes down the rest of the handrail. Only runs when this block is replaced by a different one. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        Level level = this.level;
        if (level == null || level.isClientSide() || !this.propagateBreak)
            return;
        int width = this.width;

        // Forwards and backwards
        for (boolean forward : Iterate.trueAndFalse) {
            BlockPos otherPos = AbstractHandrailBlock.nextSegmentPosition(state, pos, forward);
            if (otherPos == null)
                continue;
            BlockState otherState = level.getBlockState(otherPos);
            if (!(otherState.getBlock() instanceof AbstractHandrailBlock))
                continue;
            if (level.getBlockEntity(otherPos) instanceof HandrailBlockEntity handrailBE)
                handrailBE.width = width; // Propagate this width for blocked breaking
            level.setBlock(otherPos, ProperWaterloggedBlock.withWater(level, Blocks.AIR.defaultBlockState(), otherPos), 3);
            level.levelEvent(2001, otherPos, Block.getId(otherState));
        }

        // Destroy other side if present
        AbstractHandrailBlock.Side side = state.getValue(AbstractHandrailBlock.SIDE);
        if (side != AbstractHandrailBlock.Side.BOTH && width > 1) { // width check used for handrail relocation or mirror deletion
            Direction dir = state.getValue(AbstractHandrailBlock.FACING);
            Direction checkDir = side == AbstractHandrailBlock.Side.LEFT ? dir.getClockWise() : dir.getCounterClockWise();
            BlockPos otherPos = pos.relative(checkDir, width - 1);
            if (level.getBlockEntity(otherPos) instanceof HandrailBlockEntity handrailBE)
                handrailBE.width = 0; // Make sure this code doesn't check on the other side
            level.setBlock(otherPos, ProperWaterloggedBlock.withWater(level, Blocks.AIR.defaultBlockState(), otherPos), 3);
            level.levelEvent(2001, otherPos, Block.getId(level.getBlockState(otherPos)));
        }
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.width = view.getIntOr("Width", 1);
        this.handrailColor = view.read("Dye", DyeColor.CODEC).orElse(null);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putInt("Width", this.width);
        view.storeNullable("Dye", DyeColor.CODEC, this.handrailColor);
    }

}
