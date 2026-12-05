package my.edu.upm.csc4702.kinematics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import my.edu.upm.csc4702.math.Matrix3;
import my.edu.upm.csc4702.math.Vec2;

/**
 * These tests FAIL until you implement the TODOs in Matrix3 and RobotArm2D.
 * Run with: mvn test
 */
class RobotArm2DTest {

    private static final double EPS = 1e-9;

    @Test
    void identityTimesIdentityIsIdentity() {
        Matrix3 r = Matrix3.identity().multiply(Matrix3.identity());
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(i == j ? 1.0 : 0.0, r.get(i, j), EPS);
            }
        }
    }

    @Test
    void straightArmAlongX() {
        RobotArm2D arm = new RobotArm2D(1.0, 0.8);
        Vec2 ee = arm.endEffectorPosition(0, 0);
        assertEquals(1.8, ee.x(), EPS);
        assertEquals(0.0, ee.y(), EPS);
    }

    @Test
    void straightArmAlongY() {
        RobotArm2D arm = new RobotArm2D(1.0, 0.8);
        Vec2 ee = arm.endEffectorPosition(Math.PI / 2, 0);
        assertEquals(0.0, ee.x(), EPS);
        assertEquals(1.8, ee.y(), EPS);
    }

    @Test
    void elbowBentNinetyDegrees() {
        RobotArm2D arm = new RobotArm2D(1.0, 0.8);
        assertEquals(1.0, arm.joint2Position(0).x(), EPS);
        assertEquals(0.0, arm.joint2Position(0).y(), EPS);
        Vec2 ee = arm.endEffectorPosition(0, Math.PI / 2);
        assertEquals(1.0, ee.x(), EPS);
        assertEquals(0.8, ee.y(), EPS);
    }

    @Test
    void matchesTrigFormula() {
        // x = a1 cos q1 + a2 cos(q1+q2), y = a1 sin q1 + a2 sin(q1+q2)
        double a1 = 1.0, a2 = 0.8, q1 = Math.toRadians(30), q2 = Math.toRadians(45);
        Vec2 ee = new RobotArm2D(a1, a2).endEffectorPosition(q1, q2);
        assertEquals(a1 * Math.cos(q1) + a2 * Math.cos(q1 + q2), ee.x(), EPS);
        assertEquals(a1 * Math.sin(q1) + a2 * Math.sin(q1 + q2), ee.y(), EPS);
    }
}
