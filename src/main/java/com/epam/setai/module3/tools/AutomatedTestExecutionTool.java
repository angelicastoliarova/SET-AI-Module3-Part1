package com.epam.setai.module3.tools;

import com.epam.setai.module3.model.TestReportSummary;
import com.epam.setai.module3.model.ToolExecutionResult;
import com.epam.setai.module3.utils.PathManager;
import com.epam.setai.module3.utils.ProcessUtils;
import com.epam.setai.module3.utils.XmlToJsonReportConverter;

public class AutomatedTestExecutionTool {
    private final PathManager pathManager;
    private final XmlToJsonReportConverter converter = new XmlToJsonReportConverter();
    private final ToolExecutionErrorHandler errorHandler = new ToolExecutionErrorHandler();

    public AutomatedTestExecutionTool(PathManager pathManager) {
        this.pathManager = pathManager;
    }

    public TestReportSummary runTestsAndReturnJsonReport(String testClassPattern) {
        try {
            ToolExecutionResult result = ProcessUtils.runJUnitProcess(pathManager, testClassPattern);
            TestReportSummary summary = converter.convertReports(pathManager.reportDir(), pathManager.jsonReportDir());

            if (!result.successful() && summary.total() == 0) {
                throw new RuntimeException("JUnit execution failed before XML report generation. STDERR: " + result.stderr());
            }
            return summary;
        } catch (Exception e) {
            throw errorHandler.handle("automatedTestExecution", e);
        }
    }

    public ToolExecutionResult buildUpdatedUberJar() {
        try {
            return ProcessUtils.buildUberJarUsingMvn(pathManager.projectRoot());
        } catch (Exception e) {
            throw errorHandler.handle("buildUberJarUsingMvn", e);
        }
    }
}
