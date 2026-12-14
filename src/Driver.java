import processing.core.PApplet;
import processing.core.PVector;

import java.io.File;
import java.io.IOException;

public class Driver extends PApplet {
    private Molecule molecule;
    private PVector camera_pole;
    private PVector camera_angles;

    @Override
    public void settings() {
        size(500, 500, P3D);
    }

    @Override
    public void setup(){
        try {
            Elements.loadFromFile(new File("yippee.txt"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        camera_pole = new PVector(1.0f, 0.0f, 0.0f);
        camera_angles = new PVector(0.0f, 0.0f, 0.0f);
        molecule = new Molecule(AvailableMolecules.CO2);
        noStroke();
    }

    @Override
    public void draw() {
        molecule.repulse(1.0f/frameRate, frameCount / 100.0f);
        molecule.applyBonds(1.0f/frameRate, frameCount / 100.0f);
        molecule.updatePositions(1.0f/frameRate);
        background(192);
        lights();
        camera(molecule.getCenterPosition().x + 70.0f, molecule.getCenterPosition().y, molecule.getCenterPosition().z,
                0.0f, 0.0f, 0.0f,
                0.0f, 1.0f, 0.0f);
        molecule.drawMolecule(this, 1.0f, 1.0f, true);
    }

    public static void main(String[] args){
        String[] processingArgs = {"JavaMol"};
        Driver mySketch = new Driver();
        PApplet.runSketch(processingArgs, mySketch);
    }

    @Override
    public void mouseDragged() {
        float deltaX = mouseX - pmouseX;
        float deltaY = mouseY - pmouseY;
        camera_angles.x += deltaX;
        camera_angles.y += deltaY;
        //camera_pole.x
    }
}
