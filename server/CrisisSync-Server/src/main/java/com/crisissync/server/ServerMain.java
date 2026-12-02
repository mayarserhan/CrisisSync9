package com.crisissync.server;

import com.crisissync.server.control.CrisisSyncServer;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;

public class ServerMain {

    public static void main(String[] args)
            throws IOException, InterruptedException {

        int port = args.length > 0
                ? Integer.parseInt(args[0])
                : 5555;

        CrisisSyncServer server = new CrisisSyncServer(port);

        server.listen();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.close();
                System.out.println("Server stopped.");
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }));

        System.out.println("================================");
        System.out.println("CrisisSync Server");
        System.out.println("Listening on port: " + port);
        System.out.println("Waiting for clients...");
        System.out.println("================================");

        new CountDownLatch(1).await();
    }
}
