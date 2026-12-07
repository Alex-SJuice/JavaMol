import org.joml.Vector3d;

public class Molecule {
    private Vector3d position;
    private Vector3d velocity;

    private final Element element;

    public Molecule(Vector3d position, Element element) {
        this.position = position;
        this.velocity = new Vector3d(0.0);
        this.element = element;
    }

    public void updatePosition(double delta) {
        position = velocity.mul(delta);
    }
    public void applyForce(Vector3d force) {
        velocity.add(force.div(Elements.mass(element)));
    }

    public Vector3d getPosition() {
        return position;
    }
    public Vector3d getVelocity() {
        return velocity;
    }
    public Element element() {
        return element;
    }
}
