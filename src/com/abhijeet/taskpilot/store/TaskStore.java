package com.abhijeet.taskpilot.store;

import com.abhijeet.taskpilot.model.Task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class TaskStore {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    public TaskStore() {
        create("Revise Java Collections & Streams", "HIGH");
        create("Practice 3 SQL JOIN & Subquery problems", "MEDIUM");
        create("Finish Employee Management System JWT tests", "HIGH");
    }

    public List<Task> list(String status, String priority) {
        return tasks.values().stream()
                .filter(t -> status == null || status.isBlank() || t.status().equalsIgnoreCase(status.trim()))
                .filter(t -> priority == null || priority.isBlank() || t.priority().equalsIgnoreCase(priority.trim()))
                .sorted(Comparator.comparingLong(Task::id).reversed())
                .toList();
    }

    public Task create(String title, String priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title is required");
        }
        long id = seq.getAndIncrement();
        Task task = Task.create(id, title.trim(), priority);
        tasks.put(id, task);
        return task;
    }

    public Optional<Task> update(long id, String title, String priority, String status) {
        Task existing = tasks.get(id);
        if (existing == null) return Optional.empty();
        Task updated = existing.withUpdates(title, priority, status);
        tasks.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(long id) {
        return tasks.remove(id) != null;
    }

    public List<Task> all() {
        return new ArrayList<>(tasks.values());
    }
}
