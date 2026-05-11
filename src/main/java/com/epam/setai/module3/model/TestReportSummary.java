package com.epam.setai.module3.model;

import java.util.List;

public record TestReportSummary(int total, int passed, int failed, int errors, int skipped, List<TestCaseResult> testCases) {
    public boolean successful() {
        return failed == 0 && errors == 0;
    }
}
