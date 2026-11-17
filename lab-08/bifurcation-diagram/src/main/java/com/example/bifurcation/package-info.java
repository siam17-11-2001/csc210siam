/**
 * Entry point of the Bifurcation Diagram.
 *
 * <p>{@link com.example.bifurcation.BifurcationDiagram} is the window: the
 * r-range sliders, the animation toggle, the Reset Zoom and PNG/CSV export
 * buttons, and the listeners that keep the sliders and the plot in step.
 * The plot itself is {@link com.example.bifurcation.gui.BifurcationPanel} in
 * the {@code gui} sub-package; the double loop that samples the logistic
 * map's long-term behaviour for every {@code r} is
 * {@link com.example.bifurcation.model.BifurcationSampler} in {@code model},
 * which has no Swing in it and is what the unit tests exercise.
 */
package com.example.bifurcation;
