package my.edu.upm.csc4702.ga;

import java.util.Arrays;
import java.util.Random;

/**
 * One candidate solution: the joint angles [q1, q2] in radians.
 *
 * Chromosome representation (explain this in your report):
 * real-valued encoding, gene[0] = q1, gene[1] = q2, each in [-PI, PI].
 */
public class Chromosome {

    public static final int GENE_COUNT = 2;
    public static final double MIN_ANGLE = -Math.PI;
    public static final double MAX_ANGLE = Math.PI;

    private final double[] genes;
    private double fitness = Double.NaN; // lower is better (distance to target)

    public Chromosome(double q1, double q2) {
        this.genes = new double[]{q1, q2};
    }

    private Chromosome(double[] genes) {
        this.genes = genes.clone();
    }

    /** Random chromosome with angles uniformly distributed in [MIN_ANGLE, MAX_ANGLE]. */
    public static Chromosome random(Random rng) {
        double[] g = new double[GENE_COUNT];
        for (int i = 0; i < GENE_COUNT; i++) {
            g[i] = MIN_ANGLE + rng.nextDouble() * (MAX_ANGLE - MIN_ANGLE);
        }
        return new Chromosome(g);
    }

    public double getGene(int index) {
        return genes[index];
    }

    /** Sets a gene, wrapping it back into [-PI, PI]. Resets cached fitness. */
    public void setGene(int index, double value) {
        genes[index] = wrapAngle(value);
        fitness = Double.NaN;
    }

    public double q1() {
        return genes[0];
    }

    public double q2() {
        return genes[1];
    }

    public double getFitness() {
        return fitness;
    }

    public void setFitness(double fitness) {
        this.fitness = fitness;
    }

    public boolean isEvaluated() {
        return !Double.isNaN(fitness);
    }

    public Chromosome copy() {
        Chromosome c = new Chromosome(genes);
        c.fitness = fitness;
        return c;
    }

    /** Wraps any angle into [-PI, PI]. */
    public static double wrapAngle(double a) {
        double twoPi = 2 * Math.PI;
        a = a % twoPi;
        if (a > Math.PI) a -= twoPi;
        if (a < -Math.PI) a += twoPi;
        return a;
    }

    @Override
    public String toString() {
        return String.format("q1=%8.3f deg, q2=%8.3f deg (fitness=%.6f)",
                Math.toDegrees(genes[0]), Math.toDegrees(genes[1]), fitness);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Chromosome c && Arrays.equals(genes, c.genes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(genes);
    }
}
