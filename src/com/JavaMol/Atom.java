package com.JavaMol;

import processing.core.PApplet;
import processing.core.PVector;

/**
 * Represents one atom in the simulation.
 *
 * Stores its own lone pairs
 * @author Alex Park
 */
public class Atom {
    private PVector position;
    private PVector velocity;
    private LonePair[] lonePairs;

    private final Element element;

    public Atom(PVector position, Element element, int lonePairCount) {
        this.position = position;
        this.velocity = new PVector(0.0f,0.0f ,0.0f);
        this.element = element;
        this.lonePairs = new LonePair[lonePairCount];
        for (int i = 0; i < lonePairCount; i++) {
            lonePairs[i] = new LonePair(PVector.random3D());
        }
    }

    /**
     * updates the position of the atom
     * @param delta change in time
     */
    public void updatePosition(float delta) {
        position.add(velocity.copy().mult(delta));
        velocity.mult(0.9f);
    }
    /**
     * updates the positions of all lone pairs
     * @param delta change in time
     */
    public void updateLonePairs(float delta) {
        for (int i = 0; i < lonePairs.length; i++) {
            lonePairs[i].updatePosition(delta);
        }
    }
    /**
     * pulls lone pairs towards parent atom
     * @param tempurature how strongly to apply the force
     */
    public void pullLonePairs(float tempurature) {
        for (LonePair a : lonePairs) {
            PVector axis = a.getPosition().sub(position);
            if (axis.mag() > 0.2) {
                a.applyForce(axis.copy().normalize().mult(-0.3f * (float)Math.pow(axis.mag(), 2.0) * tempurature / 2));
                applyForce(axis.copy().normalize().mult(0.3f * (float)Math.pow(axis.mag(), 2.0) * tempurature / 2));
            }
        }
    }

    /**
     * Pushes lone pairs away from eachother
     * @param tempurature how strongly to apply the force
     */
    public void pushLonePairs(float tempurature) {
        if (lonePairs.length == 0) { return; }
        for (int i = 0; i < lonePairs.length-1; i++) {
            for (int j = i + 1; j < lonePairs.length; j++) {
                PVector axis = lonePairs[i].getPosition().sub(lonePairs[j].getPosition());
                if (axis.mag() > 0.2) {
                    lonePairs[i].applyForce(axis.copy().normalize().mult(4.0f / (float)Math.pow(axis.mag(), 1.5f) * tempurature ));
                    lonePairs[j].applyForce(axis.copy().normalize().mult(-4.0f / (float)Math.pow(axis.mag(), 1.5f) * tempurature ));
                } else {
                    lonePairs[i].applyForce(axis.copy().normalize().mult(100.0f * tempurature / 2));
                    lonePairs[j].applyForce(axis.copy().normalize().mult(-100.0f * tempurature / 2));
                }
            }
        }
    }

    /**
     * Applies a force to the atom
     * @param force the force
     */
    public void applyForce(PVector force) {
        velocity.add(force.div(Elements.mass(element)));
    }

    public LonePair[] getLonePairs() { return lonePairs; }
    public PVector getPosition() {
        return position.copy();
    }
    public PVector getVelocity() {
        return velocity.copy();
    }
    public Element getElement() {
        return element;
    }

    /**
     * Draws the atom
     * @param sketch the main processing sketch
     * @param r scale factor
     * @param showLonePairs whether to draw lone pairs
     */
    public void drawAtom(PApplet sketch, float r, boolean showLonePairs) {
        sketch.pushMatrix();
        sketch.fill(Elements.color(element));
        sketch.translate(position.x, position.y, position.z);
        sketch.sphere(Elements.radius(element) * r);
        sketch.popMatrix();
        if (showLonePairs) {
            sketch.fill(0, 0, 255);
            for (LonePair lp : lonePairs) {
                PVector p = lp.getPosition();
                sketch.pushMatrix();
                sketch.translate(p.x, p.y, p.z);
                sketch.sphere(LonePair.radius * r);
                sketch.popMatrix();
            }
        }
    }
}
