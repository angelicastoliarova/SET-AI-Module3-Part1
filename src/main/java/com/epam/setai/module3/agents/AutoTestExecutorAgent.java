package com.epam.setai.module3.agents;

import com.epam.setai.module3.llm.LlmClient;
import com.epam.setai.module3.model.TestExecutionAnalysis;
import com.epam.setai.module3.model.TestReportSummary;
import com.epam.setai.module3.tools.AutomatedTestExecutionTool;
import com.epam.setai.module3.utils.DebugOutputWriter;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import java.util.List;

public class AutoTestExecutorAgent {
    private final AutomatedTestExecutionTool testExecutionTool;
    private final LlmClient llmClient;
    private final DebugOutputWriter debugWriter = new DebugOutputWriter();

    public AutoTestExecutorAgent(AutomatedTestExecutionTool testExecutionTool, LlmClient llmClient) {
        this.testExecutionTool = testExecutionTool;
        this.llmClient = llmClient;
    }

    public TestExecutionAnalysis executeAndAnalyze(String testClassPattern) {
        TestReportSummary report = testExecutionTool.runTestsAndReturnJsonReport(testClassPattern);

        String prompt = "You are an Auto Test Executor Agent. Analyze JUnit report and return JSON only. "
                + "Schema: {successful:boolean, summary:string, suspectedRootCause:string, recommendedActions:[string]}. "
                + "Report: successful=" + report.successful()
                + ", total=" + report.total()
                + ", failed=" + report.failed()
                + ", errors=" + report.errors()
                + ", skipped=" + report.skipped()
                + ", testCases=" + report.testCases();

        String llmOutput = llmClient.generate(prompt);
        debugWriter.write("executor-llm-output", llmOutput);

        if (report.successful()) {
            return new TestExecutionAnalysis(
                    true,
                    "All tests passed. No repair is required.",
                    "No failure detected.",
                    List.of("Keep the test suite unchanged."),
                    report,
                    llmOutput
            );
        }

        return new TestExecutionAnalysis(
                false,
                "Some tests failed. Repair analysis is required.",
                inferRootCause(report),
                List.of("Inspect failed test cases.", "Review page objects.", "Run repairer agent."),
                report,
                llmOutput
        );
    }

    private String inferRootCause(TestReportSummary report) {
        return report.testCases().stream()
                .filter(testCase -> !"PASSED".equals(testCase.status()))
                .map(testCase -> {
                    String message = testCase.message() == null ? "" : testCase.message().toLowerCase();
                    if (message.contains("locator") || message.contains("selector")) {
                        return "Likely broken Playwright locator or page object issue.";
                    }
                    if (message.contains("assert") || message.contains("expected")) {
                        return "Likely assertion mismatch or application state issue.";
                    }
                    return "General test failure. More diagnostics are required.";
                })
                .findFirst()
                .orElse("Unable to infer root cause.");
    }

    interface ExecutorAssistant {
        @SystemMessage("You are an Auto Test Executor Agent. You call automated test execution tools and analyze reports. Return structured output only.")
        @UserMessage("Execute and analyze test pattern: {{testClassPattern}}. Output JSON schema: {successful:boolean, summary:string, suspectedRootCause:string, recommendedActions:[string]}")
        TestExecutionAnalysis executeAndAnalyze(String testClassPattern);
    }
}
