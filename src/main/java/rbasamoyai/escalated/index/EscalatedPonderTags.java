package rbasamoyai.escalated.index;

import com.zurrtum.create.client.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import rbasamoyai.escalated.CreateEscalated;

public class EscalatedPonderTags {

    public static final Identifier WALKWAYS = CreateEscalated.resource("walkways");

    public static void register(PonderTagRegistrationHelper<Identifier> helper) {
        PonderTagRegistrationHelper<Item> itemHelper = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);

        helper.registerTag(WALKWAYS)
                .addToIndex()
                .item(EscalatedItems.METAL_WALKWAY_STEPS, true, true)
                .title("Walkways and Escalators")
                .description("How to build walkways and escalators to move around efficiently")
                .register();

        itemHelper.addToTag(WALKWAYS)
                .add(EscalatedItems.METAL_WALKWAY_STEPS)
                .add(EscalatedItems.WOODEN_WALKWAY_STEPS);
    }
}
