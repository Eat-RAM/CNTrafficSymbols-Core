package io.github.eat_ram.cntrafficsymbols.core.block;

import io.github.eat_ram.cntrafficsymbols.core.network
       .OpenTrafficLightConfigPayload;
import io.github.eat_ram.cntrafficsymbols.core.traffic.LightConfig;
import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import io.github.eat_ram.cntrafficsymbols.core.traffic
       .TrafficLightGroupManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static net.minecraft.state.property.Properties.HORIZONTAL_FACING;

public abstract class BaseTrafficLightBlock extends HorizontalFacingBlock
implements FluidloggedConfigurable, BlockEntityProvider {
    public static final TagKey<Item> TRAFFIC_LIGHT_CONNECTORS = TagKey.of(
        RegistryKeys.ITEM,
        new Identifier("cntrafficsymbols_core", "traffic_light_connectors")
    );

    protected final int unitCount;

    protected BaseTrafficLightBlock(int unitCount, Settings properties) {
        super(properties);
        this.unitCount = unitCount;
    }

    public int getUnitCount() {
        return this.unitCount;
    }

    public LightConfig createDefaultLightConfig() {
        return new LightConfig(this.unitCount);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onStateReplaced(
        BlockState state, World world, BlockPos pos, BlockState newState,
        boolean moved
    ) {
        super.onStateReplaced(state, world, pos, newState, moved);
        if (!state.isOf(newState.getBlock()) &&
            world instanceof ServerWorld sw) {
            TrafficLightGroupManager.removePosAndSync(sw, pos);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public ActionResult onUse(
        BlockState state, World world, BlockPos pos, PlayerEntity player,
        Hand hand, BlockHitResult hit
    ) {
        if (player.getMainHandStack().isIn(TRAFFIC_LIGHT_CONNECTORS) ||
            player.getOffHandStack().isIn(TRAFFIC_LIGHT_CONNECTORS)) {
            return ActionResult.PASS;
        }
        if (!(world instanceof ServerWorld sw)) {
            return ActionResult.SUCCESS;
        }
        TrafficLightGroup group =
        TrafficLightGroupManager.get(sw).getGroupByPos(pos);
        if (group != null && player instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(
                sp, OpenTrafficLightConfigPayload.ID,
                new OpenTrafficLightConfigPayload(group, pos).toBuffer()
            );
        } else {
            player.sendMessage(Text.translatable(
                "msg.cntrafficsymbols_core.traffic_light.not_grouped"
            ), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return rotation == BlockRotation.NONE ? state : state.with(
            HORIZONTAL_FACING, rotation.rotate(state.get(HORIZONTAL_FACING))
        );
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return mirror == BlockMirror.NONE ? state : state.with(
            HORIZONTAL_FACING, mirror.apply(state.get(HORIZONTAL_FACING))
        );
    }
}
