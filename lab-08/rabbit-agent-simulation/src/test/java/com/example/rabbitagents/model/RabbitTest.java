package com.example.rabbitagents.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules of a single rabbit and of the carrot supply: the five numbers
 * (1.0 at birth, +1.0 per carrot, -0.5 per generation, dead at 0, breeds at
 * 2.0 for 1.0 each) that the whole population curve emerges from.
 */
class RabbitTest {

    private static final double EPS = 1e-12;

    @Test void newbornHasEnergyOneIsAliveAndNotReadyToMate() {
        Rabbit r = new Rabbit();
        assertEquals(1.0, r.getEnergy(), EPS);
        assertTrue(r.isAlive());
        assertFalse(r.isWillingToMate());
    }

    @Test void foragingTakesOneCarrotAndAddsOneEnergy() {
        Rabbit r = new Rabbit();
        CarrotSupply supply = new CarrotSupply(1);
        r.forage(supply);
        assertEquals(2.0, r.getEnergy(), EPS);
        assertTrue(r.isWillingToMate(), "2.0 is enough to breed");
        assertFalse(supply.takeCarrot(), "the only carrot is gone");
    }

    @Test void foragingFromAnEmptySupplyChangesNothing() {
        Rabbit r = new Rabbit();
        r.forage(new CarrotSupply(0));
        assertEquals(1.0, r.getEnergy(), EPS);
    }

    @Test void metabolizingCostsHalfAndTwoGenerationsWithoutFoodAreFatal() {
        Rabbit r = new Rabbit();
        r.metabolize();
        assertEquals(0.5, r.getEnergy(), EPS);
        assertTrue(r.isAlive());
        r.metabolize();
        assertEquals(0.0, r.getEnergy(), EPS);
        assertFalse(r.isAlive(), "energy must be strictly positive to live");
    }

    @Test void matingCostsEachParentOneAndProducesANewborn() {
        Rabbit a = new Rabbit(), b = new Rabbit();
        a.forage(new CarrotSupply(1));
        b.forage(new CarrotSupply(1));
        Rabbit child = a.mateWith(b);
        assertNotNull(child);
        assertEquals(1.0, child.getEnergy(), EPS);
        assertEquals(1.0, a.getEnergy(), EPS);
        assertEquals(1.0, b.getEnergy(), EPS);
    }

    @Test void matingNeedsBothPartnersWilling() {
        Rabbit fed = new Rabbit(), hungry = new Rabbit();
        fed.forage(new CarrotSupply(1));
        assertNull(fed.mateWith(hungry));
        assertNull(hungry.mateWith(fed));
        assertEquals(2.0, fed.getEnergy(), EPS, "no energy spent when mating fails");
        assertEquals(1.0, hungry.getEnergy(), EPS);
    }

    @Test void carrotSupplyHandsOutExactlyItsCountThenRefuses() {
        CarrotSupply supply = new CarrotSupply(3);
        assertTrue(supply.takeCarrot());
        assertTrue(supply.takeCarrot());
        assertTrue(supply.takeCarrot());
        assertFalse(supply.takeCarrot());
        assertFalse(supply.takeCarrot());
        assertFalse(new CarrotSupply(0).takeCarrot());
    }
}
