package com.example.cobweb;

import javax.swing.*;
import java.awt.*;

import com.example.cobweb.gui.CobwebPanel;

/**
 * Cobweb (web) diagram for the logistic map f(x) = r * x * (1 - x).
 *
 * <p>How to read the diagram:
 * <ul>
 *   <li>The blue curve is f(x) = r*x*(1-x).</li>
 *   <li>The gray diagonal is the line y = x.</li>
 *   <li>The red path traces the iteration: starting at x0, draw a vertical
 *       line to the curve, then a horizontal line to the diagonal, then
 *       repeat. Each bounce off the diagonal is one generation.</li>
 *   <li>Convergence to a fixed point appears as a spiral into one corner.</li>
 *   <li>Period doubling appears as a closed square or rectangle.</li>
 *   <li>Chaos fills the space with a dense, irregular web.</li>
 * </ul>
 *
 * <p>This class is the window and its input validation; the picture is
 * {@link CobwebPanel} in the {@code gui} package and the path it draws comes
 * from {@link com.example.cobweb.model.CobwebPath} in {@code model}.  Build,
 * run and test with Maven — see the README's "Build and run" and "Project
 * layout".
 */
public class CobwebDiagram extends JFrame {

    /** Growth rate currently drawn; replaced only when Draw accepts a valid value. */
    private double r = 3.5;
    /** Starting population currently drawn. */
    private double x0 = 0.2;
    /** Number of generations traced; follows the slider. */
    private int steps = 100;

    /** Text field the user types {@code r} into. */
    private JTextField rField;
    /** Text field the user types {@code x0} into. */
    private JTextField x0Field;
    /** The picture in the centre of the window. */
    private CobwebPanel cobwebPanel;

    /**
     * Builds the window: the input row along the top and the diagram in the
     * centre, already drawn for the default {@code r = 3.5}, {@code x0 = 0.2}
     * and 100 steps.
     */
    public CobwebDiagram() {
        setTitle("Cobweb Diagram - Logistic Map");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new FlowLayout());

        inputPanel.add(new JLabel("Growth Rate r ∈ [0,4]:"));
        rField = new JTextField(String.valueOf(r), 5);
        inputPanel.add(rField);

        inputPanel.add(new JLabel("Initial x₀ ∈ [0,1]:"));
        x0Field = new JTextField(String.valueOf(x0), 5);
        inputPanel.add(x0Field);

        inputPanel.add(new JLabel("Steps:"));
        JSlider stepsSlider = new JSlider(10, 500, steps);
        stepsSlider.setMajorTickSpacing(100);
        stepsSlider.setMinorTickSpacing(50);
        stepsSlider.setPaintTicks(true);
        stepsSlider.setPaintLabels(true);
        inputPanel.add(stepsSlider);

        JButton drawButton = new JButton("Draw");
        drawButton.addActionListener(e -> applyParameters(stepsSlider.getValue()));
        inputPanel.add(drawButton);

        stepsSlider.addChangeListener(e -> {
            if (!stepsSlider.getValueIsAdjusting()) {
                steps = stepsSlider.getValue();
                cobwebPanel.update(r, x0, steps);
            }
        });

        add(inputPanel, BorderLayout.NORTH);

        cobwebPanel = new CobwebPanel();
        cobwebPanel.update(r, x0, steps);
        add(cobwebPanel, BorderLayout.CENTER);
    }

    /**
     * Reads {@code r} and {@code x0} from the text fields, rejects anything
     * that is not a number in range with a dialog, and otherwise redraws
     * with the slider's current step count.
     *
     * @param currentSteps the steps slider's value at the moment Draw was pressed
     */
    private void applyParameters(int currentSteps) {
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
        steps = currentSteps;
        cobwebPanel.update(r, x0, steps);
    }

    /**
     * Application entry point: opens the window on the Swing event dispatch
     * thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CobwebDiagram().setVisible(true));
    }
}
