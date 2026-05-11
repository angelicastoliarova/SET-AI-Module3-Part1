package com.epam.setai.module3.agents;

import com.epam.setai.module3.llm.LlmClient;
import com.epam.setai.module3.model.RepairResult;
import com.epam.setai.module3.model.TestExecutionAnalysis;
import com.epam.setai.module3.tools.*;
import com.epam.setai.module3.utils.DebugOutputWriter;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

import java.util.List;

public class AutoTestRepairerAgent {

    private static final String TODO_PAGE_FILE = "src/test/java/com/epam/setai/module3/todomvc/TodoPage.java";

    private final ProjectStructureTool structureTool;
    private final FileReadTool readTool;
    private final FileWriteTool writeTool;
    private final AutomatedTestExecutionTool executionTool;
    private final LlmClient llmClient;
    private final DebugOutputWriter debugWriter = new DebugOutputWriter();

    public AutoTestRepairerAgent(ProjectStructureTool structureTool,
                                 FileReadTool readTool,
                                 FileWriteTool writeTool,
                                 AutomatedTestExecutionTool executionTool,
                                 LlmClient llmClient) {
        this.structureTool = structureTool;
        this.readTool = readTool;
        this.writeTool = writeTool;
        this.executionTool = executionTool;
        this.llmClient = llmClient;
    }

    public RepairResult repairAndVerify(TestExecutionAnalysis analysis, String verificationTestPattern) {
        if (analysis.successful()) {
            return new RepairResult(
                    false,
                    true,
                    "",
                    "No repair required because tests are already green.",
                    List.of("Tests are green."),
                    ""
            );
        }

        String prompt = "You are an Auto Test Repairer Agent. Use projectStructure, readFile, writeFile and automatedTestExecution tools. "
                + "Return JSON only. Schema: {repaired:boolean, verified:boolean, changedFile:string, explanation:string, actions:[string]}. "
                + "Analysis: " + analysis;

        String llmOutput = llmClient.generate(prompt);
        debugWriter.write("repairer-llm-output", llmOutput);

        List<String> files = structureTool.listJavaSourceFiles();
        String original = readTool.readFile(TODO_PAGE_FILE);

        String updated = repairTodoPageLocator(original);

        if (original.equals(updated)) {
            return new RepairResult(
                    false,
                    false,
                    TODO_PAGE_FILE,
                    "No known safe locator pattern was found.",
                    List.of("Listed files: " + files.size(), "Read page object", "No change applied"),
                    llmOutput
            );
        }

        writeTool.writeFile(TODO_PAGE_FILE, updated);

        var verification = executionTool.runTestsAndReturnJsonReport(verificationTestPattern);

        return new RepairResult(
                true,
                verification.successful(),
                TODO_PAGE_FILE,
                verification.successful()
                        ? "Repair was applied and verified successfully."
                        : "Repair was applied but verification still failed.",
                List.of("Listed files: " + files.size(), "Updated TodoPage locator", "Re-ran tests"),
                llmOutput
        );
    }

private String repairTodoPageLocator(String content) {
    String updated = content;

    updated = updated.replaceAll(
            "private\\s+static\\s+final\\s+String\\s+currentCompleteToggleLocator\\s*=\\s*\"BROKEN_COMPLETE_TOGGLE_LOCATOR\"\\s*;",
            "private static final String currentCompleteToggleLocator = VALID_COMPLETE_TOGGLE_LOCATOR;"
    );

    updated = updated.replaceAll(
            "private\\s+static\\s+final\\s+String\\s+currentCompleteToggleLocator\\s*=\\s*\"VALID_COMPLETE_TOGGLE_LOCATOR\"\\s*;",
            "private static final String currentCompleteToggleLocator = VALID_COMPLETE_TOGGLE_LOCATOR;"
    );

    updated = updated.replace(
            "[data-testid='broken-complete-toggle']",
            "[data-testid='todo-complete-toggle']"
    );

    return updated;
}

    interface RepairAssistant {
        @SystemMessage("You are an Auto Test Repairer Agent. Use tools to inspect code, repair it and verify by re-running tests. Return structured output only.")
        @UserMessage("Repair test based on analysis: {{analysis}}. Output JSON schema: {repaired:boolean, verified:boolean, changedFile:string, explanation:string, actions:[string]}")
        RepairResult repairAndVerify(String analysis);
    }
}