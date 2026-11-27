package io.github.eat_ram.cntrafficsymbols.core.traffic;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ClientTrafficLightCache {
    private static final ConcurrentHashMap<UUID, TrafficLightGroup> GROUPS =
    new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<BlockPos, UUID> POS_TO_GROUP =
    new ConcurrentHashMap<>();

    public static void updateGroup(@NotNull TrafficLightGroup group) {
        UUID id = group.id;
        if (group.getLights().isEmpty()) {
            removeGroup(id);
            return;
        }
        POS_TO_GROUP.values().removeIf(id::equals);
        GROUPS.put(id, group);
        for (BlockPos pos : group.getLights().keySet()) {
            POS_TO_GROUP.put(pos, id);
        }
        for (BlockPos pos : group.getCountdownBindings().keySet()) {
            POS_TO_GROUP.put(pos, id);
        }
    }

    public static void removeGroup(@NotNull UUID groupId) {
        GROUPS.remove(groupId);
        POS_TO_GROUP.values().removeIf(groupId::equals);
    }

    @Contract("null -> null")
    public static @Nullable TrafficLightGroup
    getGroup(@Nullable UUID groupId) {
        return groupId == null ? null : GROUPS.get(groupId);
    }

    public static @Nullable TrafficLightGroup
    getGroupByPos(@NotNull BlockPos pos) {
        UUID id = POS_TO_GROUP.get(pos);
        return id == null ? null : GROUPS.get(id);
    }

    public static void clear() {
        GROUPS.clear();
        POS_TO_GROUP.clear();
    }

    private ClientTrafficLightCache() {}
}
