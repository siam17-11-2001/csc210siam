/**
 * The geometry of the cobweb diagram, with no Swing in it.
 *
 * <p>{@link com.example.cobweb.model.CobwebPath} iterates the logistic map
 * from {@code x0} and records the corners of the zig-zag path — vertically to
 * the curve, horizontally to the diagonal, repeat — as {@code (x, y)} pairs
 * in the unit square.  The {@code gui} package scales those pairs to pixels
 * and draws the red line through them; because nothing here needs a display,
 * the JUnit tests in {@code src/test/java} check the points headless.
 */
package com.example.cobweb.model;
