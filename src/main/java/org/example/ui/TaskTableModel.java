package org.example.ui;

import org.example.model.Task;
import org.example.util.DateFormatter;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {

    private final String[] columns = {"ID", "Título", "Concluída", "Criada em"};
    private List<Task> tasks;

    public TaskTableModel(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        fireTableDataChanged();
    }

    public Task getTaskAt(int row) {
        return tasks.get(row);
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Task task = tasks.get(row);
        return switch (col) {
            case 0 -> task.getId();
            case 1 -> task.getTitle();
            case 2 -> task.isCompleted();
            case 3 -> DateFormatter.format(task.getCreatedAt());
            default -> "";
        };
    }

    @Override
    public Class<?> getColumnClass(int column) {
        if (column == 2) return Boolean.class;
        return String.class;
    }
}