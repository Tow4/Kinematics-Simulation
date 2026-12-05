package my.edu.upm.csc4702.app;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import my.edu.upm.csc4702.ga.FitnessFunction;
import my.edu.upm.csc4702.ga.GAConfig;
import my.edu.upm.csc4702.ga.GenerationResult;
import my.edu.upm.csc4702.ga.GeneticAlgorithm;
import my.edu.upm.csc4702.kinematics.RobotArm2D;
import my.edu.upm.csc4702.math.Vec2;

/**
 * Part B - requirement 5: input a target (x, y), run the GA, and print the
 * joint angles and end-effector position found in each generation.
 *
 * Usage:
 *   mvn exec:java                       interactive (asks for a1, a2, x, y)
 *   mvn exec:java -Dexec.args="test"    runs the 3 predefined test targets
 *
 * Each run is also saved to output/ga_&lt;x&gt;_&lt;y&gt;.csv - use it to plot the
 * convergence chart for the report, or to feed the optional animation /
 * simulation software.
 */
public class InverseKinematicsRunner {

    /** Required accuracy from the assignment brief. */
    public static final double REQUIRED_ERROR = 0.01;

    private static final double DEFAULT_A1 = 1.0;
    private static final double DEFAULT_A2 = 0.8;

    /** At least three test targets (requirement 6). Change them as you like. */
    private static final Vec2[] TEST_TARGETS = {
            new Vec2(1.2, 0.6),
            new Vec2(-0.5, 1.3),
            new Vec2(0.3, -1.1),
    };

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        GAConfig config = new GAConfig(); // tune parameters here

        if (args.length > 0 && args[0].equalsIgnoreCase("test")) {
            RobotArm2D arm = new RobotArm2D(DEFAULT_A1, DEFAULT_A2);
            for (Vec2 target : TEST_TARGETS) {
                solve(arm, target, config);
            }
            return;
        }

        try (Scanner in = new Scanner(System.in)) {
            double a1 = ask(in, "Link length a1", DEFAULT_A1);
            double a2 = ask(in, "Link length a2", DEFAULT_A2);
            double x = ask(in, "Target x", TEST_TARGETS[0].x());
            double y = ask(in, "Target y", TEST_TARGETS[0].y());
            solve(new RobotArm2D(a1, a2), new Vec2(x, y), config);
        }
    }

    private static void solve(RobotArm2D arm, Vec2 target, GAConfig config) {
        System.out.println("=".repeat(100));
        System.out.printf("Target %s | a1=%.3f a2=%.3f%n", target, arm.getA1(), arm.getA2());
        System.out.println("GA: " + config);
        System.out.println("-".repeat(100));

        if (!arm.isReachable(target)) {
            System.out.printf("Target is NOT reachable (|target| must be in [%.3f, %.3f]). Skipping.%n",
                    arm.minReach(), arm.maxReach());
            return;
        }

        GeneticAlgorithm ga = new GeneticAlgorithm(config, new FitnessFunction(arm, target));
        List<GenerationResult> history;
        try {
            history = ga.run(System.out::println);
        } catch (UnsupportedOperationException e) {
            System.out.println("Not implemented yet: " + e.getMessage());
            return;
        }

        GenerationResult last = history.get(history.size() - 1);
        System.out.println("-".repeat(100));
        System.out.printf("RESULT: q1 = %.4f deg, q2 = %.4f deg%n",
                Math.toDegrees(last.best().q1()), Math.toDegrees(last.best().q2()));
        System.out.printf("        FK end-effector = %s, final error = %.6f  -> %s%n",
                last.endEffector(), last.error(),
                last.error() < REQUIRED_ERROR ? "PASS (< 0.01)" : "FAIL (>= 0.01)");

        saveCsv(target, history);
    }

    private static void saveCsv(Vec2 target, List<GenerationResult> history) {
        Path file = Path.of("output", String.format("ga_%.2f_%.2f.csv", target.x(), target.y()));
        try {
            Files.createDirectories(file.getParent());
            try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file))) {
                w.println("generation,q1_deg,q2_deg,ee_x,ee_y,best_error,avg_error");
                for (GenerationResult r : history) {
                    w.printf("%d,%.6f,%.6f,%.6f,%.6f,%.8f,%.8f%n", r.generation(),
                            Math.toDegrees(r.best().q1()), Math.toDegrees(r.best().q2()),
                            r.endEffector().x(), r.endEffector().y(), r.error(), r.averageError());
                }
            }
            System.out.println("Saved " + file.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Could not save CSV: " + e.getMessage());
        }
    }

    private static double ask(Scanner in, String prompt, double def) {
        while (true) {
            System.out.printf("%s [%s]: ", prompt, def);
            String line = in.hasNextLine() ? in.nextLine().trim() : "";
            if (line.isEmpty()) {
                return def;
            }
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number.");
            }
        }
    }
}
