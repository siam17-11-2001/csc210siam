package com.example.bifurcation.model;

import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import static com.example.bifurcation.model.BifurcationSampler.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The sampling loop behind the diagram: shapes, bounds, and the attractor's
 * shape in each regime (one dot below r = 3, two at 3.2, four at 3.5, a
 * smear at 3.9).
 */
class BifurcationSamplerTest {

    private static long key(double x) {
        return Math.round(x * 1e9);
    }

    private static int distinctValues(double[] samples) {
        TreeSet<Long> set = new TreeSet<>();
        for (double x : samples) set.add(key(x));
        return set.size();
    }

    @Test void attractorHasIterEntriesAllInUnitInterval() {
        for (double r : new double[]{0.5, 1.0, 2.5, 3.2, 3.57, 3.9, 4.0}) {
            double[] a = attractor(r);
            assertEquals(ITER, a.length);
            for (double x : a) assertTrue(x >= 0.0 && x <= 1.0, "r=" + r + " gave x=" + x);
        }
    }

    @Test void attractorBelowThreeIsTheFixedPoint() {
        for (double r : new double[]{1.5, 2.0, 2.5, 2.9}) {
            for (double x : attractor(r)) assertEquals(1 - 1 / r, x, 1e-6, "r=" + r);
        }
        assertEquals(1, distinctValues(attractor(2.5)), "one dot per column below r = 3");
    }

    @Test void attractorBelowOneIsExtinction() {
        for (double x : attractor(0.9)) assertEquals(0.0, x, 1e-9);
    }

    @Test void attractorAtThreePointTwoHasTwoValues() {
        double[] a = attractor(3.2);
        assertEquals(2, distinctValues(a));
        TreeSet<Double> set = new TreeSet<>();
        for (double x : a) set.add(x);
        assertEquals(0.5130445095, set.first(), 1e-9);
        assertEquals(0.7994554905, set.last(), 1e-9);
    }

    @Test void attractorAtThreePointFiveHasFourValues() {
        assertEquals(4, distinctValues(attractor(3.5)));
    }

    @Test void attractorAtThreePointNineNeverRepeats() {
        assertEquals(ITER, distinctValues(attractor(3.9)), "chaos: 300 iterations, 300 different values");
    }

    @Test void sampleCoversTheRangeEvenlyWithNStepsColumns() {
        BifurcationSamples s = sample(1.0, 4.0);
        assertEquals(N_STEPS, s.rValues().length);
        assertEquals(N_STEPS, s.xValues().length);
        assertEquals(1.0, s.rValues()[0], 1e-12);
        assertEquals(4.0, s.rValues()[N_STEPS - 1], 1e-12);
        double step = 3.0 / (N_STEPS - 1);
        for (int i = 1; i < N_STEPS; i++) {
            assertEquals(step, s.rValues()[i] - s.rValues()[i - 1], 1e-9, "even spacing at column " + i);
        }
    }

    @Test void sampleRowsAreTheAttractorOfTheirGrowthRate() {
        BifurcationSamples s = sample(2.5, 3.9);
        for (int i : new int[]{0, 700, N_STEPS - 1}) {
            assertArrayEquals(attractor(s.rValues()[i]), s.xValues()[i], 0.0);
        }
    }

    @Test void everySampleIsInUnitIntervalAndCsvWouldHaveNStepsTimesIterRows() {
        BifurcationSamples s = sample(1.0, 4.0);
        long rows = 0;
        for (double[] column : s.xValues()) {
            assertEquals(ITER, column.length);
            for (double x : column) assertTrue(x >= 0.0 && x <= 1.0);
            rows += column.length;
        }
        assertEquals((long) N_STEPS * ITER, rows);
    }

    @Test void zoomedSampleStillStartsAndEndsOnItsRange() {
        BifurcationSamples s = sample(3.4, 3.6);
        assertEquals(3.4, s.rValues()[0], 1e-12);
        assertEquals(3.6, s.rValues()[N_STEPS - 1], 1e-12);
    }
}
