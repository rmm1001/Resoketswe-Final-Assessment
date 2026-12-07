
package steps;

import io.cucumber.java.en.*;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import pages.Registration;
import pages.Login;
import pages.Admin;
import utils.DriverFactory;
import utils.TestPause;

import java.time.Duration;
import java.util.UUID;

public class Steps {

    private WebDriver driver;

    private Registration registrationPage;
    private Login loginPage;
    private Admin adminPage;

    // Newly registered user details
    private String firstName;
    private String lastName;
    private String userEmail;
    private String userPassword;

    // Registration confirmation
    private String registrationMessage;

    // Administrator credentials from GitHub Actions secrets
    private final String adminEmail = System.getenv("ADMIN_EMAIL");
    private final String adminPassword = System.getenv("ADMIN_PASSWORD");

    // Initialize browser and page objects
    private void initializePages() {

        if (driver == null) {
            driver = DriverFactory.getDriver();

            registrationPage = new Registration(driver);
            loginPage = new Login(driver);
            adminPage = new Admin(driver);
        }
    }

    // STEP 1: Open registration page
    @Given("I am on the registration page")
    public void iAmOnRegistrationPage() {

        initializePages();

        driver.get(
                "https://ndosisimplifiedautomation.vercel.app/#practice"
        );

        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(30)
        );

        wait.until(
                ExpectedConditions.urlContains("#practice")
        );

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        TestPause.pause(2);

        System.out.println("Registration page opened.");
        System.out.println("Current URL: " + driver.getCurrentUrl());
    }

    // STEP 2: Register a new user
    @When("I register a new user selecting the Do Not Use {int} group")
    public void registerNewUser(Integer year) {

        Assert.assertEquals(
                year.intValue(),
                2026,
                "Unexpected group year."
        );

        String unique = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        firstName = "Reso";
        lastName = "User";
        userEmail = "resouser" + unique + "@example.com";
        userPassword = "Test@12345";

        System.out.println("\n========== NEW USER ==========");
        System.out.println("First name: " + firstName);
        System.out.println("Last name: " + lastName);
        System.out.println("Email: " + userEmail);
        System.out.println("==============================");

        TestPause.pause(2);

        registrationMessage = registrationPage.registerUser(
                firstName,
                lastName,
                userEmail,
                userPassword
        );

        TestPause.pause(3);
    }

    // STEP 3: Verify registration
    @Then("the user registration should be submitted")
    public void verifyRegistration() {

        Assert.assertNotNull(
                registrationMessage,
                "Registration confirmation was not received."
        );

        Assert.assertTrue(
                registrationMessage.contains(
                        "Registration submitted successfully"
                ),
                "Unexpected registration message: " + registrationMessage
        );

        Assert.assertTrue(
                registrationMessage.contains(
                        "pending admin approval"
                ),
                "Account was not confirmed as pending admin approval."
        );

        TestPause.pause(2);

        System.out.println("Registration successfully verified.");
    }

    // STEP 4: Admin login

    @Given("an existing admin logs into the application")
    public void adminLogsIn() {

        System.out.println("\n========== ADMIN LOGIN ==========");

        String adminEmail = System.getenv("ADMIN_EMAIL");
        String adminPassword = System.getenv("ADMIN_PASSWORD");

        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "ADMIN_EMAIL or ADMIN_PASSWORD is missing. " +
                            "Check your environment variables."
            );
        }

        System.out.println("Opening application dashboard...");

        driver.get(
                "https://ndosisimplifiedautomation.vercel.app/#dashboard"
        );

        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(30)
        );

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        TestPause.pause(2);

        System.out.println("Checking administrator session...");

        // Check whether an administrator is already logged in.
        boolean alreadyLoggedIn = false;

        try {
            alreadyLoggedIn = adminPage.isDashboardDisplayed();
        } catch (Exception e) {
            System.out.println("No existing admin session detected.");
        }

        if (!alreadyLoggedIn) {

            System.out.println("Administrator not logged in.");
            System.out.println("Starting administrator login...");

            // ACTUALLY PERFORM LOGIN
            loginPage.login(adminEmail, adminPassword);

            TestPause.pause(3);
        }

        // Verify that administrator access is available.
        adminPage.waitForAdminLogin();

        System.out.println("Administrator session confirmed.");
        System.out.println("========== ADMIN LOGIN COMPLETE ==========");
    }


    @When("the admin opens user management")
    public void adminOpensUserManagement() {

        System.out.println("\n========== CHECKING ADMIN SESSION ==========");

        System.out.println("Current URL: " + driver.getCurrentUrl());

        adminPage.inspectNavigation();

        System.out.println("\n========== OPENING ADMIN USER MANAGEMENT ==========");

        adminPage.openUsers();
    }

    // STEP 6: Approve new user
    @When("the admin approves the new user")
    public void adminApprovesUser() {

        Assert.assertNotNull(
                userEmail,
                "New user email is missing."
        );

        TestPause.pause(2);

        adminPage.approveUser(userEmail);

        TestPause.pause(3);

        System.out.println("Approved user: " + userEmail);
    }

    // STEP 7: Promote user
    @When("the admin promotes the new user to Admin")
    public void adminPromotesUser() {

        Assert.assertNotNull(
                userEmail,
                "New user email is missing."
        );

        TestPause.pause(2);

        adminPage.promoteUserToAdmin(userEmail);

        TestPause.pause(3);
    }

    // STEP 8: Logout admin
    @Given("I have logged out of the admin account")
    public void logoutAdmin() {

        TestPause.pause(2);

        adminPage.logout();

        TestPause.pause(3);

        System.out.println("Administrator logged out.");
    }

    // STEP 9: Login as new user
    @When("I log in with the newly registered user")
    public void loginNewUser() {

        Assert.assertNotNull(
                userEmail,
                "New user email is missing."
        );

        Assert.assertNotNull(
                userPassword,
                "New user password is missing."
        );

        System.out.println("\n========== NEW USER LOGIN ==========");
        System.out.println("Email: " + userEmail);

        TestPause.pause(2);

        loginPage.login(
                userEmail,
                userPassword
        );

        TestPause.pause(3);

        System.out.println("New user login submitted.");
        System.out.println("========== END NEW USER LOGIN ==========");
    }

    // STEP 10: Verify Admin role
    @Then("I should have the {string} role")
    public void verifyRole(String expectedRole) {

        Assert.assertEquals(
                expectedRole,
                "Admin",
                "Unexpected role requested for verification."
        );

        TestPause.pause(2);

        System.out.println("\n========== FINAL ADMIN ROLE ASSERTION ==========");

        boolean adminAccess = adminPage.isAdminRoleDisplayed();

        Assert.assertTrue(
                adminAccess,
                "FAILED: The newly registered user does not have Admin Panel access."
        );

        System.out.println(
                "PASSED: Newly registered user has Admin Panel access."
        );

        System.out.println(
                "========== FINAL ADMIN ROLE ASSERTION PASSED =========="
        );
    }
}
