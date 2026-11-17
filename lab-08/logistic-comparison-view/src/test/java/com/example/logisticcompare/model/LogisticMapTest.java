package com.example.logisticcompare.model;

import org.junit.jupiter.api.Test;

import static com.example.logisticcompare.model.LogisticMap.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The discrete half of the comparison: fixed point below r = 3, a 2-cycle
 * at 3.2, and chaos at 3.9 — the behaviours the continuous half never shows.
 */
class LogisticMapTest {

    private static final double EPS = 1e-9;

    @Test void nextAppliesTheFormulaOnce() {
        assertEquals(3.5 * 0.1 * 0.9, next(3.5, 0.1), EPS);
    }

    @Test void orbitHasRequestedLengthStartsAtX0AndChainsNext() {
        double[] orbit = orbit(3.5, 0.1, 200);
        assertEquals(200, orbit.length);
        assertEquals(0.1, orbit[0], EPS);
        for (int i = 1; i < orbit.length; i++) {
            assertEquals(next(3.5, orbit[i - 1]), orbit[i], EPS);
        }
    }

    @Test void orbitStaysInUnitInterval() {
        for (double r : new double[]{0.5, 2.5, 3.2, 3.9, 4.0}) {
            for (double x : orbit(r, 0.1, 200)) assertTrue(x >= 0.0 && x <= 1.0);
        }
    }

    @Test void rBetweenOneAndThreeSettlesOnFixedPoint() {
        assertEquals(1 - 1 / 2.5, orbit(2.5, 0.1, 200)[199], 1e-9);
        assertEquals(1 - 1 / 2.9, orbit(2.9, 0.1, 500)[499], 1e-6);
    }

    @Test void rThreePointTwoIsATwoCycle() {
        double[] orbit = orbit(3.2, 0.1, 300);
        assertEquals(0.5130445095, Math.min(orbit[298], orbit[299]), 1e-9);
        assertEquals(0.7994554905, Math.max(orbit[298], orbit[299]), 1e-9);
    }

    @Test void rThreePointNineIsChaotic() {
        double[] p = orbit(3.9, 0.1, 200);
        double[] q = orbit(3.9, 0.1 + 1e-9, 200);
        assertTrue(Math.abs(p[10] - q[10]) < 1e-6);
        assertTrue(Math.abs(p[60] - q[60]) > 0.01, "a billionth apart at the start, far apart by step 60");
        // and it never settles or cycles: 200 steps, 200 different values
        java.util.TreeSet<Long> seen = new java.util.TreeSet<>();
        for (double x : p) seen.add(Math.round(x * 1e9));
        assertEquals(200, seen.size());
    }
}
