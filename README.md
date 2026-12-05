# CSC4702 Assignment 1 - Forward and Inverse Kinematics (2-D SCARA)

Java 17 + JavaFX 21, built with Maven. **Due: Friday 1/1/2027** (submit via PutraBlast: source code, report and demo video).

## Project layout

```
src/main/java/my/edu/upm/csc4702/
├── math/
│   ├── Matrix3.java          3x3 homogeneous transform        [TODO Part A]
│   └── Vec2.java             2-D point
├── kinematics/
│   └── RobotArm2D.java       FK via T_0_1 * T_1_2             [TODO Part A]
├── ga/
│   ├── Chromosome.java       genes [q1, q2] in radians
│   ├── FitnessFunction.java  Euclidean distance to target     [TODO Part B]
│   ├── GAConfig.java         GA parameters (tune these!)
│   ├── GenerationResult.java best individual per generation
│   └── GeneticAlgorithm.java main loop done; operators         [TODO Part B]
└── app/
    ├── ForwardKinematicsApp.java  Part A JavaFX GUI (draw / animate / reverse)
    ├── ArmCanvas.java             draws the arm
    ├── Launcher.java              run this from VS Code for the GUI
    └── InverseKinematicsRunner.java  Part B console runner (req. 5 & 6)
src/test/java/...              JUnit tests - they pass once the TODOs are done
docs/uml.puml                  starting UML class diagram (PlantUML)
docs/REPORT_OUTLINE.md         report checklist mapped to the brief
```

Search for `TODO` to find everything you need to implement. The GUI, drawing, animation,
GA main loop, console output and CSV export are already wired up and will start working
as soon as the maths is implemented.

## Running

### VS Code (recommended)
Open the folder, wait for the Java extension to import the Maven project, then use the
**Run and Debug** panel:
- *Part A - Forward Kinematics (JavaFX)*
- *Part B - IK Runner (interactive)*
- *Part B - IK Runner (3 test targets)*

### Command line
Maven isn't on PATH on this machine; the copy downloaded by an earlier Maven wrapper is at
`%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.16\...\bin\mvn.cmd` (or add Maven to PATH).

```
mvn javafx:run                       # Part A GUI
mvn compile exec:java                # Part B interactive
mvn compile exec:java -Dexec.args=test   # Part B, 3 test targets
mvn test                             # check your implementation
```

GA runs are saved to `output/ga_<x>_<y>.csv` (generation, angles, end-effector, best/avg error) -
use them for the convergence chart in the report or to drive an animation.

## Suggested order
1. `Matrix3` -> `RobotArm2D` -> run `mvn test` (the `RobotArm2DTest` tests should pass).
2. Run the GUI, try poses, take screenshots for the report.
3. `FitnessFunction` -> GA operators in `GeneticAlgorithm`.
4. Tune `GAConfig` until `GeneticAlgorithmTest` passes (error < 0.01 for all 3 targets).
5. Optional: animate the per-generation best pose with `ArmCanvas`.
6. Update `docs/uml.puml`, write the report, record the demo.

## Rules reminder
All FK/IK maths must be your own code - no RoboDK / CoppeliaSim / Webots / MATLAB Robotics Toolbox /
ROS MoveIt solvers (zero marks for the affected part).
