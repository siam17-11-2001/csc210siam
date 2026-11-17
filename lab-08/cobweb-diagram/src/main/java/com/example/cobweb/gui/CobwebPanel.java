package com.example.cobweb.gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import com.example.cobweb.model.CobwebPath;

/**
 * The square picture of the cobweb diagram: both axes run over [0,1], the
 * blue curve is {@code f(x) = r*x*(1-x)}, the gray diagonal is {@code y = x},
 * and the red path bounces between them, one bounce per generation, starting
 * from the green dot.
 *
 * <p>{@link #update} asks the model for a new path and calls
 * {@code repaint()}; {@link #paintComponent} only draws what the path
 * contains — the model/paint split.
 */
public class CobwebPanel extends JPanel {

    /** Cobweb path as alternating (x, y) pairs of the line segments. */
    private List<double[]> path = new ArrayList<>();
    /** The growth rate the path was built for; drawn in the title and the curve. */
    private double r;

    /** Creates an empty panel; the path is drawn once {@link #update} has been called. */
    public CobwebPanel() {
    }

    /**
     * Rebuilds the path for the given parameters and schedules a repaint.
     *
     * @param r     the growth rate in [0,4]
     * @param x0    the starting population in [0,1]
     * @param steps how many generations to trace
     */
    public void update(double r, double x0, int steps) {
        this.r = r;
        path = CobwebPath.build(r, x0, steps);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight());
        int margin = 50;
        int plotSize = size - 2 * margin;

        // Background
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Grid lines
        g2.setFont(g2.getFont().deriveFont(11f));
        double[] ticks = {0.0, 0.25, 0.5, 0.75, 1.0};
        for (double tick : ticks) {
            int t = toPixel(tick, margin, margin + plotSize);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(t, margin, t, margin + plotSize);            // vertical
            g2.drawLine(margin, margin + plotSize - (t - margin),    // horizontal
                        margin + plotSize, margin + plotSize - (t - margin));
            g2.setColor(Color.BLACK);
            // x-axis labels
            g2.drawString(String.format("%.2f", tick), t - 10, margin + plotSize + 16);
            // y-axis labels
            int yLabel = margin + plotSize - (t - margin);
            g2.drawString(String.format("%.2f", tick), margin - 38, yLabel + 4);
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.drawLine(margin, margin + plotSize, margin + plotSize, margin + plotSize); // x-axis
        g2.drawLine(margin, margin, margin, margin + plotSize);                        // y-axis

        // Axis labels
        g2.drawString("xₙ", margin + plotSize / 2, margin + plotSize + 32);
        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, margin + plotSize / 2);
        g2r.drawString("f(xₙ)", 14 - 18, margin + plotSize / 2 + 4);
        g2r.dispose();

        // Title
        g2.drawString(String.format("Cobweb Diagram  r = %.3f", r), margin, margin - 12);

        // y = x diagonal (gray)
        g2.setColor(Color.GRAY);
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(margin, margin + plotSize, margin + plotSize, margin);

        // f(x) = r*x*(1-x) curve (blue), sampled at 300 points
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(1.8f));
        int prevCx = -1, prevCy = -1;
        int curvePoints = 300;
        for (int i = 0; i <= curvePoints; i++) {
            double cx = i / (double) curvePoints;
            double cy = r * cx * (1 - cx);
            int px = toPixel(cx, margin, margin + plotSize);
            int py = margin + plotSize - toPixel(cy, margin, margin + plotSize) + margin;
            if (prevCx >= 0) g2.drawLine(prevCx, prevCy, px, py);
            prevCx = px;
            prevCy = py;
        }

        // Cobweb path (red)
        if (path.size() < 2) return;
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(1.2f));
        for (int i = 1; i < path.size(); i++) {
            double[] prev = path.get(i - 1);
            double[] curr = path.get(i);
            int px1 = toPixel(prev[0], margin, margin + plotSize);
            int py1 = margin + plotSize - toPixel(prev[1], margin, margin + plotSize) + margin;
            int px2 = toPixel(curr[0], margin, margin + plotSize);
            int py2 = margin + plotSize - toPixel(curr[1], margin, margin + plotSize) + margin;
            g2.drawLine(px1, py1, px2, py2);
        }

        // Mark starting point
        double[] start = path.get(0);
        int sx = toPixel(start[0], margin, margin + plotSize);
        int sy = margin + plotSize - toPixel(start[1], margin, margin + plotSize) + margin;
        g2.setColor(Color.GREEN.darker());
        g2.fillOval(sx - 4, sy - 4, 8, 8);
    }

    // Maps a value in [0,1] to a pixel position in [pMin, pMax].
    private int toPixel(double value, int pMin, int pMax) {
        return (int) (pMin + value * (pMax - pMin));
    }
}
