# Cobweb Diagram

A cobweb (web) diagram of the logistic map `f(x) = r * x * (1 - x)`.  The
blue curve is `f`, the gray diagonal is `y = x`, and the red path traces the
iteration from `x0`: vertically to the curve, horizontally to the diagonal,
repeat — each bounce is one generation.  A spiral into a point means the
population settles; a closed rectangle means a 2-cycle; a dense web means
chaos.  Text fields set `r` and `x0`, the slider sets how many steps to
trace.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-08/cobweb-diagram/`).

## Build and run

```bash
mvn package
java -jar target/cobweb-diagram.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

## Running the tests

```bash
mvn test
```

The tests exercise the `model` package headless: the path has `1 + 2*steps`
points, starts on the diagonal, alternates curve/diagonal, stays inside the
unit square, spirals to `1 - 1/r` at `r = 2.8`, closes into a rectangle at
`r = 3.2` and never repeats at `r = 3.9`.

## Project layout

```
pom.xml                                   Maven build; artifactId cobweb-diagram
src/main/java/com/example/cobweb/
  CobwebDiagram.java                      the window: main(), text fields, steps slider, Draw button
  model/CobwebPath.java                   build(r, x0, steps): the path's (x, y) corners, no Swing
  gui/CobwebPanel.java                    the picture: axes, curve, diagonal, red path, start dot
src/test/java/com/example/cobweb/model/   JUnit 5 tests of the model package
```
