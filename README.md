# User Registration and Admin Verification Automation

## Project Description

This project automates the user registration and administrator approval process using Java, Selenium WebDriver, Cucumber and TestNG.

The automation verifies that a new user can successfully register, receive administrator approval, be promoted to an Admin role and log in with the updated permissions.

The project also uses GitHub Actions to execute automated tests continuously.

## Technologies Used

- Java 21
- Selenium WebDriver
- Cucumber
- TestNG
- Maven
- IntelliJ IDEA
- Git and GitHub
- GitHub Actions
- Chrome WebDriver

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
9. Verify the successful role update.
10. Log out of the administrator account.
11. Log in using the newly registered user's credentials.
12. Verify that the Admin Panel is accessible to the new Admin user.

## Application Under Test

[Ndosi Test Automation](https://ndosisimplifiedautomation.vercel.app/)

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
│       │   └── utils/
│       │       ├── DriverFactory.java
│       │       └── TestPause.java
│       │
│       └── resources/
│           └── UserRegistrationAdminApproval.feature
│
├── reports/
├── screenshots/
├── .github/
│   └── workflows/
│       └── [GitHub Actions workflow file]
│
├── pom.xml
└── README.md
```

## How to Run the Tests Locally

### Prerequisites

- Java 21 installed
- Maven installed
- Google Chrome installed
- IntelliJ IDEA or another Java IDE

### Execute the tests

Open a terminal in the project directory and run:

```bash
mvn clean test
```

## Test Reports

Test execution reports are generated and saved in the `reports/` directory, where configured by the project.

GitHub Actions also uploads available test reports as workflow artifacts after execution.

## Screenshots

Screenshots captured during automated test execution are saved in the `screenshots/` directory.

Screenshots provide evidence of the automated test execution.

## CI/CD Pipeline – GitHub Actions

The project uses GitHub Actions to automate test execution.

The pipeline is configured to:

- Run automatically whenever code is pushed to GitHub.
- Execute the automated tests daily at **00:00 South African time (SAST)**.
- Support manual execution through GitHub Actions.
- Set up Java 21 and Chrome in the GitHub runner.
- Execute the tests using `mvn clean test`.
- Run Chrome in headless mode.
- Upload available reports and screenshots as workflow artifacts.

Administrator credentials are securely stored using GitHub repository secrets:

- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

## Repository

[GitHub – Resoketswe Final Assessment](https://github.com/rmm1001/Resoketswe-Final-Assessment)

## Author

**Resoketswe Mashabela**

## Project Status

**In Progress – Automated registration, administrator approval, role assignment and login verification scenario implemented and passing locally.**

GitHub Actions execution is used to verify the automated tests in the CI environment.
