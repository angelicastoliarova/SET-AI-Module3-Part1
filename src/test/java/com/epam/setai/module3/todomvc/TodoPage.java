package com.epam.setai.module3.todomvc;

import java.util.ArrayList;
import java.util.List;

public class TodoPage {
    private static final String VALID_COMPLETE_TOGGLE_LOCATOR = "[data-testid='todo-complete-toggle']";
    //private static final String currentCompleteToggleLocator = VALID_COMPLETE_TOGGLE_LOCATOR;
    private static final String currentCompleteToggleLocator = VALID_COMPLETE_TOGGLE_LOCATOR;

    private final List<String> todos = new ArrayList<>();
    private final List<String> completed = new ArrayList<>();

    public void open() {
        todos.clear();
        completed.clear();
    }

    public void addTask(String taskName) {
        todos.add(taskName);
    }

    public void markTaskAsComplete(String taskName) {
        if (!VALID_COMPLETE_TOGGLE_LOCATOR.equals(currentCompleteToggleLocator)) {
            throw new IllegalStateException("Broken Playwright locator: " + currentCompleteToggleLocator);
        }
        if (!todos.contains(taskName)) {
            throw new IllegalStateException("Task not found: " + taskName);
        }
        completed.add(taskName);
    }

    public boolean isTaskCompleted(String taskName) {
        return completed.contains(taskName);
    }

    public String html() {
        return "<html><body><input class='new-todo'/><ul class='todo-list'><li data-testid='todo-item'><input data-testid='todo-complete-toggle' class='toggle' type='checkbox'/><label>"
                + (todos.isEmpty() ? "" : todos.get(0))
                + "</label></li></ul></body></html>";
    }
}
