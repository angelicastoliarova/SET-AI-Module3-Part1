package com.epam.setai.module3.agents;

import com.epam.setai.module3.llm.LlmClient;
import com.epam.setai.module3.tools.*;
import com.epam.setai.module3.utils.PathManager;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class AgentWorkflowTest {
    @Test
    void executorAgentShouldRunTestsAndAnalyzeReport() {
        System.setProperty("MOCK_LLM", "true");
        PathManager pathManager = new PathManager();
        LlmClient llmClient = new LlmClient();
        AutomatedTestExecutionTool executionTool = new AutomatedTestExecutionTool(pathManager);
        AutoTestExecutorAgent executor = new AutoTestExecutorAgent(executionTool, llmClient);

        var analysis = executor.executeAndAnalyze("MarkTaskAsCompleteTest");

        assertThat(analysis.report().total()).isGreaterThanOrEqualTo(1);
        assertThat(analysis.summary()).isNotBlank();
        assertThat(analysis.llmRawOutput()).isNotBlank();
    }

    @Test
    void repairerAgentShouldReturnStructuredResult() {
        System.setProperty("MOCK_LLM", "true");
        PathManager pathManager = new PathManager();
        LlmClient llmClient = new LlmClient();
        AutomatedTestExecutionTool executionTool = new AutomatedTestExecutionTool(pathManager);
        AutoTestExecutorAgent executor = new AutoTestExecutorAgent(executionTool, llmClient);
        var analysis = executor.executeAndAnalyze("MarkTaskAsCompleteTest");

        AutoTestRepairerAgent repairer = new AutoTestRepairerAgent(
                new ProjectStructureTool(pathManager),
                new FileReadTool(pathManager),
                new FileWriteTool(pathManager),
                executionTool,
                llmClient
        );

        var result = repairer.repairAndVerify(analysis, "MarkTaskAsCompleteTest");

        assertThat(result.explanation()).isNotBlank();
        assertThat(result.actions()).isNotEmpty();
    }
}
