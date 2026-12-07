AI-Enhanced Selenium Regression Testing Framework
An AI-enhanced UI regression automation framework built with Java 21, Selenium WebDriver, TestNG, Maven, and Page Object Model (POM) to test the SauceDemo e-commerce application. The framework integrates Gemini-powered failure analysis while keeping AI analysis isolated from test execution and test results.
Key Features
- Automated UI regression coverage for login, inventory, cart, checkout, and session workflows.
- Selenium WebDriver automation using Java and TestNG.
- Page Object Model for maintainable page and test code.
- TestNG listeners for collecting and handling test failure context.
- Gemini-powered failure analysis with structured insights and root-cause hypotheses.
- Asynchronous AI analysis to avoid blocking the test execution flow.
- Retry handling and resilience to AI service failures.
- Credential and secret redaction before sending failure context to the AI provider.
- AI analysis does not determine or alter TestNG pass/fail outcomes.
Technology Stack
flowchart TD
        A["Java 21"] --> B["Maven"]
        B --> C["TestNG"]
        C --> D["Page Object Model (POM)"]
        D --> E["Selenium WebDriver 4"]
        E --> F["WebDriverManager"]
        F --> G["ChromeDriver"]
        G --> H["Chrome Browser / Application"]

        C -. "on test failure" .-> I["AI Failure Analysis"]
        I --> J["Java HttpClient"]
        J --> K["Gemini API"]
        K --> L["Jackson"]
        I --> M["Log4j2"]
Test Coverage
The framework includes UI scenarios across the following areas:
Area	Coverage
Login	Valid and invalid authentication workflows
Inventory	Product and inventory workflows
Cart	Cart interaction and product management
Checkout	Checkout workflow
Session	Session-related behavior


The project reports 25 UI test cases and 6 AI-layer tests. In the reported verification run, all 31 tests passed in approximately 71 seconds. Results may vary depending on environment and application availability.

AI-layer tests validate aspects such as secret masking, response handling, and isolation/resilience when AI services fail. The project also includes a live Gemini API integration test.
Architecture Overview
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

TestNG Listener
        |
        v
Sanitized Failure Context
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
Structured Failure Insights
AI analysis runs independently of the core test outcome. It provides diagnostic insights; it does not silently modify locators, mark failed tests as passed, or replace assertion-based validation.
Prerequisites
- JDK 21
- Maven
- Google Gemini API key (only needed for live AI analysis)
- Chrome browser
- IntelliJ IDEA or another Java IDE (optional)
Configuration
Configure your Gemini API key as an environment variable rather than hardcoding it in source code.

Windows (Command Prompt):
setx GEMINI_API_KEY "your-api-key"
Restart your terminal or IDE after setting the variable.

Do not commit API keys, credentials, or sensitive test data to version control. Review the Gemini API provider's current data-use and retention terms before sending any diagnostic information.
Build and Run
Clone the repository and open its root directory:
git clone <your-repository-url>
cd <repository-folder>
Run the Maven test suite:
mvn clean test
If your project uses a TestNG suite XML file, run it using the configured Maven/TestNG setup or from your IDE.
Confirm the project's actual Maven Surefire and TestNG suite configuration before relying on a specific command for suite selection.

Example AI Failure Analysis Flow
1. A TestNG test fails.
2. A listener collects relevant failure details.
3. Sensitive values are redacted from the context.
4. The sanitized context is passed to the failure analyzer.
5. The configured AI provider returns structured diagnostic insights.
6. The insights are recorded for investigation while the original TestNG result remains unchanged.
Security and Reliability
- API credentials are read from environment configuration.
- Sensitive values are redacted before AI analysis.
- AI requests should use bounded timeouts and retry behavior.
- AI service outages should not fail otherwise independent test execution.
- AI-generated explanations are hypotheses and must be verified by a tester.
- Never send production credentials, personal data, or unreviewed logs to an external AI service.
Project Goals
- Demonstrate practical Selenium regression automation.
- Improve failure triage with AI-assisted diagnostics.
- Keep test execution deterministic and independent of AI availability.
- Apply maintainable automation design using POM and TestNG.
- Explore safe integration of AI into a traditional QA workflow.
Future Enhancements
- Failure screenshots and richer diagnostic attachments.
- CI pipeline integration.
- Improved test reports and trend analysis.
- Additional cross-browser coverage.
- More test scenarios and API-level validation.
Disclaimer
This is a learning and portfolio project using the SauceDemo test application. AI-generated failure insights are advisory and are not guaranteed to identify the true root cause.
Author
Dharun M
QA Automation
