package com.example.bifurcation.model;

/**
 * The result of one sweep of {@link BifurcationSampler#sample}: the growth
 * rates that were sampled and, row for row, the population values recorded
 * at each.  {@code xValues()[i]} belongs to {@code rValues()[i]} and has
 * {@link BifurcationSampler#ITER} entries; both arrays have
 * {@link BifurcationSampler#N_STEPS} rows.  The panel paints one dot per
 * entry and the CSV export writes one line per entry.
 *
 * @param rValues the sampled growth rates, in increasing order
 * @param xValues for each growth rate, the values of {@code x} recorded
 *                after the transient
 */
public record BifurcationSamples(double[] rValues, double[][] xValues) {
}
