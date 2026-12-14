package rbasamoyai.escalated.index;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.escalated.CreateEscalated;
import rbasamoyai.escalated.handrails.HandrailBlockEntity;
import rbasamoyai.escalated.walkways.WalkwayBlockEntity;

import java.util.Set;

public class EscalatedBlockEntities {

    public static final BlockEntityType<WalkwayBlockEntity> WALKWAY = register("walkway", WalkwayBlockEntity::new,
            EscalatedBlocks.METAL_WALKWAY_TERMINAL, EscalatedBlocks.METAL_NARROW_WALKWAY,
            EscalatedBlocks.METAL_WIDE_WALKWAY_SIDE, EscalatedBlocks.METAL_WIDE_WALKWAY_CENTER,
            EscalatedBlocks.METAL_NARROW_ESCALATOR, EscalatedBlocks.METAL_WIDE_ESCALATOR_SIDE, EscalatedBlocks.METAL_WIDE_ESCALATOR_CENTER,
            EscalatedBlocks.WOODEN_WALKWAY_TERMINAL, EscalatedBlocks.WOODEN_NARROW_WALKWAY,
            EscalatedBlocks.WOODEN_WIDE_WALKWAY_SIDE, EscalatedBlocks.WOODEN_WIDE_WALKWAY_CENTER,
            EscalatedBlocks.WOODEN_NARROW_ESCALATOR, EscalatedBlocks.WOODEN_WIDE_ESCALATOR_SIDE, EscalatedBlocks.WOODEN_WIDE_ESCALATOR_CENTER);

    public static final BlockEntityType<HandrailBlockEntity> HANDRAIL = register("handrail", HandrailBlockEntity::new,
            EscalatedBlocks.METAL_WALKWAY_HANDRAIL, EscalatedBlocks.METAL_ESCALATOR_HANDRAIL,
            EscalatedBlocks.WOODEN_WALKWAY_HANDRAIL, EscalatedBlocks.WOODEN_ESCALATOR_HANDRAIL,
            EscalatedBlocks.GLASS_WALKWAY_HANDRAIL, EscalatedBlocks.GLASS_ESCALATOR_HANDRAIL);

    private static <T extends BlockEntity> BlockEntityType<T> register(
            String path, BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateEscalated.resource(path),
                new BlockEntityType<>(factory, Set.of(blocks)));
    }

    public static void register() {}

}
