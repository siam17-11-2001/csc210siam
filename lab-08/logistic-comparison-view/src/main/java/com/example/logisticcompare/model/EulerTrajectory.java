package com.example.logisticcompare.model;

import java.util.List;

/**
 * The output of {@link LogisticOde#solve}: the times at which the solver
 * stopped and the population at each, in step.  {@code population().get(i)}
 * is the population at {@code time().get(i)}; both lists are read-only and
 * have the same length.
 *
 * @param time       the sample times, {@code 0, DT, 2*DT, ...}
 * @param population the population at each sample time
 */
public record EulerTrajectory(List<Double> time, List<Double> population) {

    /**
     * Keeps private, read-only copies of both lists.
     *
     * @param time       the sample times
     * @param population the population at each sample time
     */
    public EulerTrajectory {
        time = List.copyOf(time);
        population = List.copyOf(population);
    }
}
