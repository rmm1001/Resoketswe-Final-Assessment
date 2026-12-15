# User Registration and Admin Verification Automation

## Project Description

This project automates the user registration and administrator approval process using Java, Selenium WebDriver, Cucumber and JUnit Platform.

The automation verifies that a newly registered user can successfully register, receive administrator approval, be promoted from User to Admin, and log in with the updated permissions.

The project uses Maven for build and test execution, Masterthought Cucumber Reporting for HTML reporting, and GitHub Actions for continuous integration.

## Technologies Used

- Java 21
- Selenium WebDriver
- Cucumber
- JUnit Platform and JUnit Jupiter
- Maven
- Masterthought Cucumber Reporting
- IntelliJ IDEA
- Git and GitHub
- GitHub Actions
- Google Chrome

## Application Under Test

[Ndosi Test Automation](https://ndosisimplifiedautomation.vercel.app/)

## Automated Test Scenario

The automation covers the following steps:

1. Open the Ndosi Test Automation application.
2. Register a new user using unique registration details.
3. Select the group **Do Not Use (2026)**.
4. Verify the registration confirmation message.
5. Log in using the administrator account.
6. Open the Admin Panel and access user management.
7. Locate and approve the newly registered user.
8. Change the user's role from User to Admin.
9. Verify that the role update is successful.
10. Log out of the administrator account.
11. Log in using the newly registered user's credentials.
12. Verify that the Admin Panel is accessible to the new Admin user.

## Project Structure

```text
Resoketswe-Final-Assessment/
│
├── src/
│   └── test/
│       ├── java/
│       │   ├── pages/
│       │   │   ├── Registration.java
│       │   │   ├── Login.java
│       │   │   └── Admin.java
│       │   │
│       │   ├── steps/
│       │   │   └── Steps.java
│       │   │
│       │   ├── testRunner/
│       │   │   └── TestRunner.java
│       │   │
│       │   └── utils/
│       │       ├── DriverFactory.java
│       │       └── TestPause.java
│       │
│       └── resources/
│           └── UserRegistrationAdminApproval.feature
│
├── reports/
│   ├── cucumber-report.json
│   └── cucumber-html-report/
│       └── cucumber-html-reports/
│           ├── overview-features.html
│           ├── overview-steps.html
│           ├── overview-tags.html
│           └── overview-failures.html
│
├── screenshots/
│
├── .github/
│   └── workflows/
│       └── GitHub Actions workflow file
│
├── pom.xml
└── README.md
```

## How to Run the Tests Locally

### Prerequisites

Ensure the following are installed:

- Java 21
- Maven
- Google Chrome
- IntelliJ IDEA or another Java IDE

### Execute the Tests

Open a terminal in the project directory and run:

```bash
mvn clean verify
```

This command:

1. Cleans the previous build.
2. Executes the automated tests.
3. Generates the Cucumber JSON report.
4. Generates the HTML report using Masterthought Cucumber Reporting.

## Test Reports

Test reports are generated in the `reports/` directory.

### Cucumber JSON Report

```text
reports/cucumber-report.json
```

### Cucumber HTML Report

```text
reports/cucumber-html-report/cucumber-html-reports/
```

To open the main HTML report in PowerShell:

```powershell
Start-Process ".\reports\cucumber-html-report\cucumber-html-reports\overview-features.html"
```

The HTML report provides an overview of executed features, steps, tags and failures.

GitHub Actions also uploads available test reports as workflow artifacts after execution.

## Screenshots

Screenshots captured during automated test execution are saved in the `screenshots/` directory.

These screenshots provide visual evidence of the test execution.

## CI/CD Pipeline – GitHub Actions

The project uses GitHub Actions to automate test execution.

The pipeline is configured to:

- Run automatically whenever code is pushed to GitHub.
- Execute scheduled tests daily at **00:00 South African time (SAST)**.
- Support manual execution through GitHub Actions.
- Set up Java 21 and Google Chrome in the GitHub runner.
- Execute the tests using `mvn clean verify`.
- Run Chrome in headless mode.
- Upload available reports and screenshots as workflow artifacts.

### Administrator Credentials

Administrator credentials are securely stored using GitHub repository secrets:

- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

Sensitive credentials are not stored directly in the source code.

## Repository

[GitHub – Resoketswe Final Assessment](https://github.com/rmm1001/Resoketswe-Final-Assessment)

## Author

**Resoketswe Mashabela**

## Project Status

**Completed – Automated registration, administrator approval, role assignment and login verification successfully passing.**

The test execution and Cucumber HTML reporting process have been verified locally using Maven.

The GitHub Actions CI pipeline has also been successfully executed, confirming that the automated test passes in the CI environment.