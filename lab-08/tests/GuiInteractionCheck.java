import com.example.rabbitgraph.RabbitPopulationGraph;
import com.example.rabbitgraph.gui.PopulationPanel;
import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;

/** Small UI smoke test of Step 1 slider and Step 6 redraw triggers. */
public final class GuiInteractionCheck {
    private static Object field(Object object, String name) throws Exception {
        Field f = object.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(object);
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static <T extends Component> T find(Container node, Class<T> type) {
        for (Component c : node.getComponents()) {
            if (type.isInstance(c)) return type.cast(c);
            if (c instanceof Container) {
                T result = find((Container) c, type);
                if (result != null) return result;
            }
        }
        return null;
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                CircleSizeSlider circle = new CircleSizeSlider();
                circle.setVisible(true);
                JSlider size = find(circle, JSlider.class);
                check(size != null, "Step 1 slider not found");
                size.setValue(130);
                JPanel circlePanel = (JPanel) field(circle, "circlePanel");
                int actual = (Integer) field(circlePanel, "circleDiameter");
                check(actual == 130, "Step 1 changed slider but circle size not updated");
                circle.dispose();

                RabbitPopulationGraph rabbit = new RabbitPopulationGraph();
                rabbit.setVisible(true);
                PopulationPanel populationPanel = (PopulationPanel) field(rabbit, "graphPanel");
                Field valuesField = PopulationPanel.class.getDeclaredField("population");
                valuesField.setAccessible(true);
                double[] values = (double[]) valuesField.get(populationPanel);
                check(values.length == 200, "Expected 200 plotted samples including initial condition");
                check(Math.abs(values[1] - 0.8) < 1e-12, "Expected initial r=3.2, x0=0.5");
                JTextField r = (JTextField) field(rabbit, "rField");
                r.setText("3.5");
                JButton draw = find(rabbit, JButton.class);
                check(draw != null, "Step 6 Draw button not found");
                draw.doClick();
                values = (double[]) valuesField.get(populationPanel);
                check(Math.abs(values[1] - 0.875) < 1e-12, "Draw did not recompute with r=3.5");
                JSlider it = find(rabbit, JSlider.class);
                check(it != null, "Step 6 iterations slider not found");
                it.setValue(350);
                values = (double[]) valuesField.get(populationPanel);
                check(values.length == 350, "Slider did not change the plotted sample count");
                rabbit.dispose();
                System.out.println("PASS: Step 1 slider updates circle diameter.");
                System.out.println("PASS: Step 6 Draw recomputes the logistic series.");
                System.out.println("PASS: Step 6 iterations slider recomputes 350 values.");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }
}
