package com.epam.setai.module3.utils;

import com.epam.setai.module3.config.AppConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class DebugOutputWriter {
    private final boolean enabled = AppConfig.getBoolean("WRITE_LLM_OUTPUTS", true);
    private final Path outputDir = Path.of(AppConfig.get("LLM_OUTPUT_DIR", "debug-output/llm"));

    public void write(String stage, String content) {
        if (!enabled) return;
        try {
            Files.createDirectories(outputDir);
            String fileName = LocalDateTime.now().toString().replace(":", "-") + "-" + stage + ".txt";
            Files.writeString(outputDir.resolve(fileName), content == null ? "" : content);
        } catch (Exception ignored) {
        }
    }
}
