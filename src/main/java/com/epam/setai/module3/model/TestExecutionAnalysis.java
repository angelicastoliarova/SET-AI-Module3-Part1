package com.epam.setai.module3.model;

import java.util.List;

public record TestExecutionAnalysis(boolean successful, String summary, String suspectedRootCause, List<String> recommendedActions, TestReportSummary report, String llmRawOutput) {}
