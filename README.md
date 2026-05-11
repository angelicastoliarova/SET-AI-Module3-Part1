
# Module 3 Part 1 — Self-Healing Test Execution Workflow

## Overview

This project demonstrates a simple self-healing testing workflow using Java, JUnit 5, Playwright-style page objects, and AI-agent-based analysis.

The workflow includes:
mv
- automated test execution
- JUnit XML report generation
- conversion of XML reports into JSON
- HTML snapshot generation
- test failure analysis
- automatic test repair simulation
- verification re-run after repair

The project contains two agents:

- `AutoTestExecutorAgent`
- `AutoTestRepairerAgent`

---

# Environment

Requirements:

- Java 17+
- Maven 3.8+

Check Java version:

```bash
java -version
````

---

# Build Project

```bash
mvn clean install
```

---

# Run All Tests

```bash
mvn clean test
```

Expected result:

```text
BUILD SUCCESS
```

---

# Generated Artifacts

JUnit JSON report:

```text
target/json-reports/junit-report.json
```

HTML snapshots:

```text
target/html-snapshots/
```

---

# Run Main Workflow Demo

Build fat JAR:

```bash
mvn clean package -DskipTests
```

Run demo:

```bash
java -jar target/module3-part1-self-healing-agents-java-1.0.0-uber.jar
```

---

# How to Simulate Self-Healing Flow

The project already contains an example of a broken locator scenario.

Open:

```text
src/test/java/com/epam/setai/module3/todomvc/TodoPage.java
```

There is a commented line:

```java
//private static final String currentCompleteToggleLocator = "BROKEN_COMPLETE_TOGGLE_LOCATOR";
```

To simulate a broken test:

1. Uncomment this line
2. Comment the valid locator line
3. Run:

```bash
mvn clean -Dtest=MarkTaskAsCompleteTest test
```

Expected result:

```text
BUILD FAILURE
Broken Playwright locator
```

Then run the agent workflow:

```bash
mvn clean package -DskipTests
java -jar target/module3-part1-self-healing-agents-java-1.0.0-uber.jar
```

The repair agent will:

* analyze the failure
* detect broken locator issue
* update the page object
* re-run verification tests

Finally run:

```bash
mvn clean test
```

Expected result:

```text
BUILD SUCCESS
```

---

# Notes

The project supports two LLM modes:

## Mock mode

Used by default:

```env
MOCK_LLM=true
```

No external API key is required.

## Real DIAL mode

To use EPAM DIAL:

```env
MOCK_LLM=false
```

Configure:

```env
API_KEY
API_BASE_URL
API_DEPLOYMENT_NAME
```

in local `.env` file.

`.env` is excluded from Git.

```
```
