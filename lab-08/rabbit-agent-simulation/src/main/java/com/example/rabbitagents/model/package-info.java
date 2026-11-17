/**
 * The agents and their rules, with no I/O or Swing in them.
 *
 * <p>A {@link com.example.rabbitagents.model.Rabbit} has energy: foraging
 * adds some, living costs some, running out is death, having plenty is the
 * condition for breeding.  A {@link com.example.rabbitagents.model.CarrotSupply}
 * is the fixed number of carrots one generation can eat.  The
 * {@link com.example.rabbitagents.model.Ecosystem} holds the rabbits and
 * runs one generation at a time — forage, metabolize, remove the dead, pair
 * up and breed — shuffling the rabbits with a {@code java.util.Random} that
 * can be seeded, so the JUnit tests in {@code src/test/java} can replay a
 * run exactly.
 */
package com.example.rabbitagents.model;
