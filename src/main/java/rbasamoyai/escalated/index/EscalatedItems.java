package rbasamoyai.escalated.index;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import rbasamoyai.escalated.CreateEscalated;
import rbasamoyai.escalated.walkways.WalkwayConnectorItem;

import java.util.function.Function;

public class EscalatedItems {

    public static final WalkwayConnectorItem METAL_WALKWAY_STEPS = register("metal_walkway_steps",
            p -> new WalkwayConnectorItem(EscalatedBlocks.METAL_WALKWAY_TERMINAL, p,
                    EscalatedBlocks.METAL_NARROW_WALKWAY, EscalatedBlocks.METAL_NARROW_ESCALATOR,
                    EscalatedBlocks.METAL_WIDE_WALKWAY_SIDE, EscalatedBlocks.METAL_WIDE_WALKWAY_CENTER,
                    EscalatedBlocks.METAL_WIDE_ESCALATOR_SIDE, EscalatedBlocks.METAL_WIDE_ESCALATOR_CENTER));

    public static final WalkwayConnectorItem WOODEN_WALKWAY_STEPS = register("wooden_walkway_steps",
            p -> new WalkwayConnectorItem(EscalatedBlocks.WOODEN_WALKWAY_TERMINAL, p,
                    EscalatedBlocks.WOODEN_NARROW_WALKWAY, EscalatedBlocks.WOODEN_NARROW_ESCALATOR,
                    EscalatedBlocks.WOODEN_WIDE_WALKWAY_SIDE, EscalatedBlocks.WOODEN_WIDE_WALKWAY_CENTER,
                    EscalatedBlocks.WOODEN_WIDE_ESCALATOR_SIDE, EscalatedBlocks.WOODEN_WIDE_ESCALATOR_CENTER));

    private static WalkwayConnectorItem register(String path, Function<Item.Properties, WalkwayConnectorItem> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateEscalated.resource(path));
        WalkwayConnectorItem item = factory.apply(new Item.Properties().setId(key).useItemDescriptionPrefix());
        // Every walkway block gives this item for pick-block and drops
        item.registerBlocks(Item.BY_BLOCK, item);
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void register() {}

}
