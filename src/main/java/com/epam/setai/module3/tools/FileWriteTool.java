package com.epam.setai.module3.tools;

import com.epam.setai.module3.utils.PathManager;
import java.nio.file.Files;

public class FileWriteTool {
    private final PathManager pathManager;
    private final ToolExecutionErrorHandler errorHandler = new ToolExecutionErrorHandler();

    public FileWriteTool(PathManager pathManager) {
        this.pathManager = pathManager;
    }

    public void writeFile(String relativePath, String content) {
        try {
            var target = pathManager.resolve(relativePath);
            Files.createDirectories(target.getParent());
            Files.writeString(target, content == null ? "" : content);
        } catch (Exception e) {
            throw errorHandler.handle("writeFile", e);
        }
    }
}
