package my.edu.upm.csc4702.ga;

import my.edu.upm.csc4702.math.Vec2;

/**
 * Snapshot of the best individual in one generation.
 * Used for console output (requirement 5) and for the optional animation.
 */
public record GenerationResult(int generation, Chromosome best, Vec2 endEffector, double error, double averageError) {

    @Override
    public String toString() {
        return String.format("Gen %4d | q1=%9.4f deg  q2=%9.4f deg | EE=%s | error=%.6f | avg=%.4f",
                generation, Math.toDegrees(best.q1()), Math.toDegrees(best.q2()),
                endEffector, error, averageError);
    }
}
