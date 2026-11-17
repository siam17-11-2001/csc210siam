# Logistic Comparison View

Two plots side by side for the same growth rate `r` and start `x0`.  Left:
the discrete logistic map `x(n+1) = r * x(n) * (1 - x(n))`, generation by
generation.  Right: the continuous logistic equation `dx/dt = r * x * (1 - x/K)`
solved by Euler's method.  The contrast is the point — the discrete map
oscillates and turns chaotic past `r = 3.57`, while the continuous curve
always rises smoothly to the carrying capacity `K`.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-08/logistic-comparison-view/`).

## Build and run

```bash
mvn package
java -jar target/logistic-comparison-view.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

## Running the tests

```bash
mvn test
```

The tests exercise the `model` package headless: the discrete map's fixed
point, 2-cycle and chaos, and the Euler solution's 600 steps of `DT` that
climb monotonically to `K` for every `r` in `[0,4]` without overshooting or
going negative.

## Project layout

```
pom.xml                                   Maven build; artifactId logistic-comparison-view
src/main/java/com/example/logisticcompare/
  LogisticComparisonView.java             the window: main(), text fields, Draw button, split pane, legend
  model/LogisticMap.java                  next() and orbit(): the discrete map, no Swing
  model/LogisticOde.java                  K, DT, TMAX; eulerStep() and solve(): the continuous equation
  model/EulerTrajectory.java              the solver's output: time and population lists
  gui/DiscretePanel.java                  left plot of 200 generations
  gui/ContinuousPanel.java                right plot of the Euler solution with the K line
  gui/PlotHelpers.java                    shared axes/grid drawing and the value-to-pixel maps
src/test/java/com/example/logisticcompare/model/   JUnit 5 tests of the model package
```
