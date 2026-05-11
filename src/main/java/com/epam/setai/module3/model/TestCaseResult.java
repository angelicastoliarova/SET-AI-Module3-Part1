package com.epam.setai.module3.model;

public record TestCaseResult(String className, String testName, String status, String message, String htmlSnapshotPath) {}
