package com.example.logisticcompare;

import javax.swing.*;
import java.awt.*;

import com.example.logisticcompare.gui.ContinuousPanel;
import com.example.logisticcompare.gui.DiscretePanel;

/**
 * Side-by-side comparison of the discrete logistic map and the continuous
 * logistic ODE for the same growth rate r.
 *
 * <p>LEFT panel  — Discrete:  x_{n+1} = r * x_n * (1 - x_n)<br>
 * RIGHT panel — Continuous: dx/dt = r * x * (1 - x/K),  solved by Euler's method
 *
 * <p>Key contrast: the discrete map can exhibit chaos for r &gt; ~3.57, while the
 * continuous ODE always converges smoothly to the carrying capacity K.
 *
 * <p>This class is the window and its input validation; the two plots are
 * {@link DiscretePanel} and {@link ContinuousPanel} in the {@code gui}
 * package, and the numbers they draw come from
 * {@link com.example.logisticcompare.model.LogisticMap} and
 * {@link com.example.logisticcompare.model.LogisticOde} in {@code model}.
 * Build, run and test with Maven — see the README's "Build and run" and
 * "Project layout".
 */
public class LogisticComparisonView extends JFrame {

    /** Growth rate currently drawn in both panels. */
    private double r = 3.5;
    /** Initial population currently drawn in both panels. */
    private double x0 = 0.1;

    /** Text field the user types {@code r} into. */
    private JTextField rField;
    /** Text field the user types {@code x0} into. */
    private JTextField x0Field;

    /** Left half of the split pane: the discrete map. */
    private DiscretePanel  discretePanel;
    /** Right half of the split pane: the Euler solution of the ODE. */
    private ContinuousPanel continuousPanel;

    /**
     * Builds the window: controls along the top, the two plots in a split
     * pane, a legend along the bottom, all drawn for the default
     * {@code r = 3.5}, {@code x0 = 0.1}.
     */
    public LogisticComparisonView() {
        setTitle("Logistic Map: Discrete vs. Continuous");
        setSize(1200, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Controls ---
        JPanel controls = new JPanel(new FlowLayout());
        controls.add(new JLabel("Growth Rate r ∈ [0,4]:"));
        rField = new JTextField(String.valueOf(r), 5);
        controls.add(rField);

        controls.add(new JLabel("Initial x₀ ∈ [0,1]:"));
        x0Field = new JTextField(String.valueOf(x0), 5);
        controls.add(x0Field);

        JButton drawButton = new JButton("Draw");
        drawButton.addActionListener(e -> applyParameters());
        controls.add(drawButton);

        add(controls, BorderLayout.NORTH);

        // --- Split view ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        discretePanel = new DiscretePanel();
        continuousPanel = new ContinuousPanel();

        splitPane.setLeftComponent(discretePanel);
        splitPane.setRightComponent(continuousPanel);
        add(splitPane, BorderLayout.CENTER);

        // Legend
        JLabel legend = new JLabel(
            "<html><center>" +
            "<b>LEFT:</b> Discrete &mdash; x<sub>n+1</sub> = r · x<sub>n</sub>(1 − x<sub>n</sub>)" +
            "&nbsp;&nbsp;&nbsp;&nbsp;" +
            "<b>RIGHT:</b> Continuous (Euler) &mdash; dx/dt = r · x(1 − x/K)" +
            "</center></html>",
            SwingConstants.CENTER);
        legend.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        add(legend, BorderLayout.SOUTH);

        // Initial draw
        update();
    }

    /**
     * Reads {@code r} and {@code x0} from the text fields, rejects anything
     * that is not a number in range with a dialog, and otherwise redraws
     * both panels.
     */
    private void applyParameters() {
        double newR, newX0;
        try {
            newR = Double.parseDouble(rField.getText());
            newX0 = Double.parseDouble(x0Field.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers.");
            return;
        }
        if (newR < 0 || newR > 4) {
            JOptionPane.showMessageDialog(this, "r must be between 0 and 4.");
            return;
        }
        if (newX0 < 0 || newX0 > 1) {
            JOptionPane.showMessageDialog(this, "x₀ must be between 0 and 1.");
            return;
        }
        r = newR;
        x0 = newX0;
        update();
    }

    /** Recomputes and repaints both panels for the current {@code r} and {@code x0}. */
    private void update() {
        discretePanel.update(r, x0);
        continuousPanel.update(r, x0);
    }

    /**
     * Application entry point: opens the window on the Swing event dispatch
     * thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LogisticComparisonView().setVisible(true));
    }
}
