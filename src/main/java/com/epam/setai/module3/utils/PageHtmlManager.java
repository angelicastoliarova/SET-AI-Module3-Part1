package com.epam.setai.module3.utils;

import com.microsoft.playwright.Page;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class PageHtmlManager {
    private final PathManager pathManager;

    public PageHtmlManager(PathManager pathManager) {
        this.pathManager = pathManager;
    }

    public Path captureHtmlSnapshot(String testName, String html) {
        try {
            Files.createDirectories(pathManager.htmlSnapshotDir());
            String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path snapshot = pathManager.htmlSnapshotDir().resolve(safeName + "-" + LocalDateTime.now().toString().replace(":", "-") + ".html");
            Files.writeString(snapshot, html == null ? "" : html);
            return snapshot;
        } catch (Exception e) {
            throw new RuntimeException("Failed to write HTML snapshot", e);
        }
    }

    public Path captureHtmlSnapshot(String testName, Page page) {
        String html = page == null ? "<html><body>No Playwright page available</body></html>" : page.content();
        return captureHtmlSnapshot(testName, html);
    }
}
