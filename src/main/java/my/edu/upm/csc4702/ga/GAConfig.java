package my.edu.upm.csc4702.ga;

/**
 * GA parameters. Justify the values you choose in the report
 * (population size, crossover rate, mutation rate, number of generations...).
 *
 * The defaults below are only starting points - tune them.
 */
public class GAConfig {

    public enum SelectionType { ROULETTE_WHEEL, TOURNAMENT }

    public enum CrossoverType { SINGLE_POINT, UNIFORM }

    private int populationSize = 100;
    private int maxGenerations = 500;
    private double crossoverRate = 0.8;
    private double mutationRate = 0.1;
    /** Max size of a random perturbation, in radians. */
    private double mutationStep = Math.toRadians(10);
    /** Number of best individuals copied unchanged to the next generation. */
    private int eliteCount = 2;
    private int tournamentSize = 3;
    /** Stop early once the best error is below this. Assignment requires < 0.01. */
    private double targetError = 0.001;
    private SelectionType selectionType = SelectionType.TOURNAMENT;
    private CrossoverType crossoverType = CrossoverType.UNIFORM;
    /** Fixed seed makes runs reproducible for your report. Use null for random. */
    private Long seed = 42L;

    public int getPopulationSize() { return populationSize; }
    public GAConfig populationSize(int v) { populationSize = v; return this; }

    public int getMaxGenerations() { return maxGenerations; }
    public GAConfig maxGenerations(int v) { maxGenerations = v; return this; }

    public double getCrossoverRate() { return crossoverRate; }
    public GAConfig crossoverRate(double v) { crossoverRate = v; return this; }

    public double getMutationRate() { return mutationRate; }
    public GAConfig mutationRate(double v) { mutationRate = v; return this; }

    public double getMutationStep() { return mutationStep; }
    public GAConfig mutationStep(double v) { mutationStep = v; return this; }

    public int getEliteCount() { return eliteCount; }
    public GAConfig eliteCount(int v) { eliteCount = v; return this; }

    public int getTournamentSize() { return tournamentSize; }
    public GAConfig tournamentSize(int v) { tournamentSize = v; return this; }

    public double getTargetError() { return targetError; }
    public GAConfig targetError(double v) { targetError = v; return this; }

    public SelectionType getSelectionType() { return selectionType; }
    public GAConfig selectionType(SelectionType v) { selectionType = v; return this; }

    public CrossoverType getCrossoverType() { return crossoverType; }
    public GAConfig crossoverType(CrossoverType v) { crossoverType = v; return this; }

    public Long getSeed() { return seed; }
    public GAConfig seed(Long v) { seed = v; return this; }

    @Override
    public String toString() {
        return String.format(
                "population=%d, generations=%d, crossover=%.2f (%s), mutation=%.2f (step %.1f deg), "
                        + "selection=%s, elite=%d, tournament=%d, stopError=%.4g, seed=%s",
                populationSize, maxGenerations, crossoverRate, crossoverType, mutationRate,
                Math.toDegrees(mutationStep), selectionType, eliteCount, tournamentSize, targetError, seed);
    }
}
