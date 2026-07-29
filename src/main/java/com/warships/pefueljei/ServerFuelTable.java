package com.warships.pefueljei;

import com.simibubi.create.api.registry.CreateDataMaps;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Builds the fuel table from the server's data maps.
 *
 * <p>Everything here mirrors what the engine actually does, so the tab cannot drift from the
 * datapack:
 * <ul>
 *   <li>fluids — {@link PelfFuels}, {@code super_engine_fuel} taking precedence, burn time run
 *       through {@link FuelMath#engineTicksPerBucket(int)};</li>
 *   <li>items — {@code PortableEngineInventory.canInsertItem} accepts anything with a smelting
 *       burn time and {@code getNextBurnTime} burns it for exactly that long, while
 *       {@code getNextSuperHeated} only checks whether Create's superheated data map has an
 *       entry, so the superheated burn time itself never applies to this block.</li>
 * </ul>
 */
public final class ServerFuelTable {

    /** Fluids first, then longest burning first — the tab reads as a ranking top to bottom. */
    private static final Comparator<FuelEntry> ORDER = Comparator
            .comparing(FuelEntry::fluid).reversed()
            .thenComparing(Comparator.comparingInt(FuelEntry::ticks).reversed())
            .thenComparing(entry -> entry.id().toString());

    private ServerFuelTable() {
    }

    public static List<FuelEntry> build() {
        List<FuelEntry> entries = new ArrayList<>();
        PelfFuels.collectInto(entries);
        collectItems(entries);
        entries.sort(ORDER);
        return List.copyOf(entries);
    }

    private static void collectItems(List<FuelEntry> out) {
        for (Item item : BuiltInRegistries.ITEM) {
            int ticks;
            try {
                ticks = new ItemStack(item).getBurnTime(RecipeType.SMELTING);
            } catch (Throwable failure) {
                // A single misbehaving item out of a 250-mod pack must not take down login.
                PeFuelJei.LOGGER.warn("Skipping {}: burn time lookup failed", BuiltInRegistries.ITEM.getKey(item), failure);
                continue;
            }
            if (ticks <= 0) {
                continue;
            }

            boolean superheated =
                    item.builtInRegistryHolder().getData(CreateDataMaps.SUPERHEATED_BLAZE_BURNER_FUELS) != null;
            out.add(new FuelEntry(false, BuiltInRegistries.ITEM.getKey(item), ticks, superheated));
        }
    }
}
