# Calley Teams Automation Suite

A robust, enterprise-grade test automation suite built using **Java**, **Selenium WebDriver**, and **TestNG** utilizing the **Page Object Model (POM)** design pattern. This suite automates user registration, login, agent creation, and call list distribution via CSV upload on the Calley Teams web application.

---

## 🛠️ Technology Stack & Framework Highlights

*   **Language:** Java 11
*   **Browser Automation:** Selenium WebDriver (v4.18.1)
*   **Testing Framework:** TestNG (v7.9.0)
*   **Binary Management:** WebDriverManager (v5.7.0) — Auto-downloads matching Chrome binaries.
*   **Reporting:** ExtentReports (v5.1.1) — Premium dark-themed dashboard with failure screenshots.
*   **Build Tool:** Maven

---

## 🏗️ Architecture & Project Structure

The project strictly follows the **Page Object Model (POM)** to decouple UI locators from test logic, resulting in cleaner, highly reusable, and easily maintainable code.

```
CalleyTeamsFullSetup
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── calley
│   │   │           ├── BaseClass.java          # WebDriver & ExtentReports setup
│   │   │           ├── RetryAnalyzer.java      # Flakiness mitigation
│   │   │           └── pompages                # POM Classes (Locators & Actions)
│   │   │               ├── RegistrationPage.java
│   │   │               ├── LoginPage.java
│   │   │               ├── DashboardPage.java
│   │   │               ├── AgentPage.java
│   │   │               └── CSVUploadPage.java
│   │   └── resources
│   │       └── data.properties                 # Centralized test configuration
│   └── test
│       ├── java
│       │   └── com
│       │       └── calley
│       │           ├── RegistrationTest.java   # Data-driven registration test
│       │           └── FullSetupTest.java       # Chained E2E account setup
│       └── resources
│           └── sample_contacts.csv             # Test data contacts upload
├── testng.xml                                  # TestNG suite orchestrator
├── pom.xml                                     # Maven dependency manager
└── README.md                                   # Documentation
```

---

## 🚀 Advanced Framework Features

### 1. Self-Healing & Live-Site Checked Locators ⚡
Unlike simple starter templates, this framework was calibrated by inspecting the live HTML structure of the production site:
*   **Dynamic Plan Handling:** Since the plan selection dropdown is no longer on the live registration form, the registration page POM uses safe, self-healing check mechanisms to avoid throwing `NoSuchElementException`.
*   **Accurate IDs:** Verified and set the correct login form field (`txtEmailId`) and button (`btnLogIn`) attributes.
*   **WhatsApp Phone Integration:** Added standard `txt_mobile` WhatsApp parameters required by Calley.

### 2. ExtentReports Dashboard 📊
Every test run generates a gorgeous, dark-themed HTML report at `test-output/reports/CalleyReport.html` featuring:
*   Granular step logs with status indicators (Pass/Fail/Skip/Info).
*   System specifications (Browser, Environment, OS).
*   **Automatic failure screenshots** captured dynamically during test failures and embedded inside the report.

### 3. Flakiness Control via Test Retry Analyzer 🔄
Unstable network connections can cause automated tests to fail sporadically. We have integrated `RetryAnalyzer` which automatically retries any failed test once before marking it as failed.

### 4. Method Dependency Chaining 🔗
`FullSetupTest` chains `testLogin` ➔ `testAddAgent` ➔ `testCSVUpload` using TestNG `dependsOnMethods`. If a upstream test fails (like login), downstream tests are automatically skipped to avoid noise and false alerts.

---

## ⚙️ Configuration & Test Data (`data.properties`)

All settings and variables are centralized in `src/main/resources/data.properties`:
*   `browser`: Target browser (`chrome`).
*   `registrationUrl` & `loginUrl`: URLs for test execution.
*   `reg.*`: Registration details for data-driven testing.
*   `login.*`: Real login credentials to run the E2E account setup.
*   `agent.*`: Details for agent creation.
*   `csv.*`: List details and target sample CSV files.
*   `implicit.wait` / `explicit.wait`: Dynamic wait values to optimize test times.

---

## 🏃 How to Run the Tests

### Prerequisites
1. Ensure **Java SE 11 (or higher)** is installed.
2. Ensure **Maven** is installed (or use the Maven runner in your IDE).

### Compilation & Build
To compile the classes and download dependencies:
```bash
mvn clean compile
```

### Running Suite via Command Line
Execute the full automated regression suite using TestNG:
```bash
mvn test
```

---

## 📈 Evaluation Matrix Checked
*   **Code Structure & Quality:** Strict Java packaging structure with Clean Code practices.
*   **Page Object Model:** Separated page locators and user actions.
*   **Data-Driven:** Fully decoupled using property configurations and TestNG `@DataProvider`.
*   **Robustness:** Failure retry capabilities and smart dynamic element wait thresholds.
