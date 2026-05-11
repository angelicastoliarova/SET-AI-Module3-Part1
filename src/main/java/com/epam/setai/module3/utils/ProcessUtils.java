package com.epam.setai.module3.utils;

import com.epam.setai.module3.model.ToolExecutionResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ProcessUtils {
    private ProcessUtils() {}

    public static ToolExecutionResult runJUnitProcess(PathManager pathManager, String testClassPattern) {
        if (Files.exists(pathManager.junitConsoleJarPath())) {
            return runProcess(pathManager.projectRoot(), List.of(
                    "java",
                    "-jar",
                    pathManager.junitConsoleJarPath().toString(),
                    "execute",
                    "--class-path",
                    pathManager.mainClassesDir() + System.getProperty("path.separator") + pathManager.testClassesDir(),
                    "--scan-class-path",
                    pathManager.testClassesDir().toString(),
                    "--reports-dir",
                    pathManager.reportDir().toString()
            ));
        }
        return runProcess(pathManager.projectRoot(), List.of("mvn", "-Dtest=" + testClassPattern, "test"));
    }

    public static ToolExecutionResult buildUberJarUsingMvn(Path projectRoot) {
        return runProcess(projectRoot, List.of("mvn", "clean", "package", "-DskipTests"));
    }

    public static ToolExecutionResult runProcess(Path workingDirectory, List<String> command) {
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(workingDirectory.toFile());
            Process process = builder.start();
            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            int exitCode = process.waitFor();
            return new ToolExecutionResult(exitCode == 0, exitCode, stdout, stderr);
        } catch (IOException e) {
            return new ToolExecutionResult(false, -1, "", "Failed to start process: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ToolExecutionResult(false, -1, "", "Process interrupted: " + e.getMessage());
        }
    }
}
