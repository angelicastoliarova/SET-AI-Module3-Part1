package com.epam.setai.module3.model;

public record ToolExecutionResult(boolean successful, int exitCode, String stdout, String stderr) {}
