package com.epam.setai.module3.utils;

import com.epam.setai.module3.config.AppConfig;
import java.nio.file.Path;

public class PathManager {
    private final Path projectRoot = Path.of(AppConfig.get("TAF_ROOT_FOLDER", ".")).toAbsolutePath().normalize();

    public Path projectRoot() { return projectRoot; }
    public Path reportDir() { return resolve(AppConfig.get("TEST_REPORT_DIR", "target/surefire-reports")); }
    public Path htmlSnapshotDir() { return resolve(AppConfig.get("HTML_SNAPSHOT_DIR", "target/html-snapshots")); }
    public Path jsonReportDir() { return resolve(AppConfig.get("JSON_REPORT_DIR", "target/json-reports")); }
    public Path junitConsoleJarPath() { return resolve(AppConfig.get("JUNIT_CONSOLE_JAR_PATH", "tools/junit-platform-console-standalone.jar")); }
    public Path testClassesDir() { return resolve(AppConfig.get("TEST_CLASSES_DIR", "target/test-classes")); }
    public Path mainClassesDir() { return resolve(AppConfig.get("MAIN_CLASSES_DIR", "target/classes")); }

    public Path resolve(String relativeOrAbsolutePath) {
        Path path = Path.of(relativeOrAbsolutePath);
        return path.isAbsolute() ? path.normalize() : projectRoot.resolve(path).normalize();
    }
}
