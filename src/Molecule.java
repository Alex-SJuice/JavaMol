import processing.core.PVector;

public class Molecule {
    int atomCount;
    int[][] bondMatrix;
    Atom centralAtom;
    Atom[] atoms;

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
                        new Atom(new PVector(0.0f, 0.0f, 0.0f), Element.C),
                        new Atom(new PVector(0.0f, 0.0f, 0.0f), Element.O),
                        new Atom(new PVector(0.0f, 0.0f, 0.0f), Element.O)
                };
                centralAtom = atoms[0];
                break;
        }
    }

    public void updatePositions(float delta) {
        for (Atom a : atoms) {
            a.updatePosition(delta);
        }
    }

    public void applyBonds(float delta, float tempurature) {
        for (int i = 0; i < bondMatrix.length - 1; i++) {
            for (int j = i + 1; j < bondMatrix.length; j++) {
                int bond = bondMatrix[i][j];
                if (bond == 0) {
                    continue;
                }
                float bondLength =
                        switch (bond) {
                            case 1 -> Elements.singleBondLength(atoms[i].getElement(), atoms[j].getElement());
                            case 2 -> Elements.doubleBondLength(atoms[i].getElement(), atoms[j].getElement());
                            case 3 -> Elements.tripleBondLength(atoms[i].getElement(), atoms[j].getElement());
                            default -> 0.0f;
                        };
                float diff = atoms[i].getPosition().copy().sub(atoms[j].getPosition()).mag() - bondLength;
                
            }
        }
    }
}
