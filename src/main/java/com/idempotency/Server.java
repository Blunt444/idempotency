package com.idempotency;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class Server {

    record Credentials(String username, String password) {
    }

    private static final ObjectMapper mapper = new ObjectMapper();

    private static void send(HttpExchange ex, int status, String message) throws IOException {
        byte[] out = message.getBytes(StandardCharsets.UTF_8);
        try (ex) {
            ex.sendResponseHeaders(status, out.length);
            ex.getResponseBody().write(out);
        }
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/health", ex -> {
            byte[] out = "Ok!".getBytes();
            ex.sendResponseHeaders(200, out.length);
            try (OutputStream s = ex.getResponseBody()) {
                s.write(out);
            }
        });

        server.createContext("/login", ex -> {
            String method = ex.getRequestMethod();
            if (!method.equals("POST")) {
                try (ex) {
                    ex.sendResponseHeaders(405, -1);
                }
                return;
            }

            InputStream is = ex.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            Credentials c;

            try {
                c = mapper.readValue(body, Credentials.class);
            } catch (JsonProcessingException e) {
                send(ex, 400, "bad JSON");
                return;
            }

            if (c == null || c.username() == null || c.username().isBlank() || c.password() == null
                    || c.password().isBlank()) {
                send(ex, 400, "username and password is required");
                return;
            }

            if (!UserStore.validateUsername(c.username())) {
                send(ex, 400, "invalid username");
                return;
            }

            String token = UserStore.login(c.username(), c.password());

            if (token == null || token.isBlank()) {
                send(ex, 409, "failed to get session token");
            } else {
                send(ex, 201, "session token: " + token);
            }
        });

        server.createContext("/register", ex -> {
            String method = ex.getRequestMethod();
            if (!method.equals("POST")) {
                try (ex) {
                    ex.sendResponseHeaders(405, -1);
                }
                return;
            }

            InputStream is = ex.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            Credentials c;
            try {
                c = mapper.readValue(body, Credentials.class);
            } catch (JsonProcessingException e) {
                send(ex, 400, "bad JSON");
                return;
            }

            if (c == null || c.username() == null || c.username().isBlank() || c.password() == null
                    || c.password().isBlank()) {
                send(ex, 400, "username and password are required");
                return;
            }

            if (!UserStore.validateUsername(c.username())) {
                send(ex, 400, "invalid username");
                return;
            }

            boolean registered = UserStore.register(c.username(), c.password());

            if (registered) {
                send(ex, 201, "registered successfully");
            } else {
                send(ex, 409, "username is already taken");
            }
        });

        server.start();
        System.out.println("Server is running on Port:8080");
    }
}
