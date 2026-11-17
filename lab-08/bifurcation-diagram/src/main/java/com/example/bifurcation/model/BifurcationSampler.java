package com.example.bifurcation.model;

/**
 * Samples the long-term behaviour of the logistic map
 * {@code x(n+1) = r * x(n) * (1 - x(n))} across a range of growth rates.
 *
 * <p>For one growth rate, {@link #attractor} starts the population at 0.5,
 * iterates {@link #SKIP} times so the start no longer matters, then records
 * the next {@link #ITER} values: one value if the population has settled,
 * two if it alternates, a spread of values if it is chaotic.
 * {@link #sample} does that for {@link #N_STEPS} evenly spaced growth rates
 * between {@code rMin} and {@code rMax} inclusive — the double loop that is
 * the whole diagram.
 */
public final class BifurcationSampler {

    /** Number of r-values sampled — decoupled from window pixel width. */
    public static final int N_STEPS = 1500;
    /** Transient iterations to discard before recording. */
    public static final int SKIP = 300;
    /** Iterations to record (and plot) per r value. */
    public static final int ITER = 300;

    private BifurcationSampler() {
        // static helpers only
    }

    /**
     * The values the population visits after the transient has died away,
     * for one growth rate.
     *
     * @param r the growth rate
     * @return {@link #ITER} successive values of {@code x}, each in [0,1] for
     *         {@code 0 <= r <= 4}, recorded after {@link #SKIP} discarded
     *         iterations from {@code x = 0.5}
     */
    public static double[] attractor(double r) {
        double x = 0.5;
        for (int s = 0; s < SKIP; s++) x = r * x * (1 - x);
        double[] samples = new double[ITER];
        for (int j = 0; j < ITER; j++) {
            x = r * x * (1 - x);
            samples[j] = x;
        }
        return samples;
    }

    /**
     * Samples the attractor at {@link #N_STEPS} growth rates evenly spaced
     * from {@code rMin} to {@code rMax} inclusive.
     *
     * @param rMin the first growth rate sampled
     * @param rMax the last growth rate sampled
     * @return the growth rates and, for each, its {@link #attractor}
     */
    public static BifurcationSamples sample(double rMin, double rMax) {
        double[] rValues = new double[N_STEPS];
        double[][] xValues = new double[N_STEPS][];
        for (int i = 0; i < N_STEPS; i++) {
            double r = rMin + i * (rMax - rMin) / (N_STEPS - 1.0);
            rValues[i] = r;
            xValues[i] = attractor(r);
        }
        return new BifurcationSamples(rValues, xValues);
    }
}
