package my.edu.upm.csc4702.kinematics;

import my.edu.upm.csc4702.math.Matrix3;
import my.edu.upm.csc4702.math.Vec2;

/**
 * A planar 2-link SCARA arm.
 *
 * <pre>
 *  Frame {0}: base, joint 1 (q1) - fixed at the origin
 *  Frame {1}: at joint 2 (q2), end of link a1
 *  Frame {2}: end-effector, end of link a2
 *
 *  T_0_1 = linkTransform(q1, a1)
 *  T_1_2 = linkTransform(q2, a2)
 *  T_0_2 = T_0_1 * T_1_2
 * </pre>
 *
 * All angles in this class are in <b>radians</b>. Convert from degrees in the UI
 * with {@link Math#toRadians(double)}.
 *
 * Shared by Part A (drawing the pose) and Part B (fitness evaluation in the GA).
 */
public class RobotArm2D {

    private final double a1;
    private final double a2;

    public RobotArm2D(double a1, double a2) {
        if (a1 <= 0 || a2 <= 0) {
            throw new IllegalArgumentException("Link lengths must be positive");
        }
        this.a1 = a1;
        this.a2 = a2;
    }

    public double getA1() {
        return a1;
    }

    public double getA2() {
        return a2;
    }

    /** Maximum reach (arm fully stretched). */
    public double maxReach() {
        return a1 + a2;
    }

    /** Minimum reach (arm fully folded). */
    public double minReach() {
        return Math.abs(a1 - a2);
    }

    /** True if the target lies inside the reachable annulus. */
    public boolean isReachable(Vec2 target) {
        double r = target.length();
        return r <= maxReach() + 1e-9 && r >= minReach() - 1e-9;
    }

    /**
     * Homogeneous transform from frame {i-1} to frame {i} for one revolute
     * joint followed by a link of length {@code a}.
     */
    public static Matrix3 linkTransform(double theta, double a) {
        // TODO (Part A): rotate by theta, then translate a along the new x-axis.
        //   Hint: Matrix3.rotation(theta).multiply(Matrix3.translation(a, 0))
        //   which gives | cos -sin a*cos |
        //               | sin  cos a*sin |
        //               |  0    0    1   |
        throw new UnsupportedOperationException("TODO: RobotArm2D.linkTransform");
    }

    /** T_0_1 : base frame to joint-2 frame. */
    public Matrix3 transformToJoint2(double q1) {
        return linkTransform(q1, a1);
    }

    /** T_0_2 = T_0_1 * T_1_2 : base frame to end-effector frame. */
    public Matrix3 transformToEndEffector(double q1, double q2) {
        // TODO (Part A): chain the two link transforms
        throw new UnsupportedOperationException("TODO: RobotArm2D.transformToEndEffector");
    }

    /** Position of joint 2 (where q2 rotates) in the base frame. */
    public Vec2 joint2Position(double q1) {
        Matrix3 t01 = transformToJoint2(q1);
        return new Vec2(t01.tx(), t01.ty());
    }

    /** Forward kinematics: end-effector position in the base frame. */
    public Vec2 endEffectorPosition(double q1, double q2) {
        Matrix3 t02 = transformToEndEffector(q1, q2);
        return new Vec2(t02.tx(), t02.ty());
    }
}
