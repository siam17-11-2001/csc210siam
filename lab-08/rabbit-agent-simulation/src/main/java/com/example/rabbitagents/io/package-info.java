/**
 * The simulation's one output format.
 *
 * <p>{@link com.example.rabbitagents.io.SimulationCsvWriter} runs an
 * {@code Ecosystem} for a number of generations and writes a two-column
 * CSV — {@code Generation,Population} — that the lab's graphing sketches
 * read.  It can write to any {@code Writer}, which is how the JUnit tests
 * check the header and row count without touching the disk.
 */
package com.example.rabbitagents.io;
