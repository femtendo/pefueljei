package com.warships.pefueljei;

import com.xenrao.portableengineliquidfuel.EngineFuelData;
import com.xenrao.portableengineliquidfuel.PortableEngineLiquidFuelMod;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;

import java.util.List;

/**
 * Reads the liquid fuel table out of {@code portable_engine_liquid_fuel}'s data maps.
 *
 * <p>That mod is optional: every reference to its classes lives in {@link #collect}, which is
 * only reached once {@link #isLoaded()} has passed, so the class never resolves when the mod is
 * absent and the tab simply falls back to item fuels.
 */
final class PelfFuels {

    static final String MODID = "portable_engine_liquid_fuel";

    private PelfFuels() {
    }

    static boolean isLoaded() {
        return ModList.get().isLoaded(MODID);
    }

    static void collectInto(List<FuelEntry> out) {
        if (isLoaded()) {
            collect(out);
        }
    }

    private static void collect(List<FuelEntry> out) {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY || !fluid.defaultFluidState().isSource()) {
                // Flowing variants carry the same data map entry and would list every fuel twice.
                continue;
            }

            Holder.Reference<Fluid> holder = fluid.builtInRegistryHolder();
            EngineFuelData superFuel = holder.getData(PortableEngineLiquidFuelMod.SUPER_ENGINE_FUEL);
            EngineFuelData data = superFuel != null
                    ? superFuel
                    : holder.getData(PortableEngineLiquidFuelMod.ENGINE_FUEL);
            if (data == null) {
                continue;
            }

            // super_engine_fuel wins over engine_fuel, matching the mixin's own crbGetFuelData.
            out.add(new FuelEntry(
                    true,
                    BuiltInRegistries.FLUID.getKey(fluid),
                    FuelMath.engineTicksPerBucket(data.burnTime()),
                    superFuel != null));
        }
    }
}
