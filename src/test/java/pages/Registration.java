
package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import utils.TestPause;

public class Registration {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Website locators
    private final By signUpButton = By.id("signup-toggle");
    private final By firstName = By.id("register-firstName");
    private final By lastName = By.id("register-lastName");
    private final By email = By.id("register-email");
    private final By password = By.id("register-password");
    private final By confirmPassword = By.id("register-confirmPassword");
    private final By groupDropdown = By.id("register-group");
    private final By createAccountButton = By.id("register-submit");

    // Constructor
    public Registration(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(20)
        );
    }

    // Open registration form
    public void openSignUpForm() {

        System.out.println("\n========== OPENING REGISTRATION FORM ==========");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Check whether registration form is already visible
        if (!driver.findElements(firstName).isEmpty()
                && driver.findElement(firstName).isDisplayed()) {

            System.out.println("Registration form is already open.");
            return;
        }

        // Check whether Signup toggle exists and is visible
        boolean signUpAvailable = driver.findElements(signUpButton)
                .stream()
                .anyMatch(element -> element.isDisplayed());

        if (signUpAvailable) {

            System.out.println("Signup toggle found.");

            wait.until(
                    ExpectedConditions.elementToBeClickable(signUpButton)
            ).click();

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(firstName)
            );

            System.out.println("Registration form opened successfully.");
            return;
        }

        // Do not click Login as a fallback.
        // Inspect the page to identify the correct Signup control.
        System.out.println("Signup toggle not found.");
        System.out.println("Inspecting current page elements...");

        String pageSnapshot = (String)
                ((JavascriptExecutor) driver).executeScript("""
                    let output = '';

                    output += '========== PAGE TEXT ==========\\n';
                    output += document.body.innerText + '\\n\\n';

                    output += '========== BUTTONS ==========\\n';

                    document.querySelectorAll('button').forEach(button => {
                        output += 'Text: ' + button.innerText.trim() + '\\n';
                        output += 'HTML: ' + button.outerHTML + '\\n\\n';
                    });

                    output += '========== INPUTS ==========\\n';

                    document.querySelectorAll('input').forEach(input => {
                        output += 'ID: ' + input.id +
                                  ' | Type: ' + input.type +
                                  ' | Placeholder: ' + input.placeholder +
                                  '\\n';
                    });

                    output += '\\n========== FORMS ==========\\n';

                    document.querySelectorAll('form').forEach(form => {
                        output += form.outerHTML + '\\n\\n';
                    });

                    return output;
                    """);

        System.out.println(pageSnapshot);

        throw new IllegalStateException(
                "Registration form could not be opened. " +
                        "Signup toggle was not found. Check the page inspection above."
        );
    }

    // Enter first name
    public void enterFirstName(String first) {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(firstName)
        ).clear();

        driver.findElement(firstName).sendKeys(first);
    }

    // Enter last name
    public void enterLastName(String last) {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(lastName)
        ).clear();

        driver.findElement(lastName).sendKeys(last);
    }

    // Enter email
    public void enterEmail(String emailAddress) {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(email)
        ).clear();

        driver.findElement(email).sendKeys(emailAddress);
    }

    // Enter password
    public void enterPassword(String pass) {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(password)
        ).clear();

        driver.findElement(password).sendKeys(pass);
    }

    // Confirm password
    public void enterConfirmPassword(String pass) {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(confirmPassword)
        ).clear();

        driver.findElement(confirmPassword).sendKeys(pass);
    }

    // Select registration group
    public void selectGroup(String groupName) {

        System.out.println("Waiting for the registration group dropdown to become enabled...");

        try {
            // The dropdown can be visible before the application enables it.
            wait.withTimeout(Duration.ofSeconds(30)).until(driver -> {
                var dropdown = driver.findElement(groupDropdown);
                return dropdown.isDisplayed() && dropdown.isEnabled();
            });
        } catch (org.openqa.selenium.TimeoutException exception) {

            String dropdownDetails = (String) ((JavascriptExecutor) driver)
                    .executeScript("""
                        const element = document.querySelector('#register-group');
                        if (!element) return 'Dropdown #register-group was not found.';
                        return 'Dropdown HTML: ' + element.outerHTML
                             + '\\nDisabled property: ' + element.disabled
                             + '\\nDisabled attribute: ' + element.getAttribute('disabled')
                             + '\\nOptions: ' + Array.from(element.options)
                                  .map(option => option.text + ' [' + option.value + ']')
                                  .join(' | ');
                        """);

            System.out.println("GROUP DROPDOWN DIAGNOSTICS:");
            System.out.println(dropdownDetails);

            throw new IllegalStateException(
                    "The registration group dropdown remained disabled for 30 seconds. "
                            + "See GROUP DROPDOWN DIAGNOSTICS above. "
                            + "The test will not force-enable the control because that "
                            + "would bypass the application's own behaviour.",
                    exception
            );
        }

        Select select = new Select(driver.findElement(groupDropdown));

        boolean optionExists = select.getOptions().stream()
                .anyMatch(option -> option.getText().trim().equals(groupName));

        if (!optionExists) {
            String availableOptions = select.getOptions().stream()
                    .map(option -> option.getText().trim())
                    .toList()
                    .toString();

            throw new IllegalStateException(
                    "Group option '" + groupName + "' was not found. Available options: "
                            + availableOptions
            );
        }

        select.selectByVisibleText(groupName);
        System.out.println("Selected group: " + groupName);
    }

    // Submit registration and capture confirmation
    public String clickCreateAccount() {

        wait.until(
                ExpectedConditions.elementToBeClickable(createAccountButton)
        ).click();

        // Wait for confirmation alert
        wait.until(
                ExpectedConditions.alertIsPresent()
        );

        Alert alert = driver.switchTo().alert();

        String confirmationMessage = alert.getText();

        System.out.println(
                "Registration alert: " + confirmationMessage
        );

        // Close confirmation alert
        alert.accept();
        TestPause.pause(2); // Keep the confirmation visible in the browser flow.

        return confirmationMessage;
    }

    // Complete registration
    public String registerUser(
            String first,
            String last,
            String emailAddress,
            String pass
    ) {

        System.out.println("\n========== NEW USER ==========");
        System.out.println("First name: " + first);
        System.out.println("Last name: " + last);
        System.out.println("Email: " + emailAddress);
        System.out.println("==============================");

        openSignUpForm();
        TestPause.pause(2); // Let the assessor see the registration form.

        enterFirstName(first);
        enterLastName(last);
        enterEmail(emailAddress);
        enterPassword(pass);
        enterConfirmPassword(pass);

        selectGroup("Do Not Use (2026)");
        TestPause.pause(2); // Show the completed form before submission.

        String confirmationMessage = clickCreateAccount();

        System.out.println(
                "Registration submitted for: " + emailAddress
        );

        return confirmationMessage;
    }

    // Get current page text
    public String getPageText() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        ).getText();
    }
}
