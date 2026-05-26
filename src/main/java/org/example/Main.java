package org.example;

import org.example.repository.TaskRepository;
import org.example.service.TaskService;
import org.example.ui.MainWindow;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskRepository repository = new TaskRepository();
            TaskService service = new TaskService(repository);
            MainWindow window = new MainWindow(service);
            window.setVisible(true);
        });
    }
}