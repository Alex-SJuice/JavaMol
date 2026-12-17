package com.JavaMol;

import processing.core.PApplet;
import processing.core.PVector;
import processing.event.MouseEvent;

import java.io.File;
import java.io.IOException;

/**
 * Main driver class
 * @author Alex Park
 */
public class Driver extends PApplet {
    private Molecule molecule;
    private float camera_pole;
    private PVector camera_angles;
    private float time;

    @Override
    public void settings() {
        size(500, 500, P3D);
    }

    @Override
    public void setup(){
        try {
            Elements.loadFromFile(new File("element_data.txt"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        camera_pole = 70.0f;
        camera_angles = new PVector(0.0f, 0.0f);
        molecule = new Molecule(AvailableMolecules.H2O);
	time = 0.0f;
        noStroke();
    }

    @Override
    public void draw() {
        molecule.repulse(min(time, 20.0f));
        molecule.applyBonds(Math.min(time, 20.0f), 1.0f);
        molecule.updatePositions(1.0f/frameRate);
        background(192);
        lights();
        camera(	molecule.getCenterPosition().x + camera_pole * (float)Math.cos(camera_angles.x), 
		molecule.getCenterPosition().y + camera_pole * (float)Math.sin(camera_angles.y), 
		molecule.getCenterPosition().z + camera_pole * (float)Math.sin(camera_angles.x),
                molecule.getCenterPosition().x, molecule.getCenterPosition().y, molecule.getCenterPosition().z,
                0.0f, 1.0f, 0.0f);
        molecule.drawMolecule(this, 1.0f, true);
	time += 1.0f / 20.0f;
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
        camera_angles.x += deltaX / 60.0f;
        camera_angles.y -= deltaY / 60.0f;
        if (camera_angles.y > PI / 2.0f) {
            camera_angles.y = PI / 2.0f;
        }
        if (camera_angles.y < -PI / 2.0f) {
            camera_angles.y = -PI / 2.0f;
        }
    }
	
    @Override
    public void mouseWheel(MouseEvent event) {
        camera_pole += (float)event.getCount();
    }
	
    @Override
    public void keyPressed() {
	if (time != 0.0f ) {
	    switch (key) {
	        case '1':
            	molecule = new Molecule(AvailableMolecules.O2);
            	time = 0.0f;
            	break;
            case '2':
            	molecule = new Molecule(AvailableMolecules.H2O);
            	time = 0.0f;
            	break;
	        case '3':
            	molecule = new Molecule(AvailableMolecules.CO2);
            	time = 0.0f;
            	break;
       	    case '4':
            	molecule = new Molecule(AvailableMolecules.CH4);
            	time = 0.0f;
            	break;
            case '5':
                molecule = new Molecule(AvailableMolecules.CH3OH);
                time = 0.0f;
                break;
	    }	
	}
    }
}
