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

    private final By mobileMenuButton =
            By.cssSelector("button.nav-burger");

    private final By adminPanelLink =
            By.xpath(
                    "//*[self::button or self::a or @role='button' or @role='menuitem']" +
                            "[contains(normalize-space(.),'Admin Panel')]"
            );

    private final By logoutButton = By.xpath(
            "//*[self::button or self::a or @role='button' or @role='menuitem']" +
                    "[contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')" +
                    " or contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'log out')" +
                    " or contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'sign out')" +
                    " or contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'signout')]"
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

        return isAdminPanelNavigationVisible();
    }

    public String getPageText() {

        return driver.findElement(
                By.tagName("body")
        ).getText();
    }

    private void waitForPage() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );
    }

    // ==========================================
    // RESPONSIVE NAVIGATION HELPERS
    // ==========================================

    private WebElement findVisibleElement(By locator) {

        List<WebElement> elements = driver.findElements(locator);

        for (WebElement element : elements) {

            try {

                if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                }

            } catch (StaleElementReferenceException ignored) {
                // Ignore elements refreshed during checking.
            }
        }

        return null;
    }

    private void openAccountOrMobileMenu() {

        WebElement accountButton = findVisibleElement(accountMenu);

        if (accountButton != null) {

            System.out.println("Opening account menu.");

            accountButton.click();
            return;
        }

        WebElement mobileButton = findVisibleElement(mobileMenuButton);

        if (mobileButton != null) {

            System.out.println(
                    "Account button is not visible. Opening mobile navigation menu."
            );

            mobileButton.click();
            return;
        }

        throw new AssertionError(
                "Could not find a visible account button or mobile navigation button."
        );
    }

    private WebElement waitForAdminPanelOption() {

        return wait.until(driver ->
                findVisibleElement(adminPanelLink)
        );
    }

    // ==========================================
    // CHECK ADMIN PANEL NAVIGATION
    // ==========================================

    private boolean isAdminPanelNavigationVisible() {

        try {

            List<WebElement> navigationItems = driver.findElements(
                    By.xpath(
                            "//*[self::button or self::a or @role='button']" +
                                    "[contains(normalize-space(.),'Users')" +
                                    " or contains(normalize-space(.),'Approvals')]"
                    )
            );

            for (WebElement item : navigationItems) {

                try {

                    if (item.isDisplayed()) {
                        return true;
                    }

                } catch (StaleElementReferenceException ignored) {
                    // Ignore elements refreshed during checking.
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Could not verify Admin Panel navigation: " +
                            e.getMessage()
            );
        }

        return false;
    }

    // ==========================================
    // VERIFY ADMIN LOGIN
    // ==========================================

    public void waitForAdminLogin() {

        System.out.println(
                "\n========== VERIFYING ADMIN LOGIN =========="
        );

        try {

            waitForPage();

            System.out.println(
                    "Current URL: " + driver.getCurrentUrl()
            );

            System.out.println(
                    "Checking whether Admin Panel navigation is available."
            );

            // If the Admin Panel navigation is already expanded,
            // the administrator is logged in.
            if (isAdminPanelNavigationVisible()) {

                System.out.println(
                        "Admin Panel navigation is already visible."
                );

                System.out.println(
                        "Administrator login confirmed."
                );

                return;
            }

            // Otherwise, check the account menu or responsive menu.
            WebElement existingAdminOption =
                    findVisibleElement(adminPanelLink);

            if (existingAdminOption == null) {

                System.out.println(
                        "Admin Panel option is not currently visible."
                );

                openAccountOrMobileMenu();
            }

            // Do not depend on button.user-pill being visible.
            waitForAdminPanelOption();

            System.out.println(
                    "Admin Panel option found."
            );

            System.out.println(
                    "Administrator login confirmed."
            );

        } catch (TimeoutException | NoSuchElementException e) {

            System.out.println(
                    "\n========== ADMIN LOGIN DIAGNOSTICS =========="
            );

            System.out.println(
                    "Current URL: " + driver.getCurrentUrl()
            );

            System.out.println("Page content:");

            try {

                System.out.println(
                        driver.findElement(By.tagName("body")).getText()
                );

            } catch (Exception ignored) {

                System.out.println(
                        "Could not retrieve page content."
                );
            }

            System.out.println(
                    "Visible navigation controls:"
            );

            inspectNavigation();

            System.out.println(
                    "========== END ADMIN LOGIN DIAGNOSTICS =========="
            );

            throw new AssertionError(
                    "Admin login failed or Admin Panel access was not found.",
                    e
            );
        }
    }

    // ==========================================
    // OPEN ADMIN PANEL
    // ==========================================

    private void openAdminPanelIfRequired() {

        waitForPage();

        // Check for actual Admin Panel navigation,
        // not just the dashboard URL.

        if (isAdminPanelNavigationVisible()) {

            System.out.println(
                    "Admin Panel navigation is already visible."
            );

            return;
        }

        System.out.println(
                "Admin Panel navigation not found. Checking account/mobile menu."
        );

        WebElement existingAdminOption =
                findVisibleElement(adminPanelLink);

        if (existingAdminOption == null) {

            openAccountOrMobileMenu();
        }

        WebElement adminPanelButton =
                waitForAdminPanelOption();

        adminPanelButton.click();

        wait.until(currentDriver ->
                isAdminPanelNavigationVisible()
        );

        System.out.println(
                "Admin Panel opened successfully."
        );
    }

    // ==========================================
    // OPEN USERS PAGE
    // ==========================================

    public void openUsers() {

        System.out.println(
                "\n========== OPENING ADMIN USER MANAGEMENT =========="
        );

        openAdminPanelIfRequired();

        By usersButton = By.xpath(
                "//*[self::button or self::a or @role='button']" +
                        "[contains(normalize-space(.),'Users')]"
        );

        WebElement users = wait.until(
                ExpectedConditions.elementToBeClickable(
                        usersButton
                )
        );

        users.click();

        System.out.println("Users navigation button clicked.");

        wait.until(currentDriver -> {

            try {

                String pageText = currentDriver.findElement(
                        By.tagName("body")
                ).getText();

                return pageText.contains("User Management");

            } catch (StaleElementReferenceException |
                     NoSuchElementException e) {

                return false;
            }
        });

        System.out.println("Users section opened successfully.");

        System.out.println("\n========== USERS PAGE ==========");
        System.out.println(getPageText());
        System.out.println("========== END USERS PAGE ==========");
    }

    // ==========================================
    // OPEN OTHER DASHBOARD NAVIGATION
    // ==========================================

    private void clickNavigationItem(String requestedText) {

        System.out.println(
                "\n========== OPENING " +
                        requestedText.toUpperCase() +
                        " =========="
        );

        By navigationButton = By.xpath(
                "//*[self::button or self::a or @role='button']" +
                        "[contains(normalize-space(.),'" +
                        requestedText + "')]"
        );

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(
                        navigationButton
                )
        );

        button.click();

        wait.until(currentDriver -> {

            try {

                String pageText = currentDriver.findElement(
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
    // OPEN APPROVALS PAGE
    // ==========================================

    public void openApprovals() {

        System.out.println(
                "\n========== OPENING APPROVALS =========="
        );

        openAdminPanelIfRequired();

        clickNavigationItem("Approvals");

        waitForPage();

        System.out.println("Approvals page opened.");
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
                ExpectedConditions.visibilityOfElementLocated(
                        searchField
                )
        );

        search.clear();
        search.sendKeys(userEmail);

        System.out.println("Searching for: " + userEmail);

        By userRow = By.xpath(
                "//tr[.//*[normalize-space()='" + userEmail + "']]"
        );

        WebElement row = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        userRow
                )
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

            WebDriverWait alertWait = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(5)
            );

            Alert alert = alertWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            System.out.println(
                    "Approval response: " + alert.getText()
            );

            alert.accept();

        } catch (TimeoutException e) {

            System.out.println(
                    "No confirmation alert displayed."
            );
        }

        System.out.println(
                "Approval action completed for: " + userEmail
        );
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
                ExpectedConditions.visibilityOfElementLocated(
                        userRow
                )
        );

        System.out.println("User row found:");
        System.out.println(row.getText());

        By roleDropdown = By.xpath(
                "//tr[.//*[normalize-space()='" + newUserEmail + "']]" +
                        "/td[4]//select"
        );

        WebElement roleElement = wait.until(
                ExpectedConditions.elementToBeClickable(
                        roleDropdown
                )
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

        System.out.println(
                "\n========== LOGGING OUT =========="
        );

        By backToWebsite = By.xpath(
                "//button[contains(.,'Back to Website')]"
        );

        List<WebElement> backButtons =
                driver.findElements(backToWebsite);

        if (!backButtons.isEmpty()
                && backButtons.get(0).isDisplayed()) {

            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            backToWebsite
                    )
            ).click();

            System.out.println("Returned to the main website.");
        }

        // Open the desktop account menu or mobile navigation.
        openAccountOrMobileMenu();

        System.out.println(
                "Searching for a visible Logout / Log Out / Sign Out option."
        );

        WebElement logoutOption = wait.until(
                currentDriver -> findVisibleElement(logoutButton)
        );

        System.out.println(
                "Logout option found: " + logoutOption.getText()
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(logoutOption)
        );

        logoutOption.click();

        System.out.println("Logout option clicked.");

        // Handle an optional logout confirmation.
        try {

            WebDriverWait alertWait = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(5)
            );

            Alert alert = alertWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            System.out.println(
                    "Logout confirmation: " + alert.getText()
            );

            alert.accept();

        } catch (TimeoutException e) {

            System.out.println(
                    "No logout confirmation appeared."
            );
        }

        // Verify that the administrator session has ended.
        wait.until(currentDriver -> {

            try {

                WebElement accountButton =
                        findVisibleElement(accountMenu);

                if (accountButton != null) {

                    String buttonText =
                            accountButton.getText().toLowerCase();

                    if (buttonText.contains("login")
                            || buttonText.contains("sign in")) {

                        return true;
                    }
                }

                // Responsive layout: check whether the mobile
                // navigation button is available again.
                return findVisibleElement(mobileMenuButton) != null;

            } catch (StaleElementReferenceException e) {

                return false;
            }
        });

        System.out.println(
                "Administrator successfully logged out."
        );

        System.out.println(
                "========== END LOGOUT =========="
        );
    }

    // ==========================================
    // VERIFY ADMIN ROLE
    // ==========================================

    public boolean isAdminRoleDisplayed() {

        System.out.println(
                "\n========== VERIFYING ADMIN ROLE =========="
        );

        try {

            // The Admin Panel option may be in the desktop account
            // dropdown or in the collapsed mobile navigation.
            WebElement existingAdminOption =
                    findVisibleElement(adminPanelLink);

            if (existingAdminOption == null) {

                openAccountOrMobileMenu();
            }

            WebElement adminPanel =
                    waitForAdminPanelOption();

            boolean displayed = adminPanel.isDisplayed();

            if (displayed) {

                System.out.println(
                        "Admin Panel is visible after login."
                );

                return true;
            }

            return false;

        } catch (TimeoutException e) {

            System.out.println(
                    "Admin Panel was not found after login."
            );

            inspectNavigation();

            return false;

        } catch (Exception e) {

            System.out.println(
                    "Admin role verification failed: " +
                            e.getMessage()
            );

            return false;
        }
    }

    // ==========================================
    // INSPECT ADMIN NAVIGATION
    // ==========================================

    public void inspectNavigation() {

        System.out.println(
                "\n========== NAVIGATION DIAGNOSTICS =========="
        );

        System.out.println(
                "Current URL: " + driver.getCurrentUrl()
        );

        System.out.println("\nPAGE TEXT:");
        System.out.println(getPageText());

        System.out.println("\nVISIBLE NAVIGATION CONTROLS:");

        List<WebElement> elements = driver.findElements(
                By.cssSelector(
                        "button, a, [role='button'], [role='menuitem']"
                )
        );

        for (WebElement element : elements) {

            try {

                if (element.isDisplayed()) {

                    System.out.println("--------------------------------");
                    System.out.println("Tag: " + element.getTagName());
                    System.out.println("Text: " + element.getText());

                    System.out.println(
                            "Class: " + element.getAttribute("class")
                    );

                    System.out.println(
                            "HTML: " + element.getAttribute("outerHTML")
                    );
                }

            } catch (StaleElementReferenceException ignored) {
                // Ignore elements refreshed during inspection.
            }
        }

        System.out.println(
                "========== END NAVIGATION DIAGNOSTICS =========="
        );
    }
}