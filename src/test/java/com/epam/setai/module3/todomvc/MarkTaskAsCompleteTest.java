package com.epam.setai.module3.todomvc;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class MarkTaskAsCompleteTest extends BaseTest {
    @Test
    void shouldMarkTaskAsComplete() {
        TodoPage page = new TodoPage();
        page.open();
        page.addTask("Review Module 3 task");
        lastHtml = page.html();
        page.markTaskAsComplete("Review Module 3 task");
        assertThat(page.isTaskCompleted("Review Module 3 task")).isTrue();
    }
}
