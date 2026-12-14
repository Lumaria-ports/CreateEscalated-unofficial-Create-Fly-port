package rbasamoyai.escalated.walkways;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.escalated.index.EscalatedBlockEntities;
import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import rbasamoyai.escalated.advancements.WalkwayTravelTracker;
import rbasamoyai.escalated.walkways.WalkwayMovementHandler.TransportedEntityInfo;

import org.jspecify.annotations.Nullable;
import java.util.*;

/**
 * Somewhat adapated from {@link com.simibubi.create.content.kinetics.belt.BeltBlockEntity}
 */
public class WalkwayBlockEntity extends KineticBlockEntity {

    public Map<Entity, TransportedEntityInfo> passengers;
    public int walkwayLength;
    public int walkwayWidth = 1;
    @Nullable protected BlockPos controller;
    protected BlockPos widthReferencePos;
    public float visualProgress = 0;
    protected int updateCount = 0;

    private DyeColor color = null;
    public WalkwayBlockEntity(BlockPos pos, BlockState state) {
        super(EscalatedBlockEntities.WALKWAY, pos, state);
        this.widthReferencePos = this.getBlockPos();
        this.setLazyTickRate(3);
    }

    @Override
    public void tick() {
        if (this.walkwayLength == 0)
            WalkwayBlock.initWalkway(this.level, this.worldPosition);

        super.tick();

        if (!(this.level.getBlockState(this.worldPosition).getBlock() instanceof WalkwayBlock))
            return;

        if (!this.isController())
            return;

        if (this.updateCount <= 0) {
            this.visualProgress += this.getWalkwayMovementSpeed();
            if (Math.abs(this.visualProgress) > 0.5f) // reset offset
                this.visualProgress = Math.signum(this.visualProgress) * (Math.abs(this.visualProgress) % 0.5f);
            this.updateNeighbors();
        } else {
            this.updateCount = Math.max(0, this.updateCount - 1);
        }

        if (this.getSpeed() == 0)
            return;

        if (this.level.getGameTime() % 40 == 0)
            this.sendData();

        // Move Entities
        if (this.passengers == null)
            this.passengers = new HashMap<>();

        for (Iterator<Map.Entry<Entity, TransportedEntityInfo>> iter = this.passengers.entrySet().iterator(); iter.hasNext(); ) {
            Map.Entry<Entity, TransportedEntityInfo> entry = iter.next();
            Entity entity = entry.getKey();
            TransportedEntityInfo info = entry.getValue();
            boolean canBeTransported = WalkwayMovementHandler.canBeTransported(entity);
            boolean leftTheBelt = info.getTicksSinceLastCollision() > 3;
            BlockPos lastCollidedPos = info.lastCollidedPos;
            BlockState lastCollidedState = info.lastCollidedState;
            WalkwaySlope slope = lastCollidedState.getBlock() instanceof WalkwayBlock other ? other.getWalkwaySlope(lastCollidedState) : WalkwaySlope.TERMINAL;
            if (leftTheBelt && slope != WalkwaySlope.TERMINAL && slope != WalkwaySlope.HORIZONTAL) {
                if (this.level.getBlockEntity(lastCollidedPos) instanceof WalkwayBlockEntity
                    && entity.getBoundingBox().intersects(new AABB(lastCollidedPos).inflate(0, 0.5, 0))) {
                    info.refresh(lastCollidedPos, info.lastCollidedState);
                    leftTheBelt = false;
                }
            }
            if (!canBeTransported || leftTheBelt) {
                if (entity instanceof Player player && !this.level.isClientSide())
                    WalkwayTravelTracker.stopTrackingPlayerOnWalkway(player);
                iter.remove();
                continue;
            }

            info.tick();
            WalkwayMovementHandler.transportEntity(this, entity, info);
        }
    }

    @Override
    public void attachKinetics() {
        if (this.remove) // Needed because terminals are funny to prevent crashing
            return;
        super.attachKinetics();
    }

    public void updateNeighbors() {
        WalkwayBlock currentWalkway = null;
        BlockState thisState = this.getBlockState();
        if (!(thisState.getBlock() instanceof WalkwayBlock walkwayBlock))
            return;

        BlockPos pos = this.getBlockPos();
        BlockPos referencePos = this.widthReferencePos;

        Direction facing = walkwayBlock.getFacing(thisState);
        Direction left = facing.getCounterClockWise();

        int ITERATE_LIMIT = this.walkwayWidth + 2;
        List<WalkwayBlockEntity> updateSecondPass = new ArrayList<>();
        Set<BlockPos> iteratedBlocks = new HashSet<>();
        iteratedBlocks.add(pos);

        for (Direction dir : Iterate.directionsInAxis(left.getAxis())) {
            for (int i = 0; i < ITERATE_LIMIT; ++i) {
                BlockPos currentPos = pos.relative(dir, i);
                BlockState currentState = this.level.getBlockState(currentPos);
                if (!(currentState.getBlock() instanceof WalkwayBlock otherWalkway))
                    break;
                currentWalkway = otherWalkway;
                if (i > 0) {
                    if (!(this.level.getBlockEntity(currentPos) instanceof WalkwayBlockEntity otherWalkwayBE))
                        break;
                    iteratedBlocks.add(currentPos);
                    updateSecondPass.add(otherWalkwayBE);
                }
                if (!currentWalkway.connectedToWalkwayOnSide(this.level, currentState, currentPos, dir))
                    break;
            }
        }
        if (!iteratedBlocks.contains(referencePos)) // Reset reference pos
            this.widthReferencePos = pos;

        int actualWidth = iteratedBlocks.size();
        this.walkwayWidth = actualWidth;
        for (WalkwayBlockEntity walkwayBE : updateSecondPass) {
            walkwayBE.visualProgress = this.visualProgress;
            walkwayBE.setWalkwayWidth(actualWidth);
            walkwayBE.widthReferencePos = this.widthReferencePos;
            walkwayBE.updateCount = 1;
        }
    }

    @Override public float calculateStressApplied() { return this.isController() ? super.calculateStressApplied() : 0; }

    @Override
    public AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(1);
    }

    @Override
    public void clearKineticInformation() {
        super.clearKineticInformation();
        this.walkwayLength = 0;
        this.controller = null;
    }

    public WalkwayBlockEntity getControllerBE() {
        if (this.controller == null || !this.level.isLoaded(this.controller))
            return null;
        return this.controller != null && this.level.isLoaded(this.controller)
                && this.level.getBlockEntity(this.controller) instanceof WalkwayBlockEntity walkway ? walkway : null;
    }

    public void setController(BlockPos controller) { this.controller = controller; }
    public BlockPos getController() { return this.controller == null ? this.worldPosition : this.controller; }

    public boolean isController() {
        return this.controller != null && this.worldPosition.getX() == this.controller.getX()
                && this.worldPosition.getY() == this.controller.getY() && this.worldPosition.getZ() == this.controller.getZ();
    }

    public int getWalkwayWidth() {
        WalkwayBlockEntity controller = this.getControllerBE();
        return controller == null ? 1 : controller.walkwayWidth;
    }

    public void setWalkwayWidth(int width) {
        WalkwayBlockEntity controller = this.getControllerBE();
        if (controller != null)
            controller.walkwayWidth = width;
    }

    public boolean isEscalator() {
        if (!(this.getBlockState().getBlock() instanceof WalkwayBlock walkwayBlock))
            return false;
        WalkwaySlope slope = walkwayBlock.getWalkwaySlope(this.getBlockState());
        return slope != WalkwaySlope.HORIZONTAL && slope != WalkwaySlope.TERMINAL;
    }

    public List<BlockPos> getAllBlocks() {
        List<BlockPos> list = new ArrayList<>();
        WalkwayBlockEntity controller = this.getControllerBE();
        if (controller == null)
            return list;

        BlockPos current = controller.getBlockPos();
        boolean terminal = false;
        for (int i = 0; i < this.walkwayLength; ++i) {
            list.add(current);
            BlockState state = this.level.getBlockState(current);
            if (!(state.getBlock() instanceof WalkwayBlock))
                return new ArrayList<>();
            BlockPos nextPos = WalkwayBlock.nextSegmentPosition(state, current, !terminal, terminal);
            terminal = true;
            if (nextPos == null)
                break;
            current = nextPos;
        }
        return list;
    }

    @Override
    protected boolean canPropagateDiagonally(IRotate block, BlockState state) {
        return super.canPropagateDiagonally(block, state) || this.isEscalator();
    }

    @Override
    public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo, BlockPos diff, boolean connectedViaAxes, boolean connectedViaCogs) {
        if (target instanceof WalkwayBlockEntity walkway && !connectedViaAxes)
            return this.getController().equals(walkway.getController()) ? 1 : 0;
        return 0;
    }

    public float getWalkwayMovementSpeed() { return this.getSpeed() / 480f; }

    public float getVisualProgress() {
        WalkwayBlockEntity controller = this.getControllerBE();
        return controller == null ? 0 : controller.visualProgress;
    }

    public void setVisualProgress(float visualProgress) { this.visualProgress = visualProgress; }

    public boolean applyColor(@Nullable DyeColor colorIn) {
        if (colorIn == this.color)
            return false;
        if (this.level.isClientSide())
            return true;

        int WIDTH_LIMIT = 256;

        Direction facing = ((WalkwayBlock) this.getBlockState().getBlock()).getFacing(this.getBlockState());
        Direction left = facing.getCounterClockWise();

        List<BlockPos> walkwayChain = WalkwayBlock.getWalkwayChain(this.level, this.getController());
        for (BlockPos pos : walkwayChain) {
            for (Direction dir : Iterate.directionsInAxis(left.getAxis())) {
                for (int i = 0; i < WIDTH_LIMIT; ++i) {
                    BlockPos currentPos = pos.relative(dir, i);
                    WalkwayBlockEntity walkway = WalkwayHelper.getSegmentBE(this.level, currentPos);
                    if (walkway != null) {
                        walkway.color = colorIn;
                        walkway.notifyUpdate();
                    }
                    BlockState currentState = this.level.getBlockState(currentPos);
                    if (!(currentState.getBlock() instanceof WalkwayBlock walkwayBlock)
                            || !walkwayBlock.connectedToWalkwayOnSide(this.level, currentState, currentPos, dir))
                        break;
                }
            }
        }
        return true;
    }

    @Nullable public DyeColor getColor() { return this.color; }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        if (this.controller != null)
            view.store("Controller", BlockPos.CODEC, this.controller);
        view.putBoolean("IsController", this.isController());
        view.putInt("Length", this.walkwayLength);
        if (this.isController()) {
            view.putFloat("VisualProgress", this.visualProgress);
            view.putInt("Width", this.walkwayWidth);
            view.storeNullable("WidthReferencePos", BlockPos.CODEC, this.widthReferencePos);
        }
        view.storeNullable("Dye", DyeColor.CODEC, this.color);

        super.write(view, clientPacket);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);

        if (view.getBooleanOr("IsController", false)) {
            this.controller = this.worldPosition;
            this.visualProgress = view.getFloatOr("VisualProgress", 0);
            this.walkwayWidth = view.getIntOr("Width", 1);
            this.widthReferencePos = view.read("WidthReferencePos", BlockPos.CODEC).orElse(this.getBlockPos());
        }

        this.color = view.read("Dye", DyeColor.CODEC).orElse(null);

        if (!this.wasMoved) {
            if (!this.isController())
                this.controller = view.read("Controller", BlockPos.CODEC).orElse(null);
            this.walkwayLength = view.getIntOr("Length", 0);
        }

        if (clientPacket && this.isController()) {
            float speed = this.getWalkwayMovementSpeed();
            this.visualProgress += speed;
            if (Math.abs(this.visualProgress) > 0.5f) // reset offset
                this.visualProgress = Math.signum(this.visualProgress) * (Math.abs(this.visualProgress) % 0.5f);
        }
    }

    @Override
    public void writeSafe(ValueOutput view) {
        super.writeSafe(view);
        view.storeNullable("Dye", DyeColor.CODEC, this.color);
    }

}
