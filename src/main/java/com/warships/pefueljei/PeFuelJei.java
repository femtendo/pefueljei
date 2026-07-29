package com.warships.pefueljei;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Ships the Portable Engine's fuel table to clients so JEI can show it.
 *
 * <p>The mod is only useful with a client-side JEI, but it has to be installed on the server
 * too: the fuel numbers live in unsynced data maps, and this is the thing that sends them.
 */
@Mod(PeFuelJei.MODID)
public final class PeFuelJei {

    public static final String MODID = "pefueljei";
    public static final Logger LOGGER = LoggerFactory.getLogger("PortableEngineFuelJEI");

    public PeFuelJei(IEventBus modEventBus) {
        modEventBus.addListener(PeFuelJei::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(PeFuelJei::onDatapackSync);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // optional(): a required payload would refuse the connection when a client with this mod
        // joins a server without it, which is a much worse failure than an item-only fuel tab.
        event.registrar("1")
                .optional()
                .playToClient(
                        FuelSyncPayload.TYPE,
                        FuelSyncPayload.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> ClientFuelTable.accept(payload.entries())));
    }

    /** Fires both on player login and on {@code /reload}, which is exactly when the table changes. */
    private static void onDatapackSync(OnDatapackSyncEvent event) {
        List<FuelEntry> entries = ServerFuelTable.build();
        FuelSyncPayload payload = new FuelSyncPayload(entries);

        ServerPlayer joining = event.getPlayer();
        if (joining != null) {
            send(joining, payload);
        } else {
            event.getPlayerList().getPlayers().forEach(player -> send(player, payload));
        }
    }

    private static void send(ServerPlayer player, FuelSyncPayload payload) {
        if (player.connection.hasChannel(FuelSyncPayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
