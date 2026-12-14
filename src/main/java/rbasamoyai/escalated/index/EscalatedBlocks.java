package rbasamoyai.escalated.index;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import rbasamoyai.escalated.CreateEscalated;
import rbasamoyai.escalated.handrails.EscalatorHandrailBlock;
import rbasamoyai.escalated.handrails.WalkwayHandrailBlock;
import rbasamoyai.escalated.walkways.*;

import java.util.function.Function;

public class EscalatedBlocks {

    public static final WalkwayTerminalBlock METAL_WALKWAY_TERMINAL = register("metal_walkway_terminal", p -> new WalkwayTerminalBlock(p, EscalatedWalkwaySets::metalWalkwaySet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final NarrowWalkwayBlock METAL_NARROW_WALKWAY = register("metal_narrow_walkway", p -> new NarrowWalkwayBlock(p, EscalatedWalkwaySets::metalWalkwaySet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final WideWalkwaySideBlock METAL_WIDE_WALKWAY_SIDE = register("metal_wide_walkway_side", p -> new WideWalkwaySideBlock(p, EscalatedWalkwaySets::metalWalkwaySet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final WideWalkwayCenterBlock METAL_WIDE_WALKWAY_CENTER = register("metal_wide_walkway_center", p -> new WideWalkwayCenterBlock(p, EscalatedWalkwaySets::metalWalkwaySet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final NarrowEscalatorBlock METAL_NARROW_ESCALATOR = register("metal_narrow_escalator", p -> new NarrowEscalatorBlock(p, EscalatedWalkwaySets::metalEscalatorSet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final WideEscalatorSideBlock METAL_WIDE_ESCALATOR_SIDE = register("metal_wide_escalator_side", p -> new WideEscalatorSideBlock(p, EscalatedWalkwaySets::metalEscalatorSet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final WideEscalatorCenterBlock METAL_WIDE_ESCALATOR_CENTER = register("metal_wide_escalator_center", p -> new WideEscalatorCenterBlock(p, EscalatedWalkwaySets::metalEscalatorSet),
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.METAL));

    public static final WalkwayTerminalBlock WOODEN_WALKWAY_TERMINAL = register("wooden_walkway_terminal", p -> new WalkwayTerminalBlock(p, EscalatedWalkwaySets::woodenWalkwaySet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final NarrowWalkwayBlock WOODEN_NARROW_WALKWAY = register("wooden_narrow_walkway", p -> new NarrowWalkwayBlock(p, EscalatedWalkwaySets::woodenWalkwaySet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final WideWalkwaySideBlock WOODEN_WIDE_WALKWAY_SIDE = register("wooden_wide_walkway_side", p -> new WideWalkwaySideBlock(p, EscalatedWalkwaySets::woodenWalkwaySet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final WideWalkwayCenterBlock WOODEN_WIDE_WALKWAY_CENTER = register("wooden_wide_walkway_center", p -> new WideWalkwayCenterBlock(p, EscalatedWalkwaySets::woodenWalkwaySet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final NarrowEscalatorBlock WOODEN_NARROW_ESCALATOR = register("wooden_narrow_escalator", p -> new NarrowEscalatorBlock(p, EscalatedWalkwaySets::woodenEscalatorSet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final WideEscalatorSideBlock WOODEN_WIDE_ESCALATOR_SIDE = register("wooden_wide_escalator_side", p -> new WideEscalatorSideBlock(p, EscalatedWalkwaySets::woodenEscalatorSet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final WideEscalatorCenterBlock WOODEN_WIDE_ESCALATOR_CENTER = register("wooden_wide_escalator_center", p -> new WideEscalatorCenterBlock(p, EscalatedWalkwaySets::woodenEscalatorSet),
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.PODZOL));

    public static final WalkwayHandrailBlock METAL_WALKWAY_HANDRAIL = register("metal_walkway_handrail", WalkwayHandrailBlock::new,
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.NONE));

    public static final EscalatorHandrailBlock METAL_ESCALATOR_HANDRAIL = register("metal_escalator_handrail", EscalatorHandrailBlock::new,
            p -> p.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().strength(3.0f, 6.0f).mapColor(MapColor.NONE));

    public static final WalkwayHandrailBlock WOODEN_WALKWAY_HANDRAIL = register("wooden_walkway_handrail", WalkwayHandrailBlock::new,
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.NONE));

    public static final EscalatorHandrailBlock WOODEN_ESCALATOR_HANDRAIL = register("wooden_escalator_handrail", EscalatorHandrailBlock::new,
            p -> p.sound(SoundType.WOOD).strength(2.0f).mapColor(MapColor.NONE));

    public static final WalkwayHandrailBlock GLASS_WALKWAY_HANDRAIL = register("glass_walkway_handrail", WalkwayHandrailBlock::new,
            p -> p.sound(SoundType.GLASS).strength(0.3f).mapColor(MapColor.NONE));

    public static final EscalatorHandrailBlock GLASS_ESCALATOR_HANDRAIL = register("glass_escalator_handrail", EscalatorHandrailBlock::new,
            p -> p.sound(SoundType.GLASS).strength(0.3f).mapColor(MapColor.NONE));

    private static <T extends Block> T register(String path, Function<BlockBehaviour.Properties, T> factory,
                                                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> settings) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateEscalated.resource(path));
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().setId(key).noOcclusion()
                .isRedstoneConductor(EscalatedBlocks::neverConducts);
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(settings.apply(properties)));
    }

    public static void register() {}

    private static boolean neverConducts(BlockState blockState, BlockGetter level, BlockPos pos) { return false; }

}
