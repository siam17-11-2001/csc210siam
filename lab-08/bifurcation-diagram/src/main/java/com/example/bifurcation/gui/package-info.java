/**
 * The Swing plot of the Bifurcation Diagram.
 *
 * <p>{@link com.example.bifurcation.gui.BifurcationPanel} asks the
 * {@code model} package for the samples of the current r-range, caches them
 * until the range changes, and paints one dot per sample.  It also owns the
 * column-by-column animation (a Swing {@code Timer}) and the mouse-drag zoom,
 * which turns a dragged rectangle back into data coordinates — the
 * screen-mapping function run in reverse.  The window that owns the panel
 * and its controls is {@link com.example.bifurcation.BifurcationDiagram}.
 */
package com.example.bifurcation.gui;
