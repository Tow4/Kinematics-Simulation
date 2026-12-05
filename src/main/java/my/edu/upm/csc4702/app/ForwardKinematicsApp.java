package my.edu.upm.csc4702.app;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import my.edu.upm.csc4702.kinematics.RobotArm2D;
import my.edu.upm.csc4702.math.Matrix3;
import my.edu.upm.csc4702.math.Vec2;

/**
 * Part A - Forward Kinematics GUI.
 *
 * User enters q1, q2 (degrees) and a1, a2. The app:
 *  - "Draw pose"  : draws the arm at (q1, q2) immediately
 *  - "Animate"    : moves the arm from (0, 0) to (q1, q2)
 *  - "Reverse"    : moves the arm back from its current pose to (0, 0)
 * and shows T_0_1, T_1_2, T_0_2 so you can screenshot them for the report.
 *
 * All positions come from {@link RobotArm2D} (your homogeneous transforms).
 */
public class ForwardKinematicsApp extends Application {

    private static final double ANIMATION_SECONDS = 2.0;

    private final TextField q1Field = new TextField("30");
    private final TextField q2Field = new TextField("45");
    private final TextField a1Field = new TextField("1.0");
    private final TextField a2Field = new TextField("0.8");
    private final Label status = new Label();
    private final TextArea matrixArea = new TextArea();
    private final ArmCanvas canvas = new ArmCanvas(700, 600);

    /** Currently displayed joint angles in degrees. */
    private double currentQ1 = 0;
    private double currentQ2 = 0;
    private AnimationTimer timer;

    @Override
    public void start(Stage stage) {
        Button draw = new Button("Draw pose");
        Button animate = new Button("Animate");
        Button reverse = new Button("Reverse");
        Button reset = new Button("Reset");
        draw.setOnAction(e -> onDraw());
        animate.setOnAction(e -> onAnimate());
        reverse.setOnAction(e -> onReverse());
        reset.setOnAction(e -> {
            stopAnimation();
            showPose(0, 0);
        });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("q1 (deg)"), q1Field);
        form.addRow(1, new Label("q2 (deg)"), q2Field);
        form.addRow(2, new Label("a1"), a1Field);
        form.addRow(3, new Label("a2"), a2Field);

        HBox buttons = new HBox(8, draw, animate, reverse, reset);

        matrixArea.setEditable(false);
        matrixArea.setFont(Font.font("Consolas", 12));
        matrixArea.setPrefColumnCount(36);
        matrixArea.setPrefRowCount(22);

        status.setWrapText(true);
        status.setMaxWidth(320);

        VBox side = new VBox(12, new Label("2-D SCARA - Forward Kinematics"), form, buttons, status,
                new Label("Homogeneous transformation matrices"), matrixArea);
        side.setPadding(new Insets(12));
        side.setPrefWidth(360);

        Pane canvasHolder = new Pane(canvas);
        canvas.widthProperty().bind(canvasHolder.widthProperty());
        canvas.heightProperty().bind(canvasHolder.heightProperty());

        BorderPane root = new BorderPane();
        root.setLeft(side);
        root.setCenter(canvasHolder);

        stage.setTitle("CSC4702 Assignment 1 - Part A: Forward Kinematics");
        stage.setScene(new Scene(root, 1100, 650));
        stage.show();

        showPose(0, 0);
    }

    // ---------------------------------------------------------------- actions

    private void onDraw() {
        stopAnimation();
        double[] in = readInputs();
        if (in != null) {
            showPose(in[0], in[1]);
        }
    }

    private void onAnimate() {
        double[] in = readInputs();
        if (in != null) {
            animateTo(0, 0, in[0], in[1]);
        }
    }

    private void onReverse() {
        if (readInputs() != null) {
            animateTo(currentQ1, currentQ2, 0, 0);
        }
    }

    // ---------------------------------------------------------------- helpers

    /** Returns {q1, q2, a1, a2} or null (and shows an error) if invalid. */
    private double[] readInputs() {
        try {
            double q1 = Double.parseDouble(q1Field.getText().trim());
            double q2 = Double.parseDouble(q2Field.getText().trim());
            double a1 = Double.parseDouble(a1Field.getText().trim());
            double a2 = Double.parseDouble(a2Field.getText().trim());
            if (a1 <= 0 || a2 <= 0) {
                status.setText("Link lengths must be positive.");
                return null;
            }
            return new double[]{q1, q2, a1, a2};
        } catch (NumberFormatException ex) {
            status.setText("Please enter valid numbers.");
            return null;
        }
    }

    private RobotArm2D currentArm() {
        double[] in = readInputs();
        return in == null ? null : new RobotArm2D(in[2], in[3]);
    }

    /** Draws the arm at the given angles (degrees) using RobotArm2D. */
    private void showPose(double q1Deg, double q2Deg) {
        RobotArm2D arm = currentArm();
        if (arm == null) {
            return;
        }
        currentQ1 = q1Deg;
        currentQ2 = q2Deg;
        canvas.setReach(arm.maxReach());

        double q1 = Math.toRadians(q1Deg);
        double q2 = Math.toRadians(q2Deg);
        try {
            Vec2 j2 = arm.joint2Position(q1);
            Vec2 ee = arm.endEffectorPosition(q1, q2);
            canvas.setPose(j2, ee);

            Matrix3 t01 = RobotArm2D.linkTransform(q1, arm.getA1());
            Matrix3 t12 = RobotArm2D.linkTransform(q2, arm.getA2());
            Matrix3 t02 = arm.transformToEndEffector(q1, q2);
            matrixArea.setText(String.format(
                    "q1 = %.2f deg, q2 = %.2f deg%n%nT_0_1 =%n%s%nT_1_2 =%n%s%nT_0_2 = T_0_1 * T_1_2 =%n%s%n"
                            + "Joint 2      = %s%nEnd-effector = %s%n",
                    q1Deg, q2Deg, t01, t12, t02, j2, ee));
            status.setText(String.format("q1=%.1f, q2=%.1f  ->  EE %s", q1Deg, q2Deg, ee));
        } catch (UnsupportedOperationException ex) {
            stopAnimation();
            canvas.showMessage("Forward kinematics not implemented yet: " + ex.getMessage());
            status.setText(ex.getMessage() + " - implement it in Matrix3 / RobotArm2D.");
        }
    }

    /** Smoothly interpolates joint angles from (fromQ1, fromQ2) to (toQ1, toQ2). */
    private void animateTo(double fromQ1, double fromQ2, double toQ1, double toQ2) {
        stopAnimation();
        timer = new AnimationTimer() {
            private long startNs = -1;

            @Override
            public void handle(long now) {
                if (startNs < 0) {
                    startNs = now;
                }
                double t = Math.min(1.0, (now - startNs) / 1e9 / ANIMATION_SECONDS);
                double s = t * t * (3 - 2 * t); // ease-in-out
                showPose(fromQ1 + (toQ1 - fromQ1) * s, fromQ2 + (toQ2 - fromQ2) * s);
                if (t >= 1.0) {
                    stop();
                }
            }
        };
        timer.start();
    }

    private void stopAnimation() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
