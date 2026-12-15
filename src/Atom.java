import processing.core.PApplet;
import processing.core.PVector;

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

    public void updatePosition(float delta) {
        position.add(velocity.copy().mult(delta));
        velocity.mult(0.9f);
    }
    public void updateLonePairs(float delta) {
        for (int i = 0; i < lonePairs.length; i++) {
            lonePairs[i].updatePosition(delta);
        }
    }
    public void pullLonePairs(float tempurature) {
        for (LonePair a : lonePairs) {
            PVector axis = a.getPosition().sub(position);
            if (axis.mag() > 0.2) {
                a.applyForce(axis.copy().normalize().mult(-0.5f * (float)Math.pow(axis.mag(), 0.5) * tempurature / 2));
                applyForce(axis.copy().normalize().mult(0.5f * (float)Math.pow(axis.mag(), 0.5) * tempurature / 2));
            }
        }
    }
    public void pushLonePairs(float tempurature) {
        if (lonePairs.length == 0) { return; }
        for (int i = 0; i < lonePairs.length-1; i++) {
            for (int j = i + 1; j < lonePairs.length; j++) {
                PVector axis = lonePairs[i].getPosition().sub(lonePairs[j].getPosition());
                if (axis.mag() > 0.2) {
                    lonePairs[i].applyForce(axis.copy().normalize().mult(10.0f / axis.mag() * tempurature / 2));
                    lonePairs[j].applyForce(axis.copy().normalize().mult(-10.0f / axis.mag() * tempurature / 2));
                } else {
                    lonePairs[i].applyForce(axis.copy().normalize().mult(100.0f * tempurature / 2));
                    lonePairs[j].applyForce(axis.copy().normalize().mult(-100.0f * tempurature / 2));
                }
            }
        }
    }

    public void applyForce(PVector force) {
        velocity.add(force.div(Elements.mass(element)));
    }
    public boolean isColliding(Atom other) {
        return other.getPosition().copy().sub(position).mag() < Elements.radius(other.getElement()) + Elements.radius(element);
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
                System.out.println(p);
                sketch.pushMatrix();
                sketch.translate(p.x, p.y, p.z);
                sketch.sphere(LonePair.radius * r);
                sketch.popMatrix();
            }
        }
    }
}
