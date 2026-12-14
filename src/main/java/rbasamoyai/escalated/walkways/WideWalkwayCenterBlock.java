package rbasamoyai.escalated.walkways;

import com.zurrtum.create.AllItems;
import net.minecraft.util.Prediction;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.escalated.index.EscalatedShapes;

public class WideWalkwayCenterBlock extends AbstractWalkwayBlock {

    public static final BooleanProperty SHAFT = BooleanProperty.create("shaft");

    public WideWalkwayCenterBlock(Properties properties, Supplier<WalkwaySet> walkwaySetSupplier) {
        super(properties, walkwaySetSupplier);
        this.registerDefaultState(this.getStateDefinition().any().setValue(SHAFT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SHAFT);
    }

    @Override public WalkwaySlope getWalkwaySlope(BlockState state) { return WalkwaySlope.HORIZONTAL; }

    @Override public boolean hasWalkwayShaft(BlockState state) { return state.getValue(SHAFT);}

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isShiftKeyDown() || !player.mayBuild())
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (stack.is(AllItems.SHAFT)) {
            if (state.getValue(SHAFT))
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (level.isClientSide())
                return InteractionResult.SUCCESS;
            if (!player.isCreative())
                stack.shrink(1);
            KineticBlockEntity.switchToBlockState(level, pos, state.setValue(SHAFT, true));
            AllBlocks.SHAFT.playEncaseSound(level, pos);
            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override public InteractionResult onWrenched(BlockState state, UseOnContext context) { return InteractionResult.PASS; }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (state.getValue(SHAFT)) {
            if (level.isClientSide())
                return InteractionResult.SUCCESS;
            if (player != null && !player.isCreative())
                player.getInventory().placeItemBackInInventory(new ItemStack(AllItems.SHAFT), Prediction.SERVER_ONLY);
            KineticBlockEntity.switchToBlockState(level, pos, state.setValue(SHAFT, false));
            AllSoundEvents.WRENCH_REMOVE.playOnServer(level, pos, 1, level.getRandom().nextFloat() * .5f + .5f);
            return InteractionResult.SUCCESS;
        }

        return super.onSneakWrenched(state, context);
    }

    @Override
    public BlockState transformFromMerge(Level level, BlockState state, BlockPos pos, boolean left, boolean shaft, boolean remove, boolean replace) {
        Direction facing = state.getValue(HORIZONTAL_FACING);
        if (remove) {
            return this.getWalkwaySet().getWideSideBlock(level, state, pos)
                    .setValue(HORIZONTAL_FACING, facing)
                    .setValue(WideWalkwaySideBlock.LEFT, left)
                    .setValue(NarrowWalkwayBlock.CAPS_SIDED, shaft ? WalkwayCaps.NONE : WalkwayCaps.NO_SHAFT);
        } else {
            return state.setValue(SHAFT, shaft);
        }
    }

    @Override
    public boolean connectedToWalkwayOnSide(Level level, BlockState state, BlockPos pos, Direction face) {
        return face.getAxis().isHorizontal();
    }

    @Override public boolean isEscalator(Level level, BlockState state, BlockPos pos) { return false; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
        return EscalatedShapes.WIDE_WALKWAY_CENTER;
    }

}
