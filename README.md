# Portable Engine Fuel (JEI)

Adds a **Portable Engine Fuel** tab to JEI for the Warships pack, listing every fuel the Create:
Aeronautics Portable Engine accepts and how long each one actually burns. Click any of the sixteen
dyed Portable Engines in JEI to open it.

NeoForge 1.21.1. Requires Create and Create Simulated; JEI and
`portable_engine_liquid_fuel` are optional.

## Why it needs its own mod

Two things make this more than a list of numbers in a datapack.

**The datapack numbers are not the burn times.** `portable_engine_liquid_fuel`'s mixin computes
`ticksPerMb = max(1, burn_time / 1000)` with integer division and burns `1000 * ticksPerMb` for
each 1000 mB it drains. Anything that is not a whole multiple of 1000 loses its remainder, so the
pack's `plantoil: 4800` burns 4000 ticks, `crude_oil: 9600` burns 9000 and
`high_power_biodiesel: 26400` burns 26000. `FuelMath.engineTicksPerBucket` reproduces that, and
`FuelMathTest` pins it against every value in `warships_fuel_unification`.

**The data maps are not synced.** Both `portable_engine_liquid_fuel` and Create build theirs with a
plain `DataMapType.builder(...).build()`. In single player the client sees them anyway, because the
registry objects are shared; on a dedicated server it sees nothing. So the server builds the table
and sends it on login and on `/reload`, and the client caches it for JEI.

**Install the jar on the server as well as the client.** The payload is registered optional, so a
client with the mod can still join a server without it — the tab will just list item fuels.

## Where the numbers come from

| | Source | Superheated when |
|---|---|---|
| Fluids | `portable_engine_liquid_fuel:fluid/{super_,}engine_fuel` data maps, `super_engine_fuel` winning | it came from `super_engine_fuel` |
| Items | `ItemStack.getBurnTime(SMELTING)` — what `PortableEngineInventory.canInsertItem` and `getNextBurnTime` use | Create's `superheated_blaze_burner_fuels` has an entry |

Superheated fuel doubles the engine's generated speed; it does not change how long the fuel lasts.

## Building

```sh
./gradlew build      # jar lands in build/libs/
./gradlew test       # burn-time arithmetic
```

`gradle.properties` points `pack_mods_dir` at the local Warships instance for the compile-only pack
jars, and pins `org.gradle.java.home` to JDK 21. Both are machine-specific; override them on another
machine.
