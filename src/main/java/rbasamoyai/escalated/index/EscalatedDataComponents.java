package rbasamoyai.escalated.index;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import rbasamoyai.escalated.CreateEscalated;

public class EscalatedDataComponents {

    public static final DataComponentType<BlockPos> WALKWAY_FIRST_TERMINAL = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, CreateEscalated.resource("walkway_first_terminal"),
            DataComponentType.<BlockPos>builder().persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC).build());

    public static void register() {}
}
