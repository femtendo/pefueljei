package com.warships.pefueljei;

/**
 * The two bits of arithmetic that decide what players read off the JEI tab.
 * Deliberately free of Minecraft types so it can be unit tested on its own.
 */
public final class FuelMath {

    /** The Portable Engine's fluid tank capacity, and the amount it drains per refill. */
    public static final int BUCKET = 1000;

    private FuelMath() {
    }

    /**
     * Ticks actually burned per bucket, given a {@code burn_time} from the
     * {@code portable_engine_liquid_fuel} data map.
     *
     * <p>This is <b>not</b> the number in the JSON. {@code PortableEngineLavaTankMixin}
     * computes {@code ticksPerMb = max(1, burnTime / 1000)} with integer division and then
     * burns {@code 1000 * ticksPerMb} for the 1000 mB it drained, so anything that is not a
     * whole multiple of 1000 loses its remainder: the pack's {@code plantoil: 4800} burns
     * 4000 ticks, {@code crude_oil: 9600} burns 9000, {@code high_power_biodiesel: 26400}
     * burns 26000. Printing the raw JSON value would tell players a fuel is better than it is.
     */
    public static int engineTicksPerBucket(int burnTime) {
        return BUCKET * Math.max(1, burnTime / BUCKET);
    }

    /** {@code 24000 -> "20:00"}, {@code 90 -> "0:04"}. 20 ticks per second. */
    public static String formatTicks(int ticks) {
        int totalSeconds = ticks / 20;
        return "%d:%02d".formatted(totalSeconds / 60, totalSeconds % 60);
    }
}
