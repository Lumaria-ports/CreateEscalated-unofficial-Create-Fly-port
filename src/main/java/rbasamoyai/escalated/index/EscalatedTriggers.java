package rbasamoyai.escalated.index;

import com.zurrtum.create.foundation.advancement.CreateTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import rbasamoyai.escalated.CreateEscalated;

public class EscalatedTriggers {

    public static final CreateTrigger
        WALKWAY = add("walkway_builtin"),
        HANDRAIL = add("handrail_builtin"),
        ESCALATOR_100 = add("escalator_100_builtin"),
        ESCALATOR_100_NETHER = add("escalator_100_nether_builtin");

    public static void register() {}

    private static CreateTrigger add(String path) {
        Identifier id = CreateEscalated.resource(path);
        return Registry.register(BuiltInRegistries.TRIGGER_TYPES, id, new CreateTrigger(id));
    }

}
