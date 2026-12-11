package com.crisissync.server;

import com.crisissync.server.boundary.ServerMonitor;
import javafx.application.Application;

/** Plain Java entry point for the server monitor executable JAR. */
public final class ServerLauncher {

    private ServerLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(ServerMonitor.class, args);
    }
}
