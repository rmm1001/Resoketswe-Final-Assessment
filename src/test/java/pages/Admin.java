
package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

public class Admin {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By accountMenu =
            By.cssSelector("button.user-pill");

    private final By logoutButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item') " +
                    "and contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')]"
    );

    public Admin(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(30)
        );
    }

    // ==========================================
    // GENERAL PAGE METHODS
    // ==========================================

    public boolean isDashboardDisplayed() {
        return driver.getCurrentUrl().contains("#dashboard");
    }

    public String getPageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    private void waitForPage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        ));
    }

    // ==========================================
    // FIND AND CLICK DASHBOARD NAVIGATION
    // ==========================================

    private void clickNavigationItem(String requestedText) {

        System.out.println(
                "\n========== OPENING " +
                        requestedText.toUpperCase() + " =========="
        );

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        waitForPage();

        By navigationButton = By.xpath(
                "//button[contains(normalize-space(.),'" +
                        requestedText + "')]"
        );

        WebElement button = freshWait.until(driver -> {

            List<WebElement> buttons =
                    driver.findElements(navigationButton);

            for (WebElement element : buttons) {

                try {
                    if (element.isDisplayed()
                            && element.isEnabled()) {
                        return element;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Try again if the page refreshes the element.
                }
            }

            return null;
        });

        freshWait.until(
                ExpectedConditions.elementToBeClickable(navigationButton)
        );

        button.click();

        System.out.println(
                requestedText + " navigation button clicked."
        );

        freshWait.until(driver -> {

            try {
                String pageText = driver.findElement(
                        By.tagName("body")
                ).getText();

                return pageText.contains(requestedText);

            } catch (StaleElementReferenceException |
                     NoSuchElementException e) {
                return false;
            }
        });

        System.out.println(
                requestedText + " section opened successfully."
        );
    }

    // ==========================================
    // OPEN USERS PAGE
    // ==========================================

    public void openUsers() {

        System.out.println(
                "\n========== OPENING ADMIN USER MANAGEMENT =========="
        );

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        waitForPage();

        // Check whether we are already inside the Admin Panel.
        String pageText = getPageText();

        if (pageText.contains("Admin Panel")) {

            System.out.println(
                    "Already inside Admin Panel. No account menu needed."
            );

        } else {

            // Open account menu only when outside the Admin Panel.
            System.out.println("Opening account menu.");

            freshWait.until(
                    ExpectedConditions.elementToBeClickable(accountMenu)
            ).click();

            By adminPanel = By.xpath(
                    "//*[self::button or self::a]" +
                            "[contains(normalize-space(.),'Admin Panel')]"
            );

            freshWait.until(
                    ExpectedConditions.elementToBeClickable(adminPanel)
            ).click();

            freshWait.until(driver ->
                    driver.findElement(By.tagName("body"))
                            .getText()
                            .contains("Admin Panel")
            );

            System.out.println("Admin Panel opened.");
        }

        // Open Users directly.
        By usersButton = By.xpath(
                "//button[contains(normalize-space(.),'Users')]"
        );

        freshWait.until(
                ExpectedConditions.elementToBeClickable(usersButton)
        ).click();

        System.out.println("Users navigation button clicked.");

        freshWait.until(driver ->
                driver.findElement(By.tagName("body"))
                        .getText()
                        .contains("User Management")
        );

        System.out.println("Users section opened successfully.");

        System.out.println("\n========== USERS PAGE ==========");
        System.out.println(getPageText());
        System.out.println("========== END USERS PAGE ==========");
    }

    // ==========================================
    // OPEN APPROVALS PAGE
    // ==========================================

    public void openApprovals() {

        System.out.println(
                "\n========== OPENING APPROVALS =========="
        );

        clickNavigationItem("Approvals");

        waitForPage();

        System.out.println("Approvals page opened.");
        System.out.println(getPageText());
    }

    // ==========================================
    // APPROVE NEW USER
    // ==========================================

    public void approveUser(String userEmail) {

        System.out.println(
                "\n========== APPROVING NEW USER =========="
        );

        openApprovals();

        By searchField = By.cssSelector(
                "input[placeholder='Search by name or email...']"
        );

        WebElement search = wait.until(
                ExpectedConditions.visibilityOfElementLocated(searchField)
        );

        search.clear();
        search.sendKeys(userEmail);

        System.out.println("Searching for: " + userEmail);

        By userRow = By.xpath(
                "//tr[.//*[normalize-space()='" + userEmail + "']]"
        );

        WebElement row = wait.until(
                ExpectedConditions.visibilityOfElementLocated(userRow)
        );

        System.out.println("User found:");
        System.out.println(row.getText());

        By approveButton = By.xpath(
                ".//button[contains(normalize-space(.),'Approve')]"
        );

        WebElement approve = row.findElement(approveButton);

        wait.until(
                ExpectedConditions.elementToBeClickable(approve)
        );

        approve.click();

        System.out.println("Approve button clicked.");

        try {

            WebDriverWait alertWait =
                    new WebDriverWait(driver, Duration.ofSeconds(5));

            Alert alert = alertWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            System.out.println(
                    "Approval response: " + alert.getText()
            );

            alert.accept();

        } catch (TimeoutException e) {

            System.out.println("No confirmation alert displayed.");
        }

        System.out.println(
                "Approval action completed for: " + userEmail
        );
    }

    // ==========================================
    // INSPECT USERS PAGE
    // ==========================================

    public void inspectUsersPage() {

        System.out.println(
                "\n========== USERS PAGE INSPECTION =========="
        );

        System.out.println("Current URL: " + driver.getCurrentUrl());

        waitForPage();

        System.out.println("\nPAGE TEXT:");
        System.out.println(getPageText());

        System.out.println("\nBUTTONS:");

        for (WebElement element :
                driver.findElements(By.tagName("button"))) {

            try {
                System.out.println(element.getAttribute("outerHTML"));
            } catch (StaleElementReferenceException ignored) {
                // Ignore refreshed elements.
            }
        }

        System.out.println("\nINPUTS:");

        for (WebElement element :
                driver.findElements(By.tagName("input"))) {

            try {
                System.out.println(element.getAttribute("outerHTML"));
            } catch (StaleElementReferenceException ignored) {
                // Ignore refreshed elements.
            }
        }

        System.out.println("\nTABLE ROWS:");

        for (WebElement element :
                driver.findElements(By.tagName("tr"))) {

            try {
                System.out.println(element.getText());
            } catch (StaleElementReferenceException ignored) {
                // Ignore refreshed elements.
            }
        }

        System.out.println("========== END USERS INSPECTION ==========");
    }

    // ==========================================
    // PROMOTE USER TO ADMIN
    // ==========================================

    public void promoteUserToAdmin(String newUserEmail) {

        System.out.println(
                "\n========== PROMOTING USER TO ADMIN =========="
        );

        openUsers();

        By userRow = By.xpath(
                "//tr[.//*[normalize-space()='" + newUserEmail + "']]"
        );

        WebElement row = wait.until(
                ExpectedConditions.visibilityOfElementLocated(userRow)
        );

        System.out.println("User row found:");
        System.out.println(row.getText());

        By roleDropdown = By.xpath(
                "//tr[.//*[normalize-space()='" + newUserEmail + "']]" +
                        "/td[4]//select"
        );

        WebElement roleElement = wait.until(
                ExpectedConditions.elementToBeClickable(roleDropdown)
        );

        Select roleSelect = new Select(roleElement);

        System.out.println(
                "Current role: " +
                        roleSelect.getFirstSelectedOption().getText()
        );

        roleSelect.selectByValue("admin");

        System.out.println("Admin role selected.");

        Alert confirmation = wait.until(
                ExpectedConditions.alertIsPresent()
        );

        System.out.println(
                "Role confirmation: " + confirmation.getText()
        );

        confirmation.accept();

        Alert successAlert = wait.until(
                ExpectedConditions.alertIsPresent()
        );

        String successMessage = successAlert.getText();

        System.out.println(
                "Role update response: " + successMessage
        );

        successAlert.accept();

        if (!successMessage.toLowerCase().contains("successfully")) {

            throw new AssertionError(
                    "Admin role update was not confirmed: " +
                            successMessage
            );
        }

        System.out.println(
                "SUCCESS: User promoted to Admin: " + newUserEmail
        );
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    public void logout() {

        System.out.println("\n========== LOGGING OUT ==========");

        By backToWebsite = By.xpath(
                "//button[contains(.,'Back to Website')]"
        );

        if (!driver.findElements(backToWebsite).isEmpty()) {

            wait.until(
                    ExpectedConditions.elementToBeClickable(backToWebsite)
            ).click();

            System.out.println("Returned to the main website.");
        }

        WebElement accountButton = wait.until(
                ExpectedConditions.elementToBeClickable(accountMenu)
        );

        accountButton.click();

        System.out.println("Account menu opened.");

        wait.until(
                ExpectedConditions.elementToBeClickable(logoutButton)
        ).click();

        System.out.println("Logout clicked.");

        try {

            WebDriverWait alertWait =
                    new WebDriverWait(driver, Duration.ofSeconds(5));

            Alert alert = alertWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            System.out.println(
                    "Logout confirmation: " + alert.getText()
            );

            alert.accept();

        } catch (TimeoutException e) {

            System.out.println("No logout confirmation appeared.");
        }

        wait.until(driver -> {

            try {

                WebElement button = driver.findElement(accountMenu);

                return button.isDisplayed()
                        && button.getText().trim().contains("Login");

            } catch (NoSuchElementException |
                     StaleElementReferenceException e) {

                return false;
            }
        });

        System.out.println(
                "Administrator successfully logged out."
        );

        inspectPageAfterLogout();

        System.out.println("========== END LOGOUT ==========");
    }

    // ==========================================
    // INSPECT PAGE AFTER LOGOUT
    // ==========================================

    public void inspectPageAfterLogout() {

        System.out.println(
                "\n========== PAGE CONTENT AFTER LOGOUT =========="
        );

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println(getPageText());

        System.out.println("\nVISIBLE BUTTONS:");

        for (WebElement button :
                driver.findElements(By.tagName("button"))) {

            try {

                if (button.isDisplayed()) {
                    System.out.println(button.getAttribute("outerHTML"));
                }

            } catch (StaleElementReferenceException ignored) {
                // Ignore refreshed elements.
            }
        }

        System.out.println("========== END LOGOUT INSPECTION ==========");
    }

    // ==========================================
    // VERIFY ADMIN ROLE
    // ==========================================

    public boolean isAdminRoleDisplayed() {

        System.out.println(
                "\n========== VERIFYING ADMIN ROLE =========="
        );

        try {

            WebElement accountButton = wait.until(
                    ExpectedConditions.elementToBeClickable(accountMenu)
            );

            accountButton.click();

            List<WebElement> buttons = driver.findElements(
                    By.cssSelector("button, a")
            );

            for (WebElement button : buttons) {

                try {

                    if (button.isDisplayed()
                            && button.getText().trim()
                            .contains("Admin Panel")) {

                        System.out.println(
                                "Admin Panel is visible after login."
                        );

                        return true;
                    }

                } catch (StaleElementReferenceException ignored) {
                    // Ignore refreshed elements.
                }
            }

            System.out.println(
                    "Admin Panel was not found in the account menu."
            );

            return false;

        } catch (Exception e) {

            System.out.println(
                    "Admin role verification failed: " + e.getMessage()
            );

            return false;
        }
    }

    // ==========================================
    // INSPECT ADMIN NAVIGATION
    // ==========================================

    public void inspectNavigation() {

        System.out.println("\n========== NAVIGATION DIAGNOSTICS ==========");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        System.out.println("\nPAGE TEXT:");
        System.out.println(getPageText());

        System.out.println("\nVISIBLE NAVIGATION CONTROLS:");

        List<WebElement> elements = driver.findElements(
                By.cssSelector(
                        "button, a, [role='button'], [role='menuitem'], " +
                                "[onclick], [aria-label], [title]"
                )
        );

        for (WebElement element : elements) {
            try {
                if (element.isDisplayed()) {
                    System.out.println("--------------------------------");
                    System.out.println("Tag: " + element.getTagName());
                    System.out.println("Text: " + element.getText());
                    System.out.println("Class: " + element.getAttribute("class"));
                    System.out.println("ARIA: " + element.getAttribute("aria-label"));
                    System.out.println("Title: " + element.getAttribute("title"));
                    System.out.println("HTML: " + element.getAttribute("outerHTML"));
                }
            } catch (StaleElementReferenceException ignored) {
                // Ignore elements refreshed during inspection.
            }
        }

        System.out.println("\nALL USER-PILL ELEMENTS:");

        for (WebElement element :
                driver.findElements(By.cssSelector(".user-pill"))) {
            try {
                System.out.println(
                        "Displayed: " + element.isDisplayed()
                                + " | HTML: " + element.getAttribute("outerHTML")
                );
            } catch (StaleElementReferenceException ignored) {
                // Ignore refreshed elements.
            }
        }

        System.out.println("========== END NAVIGATION DIAGNOSTICS ==========");
    }
}