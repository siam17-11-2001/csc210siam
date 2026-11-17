package com.example.rabbitagents.io;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.example.rabbitagents.model.Ecosystem;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The CSV the graphing sketches read: the header, one row per generation
 * numbered from 0, generation 0 holding the starting population, and the
 * same bytes whether written to a String or to a file.
 */
class SimulationCsvWriterTest {

    private static String csv(long seed, int generations) {
        StringWriter out = new StringWriter();
        SimulationCsvWriter.write(new Ecosystem(50, 100, new Random(seed)), generations, out);
        return out.toString();
    }

    @Test void headerIsGenerationCommaPopulation() {
        String[] lines = csv(42, 50).split("\\R");
        assertEquals("Generation,Population", lines[0]);
        assertEquals(SimulationCsvWriter.HEADER, lines[0]);
    }

    @Test void oneRowPerGenerationNumberedFromZero() {
        String[] lines = csv(42, 50).split("\\R");
        assertEquals(51, lines.length, "header + 50 rows");
        for (int gen = 0; gen < 50; gen++) {
            String[] cells = lines[gen + 1].split(",");
            assertEquals(2, cells.length, "two columns on row " + gen);
            assertEquals(gen, Integer.parseInt(cells[0]));
            assertTrue(Integer.parseInt(cells[1]) >= 0);
        }
    }

    @Test void firstRowIsTheStartingPopulation() {
        assertEquals("0,50", csv(42, 50).split("\\R")[1]);
    }

    @Test void zeroGenerationsWritesJustTheHeader() {
        assertEquals(SimulationCsvWriter.HEADER + System.lineSeparator(), csv(1, 0));
    }

    @Test void sameSeedWritesTheSameFile() {
        assertEquals(csv(42, 50), csv(42, 50));
    }

    @Test void writeToFileCreatesTheFileWithTheSameContents(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("simulation_output.csv");
        SimulationCsvWriter.writeToFile(new Ecosystem(50, 100, new Random(42)), 50, file.toString());
        assertTrue(Files.exists(file));
        List<String> lines = Files.readAllLines(file);
        assertEquals(51, lines.size());
        assertEquals(String.join(System.lineSeparator(), lines) + System.lineSeparator(), csv(42, 50));
    }
}
