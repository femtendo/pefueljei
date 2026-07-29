package com.warships.pefueljei;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The burn times the tab prints. If this drifts, the tab lies to players about which fuel is
 * better, which is the whole reason the tab exists.
 */
class FuelMathTest {

    /**
     * Every value in the pack's own warships_fuel_unification datapack, put through the same
     * {@code 1000 * max(1, burnTime / 1000)} the mixin applies. The five that are not whole
     * multiples of 1000 lose their remainder.
     */
    @Test
    void packFuelValuesTruncateToWholeBuckets() {
        // Exact multiples - unchanged.
        assertEquals(24000, FuelMath.engineTicksPerBucket(24000));   // diesel, gasoline, biodiesel, biofuel
        assertEquals(21000, FuelMath.engineTicksPerBucket(21000));   // diesel_sulfur
        assertEquals(20000, FuelMath.engineTicksPerBucket(20000));   // kerosene, lava
        assertEquals(18000, FuelMath.engineTicksPerBucket(18000));   // benzol
        assertEquals(16000, FuelMath.engineTicksPerBucket(16000));   // naphtha
        assertEquals(12000, FuelMath.engineTicksPerBucket(12000));   // petroleum_gas
        assertEquals(8000, FuelMath.engineTicksPerBucket(8000));     // ethanol
        assertEquals(6000, FuelMath.engineTicksPerBucket(6000));     // lubricant

        // Not multiples of 1000 - the remainder is discarded, not rounded.
        assertEquals(26000, FuelMath.engineTicksPerBucket(26400));   // high_power_biodiesel
        assertEquals(9000, FuelMath.engineTicksPerBucket(9600));     // crude_oil
        assertEquals(4000, FuelMath.engineTicksPerBucket(4800));     // plantoil, creosote
    }

    @Test
    void anythingBelowOneThousandStillBurnsOneTickPerMillibucket() {
        assertEquals(1000, FuelMath.engineTicksPerBucket(999));
        assertEquals(1000, FuelMath.engineTicksPerBucket(1));
        assertEquals(1000, FuelMath.engineTicksPerBucket(0));
    }

    @Test
    void formatsTicksAsMinutesAndSeconds() {
        assertEquals("20:00", FuelMath.formatTicks(24000));
        assertEquals("3:20", FuelMath.formatTicks(4000));
        assertEquals("0:04", FuelMath.formatTicks(90));
        assertEquals("0:00", FuelMath.formatTicks(0));
    }
}
