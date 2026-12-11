import processing.core.PApplet;

import java.io.File;
import java.io.IOException;

public class Driver extends PApplet {
    private Molecule molecule;

    @Override
    public void settings() {
        size(500, 500, P3D);
    }

    @Override
    public void setup(){
        noStroke();
        molecule = new Molecule(AvailableMolecules.CO2);
        try {
            Elements.loadFromFile(new File("yippee.txt"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void draw() {
        background(192);
        camera();
        molecule.drawMolecule(this, 1.0f, 1.0f, false);
    }

    public static void main(String[] args){
        String[] processingArgs = {"JavaMol"};
        Driver mySketch = new Driver();
        PApplet.runSketch(processingArgs, mySketch);
    }
}
