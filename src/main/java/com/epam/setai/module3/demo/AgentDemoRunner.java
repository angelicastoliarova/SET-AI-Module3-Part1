package com.epam.setai.module3.demo;

import com.epam.setai.module3.agents.AutoTestExecutorAgent;
import com.epam.setai.module3.agents.AutoTestRepairerAgent;
import com.epam.setai.module3.llm.LlmClient;
import com.epam.setai.module3.tools.AutomatedTestExecutionTool;
import com.epam.setai.module3.tools.FileReadTool;
import com.epam.setai.module3.tools.FileWriteTool;
import com.epam.setai.module3.tools.ProjectStructureTool;
import com.epam.setai.module3.utils.PathManager;

public class AgentDemoRunner {

    public static void main(String[] args) {
        PathManager pathManager = new PathManager();
        LlmClient llmClient = new LlmClient();

        AutomatedTestExecutionTool executionTool =
                new AutomatedTestExecutionTool(pathManager);

        AutoTestExecutorAgent executorAgent =
                new AutoTestExecutorAgent(
                        executionTool,
                        llmClient
                );

        AutoTestRepairerAgent repairerAgent =
                new AutoTestRepairerAgent(
                        new ProjectStructureTool(pathManager),
                        new FileReadTool(pathManager),
                        new FileWriteTool(pathManager),
                        executionTool,
                        llmClient
                );

        String testPattern = "MarkTaskAsCompleteTest";

        var analysis = executorAgent.executeAndAnalyze(testPattern);

        System.out.println("Execution analysis:");
        System.out.println(analysis);

        if (!analysis.successful()) {
            System.out.println();
            System.out.println("Starting repair workflow...");

            var repairResult = repairerAgent.repairAndVerify(
                    analysis,
                    testPattern
            );

            System.out.println();
            System.out.println("Repair result:");
            System.out.println(repairResult);
        } else {
            System.out.println();
            System.out.println("No repair is needed because tests are already green.");
        }
    }
}