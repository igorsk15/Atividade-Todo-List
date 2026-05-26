package org.example.service;

import org.example.model.Task;
import org.example.repository.TaskRepository;

import java.util.List;
import java.util.stream.Collectors;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task addTask(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio");
        }
        return repository.insert(title.trim());
    }

    public void removeTask(int id) {
        repository.delete(id);
    }

    public void updateTask(int id, String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio");
        }
        repository.updateTitle(id, newTitle.trim());
    }

    public void completeTask(int id, boolean completed) {
        repository.updateCompleted(id, completed);
    }

    public List<Task> listTasks() {
        return repository.findAll();
    }

    public List<Task> filterTasks(FilterType filter) {
        List<Task> all = repository.findAll();
        return switch (filter) {
            case ALL -> all;
            case PENDING -> all.stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
            case COMPLETED -> all.stream().filter(Task::isCompleted).collect(Collectors.toList());
        };
    }

    public enum FilterType {
        ALL, PENDING, COMPLETED
    }
}