package com.abhijeet.taskpilot;

import com.abhijeet.taskpilot.model.Task;
import com.abhijeet.taskpilot.store.TaskStore;
import com.abhijeet.taskpilot.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TaskPilotApp {

    private static final TaskStore STORE = new TaskStore();
    private static final Path WEB_ROOT = Path.of("web");

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/health", ex -> sendJson(ex, 200, "{\"status\":\"ok\",\"service\":\"task-pilot-java\"}"));
        server.createContext("/api/tasks", TaskPilotApp::handleTasks);
        server.createContext("/", TaskPilotApp::handleStatic);

        server.setExecutor(null);
        server.start();
        System.out.println("TaskPilot running at http://localhost:" + port);
    }

    private static void handleTasks(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String suffix = path.length() > "/api/tasks".length() ? path.substring("/api/tasks".length()) : "";

        try {
            if (suffix.isEmpty() || "/".equals(suffix)) {
                switch (method) {
                    case "GET" -> {
                        Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
                        List<Task> tasks = STORE.list(q.get("status"), q.get("priority"));
                        sendJson(ex, 200, JsonUtil.toJson(tasks));
                    }
                    case "POST" -> {
                        Map<String, String> body = JsonUtil.parseFlatObject(readBody(ex));
                        Task created = STORE.create(body.get("title"), body.get("priority"));
                        sendJson(ex, 201, JsonUtil.toJson(created));
                    }
                    default -> sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
                }
                return;
            }

            long id = Long.parseLong(suffix.substring(1));
            switch (method) {
                case "PATCH", "PUT" -> {
                    Map<String, String> body = JsonUtil.parseFlatObject(readBody(ex));
                    Optional<Task> updated = STORE.update(id, body.get("title"), body.get("priority"), body.get("status"));
                    if (updated.isPresent()) {
                        sendJson(ex, 200, JsonUtil.toJson(updated.get()));
                    } else {
                        sendJson(ex, 404, "{\"error\":\"Task not found\"}");
                    }
                }
                case "DELETE" -> {
                    if (STORE.delete(id)) {
                        ex.sendResponseHeaders(204, -1);
                        ex.close();
                    } else {
                        sendJson(ex, 404, "{\"error\":\"Task not found\"}");
                    }
                }
                default -> sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
            }
        } catch (NumberFormatException e) {
            sendJson(ex, 400, "{\"error\":\"Invalid task id\"}");
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, "{\"error\":\"" + JsonUtil.escape(e.getMessage()) + "\"}");
        }
    }

    private static void handleStatic(HttpExchange ex) throws IOException {
        String reqPath = ex.getRequestURI().getPath();
        if ("/".equals(reqPath)) reqPath = "/index.html";
        Path target = WEB_ROOT.resolve(reqPath.substring(1)).normalize();
        if (!target.startsWith(WEB_ROOT) || !Files.isRegularFile(target)) {
            sendJson(ex, 404, "{\"error\":\"Not found\"}");
            return;
        }
        byte[] bytes = Files.readAllBytes(target);
        String name = target.toString();
        String ct = name.endsWith(".html") ? "text/html; charset=utf-8"
                : name.endsWith(".css") ? "text/css; charset=utf-8"
                : name.endsWith(".js") ? "application/javascript; charset=utf-8"
                : "application/octet-stream";
        ex.getResponseHeaders().set("Content-Type", ct);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String k = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
