import processing.core.PVector;

public class LonePair {
    private PVector position;
    private PVector velocity;
    public static final float mass = 1.0f;
    public static final float radius = 1.0f;

    public LonePair(PVector position) {
        this.position = position;
        this.velocity = new PVector(0.0f,0.0f ,0.0f);
    }

    public void updatePosition(float delta) {
        position.add(velocity.mult(delta));
        velocity.mult(0.9f);
    }
    public void applyForce(PVector force) {
        velocity.add(force.div(LonePair.mass));
    }
    public PVector getPosition() {
        return position.copy();
    }
    public void setPosition(PVector position) {
        this.position = position;
    }
}
