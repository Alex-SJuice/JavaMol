package com.JavaMol;

import processing.core.PVector;

/**
 * Represents a lone pair on an atom
 */
public class LonePair {
    private PVector position;
    private PVector velocity;
    public static final float mass = 1.0f;
    public static final float radius = 2.0f;

    public LonePair(PVector position) {
        this.position = position;
        this.velocity = new PVector(0.0f,0.0f ,0.0f);
    }

    /**
     * Updates the position of the lone pair
     * @param delta change in time
     */
    public void updatePosition(float delta) {
        position.add(velocity.mult(delta));
        velocity.mult(0.9f);
    }

    /**
     * Applies a force to the lone pair
     * @param force the force
     */
    public void applyForce(PVector force) {
        velocity.add(force.div(LonePair.mass));
    }

    public PVector getPosition() {
        return position.copy();
    }
}
