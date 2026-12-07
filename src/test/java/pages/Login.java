
package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Login {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By loginNavigationButton =
            By.cssSelector("button.user-pill");

    private final By emailField =
            By.id("login-email");

    private final By passwordField =
            By.id("login-password");

    private final By loginButton =
            By.id("login-submit");

    public Login(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void openLogin() {

        System.out.println("\n========== OPENING LOGIN ==========");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Check whether the login form is already visible
        if (!driver.findElements(emailField).isEmpty()
                && driver.findElement(emailField).isDisplayed()) {

            System.out.println("Login form is already open.");
            return;
        }

        System.out.println("Login form not visible. Inspecting page buttons...");

        for (WebElement element : driver.findElements(
                By.cssSelector("button, a, [role='button']"))) {

            if (element.isDisplayed()) {
                System.out.println(
                        "TAG: " + element.getTagName()
                                + " | TEXT: " + element.getText()
                                + " | CLASS: " + element.getAttribute("class")
                                + " | HTML: " + element.getAttribute("outerHTML")
                );
            }
        }

        System.out.println("Attempting to open account menu...");

        wait.until(ExpectedConditions.elementToBeClickable(
                loginNavigationButton
        )).click();

        System.out.println("Account menu clicked.");

        System.out.println("Page text after click:");
        System.out.println(
                driver.findElement(By.tagName("body")).getText()
        );

        System.out.println("Waiting for login form...");

        wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));

        System.out.println("Login form opened successfully.");
    }

    public void enterEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Login email is null or empty."
            );
        }

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(emailField)
        );

        field.clear();
        field.sendKeys(email);
    }

    public void enterPassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Login password is null or empty."
            );
        }

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(passwordField)
        );

        field.clear();
        field.sendKeys(password);
    }

    public void clickLogin() {

        wait.until(
                ExpectedConditions.elementToBeClickable(loginButton)
        ).click();

        System.out.println("Login button clicked. Checking login result...");

        try {

            wait.until(driver -> {

                // Check whether the website displayed an alert.
                try {
                    driver.switchTo().alert();
                    return true;
                } catch (NoAlertPresentException e) {
                    // No alert; continue checking.
                }

                // Check whether the login form disappeared.
                return driver.findElements(emailField).isEmpty()
                        || !driver.findElement(emailField).isDisplayed();
            });

            // If an alert appeared, report its actual message.
            try {
                String alertMessage =
                        driver.switchTo().alert().getText();

                System.out.println("Login alert: " + alertMessage);

                throw new AssertionError(
                        "Login was not confirmed. Website message: "
                                + alertMessage
                );

            } catch (NoAlertPresentException e) {
                // No alert. Continue with the form visibility check.
            }

            if (!driver.findElements(emailField).isEmpty()
                    && driver.findElement(emailField).isDisplayed()) {

                throw new AssertionError(
                        "Login form is still visible. Login was not confirmed."
                );
            }

            System.out.println("Login form disappeared after submission.");

        } catch (TimeoutException e) {

            System.out.println("\n========== LOGIN DIAGNOSTICS ==========");

            System.out.println("Current URL: " + driver.getCurrentUrl());

            System.out.println("Login form still visible: "
                    + (!driver.findElements(emailField).isEmpty()
                    && driver.findElement(emailField).isDisplayed()));

            System.out.println("Visible page text:");

            System.out.println(
                    driver.findElement(By.tagName("body")).getText()
            );

            System.out.println("========== END LOGIN DIAGNOSTICS ==========");

            throw new AssertionError(
                    "Login was not confirmed. Check the page message above.",
                    e
            );
        }
    }

    public void login(String email, String password) {

        openLogin();
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }
}
