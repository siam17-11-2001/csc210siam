/**
 * The two Swing plots of the Logistic Comparison View.
 *
 * <p>{@link com.example.logisticcompare.gui.DiscretePanel} plots an orbit of
 * the discrete map, generation by generation;
 * {@link com.example.logisticcompare.gui.ContinuousPanel} plots the Euler
 * solution of the continuous equation against time, with the carrying
 * capacity as a dashed line.  Both get their numbers from the {@code model}
 * package and share the axis and grid drawing in
 * {@link com.example.logisticcompare.gui.PlotHelpers}.  The window that owns
 * them is {@link com.example.logisticcompare.LogisticComparisonView}.
 */
package com.example.logisticcompare.gui;
