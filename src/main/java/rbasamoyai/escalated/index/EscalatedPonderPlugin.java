package rbasamoyai.escalated.index;

import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.Identifier;
import rbasamoyai.escalated.CreateEscalated;

public class EscalatedPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() { return CreateEscalated.MOD_ID; }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        EscalatedPonderScenes.register(helper);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<Identifier> helper) {
        EscalatedPonderTags.register(helper);
    }
}

