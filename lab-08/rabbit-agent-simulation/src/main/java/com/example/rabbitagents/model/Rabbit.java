package com.example.rabbitagents.model;

/**
 * The Rabbit class encapsulates all behaviors of the rabbit agents.
 *
 * <p>A rabbit is just an energy level.  It is born with 1.0, gains 1.0 for
 * every carrot it eats, pays 0.5 a generation to stay alive, dies when the
 * energy is gone, and will breed — at a cost of 1.0 — once it has 2.0 or
 * more.  Every number that shapes the population curve is one of these.
 */
public class Rabbit {
    /** Counter handing out ids to rabbits as they are born. */
    private static int nextId = 0;
    /** This rabbit's id, assigned at birth (kept for debugging; not used by the rules). */
    private int id;
    /** Energy represents the rabbit's health and ability to reproduce. */
    private double energy;

    /** Each rabbit is born with an initial energy of 1.0. */
    public Rabbit() {
        this.id = nextId++;
        this.energy = 1.0;
    }

    /**
     * This rabbit's current energy.
     *
     * @return the energy level; 1.0 at birth
     */
    public double getEnergy() {
        return energy;
    }

    /**
     * The rabbit forages for food. If a carrot is available in the supply, it eats one and gains energy.
     *
     * @param supply The shared carrot supply.
     */
    public void forage(CarrotSupply supply) {
        if (supply.takeCarrot()) {
            // Gain energy from eating a carrot
            energy += 1.0;
        }
    }

    /**
     * The rabbit metabolizes, which reduces its energy.
     * This represents the cost of living.
     */
    public void metabolize() {
        energy -= 0.5; // Metabolic cost per generation
    }

    /**
     * Determines if the rabbit is still alive (energy &gt; 0).
     *
     * @return true if alive.
     */
    public boolean isAlive() {
        return energy > 0;
    }

    /**
     * The rabbit is willing to mate if it has enough energy.
     *
     * @return true if energy is high enough for reproduction.
     */
    public boolean isWillingToMate() {
        return energy >= 2.0;
    }

    /**
     * When two rabbits mate, they each invest energy into reproduction,
     * and together they produce one offspring.
     *
     * @param partner The mate.
     * @return A new Rabbit (offspring) if mating occurs; otherwise, null.
     */
    public Rabbit mateWith(Rabbit partner) {
        if (this.isWillingToMate() && partner.isWillingToMate()) {
            // Both rabbits invest energy into reproduction.
            this.energy -= 1.0;
            partner.energy -= 1.0;
            // Offspring starts with the baseline energy.
            return new Rabbit();
        }
        return null;
    }
}
