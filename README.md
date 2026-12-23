# CSC4702 Assignment 1 — Forward and Inverse Kinematics (2-D SCARA)

Java 17 + JavaFX 21 implementation of Forward Kinematics (Part A) and Genetic Algorithm Inverse Kinematics (Part B) for a planar 2-link SCARA robot, built with Maven. All kinematics and optimization mathematics are implemented directly in Java without external robotics libraries.

## Project Structure

```
src/main/java/my/edu/upm/csc4702/
├── math/
│   ├── Matrix3.java                3x3 homogeneous transformation matrix
│   └── Vec2.java                   2-D point/vector record
├── kinematics/
│   └── RobotArm2D.java             2-link SCARA forward kinematics (T_0_1 * T_1_2)
├── ga/
│   ├── Chromosome.java             Real-valued chromosome [q1, q2] in [-pi, pi]
│   ├── FitnessFunction.java        Euclidean distance fitness using RobotArm2D FK
│   ├── GAConfig.java               Genetic Algorithm configuration parameters
│   ├── GenerationResult.java       Per-generation snapshot record
│   └── GeneticAlgorithm.java       GA engine (elitism, selection, crossover, mutation)
└── app/
    ├── ForwardKinematicsApp.java   Part A JavaFX GUI (Draw, Animate, Reverse, Reset)
    ├── ArmCanvas.java              2-D robot arm and workspace renderer
    ├── Launcher.java               IDE entry point wrapper for JavaFX
    └── InverseKinematicsRunner.java Part B console runner and CSV exporter
src/test/java/
├── my/edu/upm/csc4702/kinematics/RobotArm2DTest.java
└── my/edu/upm/csc4702/ga/GeneticAlgorithmTest.java
```

## Prerequisites

- **JDK 17** (or newer)
- **Apache Maven 3.8+**

## Build & Run

From the project root directory:

```bash
# Run all unit tests (FK matrices + 3-target GA verification)
mvn test

# Part A — Launch Forward Kinematics JavaFX GUI
mvn javafx:run

# Part B — Run Inverse Kinematics GA on the 3 test targets
mvn compile exec:java -Dexec.args="test"

# Part B — Run Inverse Kinematics GA interactively for a custom (x, y) target
mvn compile exec:java
```

*(On Windows PowerShell, quote the argument flag: `mvn compile exec:java "-Dexec.args=test"`.)*

Part B also exports per-generation convergence logs to `output/ga_<x>_<y>.csv`.
