package my.edu.upm.csc4702.app;

/**
 * Plain launcher for the JavaFX app.
 *
 * Run THIS class from VS Code / an IDE ("Run Java"). Launching a class that
 * extends Application directly from the classpath causes the error
 * "JavaFX runtime components are missing"; going through a non-JavaFX main
 * avoids that.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        ForwardKinematicsApp.main(args);
    }
}
