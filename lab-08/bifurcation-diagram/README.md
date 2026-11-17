# Bifurcation Diagram

The bifurcation diagram of the logistic map `x(n+1) = r * x(n) * (1 - x(n))`:
for each of 1500 growth rates `r` the program iterates the map 300 times,
discards those transients, then plots the next 300 values of `x` as one-pixel
dots.  One dot where the population settles, two where it alternates, bands
of chaos past `r = 3.57`.  Sliders set the r-range, a toggle animates the
drawing column by column, a left-button drag zooms into any rectangle, and
two buttons export the picture (PNG) or the plotted numbers (CSV).

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-08/bifurcation-diagram/`).

## Build and run

```bash
mvn package
java -jar target/bifurcation-diagram.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

## Running the tests

```bash
mvn test
```

The tests exercise the `model` package headless: every sample lies in
`[0,1]`, the sweep has `N_STEPS` evenly spaced columns of `ITER` values
(so a CSV export has `N_STEPS * ITER` rows), and the attractor has one value
below `r = 3`, two at `3.2`, four at `3.5` and never repeats at `3.9`.

## Project layout

```
pom.xml                                   Maven build; artifactId bifurcation-diagram
src/main/java/com/example/bifurcation/
  BifurcationDiagram.java                 the window: main(), sliders, animation toggle, export buttons
  model/BifurcationSampler.java           N_STEPS, SKIP, ITER; attractor(r) and sample(rMin, rMax), no Swing
  model/BifurcationSamples.java           the result of a sweep: rValues[] and xValues[][]
  gui/BifurcationPanel.java               the plot: sample cache, Timer animation, mouse-drag zoom
src/test/java/com/example/bifurcation/model/   JUnit 5 tests of the model package
```
