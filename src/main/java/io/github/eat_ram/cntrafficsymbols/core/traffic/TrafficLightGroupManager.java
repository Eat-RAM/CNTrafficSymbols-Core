package io.github.eat_ram.cntrafficsymbols.core.traffic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eat_ram.cntrafficsymbols.core.network
       .RemoveTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .SyncTrafficLightGroupPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TrafficLightGroupManager extends PersistentState {
    public static final Codec<TrafficLightGroupManager> CODEC =
    RecordCodecBuilder.create(instance -> instance.group(
        TrafficLightGroup.CODEC.listOf().fieldOf("groups")
        .forGetter(TrafficLightGroupManager::toGroupsList)
    ).apply(instance, TrafficLightGroupManager::fromGroupsList));

    public static final Type<TrafficLightGroupManager> TYPE = new Type<>(
        TrafficLightGroupManager::new, TrafficLightGroupManager::readNbt,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    public static void
    removePosAndSync(@NotNull ServerWorld world, @NotNull BlockPos pos) {
        TrafficLightGroupManager mgr = get(world);
        UUID id = mgr.getGroupIdByPos(pos);
        if (id == null) {
            return;
        }
        mgr.removePos(pos);
        TrafficLightGroup g = mgr.getGroup(id);
        if (g != null) {
            SyncTrafficLightGroupPayload sync =
            new SyncTrafficLightGroupPayload(g);
            for (ServerPlayerEntity p : world.getPlayers()) {
                ServerPlayNetworking.send(
                    p, SyncTrafficLightGroupPayload.ID, sync.toBuffer()
                );
            }
        } else {
            RemoveTrafficLightGroupPayload rem =
            new RemoveTrafficLightGroupPayload(id);
            for (ServerPlayerEntity p : world.getPlayers()) {
                ServerPlayNetworking.send(
                    p, RemoveTrafficLightGroupPayload.ID, rem.toBuffer()
                );
            }
        }
    }

    public static @NotNull TrafficLightGroupManager
    get(@NotNull ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
            TYPE, "cntrafficsymbols_core_traffic_light_groups"
        );
    }

    private static @NotNull TrafficLightGroupManager
    readNbt(@NotNull NbtCompound nbt) {
        return CODEC.parse(NbtOps.INSTANCE, nbt).result()
               .orElseGet(TrafficLightGroupManager::new);
    }

    @Contract("_ -> new")
    private static TrafficLightGroupManager
    fromGroupsList(List<TrafficLightGroup> list) {
        TrafficLightGroupManager mgr = new TrafficLightGroupManager();
        for (TrafficLightGroup g : list) {
            mgr.groups.put(g.id, g);
            mgr.indexGroupPositions(g);
        }
        return mgr;
    }

    private final Map<UUID, TrafficLightGroup> groups = new HashMap<>();
    private final Map<BlockPos, UUID> posToGroupId = new HashMap<>();

    public TrafficLightGroupManager() {}

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        CODEC.encodeStart(NbtOps.INSTANCE, this).result().ifPresent(tag -> {
            if (tag instanceof NbtCompound nc) {
                nbt.copyFrom(nc);
            }
        });
        return nbt;
    }

    private List<TrafficLightGroup> toGroupsList() {
        return new ArrayList<>(this.groups.values());
    }

    private void indexGroupPositions(@NotNull TrafficLightGroup g) {
        UUID id = g.id;
        for (BlockPos pos : g.getLights().keySet()) {
            this.posToGroupId.put(pos, id);
        }
        for (BlockPos pos : g.getCountdownBindings().keySet()) {
            this.posToGroupId.put(pos, id);
        }
    }

    public @Nullable TrafficLightGroup getGroup(@NotNull UUID id) {
        return this.groups.get(id);
    }

    public @Nullable UUID getGroupIdByPos(@NotNull BlockPos pos) {
        return this.posToGroupId.get(pos);
    }

    public @Nullable TrafficLightGroup getGroupByPos(@NotNull BlockPos pos) {
        UUID id = this.posToGroupId.get(pos);
        return id != null ? this.groups.get(id) : null;
    }

    public @NotNull Collection<TrafficLightGroup> getAllGroups() {
        return Collections.unmodifiableCollection(this.groups.values());
    }

    public void addOrUpdateGroup(@NotNull TrafficLightGroup group) {
        if (group.getLights().isEmpty()) {
            this.removeGroup(group.id);
            return;
        }
        this.posToGroupId.values().removeIf(group.id::equals);
        this.groups.put(group.id, group);
        this.indexGroupPositions(group);
        this.markDirty();
    }

    public void removeGroup(@NotNull UUID id) {
        TrafficLightGroup removed = this.groups.remove(id);
        if (removed != null) {
            this.posToGroupId.values().removeIf(id::equals);
            this.markDirty();
        }
    }

    public void removeLight(@NotNull UUID groupId, @NotNull BlockPos pos) {
        TrafficLightGroup group = this.groups.get(groupId);
        if (group != null) {
            group.removeLight(pos);
            if (group.getLights().isEmpty()) {
                this.removeGroup(groupId);
            } else {
                this.posToGroupId.values().removeIf(groupId::equals);
                this.indexGroupPositions(group);
                this.markDirty();
            }
        }
    }

    public void bindCountdown(
        @NotNull UUID groupId, @NotNull BlockPos timerPos,
        @NotNull BlockPos lightPos
    ) {
        TrafficLightGroup group = this.groups.get(groupId);
        if (group != null) {
            group.bindCountdown(timerPos, lightPos);
            this.posToGroupId.put(timerPos, groupId);
            this.markDirty();
        }
    }

    public void removeCountdownBinding(@NotNull BlockPos timerPos) {
        UUID id = this.posToGroupId.remove(timerPos);
        if (id != null) {
            TrafficLightGroup group = this.groups.get(id);
            if (group != null) {
                group.removeCountdown(timerPos);
                this.markDirty();
            }
        }
    }

    public void removePos(@NotNull BlockPos pos) {
        UUID id = this.posToGroupId.remove(pos);
        if (id != null) {
            TrafficLightGroup group = this.groups.get(id);
            if (group != null) {
                group.removePos(pos);
                if (group.getLights().isEmpty()) {
                    this.removeGroup(id);
                } else {
                    this.posToGroupId.values().removeIf(id::equals);
                    this.indexGroupPositions(group);
                    this.markDirty();
                }
            }
        }
    }
}
