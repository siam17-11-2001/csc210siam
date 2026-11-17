package com.example.cobweb.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the cobweb path of the logistic map {@code f(x) = r * x * (1 - x)}.
 *
 * <p>A cobweb diagram shows why an orbit settles, cycles or wanders: draw the
 * curve {@code y = f(x)} and the diagonal {@code y = x}, then from the current
 * {@code x} go vertically to the curve (that computes {@code f(x)}) and
 * horizontally to the diagonal (that makes the output the next input), and
 * repeat.  This class records the corners of that path as {@code (x, y)}
 * pairs; every generation adds two points, and the points on the diagonal
 * (every second one from the start) are the orbit itself.
 */
public final class CobwebPath {

    private CobwebPath() {
        // static helpers only
    }

    /**
     * Traces {@code steps} generations from {@code x0}.
     *
     * <p>The path starts on the diagonal at {@code (x0, x0)}.  Each generation
     * then adds the vertical segment's end {@code (x, f(x))} on the curve and
     * the horizontal segment's end {@code (f(x), f(x))} back on the diagonal,
     * so the list has {@code 1 + 2 * steps} points.
     *
     * @param r     the growth rate
     * @param x0    the starting population
     * @param steps how many generations to trace
     * @return the corners of the path as two-element {@code {x, y}} arrays,
     *         in drawing order
     */
    public static List<double[]> build(double r, double x0, int steps) {
        List<double[]> path = new ArrayList<>();

        double x = x0;
        // Start on the diagonal at (x0, x0).
        path.add(new double[]{x, x});

        for (int i = 0; i < steps; i++) {
            double fx = r * x * (1 - x);
            // Vertical segment: (x, x) -> (x, f(x))
            path.add(new double[]{x, fx});
            // Horizontal segment: (x, f(x)) -> (f(x), f(x))
            path.add(new double[]{fx, fx});
            x = fx;
        }
        return path;
    }
}
