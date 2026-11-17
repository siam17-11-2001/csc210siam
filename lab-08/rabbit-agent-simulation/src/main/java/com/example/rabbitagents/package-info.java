/**
 * Entry point of the Rabbit Agent Simulation, a console program.
 *
 * <p>{@link com.example.rabbitagents.RabbitAgentSimulationEmergent} sets the
 * three starting numbers (rabbits, carrots per generation, generations),
 * builds an {@link com.example.rabbitagents.model.Ecosystem} from the
 * {@code model} sub-package and hands it to the CSV writer in {@code io},
 * which runs the generations and records the population of each.  There is
 * no window; the output is {@code simulation_output.csv} in the directory
 * the program is run from, ready for the lab's graphing sketches.
 */
package com.example.rabbitagents;
