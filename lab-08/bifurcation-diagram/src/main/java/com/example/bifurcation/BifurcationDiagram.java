package com.example.bifurcation;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.Hashtable;

import com.example.bifurcation.gui.BifurcationPanel;

/**
 * Bifurcation Diagram of the logistic map
 * {@code x(n+1) = r * x(n) * (1 - x(n))}.
 *
 * <p>For each of 1500 growth rates {@code r} across the x-axis the program
 * iterates the map 300 times, throws those transients away, then plots the
 * next 300 values of {@code x} as one-pixel dots.  Where the population
 * settles, a column collapses to a single dot; where it cycles there are two,
 * four, eight dots; past {@code r} of about 3.57 the dots smear into the bands
 * of chaos.  Sliders choose the r-range, a toggle animates the drawing column
 * by column, a mouse drag zooms into any rectangle, and two buttons export
 * the picture as PNG or the plotted numbers as CSV.
 *
 * <p>This class is the window and its controls; the plot, the zoom and the
 * animation are {@link BifurcationPanel} in the {@code gui} package, and the
 * sampling loop is {@link com.example.bifurcation.model.BifurcationSampler}
 * in {@code model}.  Build, run and test with Maven — see the README's "Build
 * and run" and "Project layout".
 */
public class BifurcationDiagram extends JFrame {

    /**
     * Builds the window: the plot in the centre and, above it, the r-range
     * sliders, the animation toggle and the Reset Zoom / Export PNG / Export
     * CSV buttons, all wired to the panel.
     */
    public BifurcationDiagram() {
        setTitle("Bifurcation Diagram - Logistic Map");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        BifurcationPanel diagramPanel = new BifurcationPanel();
        add(diagramPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        // Row 1: rMin and rMax sliders.
        // Sliders use integer range 10–40, representing r values 1.0–4.0 (divide by 10).
        JPanel row1 = new JPanel(new FlowLayout());

        row1.add(new JLabel("r min:"));
        JSlider rMinSlider = new JSlider(JSlider.HORIZONTAL, 10, 40, 10);
        configureRSlider(rMinSlider);
        row1.add(rMinSlider);

        row1.add(new JLabel("r max:"));
        JSlider rMaxSlider = new JSlider(JSlider.HORIZONTAL, 10, 40, 40);
        configureRSlider(rMaxSlider);
        row1.add(rMaxSlider);
        controlPanel.add(row1);

        // Row 2: Animation toggle button.
        JPanel row2 = new JPanel(new FlowLayout());
        JToggleButton animToggle = new JToggleButton("Start Animation");
        row2.add(animToggle);
        controlPanel.add(row2);

        // Row 3: Zoom Reset, PNG Export, CSV Export.
        JPanel row3 = new JPanel(new FlowLayout());
        JButton resetZoomButton = new JButton("Reset Zoom");
        row3.add(resetZoomButton);
        JButton exportPNGButton = new JButton("Export PNG");
        row3.add(exportPNGButton);
        JButton exportCSVButton = new JButton("Export CSV");
        row3.add(exportCSVButton);
        controlPanel.add(row3);

        add(controlPanel, BorderLayout.NORTH);

        // --- Listeners ---

        // When the panel zooms via mouse-drag, update the sliders to reflect the
        // new rMin/rMax.  The slider values are clamped to their [10,40] range.
        diagramPanel.setOnRMinZoomed(v ->
                rMinSlider.setValue(Math.max(10, Math.min(40, (int) Math.round(v * 10)))));
        diagramPanel.setOnRMaxZoomed(v ->
                rMaxSlider.setValue(Math.max(10, Math.min(40, (int) Math.round(v * 10)))));

        rMinSlider.addChangeListener(e -> {
            // Skip when the panel is the one moving the slider (avoid echo).
            if (diagramPanel.isUpdatingSliders()) return;
            double newRMin = rMinSlider.getValue() / 10.0;
            if (newRMin >= diagramPanel.getRMax()) {
                newRMin = diagramPanel.getRMax() - 0.1;
                rMinSlider.setValue((int) (newRMin * 10));
            }
            diagramPanel.setRMin(newRMin);
        });

        rMaxSlider.addChangeListener(e -> {
            // Skip when the panel is the one moving the slider (avoid echo).
            if (diagramPanel.isUpdatingSliders()) return;
            double newRMax = rMaxSlider.getValue() / 10.0;
            if (newRMax <= diagramPanel.getRMin()) {
                newRMax = diagramPanel.getRMin() + 0.1;
                rMaxSlider.setValue((int) (newRMax * 10));
            }
            diagramPanel.setRMax(newRMax);
        });

        resetZoomButton.addActionListener(e -> {
            diagramPanel.resetView();
            rMinSlider.setValue(10);
            rMaxSlider.setValue(40);
        });

        animToggle.addActionListener(e -> {
            if (animToggle.isSelected()) {
                animToggle.setText("Stop Animation");
                diagramPanel.startAnimation(() -> {
                    // Called when animation finishes naturally.
                    animToggle.setSelected(false);
                    animToggle.setText("Start Animation");
                });
            } else {
                animToggle.setText("Start Animation");
                diagramPanel.stopAnimation();
            }
        });

        exportPNGButton.addActionListener(e -> {
            BufferedImage image = new BufferedImage(
                    diagramPanel.getWidth(), diagramPanel.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            diagramPanel.paint(g2);
            g2.dispose();
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    ImageIO.write(image, "png", chooser.getSelectedFile());
                    JOptionPane.showMessageDialog(this, "PNG exported successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error exporting PNG: " + ex.getMessage());
                }
            }
        });

        exportCSVButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(chooser.getSelectedFile()))) {
                    writer.write("r,iteration,x");
                    writer.newLine();
                    // Reuse cached simulation data — no re-computation needed.
                    double[] rValues = diagramPanel.getCachedRValues();
                    double[][] xValues = diagramPanel.getCachedXValues();
                    if (rValues != null && xValues != null) {
                        for (int i = 0; i < rValues.length; i++) {
                            for (int j = 0; j < xValues[i].length; j++) {
                                writer.write(rValues[i] + "," + j + "," + xValues[i][j]);
                                writer.newLine();
                            }
                        }
                    }
                    JOptionPane.showMessageDialog(this, "CSV exported successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error exporting CSV: " + ex.getMessage());
                }
            }
        });
    }

    /**
     * Configures a slider to display r values 1.0–4.0 with labeled tick marks.
     * The slider's integer positions 10–40 stand for {@code r = 1.0 .. 4.0}.
     *
     * @param slider the r-min or r-max slider to decorate
     */
    private void configureRSlider(JSlider slider) {
        slider.setMajorTickSpacing(10);
        slider.setMinorTickSpacing(5);
        slider.setPaintTicks(true);
        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(10, new JLabel("1.0"));
        labels.put(20, new JLabel("2.0"));
        labels.put(30, new JLabel("3.0"));
        labels.put(40, new JLabel("4.0"));
        slider.setLabelTable(labels);
        slider.setPaintLabels(true);
    }

    /**
     * Application entry point: opens the window on the Swing event dispatch
     * thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BifurcationDiagram().setVisible(true));
    }
}
