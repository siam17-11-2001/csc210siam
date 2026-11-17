package com.example.rabbitagents.io;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;

import com.example.rabbitagents.model.Ecosystem;

/**
 * Writes the population history of an {@link Ecosystem} as CSV: a header
 * line, then one {@code generation,population} line per generation, with
 * generation 0 the starting population.  Running the simulation and
 * recording it are the same loop — the population is written down, then the
 * generation is simulated — so the file has exactly {@code generations}
 * data rows and the last generation simulated is never recorded.
 */
public final class SimulationCsvWriter {

    /** The first line of every file. */
    public static final String HEADER = "Generation,Population";

    private SimulationCsvWriter() {
        // static helpers only
    }

    /**
     * Runs {@code generations} generations of the ecosystem, writing the
     * population before each one.  The writer is flushed but not closed.
     *
     * @param ecosystem   the ecosystem to run; it is advanced by this call
     * @param generations how many data rows to write
     * @param out         where the CSV goes
     */
    public static void write(Ecosystem ecosystem, int generations, Writer out) {
        PrintWriter writer = new PrintWriter(out);
        // Write CSV header.
        writer.println(HEADER);

        // Run simulation for the given number of generations.
        for (int gen = 0; gen < generations; gen++) {
            writer.println(gen + "," + ecosystem.getPopulation());
            ecosystem.simulateGeneration();
        }
        writer.flush();
    }

    /**
     * Like {@link #write} but into a file, created or overwritten.
     *
     * @param ecosystem   the ecosystem to run; it is advanced by this call
     * @param generations how many data rows to write
     * @param filename    the file to write, relative to the working directory
     * @throws IOException if the file cannot be created or written
     */
    public static void writeToFile(Ecosystem ecosystem, int generations, String filename) throws IOException {
        try (FileWriter file = new FileWriter(filename)) {
            write(ecosystem, generations, file);
        }
    }
}
