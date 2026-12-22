
package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URL;
import com.sun.net.httpserver.HttpServer;

class AppTest {

    @Test
    void testApplicationMessage() {
        assertEquals(
            "Task 3 CI/CD deployment successful! Version: 1.2",
            App.message()
        );
    }

    @Test
    void testHealthEndpoint() throws Exception {

        int port;

        // Find an available port and release it.
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }

        HttpServer server = App.createServer(port);

        try {
            server.start();

            URL url = new URL(
                "http://127.0.0.1:" + port + "/health"
            );

            HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            assertEquals(200, connection.getResponseCode());

            String response = new String(
                connection.getInputStream().readAllBytes()
            );

            assertEquals("OK", response);

            connection.disconnect();

        } finally {
            server.stop(0);
        }
    }
}
