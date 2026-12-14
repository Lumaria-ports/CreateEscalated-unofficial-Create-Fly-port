package rbasamoyai.escalated;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rbasamoyai.escalated.advancements.WalkwayTravelTracker;
import rbasamoyai.escalated.config.EscalatedConfig;
import rbasamoyai.escalated.index.EscalatedBlockEntities;
import rbasamoyai.escalated.index.EscalatedBlocks;
import rbasamoyai.escalated.index.EscalatedDataComponents;
import rbasamoyai.escalated.index.EscalatedItems;
import rbasamoyai.escalated.index.EscalatedTriggers;

public class CreateEscalated implements ModInitializer {

    public static final String MOD_ID = "escalated";
    public static final String NAME = "Create: Escalated";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitialize() {
        EscalatedConfig.load();
        EscalatedDataComponents.register();
        EscalatedTriggers.register();
        EscalatedBlocks.register();
        EscalatedItems.register();
        EscalatedBlockEntities.register();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, resource("base"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.escalated.base"))
                .icon(() -> new ItemStack(EscalatedItems.METAL_WALKWAY_STEPS))
                .displayItems((parameters, output) -> {
                    output.accept(EscalatedItems.METAL_WALKWAY_STEPS);
                    output.accept(EscalatedItems.WOODEN_WALKWAY_STEPS);
                })
                .build());

        ServerTickEvents.END_SERVER_TICK.register(server -> WalkwayTravelTracker.tick());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> WalkwayTravelTracker.clearList());
    }

    public static Identifier resource(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }

}
