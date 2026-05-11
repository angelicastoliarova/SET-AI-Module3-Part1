package com.epam.setai.module3.tools;

import com.epam.setai.module3.utils.PathManager;
import java.nio.file.Files;
import java.util.List;

public class ProjectStructureTool {
    private final PathManager pathManager;
    private final ToolExecutionErrorHandler errorHandler = new ToolExecutionErrorHandler();

    public ProjectStructureTool(PathManager pathManager) {
        this.pathManager = pathManager;
    }

    public List<String> listJavaSourceFiles() {
        try {
            return Files.walk(pathManager.projectRoot())
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.toString().contains("/target/"))
                    .map(p -> pathManager.projectRoot().relativize(p).toString())
                    .sorted()
                    .toList();
        } catch (Exception e) {
            throw errorHandler.handle("projectStructure", e);
        }
    }
}
