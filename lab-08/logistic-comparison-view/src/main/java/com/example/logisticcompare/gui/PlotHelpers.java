package com.example.logisticcompare.gui;

import java.awt.*;

/**
 * Shared rendering helpers for the two panels: the axes, grid and labels
 * they draw identically, and the two functions that map a data value to a
 * pixel.  Both panels plot {@code x} in [0,1] up the y-axis, so the
 * horizontal grid is the same; only the x-axis (generations or time) differs
 * and each panel draws that itself.
 */
final class PlotHelpers {

    private PlotHelpers() {
        // static helpers only
    }

    /**
     * Draws the horizontal grid lines and y tick labels at 0, 0.25, ... 1,
     * the two axes, and the axis titles.
     *
     * @param g2     the graphics to draw on
     * @param left   x pixel of the y-axis
     * @param top    y pixel of the top of the plot area
     * @param plotW  width of the plot area in pixels
     * @param plotH  height of the plot area in pixels
     * @param width  width of the whole panel (unused here but passed by both callers)
     * @param height height of the whole panel, used to place the x-axis title
     * @param xLabel title under the x-axis
     * @param yLabel title beside the y-axis, drawn rotated
     */
    static void drawAxesAndGrid(Graphics2D g2, int left, int top,
                                int plotW, int plotH, int width, int height,
                                String xLabel, String yLabel) {
        double[] yTicks = {0.0, 0.25, 0.5, 0.75, 1.0};
        g2.setFont(g2.getFont().deriveFont(11f));
        for (double tick : yTicks) {
            int ty = mapY(tick, 0, 1, top, plotH);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 4, ty, left, ty);
            g2.drawString(String.format("%.2f", tick), left - 38, ty + 4);
        }
        g2.setColor(Color.BLACK);
        g2.drawLine(left, top + plotH, left + plotW, top + plotH);
        g2.drawLine(left, top, left, top + plotH);
        g2.drawString(xLabel, left + plotW / 2 - 25, height - 8);
        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, top + plotH / 2);
        g2r.drawString(yLabel, 14 - 35, top + plotH / 2 + 4);
        g2r.dispose();
    }

    /**
     * Maps a data value to a pixel column: {@code srcMin} lands on
     * {@code left}, {@code srcMax} on {@code left + plotW}.
     *
     * @param v      the data value
     * @param srcMin the data value at the left edge
     * @param srcMax the data value at the right edge
     * @param left   x pixel of the left edge
     * @param plotW  width of the plot area in pixels
     * @return the pixel column
     */
    static int mapX(double v, double srcMin, double srcMax, int left, int plotW) {
        return (int) (left + (v - srcMin) * plotW / (srcMax - srcMin));
    }

    /**
     * Maps a data value to a pixel row, flipping so that larger values are
     * higher on screen: {@code srcMin} lands on {@code top + plotH},
     * {@code srcMax} on {@code top}.
     *
     * @param v      the data value
     * @param srcMin the data value at the bottom edge
     * @param srcMax the data value at the top edge
     * @param top    y pixel of the top edge
     * @param plotH  height of the plot area in pixels
     * @return the pixel row
     */
    static int mapY(double v, double srcMin, double srcMax, int top, int plotH) {
        return (int) (top + plotH - (v - srcMin) * plotH / (srcMax - srcMin));
    }
}
