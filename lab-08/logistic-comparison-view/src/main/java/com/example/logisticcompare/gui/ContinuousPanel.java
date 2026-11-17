package com.example.logisticcompare.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import com.example.logisticcompare.model.EulerTrajectory;
import com.example.logisticcompare.model.LogisticOde;

import static com.example.logisticcompare.gui.PlotHelpers.*;
import static com.example.logisticcompare.model.LogisticOde.K;
import static com.example.logisticcompare.model.LogisticOde.TMAX;

/**
 * The right-hand plot: the logistic ODE solved via Euler's method, time
 * {@code t} along the x-axis and population {@code x} up the y-axis, with
 * the carrying capacity {@code K} as a dashed red line.  Whatever {@code r}
 * is, this curve rises smoothly to {@code K} — the contrast with the
 * discrete map's chaos on the left.
 */
public class ContinuousPanel extends JPanel {
    /** The Euler solution being drawn; null until the first update. */
    private EulerTrajectory trajectory;
    /** The growth rate the solution was computed for; shown in the title. */
    private double r;

    /** Creates an empty panel; nothing is drawn until {@link #update} is called. */
    public ContinuousPanel() {
    }

    /**
     * Re-solves the equation for the given parameters and schedules a repaint.
     *
     * @param r  the growth rate in [0,4]
     * @param x0 the population at {@code t = 0}, in [0,1]
     */
    public void update(double r, double x0) {
        this.r = r;
        trajectory = LogisticOde.solve(r, x0);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (trajectory == null || trajectory.population().isEmpty()) return;
        List<Double> time       = trajectory.time();
        List<Double> population = trajectory.population();
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth(), height = getHeight();
        int left = 55, top = 30, right = 15, bottom = 45;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        g2.setColor(Color.BLACK);
        g2.drawString(String.format("Continuous (Euler)  r = %.3f", r), left, top - 10);

        drawAxesAndGrid(g2, left, top, plotW, plotH, width, height, "Time (t)", "Population (x)");

        // x-axis tick marks (time)
        g2.setFont(g2.getFont().deriveFont(11f));
        int tTickCount = 6;
        for (int t = 0; t <= tTickCount; t++) {
            double tVal = t * TMAX / tTickCount;
            int tx = mapX(tVal, 0, TMAX, left, plotW);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(tx, top, tx, top + plotH);
            g2.setColor(Color.BLACK);
            g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
            g2.drawString(String.format("%.0f", tVal), tx - 8, top + plotH + 18);
        }

        // K = 1.0 carrying-capacity line
        int ky = mapY(K, 0, 1, top, plotH);
        g2.setColor(new Color(180, 0, 0));
        g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                0, new float[]{6, 4}, 0));
        g2.drawLine(left, ky, left + plotW, ky);
        g2.drawString("K = " + K, left + plotW - 48, ky - 4);

        // Population curve
        g2.setColor(new Color(180, 60, 0));
        g2.setStroke(new BasicStroke(1.8f));
        for (int i = 1; i < population.size(); i++) {
            int x1 = mapX(time.get(i - 1), 0, TMAX, left, plotW);
            int y1 = mapY(population.get(i - 1), 0, 1, top, plotH);
            int x2 = mapX(time.get(i), 0, TMAX, left, plotW);
            int y2 = mapY(population.get(i), 0, 1, top, plotH);
            g2.drawLine(x1, y1, x2, y2);
        }
    }
}
