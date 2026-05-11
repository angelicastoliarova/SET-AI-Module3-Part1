package com.epam.setai.module3.llm;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class LlmClientTest {
    @Test
    void shouldReturnMockResponseWhenMockModeEnabled() {
        System.setProperty("MOCK_LLM", "true");
        LlmClient client = new LlmClient();
        assertThat(client.generate("analyze test report")).contains("successful");
    }
}
