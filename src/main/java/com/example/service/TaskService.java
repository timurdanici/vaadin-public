package com.example.service;

import com.example.model.Bug;
import com.example.model.Task;
import com.example.model.User;
import com.example.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getTasksForBug(Long bugId) {
        return taskRepository.findByBugId(bugId);
    }

    public Task createTask(String title, Bug bug, User createdBy) {
        Task task = new Task(title, bug/*, createdBy*/);
        return taskRepository.save(task);
    }

    public Task updateTask(Task task) {
        return taskRepository.save(task);
    }

    public void deleteTask(Long taskId) {
        taskRepository.deleteById(taskId);
    }

    public int getCompletedCount(Long bugId) {
        return (int) getTasksForBug(bugId).stream()
                .filter(Task::getCompleted)
                .count();
    }

    public int getTotalCount(Long bugId) {
        return getTasksForBug(bugId).size();
    }

    public double getProgressPercentage(Long bugId) {
        int total = getTotalCount(bugId);
        if (total == 0) return 0;
        int completed = getCompletedCount(bugId);
        return (completed * 100.0) / total;
    }

    public boolean hasIncompleteTasks(Long bugId) {
        if (bugId == null) return false;
        // Возвращает true, если есть хотя бы одна задача, где completed == false
        return getTasksForBug(bugId).stream().anyMatch(task -> !task.getCompleted());
    }

    @Transactional
    public void changeTaskStatus(Long taskId, boolean completed) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow();

        task.setCompleted(completed);
        taskRepository.save(task);
    }

}

