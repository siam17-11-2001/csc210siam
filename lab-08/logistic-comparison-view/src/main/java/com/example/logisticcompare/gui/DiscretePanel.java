package com.example.logisticcompare.gui;

import javax.swing.*;
import java.awt.*;

import com.example.logisticcompare.model.LogisticMap;

import static com.example.logisticcompare.gui.PlotHelpers.*;

/**
 * The left-hand plot: {@value #ITERATIONS} generations of the discrete
 * logistic map, generation {@code n} along the x-axis and population
 * {@code x} up the y-axis.  For {@code r} near 4 this line jumps all over
 * the place while its neighbour on the right rises smoothly.
 */
public class DiscretePanel extends JPanel {
    /** The orbit being drawn: {@code population[i]} is generation {@code i}; null until the first update. */
    private double[] population;
    /** The growth rate the orbit was computed for; shown in the title. */
    private double r;
    /** How many generations are computed and plotted. */
    private static final int ITERATIONS = 200;

    /** Creates an empty panel; nothing is drawn until {@link #update} is called. */
    public DiscretePanel() {
    }

    /**
     * Recomputes the orbit for the given parameters and schedules a repaint.
     *
     * @param r  the growth rate in [0,4]
     * @param x0 the initial population in [0,1]
     */
    public void update(double r, double x0) {
        this.r = r;
        population = LogisticMap.orbit(r, x0, ITERATIONS);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (population == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth(), height = getHeight();
        int left = 55, top = 30, right = 15, bottom = 45;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        g2.setColor(Color.BLACK);
        g2.drawString(String.format("Discrete  r = %.3f", r), left, top - 10);

        drawAxesAndGrid(g2, left, top, plotW, plotH, width, height, "Generation (n)", "Population (x)");

        // x-axis tick marks
        int step = Math.max(1, (ITERATIONS - 1) / 8);
        g2.setFont(g2.getFont().deriveFont(11f));
        for (int i = 0; i < ITERATIONS; i += step) {
            int tx = mapX(i, 0, ITERATIONS - 1, left, plotW);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(tx, top, tx, top + plotH);
            g2.setColor(Color.BLACK);
            g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
            g2.drawString(String.valueOf(i), tx - 8, top + plotH + 18);
        }

        g2.setColor(new Color(0, 80, 200));
        g2.setStroke(new BasicStroke(1.5f));
        for (int i = 1; i < ITERATIONS; i++) {
            int x1 = mapX(i - 1, 0, ITERATIONS - 1, left, plotW);
            int y1 = mapY(population[i - 1], 0, 1, top, plotH);
            int x2 = mapX(i, 0, ITERATIONS - 1, left, plotW);
            int y2 = mapY(population[i], 0, 1, top, plotH);
            g2.drawLine(x1, y1, x2, y2);
        }
    }
}
