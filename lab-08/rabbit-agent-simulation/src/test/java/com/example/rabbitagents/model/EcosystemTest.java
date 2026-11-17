package com.example.rabbitagents.model;

import java.util.Random;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The population as a whole: it starts where it is told, is reproducible
 * for a seed, starves out without carrots, breeds when carrots are plentiful,
 * and is held in check by a limited supply.
 */
class EcosystemTest {

    private static int[] run(Ecosystem eco, int generations) {
        int[] history = new int[generations + 1];
        for (int g = 0; g < generations; g++) {
            history[g] = eco.getPopulation();
            eco.simulateGeneration();
        }
        history[generations] = eco.getPopulation();
        return history;
    }

    @Test void startsWithTheRequestedPopulation() {
        assertEquals(50, new Ecosystem(50, 100).getPopulation());
        assertEquals(0, new Ecosystem(0, 100).getPopulation());
    }

    @Test void sameSeedGivesTheSameHistory() {
        int[] a = run(new Ecosystem(50, 100, new Random(42)), 50);
        int[] b = run(new Ecosystem(50, 100, new Random(42)), 50);
        assertArrayEquals(a, b);
    }

    @Test void populationIsNeverNegative() {
        for (int pop : run(new Ecosystem(50, 100, new Random(7)), 200)) {
            assertTrue(pop >= 0);
        }
    }

    @Test void withoutCarrotsEveryRabbitStarvesInTwoGenerations() {
        int[] h = run(new Ecosystem(50, 0, new Random(1)), 3);
        assertEquals(50, h[0]);
        assertEquals(50, h[1], "after one lean generation everyone is at 0.5 energy, still alive");
        assertEquals(0, h[2], "after two, energy is 0 and nobody is alive");
        assertEquals(0, h[3]);
    }

    @Test void withPlentyOfCarrotsEveryPairBreedsInTheSecondGeneration() {
        // 1000 carrots for 50 rabbits: generation 1 takes everyone to 1.5,
        // generation 2 to 2.0 — 25 pairs, 25 kits — regardless of the shuffle.
        int[] h = run(new Ecosystem(50, 1000, new Random(3)), 2);
        assertEquals(50, h[1]);
        assertEquals(75, h[2]);
    }

    @Test void withPlentyOfCarrotsThePopulationNeverFalls() {
        int[] h = run(new Ecosystem(50, 100000, new Random(5)), 20);
        for (int g = 1; g < h.length; g++) {
            assertTrue(h[g] >= h[g - 1], "fell at generation " + g);
        }
        assertTrue(h[20] > 50);
    }

    @Test void aLimitedCarrotSupplyHoldsThePopulationInCheck() {
        // 100 carrots a generation can feed 100 rabbits; the energy budget
        // (100 carrots in, 0.5 per rabbit out) cannot sustain more than about
        // 200 rabbits, so the population is bounded far below runaway growth.
        int[] h = run(new Ecosystem(50, 100, new Random(42)), 200);
        int max = 0;
        for (int pop : h) max = Math.max(max, pop);
        assertTrue(max <= 250, "peak population was " + max);
        assertTrue(h[200] > 0, "but the population does not die out either");
    }
}
