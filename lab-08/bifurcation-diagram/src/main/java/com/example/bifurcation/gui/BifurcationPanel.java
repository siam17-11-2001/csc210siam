package com.example.bifurcation.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

import com.example.bifurcation.model.BifurcationSampler;
import com.example.bifurcation.model.BifurcationSamples;

import static com.example.bifurcation.model.BifurcationSampler.ITER;
import static com.example.bifurcation.model.BifurcationSampler.N_STEPS;

/**
 * The bifurcation plot: growth rate {@code r} along the x-axis, population
 * {@code x} up the y-axis, one dot per recorded value.
 *
 * <p>The panel keeps the current view ({@code rMin..rMax} by
 * {@code yMin..yMax}) and a cache of the samples for that r-range, refilled
 * from the model only when the range changes.  Three things can change the
 * view: the setters the window's sliders call, {@link #resetView}, and a
 * left-button mouse drag, which zooms into the dragged rectangle and tells the
 * window (through two callbacks) so its sliders can follow.
 * {@link #startAnimation} reveals the diagram column by column with a Swing
 * {@code Timer}.
 */
public class BifurcationPanel extends JPanel implements MouseListener, MouseMotionListener {

    /** Left edge of the visible r-range. */
    private double rMin = 1.0;
    /** Right edge of the visible r-range. */
    private double rMax = 4.0;
    /** Bottom of the visible population range (changes only by zooming). */
    private double yMin = 0.0;
    /** Top of the visible population range (changes only by zooming). */
    private double yMax = 1.0;

    /** Cached growth rates for the current r-range; null before the first paint. */
    private double[] cachedRValues;
    /** Cached population samples, one row per growth rate; null before the first paint. */
    private double[][] cachedXValues;
    /** The r-range the cache was computed for — NaN means "stale, recompute". */
    private double lastCachedRMin = Double.NaN;
    /** See {@link #lastCachedRMin}. */
    private double lastCachedRMax = Double.NaN;

    /** True while the column-by-column animation is running. */
    private boolean animateDrawing = false;
    /** How many columns the animation has revealed so far. */
    private int currentStep = 0;
    /** Drives the animation at roughly 60 ticks per second. */
    private Timer animationTimer;
    /** Told when the animation reaches the last column on its own. */
    private Runnable onAnimationComplete;

    /** Pixel where the zoom drag started. */
    private int zoomStartX, zoomStartY;
    /** Pixel the zoom drag has reached. */
    private int zoomCurrentX, zoomCurrentY;
    /** True between mouse press and release while a zoom rectangle is being dragged. */
    private boolean drawingZoomRect = false;

    /**
     * Callback fired when {@code rMin} changes due to a mouse-zoom, so the
     * slider in the outer frame can stay in sync with the panel's state.
     */
    private Consumer<Double> onRMinZoomed;
    /** Callback fired when {@code rMax} changes due to a mouse-zoom; see {@link #onRMinZoomed}. */
    private Consumer<Double> onRMaxZoomed;

    /**
     * Registers the callback that receives the new {@code rMin} after a mouse zoom.
     *
     * @param cb receives the zoomed-in minimum growth rate
     */
    public void setOnRMinZoomed(Consumer<Double> cb) { onRMinZoomed = cb; }

    /**
     * Registers the callback that receives the new {@code rMax} after a mouse zoom.
     *
     * @param cb receives the zoomed-in maximum growth rate
     */
    public void setOnRMaxZoomed(Consumer<Double> cb) { onRMaxZoomed = cb; }

    /**
     * Flag set while the panel is programmatically updating the sliders to
     * prevent the slider ChangeListeners from echoing the value back and
     * overwriting the exact zoom coordinates with a rounded slider value.
     */
    private boolean updatingSliders = false;

    /**
     * Whether the panel is currently pushing a zoomed range to the sliders.
     * The sliders' change listeners check this to avoid echoing the value back.
     *
     * @return true while the zoom callbacks are being fired
     */
    public boolean isUpdatingSliders() { return updatingSliders; }

    /** Creates the panel showing the full range {@code r} in [1,4], {@code x} in [0,1], and listens for zoom drags. */
    public BifurcationPanel() {
        addMouseListener(this);
        addMouseMotionListener(this);
    }

    // --- Getters / Setters (invalidate cache on parameter change) ---

    /**
     * The left edge of the visible r-range.
     *
     * @return the current minimum growth rate
     */
    public double getRMin() { return rMin; }

    /**
     * The right edge of the visible r-range.
     *
     * @return the current maximum growth rate
     */
    public double getRMax() { return rMax; }

    /**
     * Moves the left edge of the r-range, throws the cached samples away and
     * repaints.
     *
     * @param rMin the new minimum growth rate
     */
    public void setRMin(double rMin) {
        this.rMin = rMin;
        invalidateCache();
        repaint();
    }

    /**
     * Moves the right edge of the r-range, throws the cached samples away and
     * repaints.
     *
     * @param rMax the new maximum growth rate
     */
    public void setRMax(double rMax) {
        this.rMax = rMax;
        invalidateCache();
        repaint();
    }

    /** Returns to the full view, {@code r} in [1,4] and {@code x} in [0,1], and repaints. */
    public void resetView() {
        rMin = 1.0; rMax = 4.0;
        yMin = 0.0; yMax = 1.0;
        invalidateCache();
        repaint();
    }

    private void invalidateCache() {
        lastCachedRMin = Double.NaN;
        lastCachedRMax = Double.NaN;
    }

    /**
     * The growth rates of the cached samples, for the CSV export.
     *
     * @return the cached r-values, or null before the first paint
     */
    public double[] getCachedRValues() { return cachedRValues; }

    /**
     * The population samples of the cache, one row per growth rate, for the
     * CSV export.
     *
     * @return the cached x-values, or null before the first paint
     */
    public double[][] getCachedXValues() { return cachedXValues; }

    // --- Simulation ---

    private void ensureSimulationData() {
        if (rMin == lastCachedRMin && rMax == lastCachedRMax) return;
        BifurcationSamples samples = BifurcationSampler.sample(rMin, rMax);
        cachedRValues = samples.rValues();
        cachedXValues = samples.xValues();
        lastCachedRMin = rMin;
        lastCachedRMax = rMax;
    }

    // --- Painting ---

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        ensureSimulationData();
        drawDiagram((Graphics2D) g);

        if (drawingZoomRect) {
            g.setColor(Color.RED);
            int x = Math.min(zoomStartX, zoomCurrentX);
            int y = Math.min(zoomStartY, zoomCurrentY);
            g.drawRect(x, y, Math.abs(zoomCurrentX - zoomStartX),
                              Math.abs(zoomCurrentY - zoomStartY));
        }
    }

    private void drawDiagram(Graphics2D g2) {
        int width = getWidth();
        int height = getHeight();
        int left = 60, right = 20, top = 30, bottom = 50;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        // Background
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        // Title
        g2.setColor(Color.BLACK);
        g2.drawString("Bifurcation Diagram: xₙ₊₁ = r · xₙ(1 − xₙ)", left, top - 10);

        // Y-axis tick marks and horizontal grid lines — generated dynamically
        // so they stay within [yMin, yMax] after a zoom.
        g2.setFont(g2.getFont().deriveFont(11f));
        for (int t = 0; t <= 4; t++) {
            double tick = yMin + t * (yMax - yMin) / 4.0;
            int ty = mapToScreen(tick, yMin, yMax, top + plotH, top);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 4, ty, left, ty);
            g2.drawString(String.format("%.3f", tick), left - 42, ty + 4);
        }

        // X-axis tick marks (r values)
        int rTickCount = 7;
        for (int t = 0; t <= rTickCount; t++) {
            double rVal = rMin + t * (rMax - rMin) / rTickCount;
            int tx = mapToScreen(rVal, rMin, rMax, left, left + plotW);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(tx, top, tx, top + plotH);
            g2.setColor(Color.BLACK);
            g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
            g2.drawString(String.format("%.2f", rVal), tx - 12, top + plotH + 18);
        }

        // Axes (on top of grid)
        g2.setColor(Color.BLACK);
        g2.drawLine(left, top + plotH, left + plotW, top + plotH);
        g2.drawLine(left, top, left, top + plotH);

        // Axis labels
        g2.drawString("Growth rate (r)", left + plotW / 2 - 35, height - 8);
        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, top + plotH / 2);
        g2r.drawString("Population (x)", 14 - 42, top + plotH / 2 + 4);
        g2r.dispose();

        // Plot from cached data
        g2.setColor(new Color(0, 0, 150));
        int maxStep = animateDrawing ? currentStep : N_STEPS;
        for (int i = 0; i < maxStep && i < N_STEPS; i++) {
            double r = cachedRValues[i];
            int px = mapToScreen(r, rMin, rMax, left, left + plotW);
            for (int j = 0; j < ITER; j++) {
                double x = cachedXValues[i][j];
                if (x >= yMin && x <= yMax) {
                    int py = mapToScreen(x, yMin, yMax, top + plotH, top);
                    g2.fillRect(px, py, 1, 1);
                }
            }
        }
    }

    private int mapToScreen(double value, double srcMin, double srcMax, int dstMin, int dstMax) {
        return (int) (dstMin + (value - srcMin) * (dstMax - dstMin) / (srcMax - srcMin));
    }

    // --- Animation ---

    /**
     * Starts revealing the diagram column by column from the left, about five
     * columns per 16 ms tick.  Any animation already running is restarted.
     *
     * @param onComplete run on the event dispatch thread when the last column
     *                   has been drawn (not when {@link #stopAnimation} cuts
     *                   the animation short)
     */
    public void startAnimation(Runnable onComplete) {
        this.onAnimationComplete = onComplete;
        animateDrawing = true;
        currentStep = 0;
        if (animationTimer != null && animationTimer.isRunning()) animationTimer.stop();
        animationTimer = new Timer(16, e -> {
            // Advance multiple steps per tick for a reasonable pace.
            currentStep += Math.max(1, N_STEPS / 300);
            if (currentStep >= N_STEPS) {
                currentStep = N_STEPS;
                animationTimer.stop();
                animateDrawing = false;
                if (onAnimationComplete != null) onAnimationComplete.run();
            }
            repaint();
        });
        animationTimer.start();
    }

    /** Stops the animation and shows the whole diagram at once. */
    public void stopAnimation() {
        animateDrawing = false;
        if (animationTimer != null) animationTimer.stop();
        repaint();
    }

    // --- Mouse zoom ---

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            zoomStartX = e.getX();
            zoomStartY = e.getY();
            drawingZoomRect = true;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!drawingZoomRect) return;
        drawingZoomRect = false;
        zoomCurrentX = e.getX();
        zoomCurrentY = e.getY();

        int x1 = Math.min(zoomStartX, zoomCurrentX);
        int x2 = Math.max(zoomStartX, zoomCurrentX);
        int y1 = Math.min(zoomStartY, zoomCurrentY);
        int y2 = Math.max(zoomStartY, zoomCurrentY);

        if (x2 - x1 <= 10 || y2 - y1 <= 10) return;

        int width = getWidth(), height = getHeight();
        int left = 60, right = 20, top = 30, bottom = 50;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        double newRMin = mapFromScreen(x1, left, left + plotW, rMin, rMax);
        double newRMax = mapFromScreen(x2, left, left + plotW, rMin, rMax);
        double newYMax = mapFromScreen(y1, top + plotH, top, yMin, yMax);
        double newYMin = mapFromScreen(y2, top + plotH, top, yMin, yMax);

        rMin = newRMin; rMax = newRMax;
        yMin = newYMin; yMax = newYMax;
        // Notify the outer frame's sliders so they reflect the zoomed range.
        updatingSliders = true;
        if (onRMinZoomed != null) onRMinZoomed.accept(rMin);
        if (onRMaxZoomed != null) onRMaxZoomed.accept(rMax);
        updatingSliders = false;
        invalidateCache();
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (drawingZoomRect) {
            zoomCurrentX = e.getX();
            zoomCurrentY = e.getY();
            repaint();
        }
    }

    private double mapFromScreen(int pixel, int srcMin, int srcMax, double dstMin, double dstMax) {
        return dstMin + (double)(pixel - srcMin) * (dstMax - dstMin) / (srcMax - srcMin);
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseMoved(MouseEvent e) {}
}
