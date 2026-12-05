package my.edu.upm.csc4702.ga;

import my.edu.upm.csc4702.kinematics.RobotArm2D;
import my.edu.upm.csc4702.math.Vec2;

/**
 * Fitness = Euclidean distance between the target and the end-effector
 * position computed by YOUR forward kinematics. Lower is better; 0 is perfect.
 */
public class FitnessFunction {

    private final RobotArm2D arm;
    private final Vec2 target;

    public FitnessFunction(RobotArm2D arm, Vec2 target) {
        this.arm = arm;
        this.target = target;
    }

    public RobotArm2D getArm() {
        return arm;
    }

    public Vec2 getTarget() {
        return target;
    }

    /** Computes, caches and returns the fitness of {@code c}. */
    public double evaluate(Chromosome c) {
        // TODO (Part B): use arm.endEffectorPosition(c.q1(), c.q2()) and return
        //   the Euclidean distance to the target. Remember to c.setFitness(...).
        throw new UnsupportedOperationException("TODO: FitnessFunction.evaluate");
    }
}
