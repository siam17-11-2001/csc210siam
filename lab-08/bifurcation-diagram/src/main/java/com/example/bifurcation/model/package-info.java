/**
 * The sampling loop behind the bifurcation diagram, with no Swing in it.
 *
 * <p>{@link com.example.bifurcation.model.BifurcationSampler} iterates the
 * logistic map for every growth rate in a range, discards the transient and
 * keeps the values the population visits afterwards — the attractor — in a
 * {@link com.example.bifurcation.model.BifurcationSamples}.  The {@code gui}
 * package draws one dot per kept value; because nothing here needs a display,
 * the JUnit tests in {@code src/test/java} check the numbers headless.
 */
package com.example.bifurcation.model;
