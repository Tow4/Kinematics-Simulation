package my.edu.upm.csc4702.app;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import my.edu.upm.csc4702.math.Vec2;

/**
 * Resizable canvas that draws the SCARA arm from three points:
 * base (origin), joint 2 and end-effector, all in world units.
 * Contains no kinematics - positions must come from RobotArm2D.
 * Reusable for the optional GA animation.
 */
public class ArmCanvas extends Canvas {

    private double worldRadius = 2.3; // world units shown from centre to edge
    private double reach = 2.0;       // max reach of the arm (dashed circle)
    private Vec2 joint2;
    private Vec2 endEffector;
    private Vec2 target;
    private String message;

    public ArmCanvas(double width, double height) {
        super(width, height);
        widthProperty().addListener(o -> redraw());
        heightProperty().addListener(o -> redraw());
        redraw();
    }

    @Override
    public boolean isResizable() {
        return true;
    }

    @Override
    public double prefWidth(double h) {
        return getWidth();
    }

    @Override
    public double prefHeight(double w) {
        return getHeight();
    }

    /** Sets the arm's maximum reach; the view is zoomed so it fits with a margin. */
    public void setReach(double reach) {
        this.reach = Math.max(reach, 1e-6);
        this.worldRadius = this.reach * 1.15;
        redraw();
    }

    public void setPose(Vec2 joint2, Vec2 endEffector) {
        this.joint2 = joint2;
        this.endEffector = endEffector;
        this.message = null;
        redraw();
    }

    /** Optional target marker (useful for Part B animation). */
    public void setTarget(Vec2 target) {
        this.target = target;
        redraw();
    }

    public void showMessage(String message) {
        this.message = message;
        this.joint2 = null;
        this.endEffector = null;
        redraw();
    }

    // ---------------------------------------------------------------- drawing

    private double scale() {
        return 0.9 * Math.min(getWidth(), getHeight()) / 2.0 / worldRadius;
    }

    private double sx(double x) {
        return getWidth() / 2.0 + x * scale();
    }

    private double sy(double y) {
        return getHeight() / 2.0 - y * scale(); // screen y grows downward
    }

    private void redraw() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        GraphicsContext g = getGraphicsContext2D();
        g.setFill(Color.web("#fafafa"));
        g.fillRect(0, 0, w, h);

        drawGrid(g, w, h);
        drawWorkspace(g);

        if (target != null) {
            g.setStroke(Color.RED);
            g.setLineWidth(2);
            double tx = sx(target.x()), ty = sy(target.y());
            g.strokeLine(tx - 8, ty - 8, tx + 8, ty + 8);
            g.strokeLine(tx - 8, ty + 8, tx + 8, ty - 8);
        }

        if (joint2 != null && endEffector != null) {
            drawArm(g);
        }

        if (message != null) {
            g.setFill(Color.DARKRED);
            g.setFont(Font.font(14));
            g.fillText(message, 12, 24);
        }
    }

    private void drawGrid(GraphicsContext g, double w, double h) {
        double s = scale();
        if (s <= 0) {
            return;
        }
        double step = niceStep(worldRadius / 4);
        g.setLineWidth(1);
        g.setStroke(Color.web("#e4e4e4"));
        g.setFill(Color.GRAY);
        g.setFont(Font.font(10));
        int n = (int) Math.ceil(Math.max(w, h) / s / step);
        for (int i = -n; i <= n; i++) {
            double x = sx(i * step);
            double y = sy(i * step);
            g.strokeLine(x, 0, x, h);
            g.strokeLine(0, y, w, y);
            if (i != 0) {
                g.fillText(trim(i * step), x + 2, sy(0) + 12);
                g.fillText(trim(i * step), sx(0) + 4, y - 2);
            }
        }
        g.setStroke(Color.web("#999999"));
        g.strokeLine(0, sy(0), w, sy(0));
        g.strokeLine(sx(0), 0, sx(0), h);
        g.fillText("x", w - 12, sy(0) - 4);
        g.fillText("y", sx(0) + 6, 12);
    }

    private void drawWorkspace(GraphicsContext g) {
        // Dashed circle showing the maximum reach a1 + a2
        double r = reach * scale();
        g.setStroke(Color.web("#cfe3ff"));
        g.setLineDashes(6, 6);
        g.strokeOval(sx(0) - r, sy(0) - r, 2 * r, 2 * r);
        g.setLineDashes((double[]) null);
    }

    private void drawArm(GraphicsContext g) {
        double bx = sx(0), by = sy(0);
        double jx = sx(joint2.x()), jy = sy(joint2.y());
        double ex = sx(endEffector.x()), ey = sy(endEffector.y());

        g.setLineWidth(10);
        g.setStroke(Color.web("#3b6fb6"));
        g.strokeLine(bx, by, jx, jy);
        g.setStroke(Color.web("#e08a2c"));
        g.strokeLine(jx, jy, ex, ey);

        g.setFill(Color.web("#333333"));
        g.fillRect(bx - 14, by - 14, 28, 28);          // base
        g.setFill(Color.WHITE);
        g.fillOval(bx - 6, by - 6, 12, 12);            // joint 1
        g.setFill(Color.web("#222222"));
        g.fillOval(jx - 8, jy - 8, 16, 16);            // joint 2
        g.setFill(Color.web("#2ca02c"));
        g.fillOval(ex - 7, ey - 7, 14, 14);            // end-effector

        g.setFill(Color.BLACK);
        g.setFont(Font.font(12));
        g.fillText("J2 " + joint2, jx + 10, jy - 10);
        g.fillText("EE " + endEffector, ex + 10, ey - 10);
    }

    private static double niceStep(double raw) {
        double exp = Math.pow(10, Math.floor(Math.log10(raw)));
        double f = raw / exp;
        double nice = f < 1.5 ? 1 : f < 3.5 ? 2 : f < 7.5 ? 5 : 10;
        return nice * exp;
    }

    private static String trim(double v) {
        return (Math.abs(v - Math.rint(v)) < 1e-9) ? String.valueOf((long) Math.rint(v)) : String.format("%.2f", v);
    }
}
