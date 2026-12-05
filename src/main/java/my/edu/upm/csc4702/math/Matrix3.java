package my.edu.upm.csc4702.math;

/**
 * A 3x3 homogeneous transformation matrix for 2-D (planar) robotics.
 *
 * <pre>
 *     | r11  r12  tx |
 * T = | r21  r22  ty |     upper-left 2x2 = rotation, right column = translation
 *     |  0    0    1 |
 * </pre>
 *
 * Immutable: every operation returns a new matrix.
 * NOTE: the assignment requires you to implement the maths yourself - do not
 * replace this class with a library.
 */
public final class Matrix3 {

    private final double[][] m;

    public Matrix3(double[][] values) {
        if (values.length != 3 || values[0].length != 3 || values[1].length != 3 || values[2].length != 3) {
            throw new IllegalArgumentException("Matrix3 needs a 3x3 array");
        }
        this.m = new double[3][3];
        for (int r = 0; r < 3; r++) {
            System.arraycopy(values[r], 0, this.m[r], 0, 3);
        }
    }

    public static Matrix3 identity() {
        return new Matrix3(new double[][]{
                {1, 0, 0},
                {0, 1, 0},
                {0, 0, 1}
        });
    }

    public double get(int row, int col) {
        return m[row][col];
    }

    /** x component of the translation (column 3, row 1). */
    public double tx() {
        return m[0][2];
    }

    /** y component of the translation (column 3, row 2). */
    public double ty() {
        return m[1][2];
    }

    /**
     * Pure rotation about the z-axis by {@code theta} radians.
     */
    public static Matrix3 rotation(double theta) {
        // TODO (Part A): build the 3x3 rotation matrix
        //   | cos -sin 0 |
        //   | sin  cos 0 |
        //   |  0    0  1 |
        throw new UnsupportedOperationException("TODO: Matrix3.rotation");
    }

    /**
     * Pure translation by (x, y).
     */
    public static Matrix3 translation(double x, double y) {
        // TODO (Part A): build the 3x3 translation matrix
        throw new UnsupportedOperationException("TODO: Matrix3.translation");
    }

    /**
     * Matrix product {@code this * other}.
     * Used to chain frames: T_0_2 = T_0_1.multiply(T_1_2).
     */
    public Matrix3 multiply(Matrix3 other) {
        // TODO (Part A): standard 3x3 matrix multiplication
        //   result[r][c] = sum over k of this[r][k] * other[k][c]
        throw new UnsupportedOperationException("TODO: Matrix3.multiply");
    }

    /**
     * Transforms a point P expressed in the child frame into the parent frame:
     * [x' y' 1]^T = T * [x y 1]^T.
     */
    public Vec2 transform(Vec2 p) {
        // TODO (Part A): multiply this matrix by the homogeneous vector [p.x, p.y, 1]
        throw new UnsupportedOperationException("TODO: Matrix3.transform");
    }

    /** Pretty multi-line string, handy for printing in the report / UI. */
    public String toPrettyString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 3; r++) {
            sb.append(String.format("| %9.4f %9.4f %9.4f |%n", m[r][0], m[r][1], m[r][2]));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return toPrettyString();
    }
}
