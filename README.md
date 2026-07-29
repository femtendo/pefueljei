# Portable Engine Fuel (JEI)

A JEI tab listing every fuel the Create: Aeronautics Portable Engine accepts, and how long each one really burns.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1%2B-orange?style=flat-square)
![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)

## Features

- **One tab for every fuel** — liquids and items together, opened by clicking any of the sixteen dyed Portable Engines in JEI
- **Real burn times**, not the numbers in the datapack — the engine truncates fuel to whole buckets, and the tab shows what it actually does with them
- **Ranked best to worst**, liquids first, so "which fuel should I use" is answered by reading down the list
- **Superheated fuels marked** — the ones that run the engine at double speed are called out on their own line
- **Works on dedicated servers** — the burn times live in unsynced data maps, so the server builds the table and sends it to clients on login and on `/reload`
- **Reads the live data map**, never a hardcoded list, so retuning your fuel datapack retunes the tab
- **Degrades instead of breaking** — without `portable_engine_liquid_fuel` the tab lists item fuels only, and a client with this mod can still join a server without it

## Reading the tab

Each row is one fuel:

```
[Diesel]   20:00 per bucket (24000 ticks)
[Blaze Cake]  0:50 per item (1000 ticks)
              Superheated — double speed
```

The engine's tank holds exactly one bucket and drains it whole, so a bucket is the unit for liquids and a single item is the unit for solids. **Superheated** doubles the engine's generated speed; it does not make the fuel last longer.

Item fuel takes priority over liquid, and while the tank holds any fluid at all, items cannot be inserted.

## Why the burn times don't match the datapack

`portable_engine_liquid_fuel` does not burn a fuel for its `burn_time`. It computes:

```java
ticksPerMb = max(1, burn_time / 1000)   // integer division
burnTime   = 1000 * ticksPerMb          // for the 1000 mB it just drained
```

Any `burn_time` that is not a whole multiple of 1000 loses its remainder. With the Warships fuel datapack that means:

| Fuel | `burn_time` in JSON | Actually burns |
| --- | --- | --- |
| High power biodiesel | 26400 | **26000** |
| Crude oil | 9600 | **9000** |
| Plant oil / creosote | 4800 | **4000** |
| Diesel, gasoline, biofuel | 24000 | 24000 |

A hand-written fuel list would advertise burn times the engine never delivers. `FuelMath.engineTicksPerBucket` reproduces the arithmetic instead, and `FuelMathTest` pins it against every value in the pack's datapack.

## Where the numbers come from

| | Source | Superheated when |
| --- | --- | --- |
| Fluids | the `portable_engine_liquid_fuel:fluid/engine_fuel` and `super_engine_fuel` data maps, `super_engine_fuel` winning | the entry came from `super_engine_fuel` |
| Items | `ItemStack.getBurnTime(SMELTING)` — the same value `PortableEngineInventory.canInsertItem` and `getNextBurnTime` read | Create's `superheated_blaze_burner_fuels` has an entry |

## Screenshot

![The Portable Engine Fuel tab in JEI, showing liquid fuels with their burn times per bucket](https://i.imgur.com/dta2fn8.png)

The engine catalysts run down the left edge, so the tab opens from whichever colour you happen to be holding.

## Installation

1. Install [NeoForge](https://neoforged.net/) for Minecraft 1.21.1.
2. Drop the mod jar into your `mods` folder, **on the server as well as the client**.
3. Launch the game.

The server install is not optional in the usual sense. Neither `portable_engine_liquid_fuel` nor Create sync the data maps these numbers live in, so a client on a dedicated server has no way to read them — this mod builds the table server-side and sends it. In single player the client sees the data maps anyway and one install is enough.

Its sync packet is registered as optional, so joining a server without the mod is not refused; the tab just falls back to item fuels.

**Required:** [Create](https://www.curseforge.com/minecraft/mc-mods/create) and Create Simulated (shipped inside Create: Aeronautics).
**Optional:** [JEI](https://www.curseforge.com/minecraft/mc-mods/jei), without which there is no tab to show, and `portable_engine_liquid_fuel`, without which there are no liquid fuels to list.

## Building from source

Requires Java 21.

```
./gradlew build
```

The built jar will be in `build/libs/`. `./gradlew test` runs the burn-time arithmetic on its own, with no Minecraft on the classpath.

`gradle.properties` points `pack_mods_dir` at a local Warships instance for the compile-only pack jars and pins `org.gradle.java.home` to JDK 21. Both are machine-specific — override them on another machine.

## Credits

Liquid fuel support for the Portable Engine comes from **Create Aeronautics: Portable Engine Liquid Fuel** by XenraO; this mod only reads the data maps that mod defines and displays them. The Portable Engine itself is from **Create Simulated**, part of [Create: Aeronautics](https://www.curseforge.com/minecraft/mc-mods/create-aeronautics).

## License

Released under the [MIT License](LICENSE).
