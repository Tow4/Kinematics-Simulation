package my.edu.upm.csc4702.ga;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import my.edu.upm.csc4702.math.Vec2;

/**
 * Genetic Algorithm that searches for joint angles (q1, q2) minimising the
 * distance between the end-effector and a target point.
 *
 * The main loop in {@link #run(Consumer)} is provided. Your job (Part B) is to
 * implement the operators: selection, crossover and mutation.
 */
public class GeneticAlgorithm {

    private final GAConfig config;
    private final FitnessFunction fitness;
    private final Random rng;

    public GeneticAlgorithm(GAConfig config, FitnessFunction fitness) {
        this.config = config;
        this.fitness = fitness;
        this.rng = config.getSeed() == null ? new Random() : new Random(config.getSeed());
    }

    /**
     * Runs the GA.
     *
     * @param onGeneration called once per generation with the best individual
     *                     (print it, record it for a chart, feed an animation...)
     * @return list of per-generation results; the last element is the final answer
     */
    public List<GenerationResult> run(Consumer<GenerationResult> onGeneration) {
        List<GenerationResult> history = new ArrayList<>();
        List<Chromosome> population = initialPopulation();

        for (int gen = 0; gen <= config.getMaxGenerations(); gen++) {
            evaluateAll(population);
            population.sort(Comparator.comparingDouble(Chromosome::getFitness));

            GenerationResult result = summarise(gen, population);
            history.add(result);
            if (onGeneration != null) {
                onGeneration.accept(result);
            }

            if (result.error() < config.getTargetError() || gen == config.getMaxGenerations()) {
                break;
            }
            population = nextGeneration(population);
        }
        return history;
    }

    // ------------------------------------------------------------------ loop helpers

    private List<Chromosome> initialPopulation() {
        List<Chromosome> pop = new ArrayList<>(config.getPopulationSize());
        for (int i = 0; i < config.getPopulationSize(); i++) {
            pop.add(Chromosome.random(rng));
        }
        return pop;
    }

    private void evaluateAll(List<Chromosome> population) {
        for (Chromosome c : population) {
            if (!c.isEvaluated()) {
                fitness.evaluate(c);
            }
        }
    }

    private GenerationResult summarise(int gen, List<Chromosome> sortedPopulation) {
        Chromosome best = sortedPopulation.get(0).copy();
        Vec2 ee = fitness.getArm().endEffectorPosition(best.q1(), best.q2());
        double avg = sortedPopulation.stream().mapToDouble(Chromosome::getFitness).average().orElse(Double.NaN);
        return new GenerationResult(gen, best, ee, best.getFitness(), avg);
    }

    /** Builds the next generation: elitism, then selection -> crossover -> mutation. */
    private List<Chromosome> nextGeneration(List<Chromosome> sortedPopulation) {
        List<Chromosome> next = new ArrayList<>(config.getPopulationSize());

        for (int i = 0; i < config.getEliteCount() && i < sortedPopulation.size(); i++) {
            next.add(sortedPopulation.get(i).copy());
        }

        while (next.size() < config.getPopulationSize()) {
            Chromosome parent1 = select(sortedPopulation);
            Chromosome parent2 = select(sortedPopulation);

            Chromosome[] children = (rng.nextDouble() < config.getCrossoverRate())
                    ? crossover(parent1, parent2)
                    : new Chromosome[]{parent1.copy(), parent2.copy()};

            for (Chromosome child : children) {
                mutate(child);
                if (next.size() < config.getPopulationSize()) {
                    next.add(child);
                }
            }
        }
        return next;
    }

    // ------------------------------------------------------------------ operators (TODO)

    private Chromosome select(List<Chromosome> population) {
        return switch (config.getSelectionType()) {
            case TOURNAMENT -> tournamentSelection(population);
            case ROULETTE_WHEEL -> rouletteWheelSelection(population);
        };
    }

    /** Pick {@code tournamentSize} random individuals, return the best (lowest fitness). */
    Chromosome tournamentSelection(List<Chromosome> population) {
        Chromosome best = null;
        for (int i = 0; i < config.getTournamentSize(); i++) {
            Chromosome candidate = population.get(rng.nextInt(population.size()));
            if (best == null || candidate.getFitness() < best.getFitness()) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Fitness-proportionate selection. Because LOWER error is better, convert
     * first, e.g. weight = 1 / (1 + error), then spin the wheel.
     */
    Chromosome rouletteWheelSelection(List<Chromosome> population) {
        double total = 0;
        for (Chromosome c : population) {
            total += 1.0 / (1.0 + c.getFitness());
        }
        double spin = rng.nextDouble() * total;
        for (Chromosome c : population) {
            spin -= 1.0 / (1.0 + c.getFitness());
            if (spin <= 0) {
                return c;
            }
        }
        return population.get(population.size() - 1); // fallback
    }

    private Chromosome[] crossover(Chromosome p1, Chromosome p2) {
        return switch (config.getCrossoverType()) {
            case SINGLE_POINT -> singlePointCrossover(p1, p2);
            case UNIFORM -> uniformCrossover(p1, p2);
        };
    }

    /** With 2 genes the only cut point is between q1 and q2: children swap q2. */
    Chromosome[] singlePointCrossover(Chromosome p1, Chromosome p2) {
        Chromosome child1 = new Chromosome(p1.q1(), p2.q2());
        Chromosome child2 = new Chromosome(p2.q1(), p1.q2());
        return new Chromosome[]{child1, child2};
    }

    /** For each gene, flip a coin to decide which parent each child inherits from. */
    Chromosome[] uniformCrossover(Chromosome p1, Chromosome p2) {
        boolean swapQ1 = rng.nextBoolean();
        boolean swapQ2 = rng.nextBoolean();
        Chromosome child1 = new Chromosome(
                swapQ1 ? p2.q1() : p1.q1(),
                swapQ2 ? p2.q2() : p1.q2());
        Chromosome child2 = new Chromosome(
                swapQ1 ? p1.q1() : p2.q1(),
                swapQ2 ? p1.q2() : p2.q2());
        return new Chromosome[]{child1, child2};
    }

    /**
     * Random perturbation: for each gene, with probability mutationRate, add a
     * random value in [-mutationStep, +mutationStep]. Use child.setGene(...) so
     * the angle is wrapped and the cached fitness is cleared.
     *
     * Tip: shrinking mutationStep as the error gets small helps reach < 0.01.
     */
    void mutate(Chromosome child) {
        for (int i = 0; i < 2; i++) {
            if (rng.nextDouble() < config.getMutationRate()) {
                double delta = (rng.nextDouble() * 2 - 1) * config.getMutationStep();
                child.setGene(i, child.getGene(i) + delta);
            }
        }
    }

    // ------------------------------------------------------------------ accessors

    public GAConfig getConfig() {
        return config;
    }

    Random getRng() {
        return rng;
    }
}
