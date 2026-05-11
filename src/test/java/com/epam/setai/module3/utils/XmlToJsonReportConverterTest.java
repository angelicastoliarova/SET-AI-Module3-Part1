package com.epam.setai.module3.utils;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class XmlToJsonReportConverterTest {

    @Test
    void shouldConvertJUnitXmlToJsonSummary() throws Exception {
        Path xmlDir = Files.createTempDirectory("xml-report");
        Path jsonDir = Files.createTempDirectory("json-report");

String xml = "<testsuite tests=\"1\" failures=\"0\" errors=\"0\" skipped=\"0\"><testcase classname=\"DemoTest\" name=\"shouldPass\"/></testsuite>";

Files.writeString(xmlDir.resolve("TEST-demo.xml"), xml);

        XmlToJsonReportConverter converter = new XmlToJsonReportConverter();
        var summary = converter.convertReports(xmlDir, jsonDir);

        assertThat(summary.total()).isEqualTo(1);
        assertThat(summary.passed()).isEqualTo(1);
        assertThat(Files.exists(jsonDir.resolve("junit-report.json"))).isTrue();
    }
}