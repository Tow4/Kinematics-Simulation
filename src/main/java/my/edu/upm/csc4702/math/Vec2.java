package my.edu.upm.csc4702.math;

/**
 * Simple immutable 2-D point / vector.
 */
public record Vec2(double x, double y) {

    public static final Vec2 ORIGIN = new Vec2(0, 0);

    public double distanceTo(Vec2 other) {
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public double length() {
        return Math.sqrt(x * x + y * y);
    }

    @Override
    public String toString() {
        return String.format("(%.4f, %.4f)", x, y);
    }
}
