
package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import utils.TestPause;

public class Registration {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Website locators
    private final By loginButton =
            By.cssSelector("button.user-pill");

    private final By mobileMenuButton =
            By.cssSelector("button.nav-burger");

    private final By loginNavigationOption = By.xpath(
            "//*[self::button or self::a or @role='button']" +
                    "[contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')" +
                    " or contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'log in')" +
                    " or contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'sign up')" +
                    " or contains(@class,'user-pill')]"
    );

    private final By signUpButton =
            By.id("signup-toggle");

    private final By signUpText = By.xpath(
            "//*[self::button or self::a or @role='button']" +
                    "[contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')," +
                    "'sign up')]"
    );

    private final By firstName =
            By.id("register-firstName");

    private final By lastName =
            By.id("register-lastName");

    private final By email =
            By.id("register-email");

    private final By password =
            By.id("register-password");

    private final By confirmPassword =
            By.id("register-confirmPassword");

    private final By groupDropdown =
            By.id("register-group");

    private final By createAccountButton =
            By.id("register-submit");


    // Constructor
    public Registration(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(20)
        );
    }


    // Check whether an element is visible
    private boolean isVisible(By locator) {

        return driver.findElements(locator)
                .stream()
                .anyMatch(element -> {

                    try {
                        return element.isDisplayed();
                    } catch (Exception e) {
                        return false;
                    }
                });
    }


    // Find the first visible and enabled element
    private WebElement findVisibleElement(By locator) {

        for (WebElement element : driver.findElements(locator)) {

            try {

                if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                }

            } catch (Exception ignored) {
                // Element may have become stale
            }
        }

        return null;
    }


    // Open registration form
    public void openSignUpForm() {

        System.out.println(
                "\n========== OPENING REGISTRATION FORM =========="
        );

        System.out.println(
                "Current URL: " + driver.getCurrentUrl()
        );

        // Step 1: Check whether registration form is already open
        if (isVisible(firstName)) {

            System.out.println(
                    "Registration form is already open."
            );

            return;
        }

        // Step 2: Check whether signup is already available
        if (!isVisible(signUpButton) && !isVisible(signUpText)) {

            System.out.println(
                    "Signup option not visible yet."
            );

            System.out.println(
                    "Looking for Login / Sign Up navigation..."
            );

            WebElement login =
                    findVisibleElement(loginNavigationOption);

            // Step 3: Try opening responsive navigation
            if (login == null) {

                System.out.println(
                        "Login option not immediately visible."
                );

                WebElement mobileMenu =
                        findVisibleElement(mobileMenuButton);

                if (mobileMenu != null) {

                    System.out.println(
                            "Opening mobile navigation menu."
                    );

                    mobileMenu.click();
                }

                // Wait for Login / Sign Up navigation
                wait.until(d ->
                        findVisibleElement(loginNavigationOption) != null
                                || isVisible(signUpButton)
                                || isVisible(signUpText)
                );

                login =
                        findVisibleElement(loginNavigationOption);
            }

            // Step 4: Open Login interface
            if (!isVisible(signUpButton) && !isVisible(signUpText)) {

                if (login == null) {

                    throw new IllegalStateException(
                            "Could not find Login / Sign Up navigation."
                    );
                }

                System.out.println(
                        "Clicking Login / Sign Up navigation: " +
                                login.getText()
                );

                login.click();
            }
        }

        // Step 5: Wait for signup option or registration form
        wait.until(d ->
                isVisible(firstName)
                        || isVisible(signUpButton)
                        || isVisible(signUpText)
        );

        // Registration form may already have opened
        if (isVisible(firstName)) {

            System.out.println(
                    "Registration form opened successfully."
            );

            System.out.println(
                    "==============================================="
            );

            return;
        }

        // Step 6: Click signup option
        WebElement signUp =
                findVisibleElement(signUpButton);

        if (signUp != null) {

            System.out.println(
                    "Signup toggle found."
            );

            signUp.click();

        } else {

            signUp = findVisibleElement(signUpText);

            if (signUp != null) {

                System.out.println(
                        "Sign Up option found."
                );

                signUp.click();

            } else {

                throw new IllegalStateException(
                        "Could not find a visible Sign Up option."
                );
            }
        }

        // Step 7: Confirm registration form opened
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        firstName
                )
        );

        System.out.println(
                "Registration form opened successfully."
        );

        System.out.println(
                "==============================================="
        );
    }


    // Enter first name
    public void enterFirstName(String first) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        firstName
                )
        );

        field.clear();
        field.sendKeys(first);
    }


    // Enter last name
    public void enterLastName(String last) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        lastName
                )
        );

        field.clear();
        field.sendKeys(last);
    }


    // Enter email
    public void enterEmail(String emailAddress) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        email
                )
        );

        field.clear();
        field.sendKeys(emailAddress);
    }


    // Enter password
    public void enterPassword(String pass) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        password
                )
        );

        field.clear();
        field.sendKeys(pass);
    }


    // Confirm password
    public void enterConfirmPassword(String pass) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        confirmPassword
                )
        );

        field.clear();
        field.sendKeys(pass);
    }


    // Select registration group
    public void selectGroup(String groupName) {

        System.out.println(
                "Waiting for the registration group dropdown to become enabled..."
        );

        try {

            new WebDriverWait(
                    driver,
                    Duration.ofSeconds(30)
            ).until(d -> {

                WebElement dropdown =
                        d.findElement(groupDropdown);

                return dropdown.isDisplayed()
                        && dropdown.isEnabled();
            });

        } catch (org.openqa.selenium.TimeoutException exception) {

            String dropdownDetails = (String)
                    ((JavascriptExecutor) driver).executeScript("""
                        const element =
                            document.querySelector('#register-group');

                        if (!element) {
                            return 'Dropdown #register-group was not found.';
                        }

                        return 'Dropdown HTML: ' + element.outerHTML
                            + '\\nDisabled property: ' + element.disabled
                            + '\\nDisabled attribute: ' +
                                element.getAttribute('disabled')
                            + '\\nOptions: ' +
                                Array.from(element.options)
                                    .map(option =>
                                        option.text + ' [' + option.value + ']'
                                    )
                                    .join(' | ');
                        """);

            System.out.println(
                    "GROUP DROPDOWN DIAGNOSTICS:"
            );

            System.out.println(dropdownDetails);

            throw new IllegalStateException(
                    "The registration group dropdown remained disabled " +
                            "for 30 seconds. See diagnostics above. " +
                            "The test will not force-enable the control.",
                    exception
            );
        }

        Select select = new Select(
                driver.findElement(groupDropdown)
        );

        boolean optionExists = select.getOptions()
                .stream()
                .anyMatch(option ->
                        option.getText().trim().equals(groupName)
                );

        if (!optionExists) {

            String availableOptions = select.getOptions()
                    .stream()
                    .map(option -> option.getText().trim())
                    .toList()
                    .toString();

            throw new IllegalStateException(
                    "Group option '" + groupName +
                            "' was not found. Available options: " +
                            availableOptions
            );
        }

        select.selectByVisibleText(groupName);

        System.out.println(
                "Selected group: " + groupName
        );
    }


    // Submit registration and capture confirmation
    public String clickCreateAccount() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        createAccountButton
                )
        ).click();

        wait.until(
                ExpectedConditions.alertIsPresent()
        );

        Alert alert = driver.switchTo().alert();

        String confirmationMessage = alert.getText();

        System.out.println(
                "Registration alert: " + confirmationMessage
        );

        alert.accept();

        TestPause.pause(2);

        return confirmationMessage;
    }


    // Complete registration
    public String registerUser(
            String first,
            String last,
            String emailAddress,
            String pass
    ) {

        System.out.println(
                "\n========== NEW USER =========="
        );

        System.out.println(
                "First name: " + first
        );

        System.out.println(
                "Last name: " + last
        );

        System.out.println(
                "Email: " + emailAddress
        );

        System.out.println(
                "=============================="
        );

        openSignUpForm();

        TestPause.pause(2);

        enterFirstName(first);
        enterLastName(last);
        enterEmail(emailAddress);
        enterPassword(pass);
        enterConfirmPassword(pass);

        selectGroup("Do Not Use (2026)");

        TestPause.pause(2);

        String confirmationMessage =
                clickCreateAccount();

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
