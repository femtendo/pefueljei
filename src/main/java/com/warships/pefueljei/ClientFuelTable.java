package com.warships.pefueljei;

import net.neoforged.fml.ModList;

import java.util.List;

/**
 * Client-side cache of the last table the server sent.
 *
 * <p>Only ever touched from the client thread (the payload handler runs inside
 * {@code enqueueWork}), and only ever loaded on a client — the payload handler lambda in
 * {@link PeFuelJei} is the sole reference, and it is never invoked on a dedicated server.
 */
public final class ClientFuelTable {

    private static List<FuelEntry> entries = List.of();

    private ClientFuelTable() {
    }

    public static List<FuelEntry> entries() {
        return entries;
    }

    static void accept(List<FuelEntry> received) {
        List<FuelEntry> known = received.stream().filter(FuelEntry::isKnownHere).toList();
        if (known.equals(entries)) {
            // A /reload that changed nothing. Re-pushing identical recipes into JEI would
            // duplicate every row in the tab.
            return;
        }
        entries = known;

        // JEI builds its recipes on RecipesUpdatedEvent, which on first join has usually already
        // fired by the time this payload lands, so the plugin alone cannot be relied on to pick
        // the table up. Nudging the live runtime covers that and /reload both.
        if (ModList.get().isLoaded("jei")) {
            com.warships.pefueljei.jei.PortableEngineFuelJeiPlugin.refresh();
        }
    }
}
