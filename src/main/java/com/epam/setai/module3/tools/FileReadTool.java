package com.epam.setai.module3.tools;

import com.epam.setai.module3.utils.PathManager;
import java.nio.file.Files;

public class FileReadTool {
    private final PathManager pathManager;
    private final ToolExecutionErrorHandler errorHandler = new ToolExecutionErrorHandler();

    public FileReadTool(PathManager pathManager) {
        this.pathManager = pathManager;
    }

    public String readFile(String relativePath) {
        try {
            return Files.readString(pathManager.resolve(relativePath));
        } catch (Exception e) {
            throw errorHandler.handle("readFile", e);
        }
    }
}
