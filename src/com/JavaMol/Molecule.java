package com.JavaMol;

import processing.core.PApplet;
import processing.core.PVector;

/**
 * Represents the molecule in the simulation.
 *
 * Holds all of the data for the atoms
 * @author Alex Park
 */
public class Molecule {
    private int atomCount;
    private int bondCount;
    private int[][] bondMatrix;
    private Atom centralAtom;
    private Atom[] atoms;

    //
    public Molecule(AvailableMolecules molecule) {
        switch (molecule) {
            case CO2:
                // C, O, O
                atomCount = 3;
                bondMatrix = new int[][]{
                        {0, 2, 2},
                        {2, 0, 0},
                        {2, 0, 0}};
                atoms = new Atom[] {
                        new Atom(PVector.random3D(), Element.C, 0),
                        new Atom(PVector.random3D(), Element.O, 2),
                        new Atom(PVector.random3D(), Element.O, 2)
                };
                centralAtom = atoms[0];
                break;
            case O2:
                atomCount = 2;
                bondMatrix = new int[][]{
                        {0, 2},
                        {2, 0}};
                atoms = new Atom[] {
                        new Atom(PVector.random3D(), Element.O, 2),
                        new Atom(PVector.random3D(), Element.O, 2)
                };
                centralAtom = atoms[0];
                break;
            case H2O:
                atomCount = 3;
                bondMatrix = new int[][]{
                        {0, 1, 0},
                        {1, 0, 1},
                        {0, 1, 0}};
                atoms = new Atom[] {
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.O, 2),
                        new Atom(PVector.random3D(), Element.H, 0)
                };
                centralAtom = atoms[1];
                break;
            case CH4:
                atomCount = 5;
                bondMatrix = new int[][]{
                        {0, 1, 1, 1, 1},
                        {1, 0, 0, 0, 0},
                        {1, 0, 0, 0, 0},
                        {1, 0, 0, 0, 0},
                        {1, 0, 0, 0, 0}};
                atoms = new Atom[] {
                        new Atom(PVector.random3D(), Element.C, 0),
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.H, 0)
                };
                centralAtom = atoms[0];
                break;
            case CH3OH:
                atomCount = 6;
                bondMatrix = new int[][]{
                        {0, 1, 1, 1, 1, 0},
                        {1, 0, 0, 0, 0, 0},
                        {1, 0, 0, 0, 0, 0},
                        {1, 0, 0, 0, 0, 0},
                        {1, 0, 0, 0, 0, 1},
                        {0, 0, 0, 0, 1, 0}};
                atoms = new Atom[] {
                        new Atom(PVector.random3D(), Element.C, 0),
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.H, 0),
                        new Atom(PVector.random3D(), Element.O, 2),
                        new Atom(PVector.random3D(), Element.H, 0)
                };
                centralAtom = atoms[0];
                break;
        }
    }

    /**
     * Updates the position of all atoms
     * @param delta change in time
     */
    public void updatePositions(float delta) {
        for (Atom a : atoms) {
            a.updatePosition(delta);
            a.updateLonePairs(delta);
        }
    }

    /**
     * Pulls bonded atoms together
     * @param tempurature how strongly to apply the force
     * @param r scale factor
     */
    public void applyBonds(float tempurature, float r) {
        for (int i = 0; i < bondMatrix.length - 1; i++) {
            for (int j = i + 1; j < bondMatrix.length; j++) {
                int bond = bondMatrix[i][j];
                if (bond == 0) {
                    continue;
                }
                float bondLength =
                        switch (bond) {
                            case 1 -> Elements.singleBondLength(atoms[i].getElement(), atoms[j].getElement()) * r;
                            case 2 -> Elements.doubleBondLength(atoms[i].getElement(), atoms[j].getElement()) * r;
                            case 3 -> Elements.tripleBondLength(atoms[i].getElement(), atoms[j].getElement()) * r;
                            default -> 0.0f;
                        };
                PVector axis = atoms[i].getPosition().sub(atoms[j].getPosition());
                float diff = axis.mag() - bondLength;
                float massTotal = Elements.mass(atoms[i].getElement()) + Elements.mass(atoms[j].getElement());
                atoms[i].applyForce(axis.copy().normalize().mult(-2.0f * diff / 2 * tempurature));// * Elements.mass(atoms[j].getElement()) / massTotal));
                atoms[j].applyForce(axis.normalize().mult(2.0f * diff / 2 * tempurature));// * Elements.mass(atoms[i].getElement()) / massTotal));
                atoms[i].pullLonePairs(tempurature);
                atoms[j].pullLonePairs(tempurature);
            }
        }
    }

    /**
     * Pushes
     *
     * 1. Atoms away from other atoms
     *
     * 2. Atoms away from lone pairs
     *
     * 3. lone pairs from lone pairs
     * @param tempurature how strongly to apply the force
     */
    public void repulse(float tempurature) {
        for (int i = 0; i < bondMatrix.length - 1; i++) {
            for (int j = i + 1; j < bondMatrix.length; j++) {
                PVector axis = atoms[i].getPosition().sub(atoms[j].getPosition());
                if (axis.mag() > 0.001) {
                    float massTotal = Elements.mass(atoms[i].getElement()) + Elements.mass(atoms[j].getElement());
                    atoms[i].applyForce(axis.copy().normalize().mult(4.0f / (float)Math.pow(axis.mag(), 1.5f) * tempurature ));//* Elements.mass(atoms[j].getElement()) / massTotal));
                    atoms[j].applyForce(axis.copy().normalize().mult(-4.0f / (float)Math.pow(axis.mag(), 1.5f) * tempurature ));//* Elements.mass(atoms[i].getElement()) / massTotal));
                } else {
                    float massTotal = Elements.mass(atoms[i].getElement()) + Elements.mass(atoms[j].getElement());
                    atoms[i].applyForce(axis.copy().normalize().mult(1.0f * tempurature * Elements.mass(atoms[j].getElement()) / massTotal));
                    atoms[j].applyForce(axis.copy().normalize().mult(-1.0f * tempurature * Elements.mass(atoms[i].getElement()) / massTotal));
                }
                for (LonePair lp : atoms[i].getLonePairs()) {
                    if (lp == null) { break; }
                    axis = atoms[j].getPosition().sub(lp.getPosition());
                    if (axis.mag() > 0.2) {
                        float massTotal = Elements.mass(atoms[j].getElement()) + LonePair.mass;
                        atoms[j].applyForce(axis.copy().normalize().mult(0.5f / (float)Math.pow(axis.mag(), 4.0f) * tempurature ));//* LonePair.mass / massTotal));
                        lp.applyForce(axis.normalize().mult(-0.5f / (float)Math.pow(axis.mag(), 4.0f) * tempurature ));//* Elements.mass(atoms[j].getElement()) / massTotal));
                    }
                }
                for (LonePair lp : atoms[j].getLonePairs()) {
                    if (lp == null) { break; }
                    axis = atoms[i].getPosition().sub(lp.getPosition());
                    if (axis.mag() > 0.2) {
                        float massTotal = Elements.mass(atoms[i].getElement()) + LonePair.mass;
                        atoms[i].applyForce(axis.copy().normalize().mult(0.5f / (float)Math.pow(axis.mag(), 4.0f) * tempurature ));//* LonePair.mass / massTotal));
                        lp.applyForce(axis.normalize().mult(-0.5f / (float)Math.pow(axis.mag(), 4.0f) * tempurature ));//* Elements.mass(atoms[i].getElement()) / massTotal));
                    }
                }
                for (LonePair lp1 : atoms[i].getLonePairs()) {
                    if (lp1 == null) {
                        break;
                    }
                    for (LonePair lp2 : atoms[j].getLonePairs()) {
                        if (lp2 == null) {
                            break;
                        }
                        axis = lp2.getPosition().sub(lp1.getPosition());
                        if (axis.mag() > 0.2) {
                            lp2.applyForce(axis.copy().normalize().mult(1.5f / axis.mag() * tempurature / 2));
                            lp1.applyForce(axis.copy().normalize().mult(-1.5f / axis.mag() * tempurature / 2));
                        }
                    }
                }
            }
            atoms[i].pushLonePairs(tempurature);
        }
    }

    /**
     * @return position of the central atom
     */
    public PVector getCenterPosition() {
        return centralAtom.getPosition();
    }

    /**
     * Draws the molecule
     * @param sketch main sketch
     * @param r scale factor
     * @param showLonePairs whether to show lone pairs
     */
    public void drawMolecule(PApplet sketch, float r, boolean showLonePairs) {
        for(Atom a : atoms) {
            a.drawAtom(sketch, r, showLonePairs);
        }
    }
}
