package com.epam.setai.module3.tools;

public class ToolExecutionErrorHandler {
    public RuntimeException handle(String toolName, Exception exception) {
        return new RuntimeException("Tool execution failed: " + toolName + " | " + exception.getMessage(), exception);
    }
}
