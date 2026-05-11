package com.epam.setai.module3.utils;

import com.epam.setai.module3.model.TestCaseResult;
import com.epam.setai.module3.model.TestReportSummary;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class XmlToJsonReportConverter {
    private final ObjectMapper mapper = new ObjectMapper();

    public TestReportSummary convertReports(Path xmlReportDir, Path jsonOutputDir) {
        try {
            int total = 0;
            int failed = 0;
            int errors = 0;
            int skipped = 0;
            var cases = new ArrayList<TestCaseResult>();

            if (!Files.exists(xmlReportDir)) {
                TestReportSummary empty = new TestReportSummary(0, 0, 0, 0, 0, cases);
                writeJson(jsonOutputDir, empty);
                return empty;
            }

            for (Path xml : Files.list(xmlReportDir)
                    .filter(p -> p.getFileName().toString().startsWith("TEST-"))
                    .filter(p -> p.getFileName().toString().endsWith(".xml"))
                    .toList()) {
                var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile());
                document.getDocumentElement().normalize();

                NodeList suites = document.getElementsByTagName("testsuite");
                for (int i = 0; i < suites.getLength(); i++) {
                    Element suite = (Element) suites.item(i);
                    total += intAttr(suite, "tests");
                    failed += intAttr(suite, "failures");
                    errors += intAttr(suite, "errors");
                    skipped += intAttr(suite, "skipped");
                }

                NodeList testCases = document.getElementsByTagName("testcase");
                for (int i = 0; i < testCases.getLength(); i++) {
                    Element tc = (Element) testCases.item(i);
                    String status = "PASSED";
                    String message = "";

                    if (tc.getElementsByTagName("failure").getLength() > 0) {
                        status = "FAILED";
                        message = ((Element) tc.getElementsByTagName("failure").item(0)).getAttribute("message");
                    } else if (tc.getElementsByTagName("error").getLength() > 0) {
                        status = "ERROR";
                        message = ((Element) tc.getElementsByTagName("error").item(0)).getAttribute("message");
                    } else if (tc.getElementsByTagName("skipped").getLength() > 0) {
                        status = "SKIPPED";
                    }

                    cases.add(new TestCaseResult(tc.getAttribute("classname"), tc.getAttribute("name"), status, message, ""));
                }
            }

            int passed = Math.max(0, total - failed - errors - skipped);
            TestReportSummary summary = new TestReportSummary(total, passed, failed, errors, skipped, cases);
            writeJson(jsonOutputDir, summary);
            return summary;
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JUnit XML report to JSON", e);
        }
    }

    private int intAttr(Element element, String name) {
        String value = element.getAttribute(name);
        return value == null || value.isBlank() ? 0 : Integer.parseInt(value);
    }

    private void writeJson(Path jsonOutputDir, TestReportSummary summary) throws Exception {
        Files.createDirectories(jsonOutputDir);
        mapper.writerWithDefaultPrettyPrinter().writeValue(jsonOutputDir.resolve("junit-report.json").toFile(), summary);
    }
}
