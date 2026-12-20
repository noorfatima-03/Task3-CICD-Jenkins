
package com.example;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {

    public static String message() {
        return "Task 3 CI/CD deployment successful! Version: 1.0";
    }

    public static String healthStatus() {
        return "OK";
    }

    public static HttpServer createServer(int port) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress("0.0.0.0", port), 0
        );

        server.createContext("/health", exchange -> {
            byte[] response = healthStatus().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders()
                    .set("Content-Type", "text/plain; charset=UTF-8");

            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.createContext("/", exchange -> {
            byte[] response = message().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders()
                    .set("Content-Type", "text/plain; charset=UTF-8");

            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        return server;
    }

    public static void main(String[] args) throws IOException {

        HttpServer server = createServer(8080);
        server.start();

        System.out.println("Application running on port 8080");
    }
}
