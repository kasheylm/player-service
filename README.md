# Player Controller API Test Automation Suite

This repository contains an automated test suite for the Player Controller API. The suite is built using Java, Maven, TestNG, and REST Assured, with Allure for detailed reporting.

## Overview

The project is designed to test the functionality of a Player Management API. It covers various aspects of the API, including player creation, retrieval, updates, and deletion, while also testing authorization rules, validation, and end-to-end scenarios.

## Features

*   **Test Framework**: [TestNG](https://testng.org/doc/) is used for managing test cases, suites, and assertions.
*   **API Automation**: [REST Assured](http://rest-assured.io/) is used for simplifying the testing of RESTful services.
*   **Reporting**: [Allure Framework](https://qameta.io/allure-report/) provides clear and detailed test execution reports.
*   **Build & Dependency Management**: [Apache Maven](https://maven.apache.org/) handles the project build and dependencies.
*   **Parallel Execution**: Configured to run tests in parallel to reduce execution time.
*   **Structured Design**: The project follows a structured design pattern, separating API clients, data objects (DTOs), and test cases for better maintainability.

---

## Prerequisites

Before you begin, ensure you have the following installed on your system:
*   **Java Development Kit (JDK)**: Version 21 or higher.
*   **Apache Maven**: Version 3.8 or higher.

---

## Project Structure

The project is organized into the following key directories:

```
player-api-tests/
├── pom.xml                   # Maven Project Object Model file
├── allure-results/           # Directory for raw Allure test results
├── src/
│   ├── test/
│   │   ├── java/
│   │   │   └── com/qa/tests/
│   │   │       ├── BaseTest.java              # Base class for test setup
│   │   │       ├── PlayerControllerTest.java  # Main test class with all test cases
│   │   │       ├── clients/
│   │   │       │   └── PlayerClient.java      # REST Assured client for API interactions
│   │   │       ├── dto/
│   │   │       │   └── Player.java            # POJO representing the player data
│   │   │       └── utils/
│   │   │           ├── ConfigManager.java     # Utility to read configuration properties
│   │   │           └── TestDataGenerator.java # Utility for generating test data
│   │   └── resources/
│   │       ├── config.properties      # Configuration for the application URL
│   │       ├── allure.properties      # Allure report configuration
│   │       ├── logback-test.xml       # Logger configuration
│   │       └── testng.xml             # TestNG suite definition
```

---

## Configuration

The base URL for the API is configured in the `src/test/resources/config.properties` file. You can modify this file to point the tests to a different environment.

**`src/test/resources/config.properties`**:
```properties
app.url=http://3.68.165.45
```

---

## How to Run Tests

You can execute the entire test suite from the command line using Maven.

1.  Open your terminal or command prompt.
2.  Navigate to the root directory of the project.
3.  Run the following Maven command:

    ```bash
    mvn clean test
    ```

This command will compile the project, download dependencies, and run the tests as defined in the `src/test/resources/testng.xml` file.

### Running Tests in Parallel

This project is pre-configured to run tests in parallel to speed up execution. The parallel configuration is defined in the `testng.xml` file, which runs test **methods** across **3 threads**.

**`src/test/resources/testng.xml`**:
```xml
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">
<suite name="PlayerControllerSuite" parallel="methods" thread-count="3">
    <test name="PlayerAPI Tests">
        <classes>
            <class name="com.qa.tests.PlayerControllerTest"/>
        </classes>
    </test>
</suite>
```

You can adjust the `parallel` mode and `thread-count` attributes in this file to change the parallel execution strategy.

---

## Allure Reporting

This project uses the Allure Framework to generate comprehensive and interactive test reports.

### Generating the Report

After running the tests, the results will be saved in the `allure-results` directory. To generate the HTML report, run the following command:

```bash
mvn allure:report```

This will generate the report in the `target/site/allure-maven-plugin` directory.

### Viewing the Report

To generate the report and open it in your default web browser automatically, use the `allure:serve` command:

```bash
mvn allure:serve
```

This will create a temporary web server to display the report. You can stop the server by pressing `Ctrl+C` in the terminal.

The Allure report provides a detailed overview of the test execution, including:
*   Categorization of tests by Epic, Feature, and Story.
*   Execution steps for each test.
*   Attached API request and response details.
*   Graphs and timelines for analysis.