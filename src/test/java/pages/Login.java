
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
            By.xpath("//button[normalize-space()='Go to Login' or contains(normalize-space(.),'Login / Sign Up') or contains(@class,'user-pill')]");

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

        // Check whether the login form is already visible.
        if (!driver.findElements(emailField).isEmpty()
                && driver.findElement(emailField).isDisplayed()) {

            System.out.println("Login form is already open.");
            return;
        }

        // Use the Overview page because its Login button worked
        // in the successful local test.
        System.out.println("Opening Overview page for login...");

        driver.get("https://ndosisimplifiedautomation.vercel.app/#overview");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        ));

        // Find a visible Login button or account navigation button.
        WebElement loginControl = null;

        try {
            loginControl = new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(d -> {
                        for (WebElement element : d.findElements(
                                By.cssSelector("button, a, [role='button']"))) {

                            if (!element.isDisplayed() || !element.isEnabled()) {
                                continue;
                            }

                            String text = element.getText().toLowerCase();
                            String className = element.getAttribute("class");

                            if (text.contains("login")
                                    || text.contains("sign up")
                                    || (className != null
                                    && className.contains("user-pill"))) {
                                return element;
                            }
                        }

                        return null;
                    });

        } catch (TimeoutException e) {
            System.out.println("Login button not immediately visible.");
        }

        // If the page uses mobile navigation, open its menu.
        if (loginControl == null) {

            System.out.println("Checking mobile navigation menu...");

            By menuButton = By.cssSelector("button.nav-burger");

            try {
                WebElement menu = wait.until(
                        ExpectedConditions.elementToBeClickable(menuButton)
                );

                menu.click();

                loginControl = wait.until(d -> {
                    for (WebElement element : d.findElements(
                            By.cssSelector("button, a, [role='button']"))) {

                        if (!element.isDisplayed() || !element.isEnabled()) {
                            continue;
                        }

                        String text = element.getText().toLowerCase();
                        String className = element.getAttribute("class");

                        if (text.contains("login")
                                || text.contains("sign up")
                                || (className != null
                                && className.contains("user-pill"))) {
                            return element;
                        }
                    }

                    return null;
                });

            } catch (TimeoutException ex) {
                throw new AssertionError(
                        "Could not find a visible Login button, even after "
                                + "checking the mobile navigation. Page text: "
                                + driver.findElement(By.tagName("body")).getText(),
                        ex
                );
            }
        }

        System.out.println("Clicking login navigation: "
                + loginControl.getText());

        loginControl.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));

        System.out.println("Login form opened successfully.");
        System.out.println("==================================");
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

        WebElement button = wait.until(
                ExpectedConditions.visibilityOfElementLocated(loginButton)
        );

        // Scroll the login button into the centre of the browser window.
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript(
                        "arguments[0].scrollIntoView({block: 'center'});",
                        button
                );

        // Wait until the button is clickable.
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));

        try {
            button.click();

        } catch (org.openqa.selenium.ElementClickInterceptedException e) {

            System.out.println(
                    "Normal login click was intercepted. Trying JavaScript click."
            );

            button = driver.findElement(loginButton);

            ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", button);
        }

        System.out.println("Login button clicked. Checking login result...");

        try {

            wait.until(d -> {

                // Check whether the website displayed an alert.
                try {
                    d.switchTo().alert();
                    return true;
                } catch (NoAlertPresentException e) {
                    // No alert; continue checking.
                }

                // Check whether the login form disappeared.
                return d.findElements(emailField).isEmpty()
                        || !d.findElement(emailField).isDisplayed();
            });

            // If an alert appeared, report its actual message.
            try {
                String alertMessage = driver.switchTo().alert().getText();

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
