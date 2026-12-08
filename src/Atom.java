import processing.core.PVector;

public class Atom {
    private PVector position;
    private PVector velocity;

    private final Element element;

    public Atom(PVector position, Element element) {
        this.position = position;
        this.velocity = new PVector(0.0f,0.0f ,0.0f);
        this.element = element;
    }

    public void updatePosition(float delta) {
        position.add(velocity.mult(delta));
    }
    public void applyForce(PVector force) {
        velocity.add(force.div(Elements.mass(element)));
    }
    public boolean isColliding(Atom other) {
        PVector otherPosition = other.getPosition();
        return otherPosition.sub(position).mag() < Elements.radius(other.getElement()) + Elements.radius(element);
    }

    public PVector getPosition() {
        return position;
    }
    public PVector getVelocity() {
        return velocity;
    }
    public Element getElement() {
        return element;
    }
}
