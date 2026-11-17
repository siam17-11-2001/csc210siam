package com.example.logisticcompare.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The continuous logistic equation {@code dx/dt = r * x * (1 - x/K)} solved
 * by Euler's method: at every time step the population changes by its
 * current rate of change times {@link #DT}.  Because time is continuous the
 * population never overshoots {@link #K}; whatever {@code r} is, it rises
 * smoothly to the carrying capacity and stays there — the right-hand panel's
 * model, and the contrast to the discrete map's chaos.
 */
public final class LogisticOde {

    /** Carrying capacity (normalised). */
    public static final double K    = 1.0;
    /** Euler time step. */
    public static final double DT   = 0.05;
    /** Total time simulated. */
    public static final double TMAX = 30.0;

    private LogisticOde() {
        // static helpers only
    }

    /**
     * One Euler step: {@code x + dx * DT} with {@code dx = r * x * (1 - x/K)},
     * clamped so the population never goes below zero.
     *
     * @param r the growth rate
     * @param x the population now
     * @return the population {@link #DT} later
     */
    public static double eulerStep(double r, double x) {
        double dx = r * x * (1 - x / K);
        return Math.max(0, x + dx * DT);
    }

    /**
     * Steps the equation from {@code x0} at {@code t = 0} until {@code t}
     * passes {@link #TMAX}, recording time and population at every step.
     *
     * @param r  the growth rate
     * @param x0 the population at {@code t = 0}
     * @return the recorded trajectory, {@code (0, x0)} first
     */
    public static EulerTrajectory solve(double r, double x0) {
        List<Double> time       = new ArrayList<>();
        List<Double> population = new ArrayList<>();
        double t = 0, x = x0;
        while (t <= TMAX) {
            time.add(t);
            population.add(x);
            x = eulerStep(r, x);
            t += DT;
        }
        return new EulerTrajectory(time, population);
    }
}
