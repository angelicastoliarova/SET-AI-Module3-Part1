package com.epam.setai.module3.model;

import java.util.List;

public record RepairResult(boolean repaired, boolean verified, String changedFile, String explanation, List<String> actions, String llmRawOutput) {}
