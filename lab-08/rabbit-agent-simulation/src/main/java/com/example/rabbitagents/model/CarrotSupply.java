package com.example.rabbitagents.model;

/**
 * The CarrotSupply class represents the limiting food resource.
 * Each generation, a fixed number of carrots is available.
 *
 * <p>This is the only limit in the simulation: there is no carrying
 * capacity written anywhere else, yet because only this many rabbits can
 * eat each generation, the population cannot grow without bound.
 */
public class CarrotSupply {
    /** Carrots not yet eaten this generation. */
    private int availableCarrots;

    /**
     * Fills the supply for one generation.
     *
     * @param count how many carrots the generation has to share
     */
    public CarrotSupply(int count) {
        availableCarrots = count;
    }

    /**
     * Attempt to take a carrot from the supply.
     *
     * @return true if a carrot was taken, false if none remain.
     */
    public boolean takeCarrot() {
        if (availableCarrots > 0) {
            availableCarrots--;
            return true;
        }
        return false;
    }
}
