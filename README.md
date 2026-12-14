content = """# AI-Enhanced Selenium Regression Testing Framework

An AI-assisted UI regression automation framework built with **Java 21, Selenium WebDriver, TestNG, Maven, and Page Object Model (POM)** for testing the [SauceDemo](https://www.saucedemo.com/) e-commerce application.

The framework combines conventional Selenium regression testing with Gemini-powered failure analysis. AI diagnostics are designed to support troubleshooting without changing the original test execution results.

## Overview

This project demonstrates how AI can be integrated into a Selenium automation framework in a controlled and maintainable way. TestNG executes UI tests, while a listener captures relevant failure context and forwards sanitized information to an AI analysis layer for diagnostic suggestions.

## Key Features

- Automated UI regression scenarios covering login, inventory, cart, checkout, and session workflows.
- Selenium WebDriver automation using Java and TestNG.
- Page Object Model (POM) for separation of test logic and page interactions.
- TestNG listener integration for failure-context collection.
- Gemini-powered analysis that provides structured diagnostic insights and possible root-cause hypotheses.
- Asynchronous AI analysis to reduce interference with the primary test flow.
- Resilience measures such as timeouts and retry handling for AI requests.
- Redaction of sensitive values before diagnostic context is sent to an external provider.
- AI analysis remains advisory and does not change TestNG pass/fail results.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Selenium WebDriver 4 | Browser UI automation |
| TestNG | Test execution, assertions, and listeners |
| Maven | Dependency and build management |
| Page Object Model | Maintainable automation structure |
| WebDriverManager / Selenium Manager | Browser driver management, as configured |
| Chrome | Browser under test |
| Java HttpClient | HTTP communication with AI service |
| Gemini API | AI-assisted failure analysis |
| Jackson | JSON serialization and parsing |
| Log4j2 | Logging |

## Test Coverage

The suite includes UI scenarios in the following areas:

| Module | Coverage |
|---|---|
| Login | Valid and invalid authentication flows |
| Inventory | Product and inventory interactions |
| Cart | Cart operations and product management |
| Checkout | Checkout workflow |
| Session | Session-related behavior |

### Test Results

The project’s recorded verification run covered **25 UI tests and 6 AI-layer tests**. All **31 tests passed** in approximately **71 seconds** during that run.

Execution results may vary with browser, environment, application availability, and external AI service conditions. AI-layer tests include checks for behaviors such as secret masking, response handling, and resilience/isolation. A live Gemini integration test is also included.

## Architecture

### UI Automation Flow

```text
TestNG Test Classes
        |
        v
Page Objects (POM)
        |
        v
Selenium WebDriver
        |
        v
SauceDemo Application
```

### AI Failure Analysis Flow

```text
TestNG Failure Listener
        |
        v
Collect Failure Context
        |
        v
Redact Sensitive Information
        |
        v
AI Failure Analyzer
        |
        v
AIProvider Interface
        |
        v
Gemini Provider
        |
        v
Structured Diagnostic Insights
```

The AI component is a diagnostic aid. Assertions and TestNG determine the actual test outcome; AI-generated explanations do not mark failed tests as passed, alter assertions, or automatically modify test scripts.

## Prerequisites

- JDK 21
- Apache Maven
- Google Gemini API key (required only for live AI analysis)
- Google Chrome
- IntelliJ IDEA, Eclipse, or another Java IDE (optional)

Verify Java and Maven are installed:

```bash
java -version
mvn -version
```

## Configuration

Set your Gemini API key as an environment variable. Do not hardcode it in source code or commit it to Git.

### Windows Command Prompt

```cmd
setx GEMINI_API_KEY \"your-api-key\"
```

Restart the terminal or IDE after setting the variable.

### macOS / Linux

```bash
export GEMINI_API_KEY=\"your-api-key\"
```

Review the AI provider’s current data-use and retention policies before sending logs or diagnostic context. Avoid transmitting production credentials, personal information, or sensitive application data.

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Dharun45/AI-Enhanced-Selenium-regression-framework.git
cd AI-Enhanced-Selenium-regression-framework
```

### 2. Build the Project

```bash
mvn clean compile
```

### 3. Run Tests

```bash
mvn test
```

If the project configures a specific TestNG suite XML or Maven Surefire profile, use the suite/profile configured in the repository. You can also run test classes from your IDE.

## AI Failure Analysis Workflow

1. A UI test fails during TestNG execution.
2. The listener captures relevant failure information.
3. Sensitive values are sanitized or redacted.
4. The failure analyzer submits the approved context to the configured AI provider.
5. The provider returns structured diagnostic suggestions.
6. The analysis is logged or reported for investigation.
7. The original TestNG result remains unchanged.

AI output should be reviewed and verified by a tester. It is a hypothesis—not proof of the root cause.

## Security and Reliability

- Store API keys in environment variables or approved secret-management mechanisms.
- Redact sensitive data before external AI requests.
- Use bounded request timeouts and controlled retry behavior.
- Keep AI service failures isolated from core UI test outcomes where designed.
- Do not expose secrets in logs, reports, screenshots, or repository history.
- Verify AI-generated recommendations before making code changes.

## Project Goals

- Demonstrate maintainable Selenium regression automation.
- Apply POM and TestNG practices to UI test design.
- Explore AI-assisted failure triage and debugging.
- Preserve deterministic, assertion-driven test outcomes.
- Integrate external AI capabilities with security and resilience considerations.

## Future Enhancements

- Capture and attach failure screenshots and richer diagnostic artifacts.
- Integrate the framework into a CI pipeline.
- Add enhanced test reports and execution trend analysis.
- Expand cross-browser coverage.
- Add further UI scenarios and API-level validations.

## Disclaimer

This is a learning and portfolio project using the SauceDemo test application. AI-generated diagnostic insights may be incomplete or incorrect and should not be treated as definitive root-cause analysis.

## Author

**Dharun M**

[GitHub Repository](https://github.com/Dharun45/AI-Enhanced-Selenium-regression-framework)
"""
path = "/mnt/data/README_AI_Enhanced_Selenium.md"
with open(path, "w", encoding="utf-8") as f:
    f.write(content)
print(path)
