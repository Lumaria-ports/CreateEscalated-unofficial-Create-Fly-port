package rbasamoyai.escalated.client;

import com.zurrtum.create.client.AllExtensions;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import rbasamoyai.escalated.handrails.HandrailRenderer;
import rbasamoyai.escalated.index.EscalatedBlockEntities;
import rbasamoyai.escalated.index.EscalatedBlockPartials;
import rbasamoyai.escalated.index.EscalatedPonderPlugin;
import rbasamoyai.escalated.index.EscalatedSpriteShiftEntries;
import rbasamoyai.escalated.walkways.WalkwayBlock;
import rbasamoyai.escalated.walkways.WalkwayBlockEntity;
import rbasamoyai.escalated.walkways.WalkwayConnectorHandler;
import rbasamoyai.escalated.walkways.WalkwayRenderer;

import java.util.HashSet;

public class EscalatedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EscalatedBlockPartials.init();
        EscalatedSpriteShiftEntries.init();
        BlockEntityRenderers.register(EscalatedBlockEntities.WALKWAY, WalkwayRenderer::new);
        BlockEntityRenderers.register(EscalatedBlockEntities.HANDRAIL, HandrailRenderer::new);
        PonderIndex.addPlugin(new EscalatedPonderPlugin());

        // Show the break animation along the whole walkway
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof WalkwayBlock))
                continue;
            AllExtensions.MULTI_POS.put(block, (level, pos, state, progress) ->
                    level.getBlockEntity(pos) instanceof WalkwayBlockEntity walkway
                            ? new HashSet<>(WalkwayBlock.getWalkwayChain(level, walkway.getController())) : null);
        }

        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (minecraft.level != null && minecraft.player != null)
                WalkwayConnectorHandler.tick();
        });
    }

}
