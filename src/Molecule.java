import processing.core.PApplet;
import processing.core.PVector;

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
        }
    }

    public void updatePositions(float delta) {
        for (Atom a : atoms) {
            a.updatePosition(delta);
            a.updateLonePairs(delta);
        }
    }

    public void applyBonds(float delta, float tempurature, float r) {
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
                atoms[i].applyForce(axis.copy().normalize().mult(-1.5f * diff / 2 * tempurature * Elements.mass(atoms[j].getElement()) / massTotal));
                atoms[j].applyForce(axis.normalize().mult(1.5f * diff / 2 * tempurature * Elements.mass(atoms[i].getElement()) / massTotal));
                atoms[i].pullLonePairs(tempurature);
                atoms[j].pullLonePairs(tempurature);
            }
        }
    }

    public void repulse(float delta, float tempurature) {
        for (int i = 0; i < bondMatrix.length - 1; i++) {
            for (int j = i + 1; j < bondMatrix.length; j++) {
                PVector axis = atoms[i].getPosition().sub(atoms[j].getPosition());
                if (axis.mag() > 0.001) {
                    float massTotal = Elements.mass(atoms[i].getElement()) + Elements.mass(atoms[j].getElement());
                    atoms[i].applyForce(axis.copy().normalize().mult(1.0f / (float)Math.sqrt(axis.mag()) * tempurature * Elements.mass(atoms[j].getElement()) / massTotal));
                    atoms[j].applyForce(axis.copy().normalize().mult(-1.0f / (float)Math.sqrt(axis.mag()) * tempurature * Elements.mass(atoms[i].getElement()) / massTotal));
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
                        atoms[j].applyForce(axis.copy().normalize().mult(1.3f / (float)Math.sqrt(axis.mag()) * tempurature * LonePair.mass / massTotal));
                        lp.applyForce(axis.normalize().mult(-1.3f / (float)Math.sqrt(axis.mag()) * tempurature * Elements.mass(atoms[j].getElement()) / massTotal));
                    }
                }
                for (LonePair lp : atoms[j].getLonePairs()) {
                    if (lp == null) { break; }
                    axis = atoms[i].getPosition().sub(lp.getPosition());
                    if (axis.mag() > 0.2) {
                        float massTotal = Elements.mass(atoms[i].getElement()) + LonePair.mass;
                        atoms[i].applyForce(axis.copy().normalize().mult(1.3f / (float)Math.sqrt(axis.mag()) * tempurature * LonePair.mass / massTotal));
                        lp.applyForce(axis.normalize().mult(-1.3f / (float)Math.sqrt(axis.mag()) * tempurature * Elements.mass(atoms[i].getElement()) / massTotal));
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
    public Atom[] getAtoms() {
        return atoms;
    }
    public PVector getCenterPosition() {
        return centralAtom.getPosition();
    }

    public void drawMolecule(PApplet sketch, float r, float rodWidth, boolean showLonePairs) {
        for(Atom a : atoms) {
            a.drawAtom(sketch, r, showLonePairs);
        }
    }
}
