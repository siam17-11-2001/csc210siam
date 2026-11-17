package com.example.logisticcompare.model;

import java.util.List;

import org.junit.jupiter.api.Test;

import static com.example.logisticcompare.model.LogisticOde.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The continuous half of the comparison: Euler steps of
 * dx/dt = r x (1 - x/K) climb monotonically to K for every r the GUI allows,
 * never overshoot, and never go negative.
 */
class LogisticOdeTest {

    private static final double EPS = 1e-12;

    @Test void eulerStepIsXPlusDxTimesDt() {
        double x = 0.1, r = 3.5;
        assertEquals(x + r * x * (1 - x / K) * DT, eulerStep(r, x), EPS);
    }

    @Test void eulerStepLeavesZeroAndKAlone() {
        assertEquals(0.0, eulerStep(3.5, 0.0), EPS, "no rabbits, no growth");
        assertEquals(K, eulerStep(3.5, K), EPS, "at capacity, no growth");
    }

    @Test void eulerStepNeverGoesNegative() {
        // far above K the derivative is hugely negative; the clamp holds the floor at 0
        assertEquals(0.0, eulerStep(4.0, 50.0), EPS);
    }

    @Test void trajectoryRunsFromZeroToTmaxInStepsOfDt() {
        EulerTrajectory t = solve(3.5, 0.1);
        List<Double> time = t.time();
        assertEquals(600, time.size(), "0, 0.05, ... up to TMAX");
        assertEquals(time.size(), t.population().size());
        assertEquals(0.0, time.get(0), EPS);
        for (int i = 1; i < time.size(); i++) {
            assertEquals(DT, time.get(i) - time.get(i - 1), 1e-9);
        }
        assertTrue(time.get(time.size() - 1) <= TMAX);
        assertTrue(time.get(time.size() - 1) + DT > TMAX - 1e-9);
    }

    @Test void trajectoryStartsAtX0AndChainsEulerStep() {
        EulerTrajectory t = solve(3.5, 0.1);
        List<Double> p = t.population();
        assertEquals(0.1, p.get(0), EPS);
        for (int i = 1; i < p.size(); i++) {
            assertEquals(eulerStep(3.5, p.get(i - 1)), p.get(i), EPS);
        }
    }

    @Test void populationApproachesKForEveryGrowthRate() {
        for (double r : new double[]{0.5, 1.0, 2.5, 3.2, 3.9, 4.0}) {
            List<Double> p = solve(r, 0.1).population();
            assertEquals(K, p.get(p.size() - 1), 1e-4, "r=" + r + " should end near K");
        }
        // r = 3.5 reaches K exactly in double arithmetic within TMAX
        List<Double> p = solve(3.5, 0.1).population();
        assertEquals(K, p.get(p.size() - 1), EPS);
    }

    @Test void populationRisesMonotonicallyAndNeverOvershootsK() {
        for (double r : new double[]{0.5, 2.5, 3.9, 4.0}) {
            List<Double> p = solve(r, 0.1).population();
            for (int i = 1; i < p.size(); i++) {
                assertTrue(p.get(i) >= p.get(i - 1) - EPS, "r=" + r + " dipped at step " + i);
                assertTrue(p.get(i) <= K + EPS, "r=" + r + " overshot K at step " + i);
            }
        }
    }

    @Test void trajectoryListsAreReadOnly() {
        EulerTrajectory t = solve(2.0, 0.1);
        assertThrows(UnsupportedOperationException.class, () -> t.population().add(0.0));
        assertThrows(UnsupportedOperationException.class, () -> t.time().clear());
    }
}
