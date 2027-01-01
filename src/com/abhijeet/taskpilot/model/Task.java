package com.abhijeet.taskpilot.model;

import java.time.Instant;

public record Task(
        long id,
        String title,
        String priority,
        String status,
        String createdAt
) {
    public static Task create(long id, String title, String priority) {
        return new Task(id, title, normalizePriority(priority), "TODO", Instant.now().toString());
    }

    public Task withUpdates(String newTitle, String newPriority, String newStatus) {
        return new Task(
                id,
                (newTitle != null && !newTitle.isBlank()) ? newTitle.trim() : title,
                (newPriority != null && !newPriority.isBlank()) ? normalizePriority(newPriority) : priority,
                (newStatus != null && !newStatus.isBlank()) ? normalizeStatus(newStatus) : status,
                createdAt
        );
    }

    public static String normalizePriority(String p) {
        if (p == null) return "MEDIUM";
        return switch (p.trim().toUpperCase()) {
            case "HIGH", "MEDIUM", "LOW" -> p.trim().toUpperCase();
            default -> "MEDIUM";
        };
    }

    public static String normalizeStatus(String s) {
        if (s == null) return "TODO";
        return switch (s.trim().toUpperCase()) {
            case "TODO", "IN_PROGRESS", "DONE" -> s.trim().toUpperCase();
            default -> "TODO";
        };
    }
}
