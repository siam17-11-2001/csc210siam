package com.example.rabbitagents.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;

/**
 * The Ecosystem class manages the rabbit population and food resource.
 * Over each generation, rabbits forage, metabolize, and mate.
 * Emergent population dynamics arise from competition for a limited supply of carrots.
 *
 * <p>Randomness enters in two places — who gets to the carrots first, and
 * who pairs up with whom — through a single {@link Random}.  The program
 * uses a fresh one; a test can pass a seeded one and replay a run exactly.
 */
public class Ecosystem {
    /** The living rabbits, in the order they last foraged or paired up. */
    private ArrayList<Rabbit> rabbits;
    /** Carrots made available at the start of every generation. */
    private int carrotSupplyPerGen;
    /** Shuffles the rabbits before foraging and before pairing. */
    private final Random random;

    /**
     * Creates an ecosystem of newborn rabbits with unseeded randomness —
     * every run is different.
     *
     * @param initialPopulation  how many rabbits to start with
     * @param carrotSupplyPerGen how many carrots appear each generation
     */
    public Ecosystem(int initialPopulation, int carrotSupplyPerGen) {
        this(initialPopulation, carrotSupplyPerGen, new Random());
    }

    /**
     * Creates an ecosystem of newborn rabbits whose foraging order and
     * pairing are drawn from the given source of randomness; two ecosystems
     * built with equally seeded {@code Random}s evolve identically.
     *
     * @param initialPopulation  how many rabbits to start with
     * @param carrotSupplyPerGen how many carrots appear each generation
     * @param random             the source of randomness for the shuffles
     */
    public Ecosystem(int initialPopulation, int carrotSupplyPerGen, Random random) {
        this.carrotSupplyPerGen = carrotSupplyPerGen;
        this.random = random;
        rabbits = new ArrayList<>();
        for (int i = 0; i < initialPopulation; i++) {
            rabbits.add(new Rabbit());
        }
    }

    /**
     * How many rabbits are alive right now.
     *
     * @return the current population
     */
    public int getPopulation() {
        return rabbits.size();
    }

    /**
     * Simulate one generation:
     * 1. Reset the carrot supply.
     * 2. Each rabbit forages for food.
     * 3. Rabbits lose energy due to metabolism.
     * 4. Rabbits with insufficient energy die.
     * 5. Rabbits that are sufficiently energized mate to produce offspring.
     */
    public void simulateGeneration() {
        // Reset carrot supply for this generation.
        CarrotSupply supply = new CarrotSupply(carrotSupplyPerGen);

        // Rabbits forage in random order.
        Collections.shuffle(rabbits, random);
        for (Rabbit r : rabbits) {
            r.forage(supply);
        }

        // All rabbits metabolize.
        for (Rabbit r : rabbits) {
            r.metabolize();
        }

        // Remove rabbits that have died (energy <= 0).
        Iterator<Rabbit> iter = rabbits.iterator();
        while (iter.hasNext()) {
            Rabbit r = iter.next();
            if (!r.isAlive()) {
                iter.remove();
            }
        }

        // Mating phase: rabbits that are willing to mate pair up randomly.
        ArrayList<Rabbit> offspring = new ArrayList<>();
        Collections.shuffle(rabbits, random);
        for (int i = 0; i < rabbits.size() - 1; i += 2) {
            Rabbit r1 = rabbits.get(i);
            Rabbit r2 = rabbits.get(i + 1);
            if (r1.isWillingToMate() && r2.isWillingToMate()) {
                Rabbit child = r1.mateWith(r2);
                if (child != null) {
                    offspring.add(child);
                }
            }
        }

        // Add the offspring to the population.
        rabbits.addAll(offspring);
    }
}
