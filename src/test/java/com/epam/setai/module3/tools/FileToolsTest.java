package com.epam.setai.module3.tools;

import com.epam.setai.module3.utils.PathManager;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class FileToolsTest {
    @Test
    void shouldListReadAndWriteFiles() {
        PathManager pathManager = new PathManager();
        ProjectStructureTool structureTool = new ProjectStructureTool(pathManager);
        FileReadTool readTool = new FileReadTool(pathManager);
        FileWriteTool writeTool = new FileWriteTool(pathManager);

        assertThat(structureTool.listJavaSourceFiles()).isNotEmpty();

        String target = "target/file-tool-demo.txt";
        writeTool.writeFile(target, "hello");
        assertThat(readTool.readFile(target)).isEqualTo("hello");
    }
}
