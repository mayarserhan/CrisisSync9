package com.crisissync;

import com.crisissync.client.boundary.Main;
import javafx.application.Application;

/**
 * Plain Java entry point for the executable JAR.
 *
 * <p>Keeping the manifest entry point separate from the JavaFX
 * {@link Application} subclass avoids the Java launcher trying to handle the
 * main class as a special JavaFX application before the application classpath
 * has been initialized.</p>
 */
public final class ClientLauncher {

    private ClientLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
