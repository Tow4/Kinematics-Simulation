package my.edu.upm.csc4702.ga;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import my.edu.upm.csc4702.kinematics.RobotArm2D;
import my.edu.upm.csc4702.math.Vec2;

/**
 * FAILS until Part A and Part B TODOs are implemented.
 * Checks requirement 6: error < 0.01 on at least three targets.
 */
class GeneticAlgorithmTest {

    @Test
    void reachesThreeTargetsWithinRequiredError() {
        RobotArm2D arm = new RobotArm2D(1.0, 0.8);
        Vec2[] targets = {new Vec2(1.2, 0.6), new Vec2(-0.5, 1.3), new Vec2(0.3, -1.1)};

        for (Vec2 t : targets) {
            GeneticAlgorithm ga = new GeneticAlgorithm(new GAConfig(), new FitnessFunction(arm, t));
            List<GenerationResult> history = ga.run(null);
            double error = history.get(history.size() - 1).error();
            assertTrue(error < 0.01, "Target " + t + " error " + error);
        }
    }
}
