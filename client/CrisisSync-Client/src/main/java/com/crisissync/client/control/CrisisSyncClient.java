
package com.crisissync.client.control;

import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import javafx.application.Platform;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

public class CrisisSyncClient extends EnhancedClient {

    public CrisisSyncClient(String host, int port) {
        super(host, port);
    }

    public CompletableFuture<Void> connectAsync() {

        return CompletableFuture.runAsync(() -> {

            try {
                connect();

            } catch (IOException exception) {

                throw new CompletionException(exception);
            }
        });
    }

    public CompletableFuture<Void> disconnectAsync() {

        return CompletableFuture.runAsync(
                this::disconnect
        );
    }

    public CompletableFuture<MessageEnvelope> sendAsync(
            Enum<?> action,
            Serializable payload
    ) {

        return CompletableFuture
                .supplyAsync(() -> {

                    if (!isConnected()) {

                        throw new IllegalStateException(
                                "Client is not connected."
                        );
                    }

                    return sendRequest(action, payload);
                })
                .thenCompose(future -> future);
    }

    public void registerBroadcastListener(
            Enum<?> action,
            Consumer<MessageEnvelope> listener
    ) {

        onPush(action, message -> {

            runOnFxThread(() ->
                    listener.accept(message)
            );
        });
    }

    public void registerDisconnectListener(
            Consumer<String> listener
    ) {

        setOnDisconnected(message -> {

            runOnFxThread(() ->
                    listener.accept(message)
            );
        });
    }

    public boolean isServerConnected() {

        return isConnected();
    }

    private void runOnFxThread(Runnable action) {

        if (Platform.isFxApplicationThread()) {

            action.run();

        } else {

            Platform.runLater(action);
        }
    }
}
