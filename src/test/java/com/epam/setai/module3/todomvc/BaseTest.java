package com.epam.setai.module3.todomvc;

import com.epam.setai.module3.utils.PageHtmlManager;
import com.epam.setai.module3.utils.PathManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.TestInfo;

public abstract class BaseTest {
    protected final PathManager pathManager = new PathManager();
    protected final PageHtmlManager pageHtmlManager = new PageHtmlManager(pathManager);
    protected String lastHtml = "<html><body><ul class='todo-list'><li>Review Module 3 task</li></ul></body></html>";

    @AfterEach
    void captureHtmlSnapshot(TestInfo testInfo) {
        pageHtmlManager.captureHtmlSnapshot(testInfo.getDisplayName(), lastHtml);
    }
}
