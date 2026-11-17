# Rabbit Agent Simulation

A console program.  Fifty rabbits compete for a hundred carrots a generation:
each rabbit forages (one carrot if any are left), pays a metabolic cost, dies
if its energy is gone, and pairs off to breed if it has energy to spare.  No
growth rate or carrying capacity is written anywhere, yet the population
curve that comes out looks much like the logistic map's.  The program writes
`simulation_output.csv` (`Generation,Population`, 50 rows) to the directory
it is run from, ready for the lab's graphing sketches.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-08/rabbit-agent-simulation/`).

## Build and run

```bash
mvn package
java -jar target/rabbit-agent-simulation.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

Either way the output lands in this directory as `simulation_output.csv`.
To experiment, change the three numbers at the top of `main` in
`src/main/java/com/example/rabbitagents/RabbitAgentSimulationEmergent.java`
(starting rabbits, carrots per generation, generations) and the output file
name, then build and run again.

## Running the tests

```bash
mvn test
```

The tests exercise the `model` and `io` packages headless: the single
rabbit's rules, an ecosystem that replays exactly for a seeded `Random`,
starvation without carrots, growth with plenty, the ceiling a limited supply
imposes, and the CSV's header and row count.

## Project layout

```
pom.xml                                   Maven build; artifactId rabbit-agent-simulation
src/main/java/com/example/rabbitagents/
  RabbitAgentSimulationEmergent.java      main(): the starting numbers, then run and write the CSV
  model/Rabbit.java                       one agent: energy, forage, metabolize, isAlive, mateWith
  model/CarrotSupply.java                 the carrots one generation can eat
  model/Ecosystem.java                    the population and one generation's rules; seedable Random
  io/SimulationCsvWriter.java             Generation,Population rows to a Writer or a file
src/test/java/com/example/rabbitagents/   JUnit 5 tests of model and io
```
