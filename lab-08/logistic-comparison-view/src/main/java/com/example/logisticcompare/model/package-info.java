/**
 * The two logistic models being compared, with no Swing in them.
 *
 * <p>{@link com.example.logisticcompare.model.LogisticMap} is the discrete
 * map {@code x(n+1) = r * x(n) * (1 - x(n))}, one generation at a time.
 * {@link com.example.logisticcompare.model.LogisticOde} is the continuous
 * equation {@code dx/dt = r * x * (1 - x/K)}, stepped with Euler's method
 * into an {@link com.example.logisticcompare.model.EulerTrajectory}.  The
 * {@code gui} package plots both; because nothing here needs a display, the
 * JUnit tests in {@code src/test/java} check the numbers headless.
 */
package com.example.logisticcompare.model;
