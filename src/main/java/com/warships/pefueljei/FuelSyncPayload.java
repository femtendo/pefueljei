package com.warships.pefueljei;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: the whole fuel table, sent on login and on {@code /reload}.
 *
 * <p>It has to be sent rather than read locally because neither data map behind it is synced —
 * {@code portable_engine_liquid_fuel} and Create both build theirs with a plain
 * {@code DataMapType.builder(...).build()}. In single player the client happens to see them
 * anyway (shared registry objects); on a dedicated server it sees nothing at all.
 */
public record FuelSyncPayload(List<FuelEntry> entries) implements CustomPacketPayload {

    public static final Type<FuelSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PeFuelJei.MODID, "fuel_table"));

    public static final StreamCodec<FriendlyByteBuf, FuelSyncPayload> STREAM_CODEC =
            FuelEntry.STREAM_CODEC.apply(ByteBufCodecs.list(4096))
                    .map(FuelSyncPayload::new, FuelSyncPayload::entries);

    @Override
    public Type<FuelSyncPayload> type() {
        return TYPE;
    }
}
