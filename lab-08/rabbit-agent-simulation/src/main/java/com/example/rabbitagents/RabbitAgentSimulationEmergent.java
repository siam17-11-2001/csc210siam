package com.example.rabbitagents;

import java.io.File;
import java.io.IOException;

import com.example.rabbitagents.io.SimulationCsvWriter;
import com.example.rabbitagents.model.Ecosystem;

/**
 * Agent-based simulation where rabbits behave autonomously.
 * Their behavior emerges solely from interactions with a limited food resource (carrots),
 * without explicitly coding logistic map parameters.
 * The simulation output is saved to a CSV file.
 *
 * <p>Each generation every rabbit forages (one carrot, if any are left), pays
 * a metabolic cost, dies if its energy is gone, and pairs off to breed if it
 * has energy to spare.  Nothing in the rules mentions a growth rate or a
 * carrying capacity, yet the population curve that comes out looks much like
 * the logistic map's — the lab's step 8 asks how close.
 *
 * <p>This class is the console entry point and the place to change the
 * starting numbers; the agents and their rules are {@code Rabbit},
 * {@code CarrotSupply} and {@link Ecosystem} in the {@code model} package,
 * and the CSV output is {@link SimulationCsvWriter} in {@code io}.  Build,
 * run and test with Maven — see the README's "Build and run" and "Project
 * layout".
 */
public class RabbitAgentSimulationEmergent {

    /** Not instantiated: this class is just {@link #main}. */
    private RabbitAgentSimulationEmergent() {
    }

    /**
     * Runs 50 generations of 50 rabbits competing for 100 carrots a
     * generation and writes {@code simulation_output.csv} to the current
     * directory.  Change the three numbers at the top to experiment.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        // Simulation parameters
        int initialPopulation = 50;           // Starting number of rabbits
        int carrotSupplyPerGeneration = 100;  // Total carrots available each generation
        int generations = 50;                 // Number of generations to simulate

        Ecosystem ecosystem = new Ecosystem(initialPopulation, carrotSupplyPerGeneration);

        // Define the output file name.
        String outputFilename = "simulation_output.csv";

        // Write simulation data to a CSV file.
        try {
            SimulationCsvWriter.writeToFile(ecosystem, generations, outputFilename);
            System.out.println("Simulation complete! Output written to "
                    + new File(outputFilename).getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
}
