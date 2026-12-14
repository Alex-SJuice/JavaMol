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
            lonePairs[i] = new LonePair(position);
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
    public void pullLonePairs() {
        for (LonePair a : lonePairs) {
             a.setPosition(a.getPosition().sub(position).normalize().mult(LonePair.radius + Elements.radius(element)));
        }
    }
    public void pushLonePairs(float tempurature) {
        if (lonePairs.length == 0) { return; }
        for (int i = 0; i < lonePairs.length-1; i++) {
            for (int j = i + 1; j < lonePairs.length; j++) {
                PVector axis = lonePairs[i].getPosition().sub(lonePairs[j].getPosition());
                if (axis.mag() > 0.2) {
                    lonePairs[i].applyForce(axis.copy().normalize().mult(1.0f / axis.mag() / axis.mag() * tempurature / 2));
                    lonePairs[j].applyForce(axis.normalize().mult(-1.0f / axis.mag() / axis.mag() * tempurature / 2));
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
            sketch.fill(PApplet.unhex("a2eff5"));
            for (LonePair lp : lonePairs) {
                PVector p = lp.getPosition();
                sketch.pushMatrix();
                sketch.translate(p.x, p.y, p.z);
                sketch.sphere(0.5f * r);
                sketch.popMatrix();
            }
        }
    }
}
