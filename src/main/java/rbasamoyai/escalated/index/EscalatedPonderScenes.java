package rbasamoyai.escalated.index;

import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import rbasamoyai.escalated.ponder.WalkwayPonders;

public class EscalatedPonderScenes {
    public static void register(PonderSceneRegistrationHelper<Identifier> helper) {
        PonderSceneRegistrationHelper<Item> itemHelper = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);
        itemHelper.forComponents(EscalatedItems.METAL_WALKWAY_STEPS, EscalatedItems.WOODEN_WALKWAY_STEPS)
                .addStoryBoard("walkways/creating_walkways", WalkwayPonders::creatingWalkways)
                .addStoryBoard("walkways/adding_shafts_to_walkways", WalkwayPonders::addingShaftsToWalkways)
                .addStoryBoard("walkways/customizing_walkways", WalkwayPonders::customizingWalkways)
                .addStoryBoard("walkways/widening_walkways", WalkwayPonders::wideningWalkways);
    }
}
