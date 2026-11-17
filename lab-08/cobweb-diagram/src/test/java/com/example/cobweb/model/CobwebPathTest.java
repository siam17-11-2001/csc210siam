package com.example.cobweb.model;

import java.util.List;

import org.junit.jupiter.api.Test;

import static com.example.cobweb.model.CobwebPath.build;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The cobweb path: its shape (start on the diagonal, then curve/diagonal
 * alternately), the orbit hidden in its diagonal points, and the three
 * pictures the lecture promises — a spiral into a point at r = 2.8, a closed
 * rectangle at r = 3.2, a web at r = 3.9.
 */
class CobwebPathTest {

    private static final double EPS = 1e-9;

    private static double f(double r, double x) {
        return r * x * (1 - x);
    }

    @Test void pathHasOnePlusTwoPointsPerStep() {
        assertEquals(1, build(3.5, 0.2, 0).size());
        assertEquals(3, build(3.5, 0.2, 1).size());
        assertEquals(201, build(3.5, 0.2, 100).size());
    }

    @Test void pathStartsOnTheDiagonalAtX0() {
        double[] start = build(3.5, 0.2, 100).get(0);
        assertEquals(0.2, start[0], EPS);
        assertEquals(0.2, start[1], EPS);
    }

    @Test void firstStepGoesUpToTheCurveThenAcrossToTheDiagonal() {
        List<double[]> path = build(3.5, 0.2, 1);
        double fx = f(3.5, 0.2);
        assertArrayEquals(new double[]{0.2, fx}, path.get(1), EPS, "vertical: (x, f(x))");
        assertArrayEquals(new double[]{fx, fx}, path.get(2), EPS, "horizontal: (f(x), f(x))");
    }

    @Test void everyOddPointIsOnTheCurveAndEveryEvenPointOnTheDiagonal() {
        List<double[]> path = build(3.7, 0.3, 50);
        for (int i = 1; i < path.size(); i++) {
            double[] p = path.get(i);
            if (i % 2 == 1) {
                assertEquals(f(3.7, p[0]), p[1], EPS, "point " + i + " on the curve");
            } else {
                assertEquals(p[0], p[1], EPS, "point " + i + " on the diagonal");
                assertEquals(path.get(i - 1)[1], p[1], EPS, "horizontal segment keeps y");
            }
        }
    }

    @Test void diagonalPointsAreTheOrbit() {
        List<double[]> path = build(3.2, 0.2, 10);
        double x = 0.2;
        for (int n = 0; n <= 10; n++) {
            assertEquals(x, path.get(2 * n)[0], EPS, "generation " + n);
            x = f(3.2, x);
        }
    }

    @Test void pathStaysInsideTheUnitSquareForRUpToFour() {
        for (double r : new double[]{0.5, 2.8, 3.2, 3.9, 4.0}) {
            for (double[] p : build(r, 0.2, 500)) {
                assertTrue(p[0] >= 0 && p[0] <= 1 && p[1] >= 0 && p[1] <= 1, "r=" + r);
            }
        }
    }

    @Test void atTwoPointEightThePathSpiralsIntoTheFixedPoint() {
        List<double[]> path = build(2.8, 0.2, 200);
        double[] last = path.get(path.size() - 1);
        assertEquals(1 - 1 / 2.8, last[0], 1e-6);
        assertEquals(last[0], last[1], EPS);
        // the default r = 2.5 case lands on 0.6 exactly
        assertEquals(0.6, build(2.5, 0.2, 100).get(200)[0], EPS);
    }

    @Test void atThreePointTwoThePathClosesIntoARectangle() {
        List<double[]> path = build(3.2, 0.2, 300);
        double[] a = path.get(path.size() - 1);
        double[] b = path.get(path.size() - 3);
        double[] c = path.get(path.size() - 5);
        assertEquals(a[0], c[0], 1e-9, "every second diagonal point repeats");
        assertNotEquals(a[0], b[0], "but neighbouring ones differ: a 2-cycle");
        assertEquals(0.5130445095, Math.min(a[0], b[0]), 1e-9);
        assertEquals(0.7994554905, Math.max(a[0], b[0]), 1e-9);
    }

    @Test void atThreePointNineThePathNeverSettles() {
        List<double[]> path = build(3.9, 0.2, 300);
        java.util.TreeSet<Long> seen = new java.util.TreeSet<>();
        for (int i = 0; i < path.size(); i += 2) seen.add(Math.round(path.get(i)[0] * 1e9));
        assertEquals(301, seen.size(), "301 diagonal points (start + one per step), 301 different values");
    }
}
