package rbasamoyai.escalated.index;

import rbasamoyai.escalated.walkways.WalkwaySet;

public class EscalatedWalkwaySets {

    public static WalkwaySet metalWalkwaySet() {
        return new WalkwaySet.Impl(() -> EscalatedBlocks.METAL_NARROW_WALKWAY, () -> EscalatedBlocks.METAL_WIDE_WALKWAY_SIDE,
                () -> EscalatedBlocks.METAL_WIDE_WALKWAY_CENTER, () -> EscalatedBlocks.METAL_WALKWAY_TERMINAL, () -> EscalatedBlocks.METAL_WALKWAY_HANDRAIL);
    }
    
    public static WalkwaySet metalEscalatorSet() {
        return new WalkwaySet.Impl(() -> EscalatedBlocks.METAL_NARROW_ESCALATOR, () -> EscalatedBlocks.METAL_WIDE_ESCALATOR_SIDE,
                () -> EscalatedBlocks.METAL_WIDE_ESCALATOR_CENTER, () -> EscalatedBlocks.METAL_WALKWAY_TERMINAL, () -> EscalatedBlocks.METAL_ESCALATOR_HANDRAIL);
    }

    public static WalkwaySet woodenWalkwaySet() {
        return new WalkwaySet.Impl(() -> EscalatedBlocks.WOODEN_NARROW_WALKWAY, () -> EscalatedBlocks.WOODEN_WIDE_WALKWAY_SIDE,
                () -> EscalatedBlocks.WOODEN_WIDE_WALKWAY_CENTER, () -> EscalatedBlocks.WOODEN_WALKWAY_TERMINAL, () -> EscalatedBlocks.WOODEN_WALKWAY_HANDRAIL);
    }

    public static WalkwaySet woodenEscalatorSet() {
        return new WalkwaySet.Impl(() -> EscalatedBlocks.WOODEN_NARROW_ESCALATOR, () -> EscalatedBlocks.WOODEN_WIDE_ESCALATOR_SIDE,
                () -> EscalatedBlocks.WOODEN_WIDE_ESCALATOR_CENTER, () -> EscalatedBlocks.WOODEN_WALKWAY_TERMINAL, () -> EscalatedBlocks.WOODEN_ESCALATOR_HANDRAIL);
    }

}
