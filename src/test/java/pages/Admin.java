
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

    private final By dashboardHeading = By.xpath(
            "//*[contains(normalize-space(.),'Admin Dashboard')]"
    );

    private final By logoutButton = By.xpath(
            "//*[self::a or self::button][contains(" +
                    "translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ'," +
                    "'abcdefghijklmnopqrstuvwxyz'),'logout')]"
    );

    public Admin(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(20)
        );
    }

    public boolean isDashboardDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        dashboardHeading
                )
        ).isDisplayed();
    }

    // ==========================================
    // OPEN USERS PAGE
    // ==========================================

    public void openUsers() {

        System.out.println("\n========== OPENING ADMIN USER MANAGEMENT ==========");

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(20));

        // STEP 1: Open account menu
        By accountMenu = By.cssSelector("button.user-pill");

        freshWait.until(
                ExpectedConditions.elementToBeClickable(accountMenu)
        ).click();

        System.out.println("Account menu opened.");

        // STEP 2: Print the account menu contents
        System.out.println("\n========== ACCOUNT MENU CONTENTS ==========");

        System.out.println(
                "PAGE TEXT:\n" +
                        driver.findElement(By.tagName("body")).getText()
        );

        List<WebElement> menuElements =
                driver.findElements(
                        By.cssSelector(
                                "button, a, [role='menuitem']"
                        )
                );

        for (WebElement element : menuElements) {

            if (element.isDisplayed()) {

                System.out.println(
                        "MENU ITEM: " +
                                element.getText() +
                                "\nHTML: " +
                                element.getAttribute("outerHTML")
                );
            }
        }

        System.out.println("========== END ACCOUNT MENU ==========");

        // STEP 3: Find Admin Panel
        By adminPanelButton = By.xpath(
                "//button[contains(@class,'nav-dropdown-item') " +
                        "and contains(normalize-space(.),'Admin Panel')]"
        );

        freshWait.until(
                ExpectedConditions.elementToBeClickable(adminPanelButton)
        ).click();

        System.out.println("Admin Panel selected.");

        // STEP 4: Allow the page to update and print what loaded
        freshWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        System.out.println("\n========== AFTER CLICKING ADMIN PANEL ==========");

        System.out.println("CURRENT URL: " + driver.getCurrentUrl());

        System.out.println(
                "PAGE TEXT:\n" +
                        driver.findElement(By.tagName("body")).getText()
        );

        System.out.println("\nVISIBLE BUTTONS:");

        List<WebElement> buttons =
                driver.findElements(By.tagName("button"));

        for (WebElement button : buttons) {

            if (button.isDisplayed()) {

                System.out.println(
                        "BUTTON TEXT: " + button.getText() +
                                " | HTML: " +
                                button.getAttribute("outerHTML")
                );
            }
        }

        System.out.println("========== END ADMIN PANEL INSPECTION ==========");
    }

    // ==========================================
    // OPEN APPROVALS PAGE
    // ==========================================

    public void openApprovals() {

        System.out.println("\n========== OPENING APPROVALS ==========");

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        By approvalsButton = By.xpath(
                "//button[contains(.,'Approvals')]"
        );

        WebElement button = freshWait
                .ignoring(StaleElementReferenceException.class)
                .until(
                        ExpectedConditions.elementToBeClickable(
                                approvalsButton
                        )
                );

        button.click();

        freshWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        freshWait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//*[contains(.,'User Approvals')]")
                )
        );

        System.out.println("Approvals page opened successfully.");

        System.out.println(
                driver.findElement(By.tagName("body")).getText()
        );
    }

    // ==========================================
    // APPROVE NEW USER
    // ==========================================

    public void approveUser(String userEmail) {

        System.out.println("\n========== APPROVING NEW USER ==========");

        openApprovals();

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        By searchField = By.cssSelector(
                "input[placeholder='Search by name or email...']"
        );

        WebElement search = freshWait.until(
                ExpectedConditions.visibilityOfElementLocated(searchField)
        );

        search.clear();
        search.sendKeys(userEmail);

        System.out.println("Searching for: " + userEmail);

        By userRow = By.xpath(
                "//tr[.//td[normalize-space()='" + userEmail + "']]"
        );

        WebElement row = freshWait.until(
                ExpectedConditions.visibilityOfElementLocated(userRow)
        );

        System.out.println("New user found: " + userEmail);
        System.out.println("User details: " + row.getText());

        By approveButton = By.xpath(
                ".//button[contains(normalize-space(.),'Approve')]"
        );

        WebElement approve = row.findElement(approveButton);

        freshWait.until(
                ExpectedConditions.elementToBeClickable(approve)
        );

        approve.click();

        System.out.println("Approve button clicked.");

        try {

            WebDriverWait alertWait =
                    new WebDriverWait(driver, Duration.ofSeconds(3));

            alertWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            System.out.println(
                    "Approval alert: " +
                            driver.switchTo().alert().getText()
            );

            driver.switchTo().alert().accept();

        } catch (org.openqa.selenium.TimeoutException e) {

            System.out.println("No confirmation alert displayed.");
        }

        freshWait.until(
                ExpectedConditions.invisibilityOfElementLocated(userRow)
        );

        System.out.println(
                "SUCCESS: User approval verified for " + userEmail
        );
    }

    // ==========================================
    // INSPECT USERS PAGE CONTROLS
    // ==========================================


    public void inspectUsersPage() {

        System.out.println("\n========== USERS PAGE INSPECTION ==========");

        // Wait until the page has finished loading
        wait.until(driver ->
                ((org.openqa.selenium.JavascriptExecutor) driver)
                        .executeScript("return document.readyState")
                        .equals("complete")
        );

        // Allow the application to render its user data
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        ));

        System.out.println("\nCURRENT URL:");
        System.out.println(driver.getCurrentUrl());

        System.out.println("\n========== PAGE TEXT ==========");
        System.out.println(
                driver.findElement(By.tagName("body")).getText()
        );

        System.out.println("\n========== BUTTONS ==========");

        for (WebElement element :
                driver.findElements(By.tagName("button"))) {
            System.out.println(element.getAttribute("outerHTML"));
        }

        System.out.println("\n========== INPUTS ==========");

        for (WebElement element :
                driver.findElements(By.tagName("input"))) {
            System.out.println(element.getAttribute("outerHTML"));
        }

        System.out.println("\n========== SELECT ELEMENTS ==========");

        for (WebElement element :
                driver.findElements(By.tagName("select"))) {
            System.out.println(element.getAttribute("outerHTML"));
        }

        System.out.println("\n========== TABLE ROWS ==========");

        for (WebElement element :
                driver.findElements(By.tagName("tr"))) {
            System.out.println(element.getText());
            System.out.println(element.getAttribute("outerHTML"));
        }

        System.out.println("\n========== END USERS PAGE INSPECTION ==========");
    }

    // ==========================================
    // PROMOTE USER TO ADMIN
    // ==========================================

    public void promoteUserToAdmin(String newUserEmail) {

        System.out.println("\n========== PROMOTING USER TO ADMIN ==========");

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        // STEP 1: Open Users section.
        By usersButton = By.xpath(
                "//button[.//span[normalize-space()='👥'] " +
                        "and contains(normalize-space(.), 'Users')]"
        );

        freshWait.until(
                ExpectedConditions.elementToBeClickable(usersButton)
        ).click();

        System.out.println("Users section opened.");

        // STEP 2: Find the new user's row.
        By userRow = By.xpath(
                "//tr[.//*[normalize-space()='" + newUserEmail + "']]"
        );

        freshWait.until(
                ExpectedConditions.visibilityOfElementLocated(userRow)
        );

        // STEP 3: Find the role dropdown.
        By roleDropdown = By.xpath(
                "//tr[.//*[normalize-space()='" + newUserEmail + "']]" +
                        "/td[4]//select"
        );

        WebElement roleElement = freshWait.until(
                ExpectedConditions.elementToBeClickable(roleDropdown)
        );

        Select roleSelect = new Select(roleElement);

        System.out.println(
                "Current role: " +
                        roleSelect.getFirstSelectedOption().getText()
        );

        // STEP 4: Select Admin.
        roleSelect.selectByValue("admin");

        System.out.println("Admin role selected.");

        // STEP 5: Accept the role-change confirmation.
        Alert confirmation = freshWait.until(
                ExpectedConditions.alertIsPresent()
        );

        String confirmationMessage = confirmation.getText();

        System.out.println(
                "Role confirmation: " + confirmationMessage
        );

        confirmation.accept();

        System.out.println("Role change confirmation accepted.");

        // STEP 6: Wait for the success alert.
        Alert successAlert = freshWait.until(
                ExpectedConditions.alertIsPresent()
        );

        String successMessage = successAlert.getText();

        System.out.println(
                "Role update response: " + successMessage
        );

        // Confirm that the application reports a successful update.
        if (!successMessage.toLowerCase().contains("successfully")) {

            successAlert.accept();

            throw new AssertionError(
                    "The application did not confirm the Admin role update: "
                            + successMessage
            );
        }

        successAlert.accept();

        System.out.println("Success alert accepted.");

        // STEP 7: Wait until all alerts are closed.
        freshWait.until(driver -> {
            try {
                driver.switchTo().alert();
                return false;

            } catch (NoAlertPresentException e) {
                return true;
            }
        });

        System.out.println(
                "SUCCESS: Application confirmed Admin role assignment."
        );

        System.out.println(
                "User promoted: " + newUserEmail
        );

        System.out.println("========== END PROMOTION ==========");
    }


    // ==========================================
    // INSPECT PAGE AFTER LOGOUT
    // ==========================================

    public void inspectPageAfterLogout() {

        System.out.println("\n========== PAGE CONTENT AFTER LOGOUT ==========");

        System.out.println("Current URL: " + driver.getCurrentUrl());

        System.out.println("\n========== PAGE TEXT ==========");

        System.out.println(
                driver.findElement(By.tagName("body")).getText()
        );

        System.out.println("\n========== BUTTON DETAILS ==========");

        for (WebElement button : driver.findElements(By.tagName("button"))) {

            System.out.println(
                    "Button text: " + button.getText()
                            + " | HTML: " + button.getAttribute("outerHTML")
            );
        }

        System.out.println("\n========== INPUT DETAILS ==========");

        for (WebElement input : driver.findElements(By.tagName("input"))) {

            System.out.println(
                    "HTML: " + input.getAttribute("outerHTML")
            );
        }

        System.out.println("\n========== LINKS ==========");

        for (WebElement link : driver.findElements(By.tagName("a"))) {

            System.out.println(
                    "Text: " + link.getText()
                            + " | HREF: " + link.getAttribute("href")
            );
        }

        System.out.println("\n========== END LOGOUT INSPECTION ==========");
    }

// ==========================================
// LOGOUT
// ==========================================

    public void logout() {

        System.out.println("\n========== LOGGING OUT ==========");

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        By backToWebsite = By.xpath(
                "//button[contains(.,'Back to Website')]"
        );

        // Return to the main website if currently in Admin Dashboard
        if (!driver.findElements(backToWebsite).isEmpty()) {

            freshWait.until(
                    ExpectedConditions.elementToBeClickable(backToWebsite)
            ).click();

            System.out.println("Returned to the main website.");
        }

        By accountMenu = By.cssSelector("button.user-pill");

        // Wait for account menu
        WebElement accountButton = freshWait.until(
                ExpectedConditions.elementToBeClickable(accountMenu)
        );

        accountButton.click();

        System.out.println("Account menu opened.");

        // Click Logout
        freshWait.until(
                ExpectedConditions.elementToBeClickable(logoutButton)
        ).click();

        System.out.println("Logout clicked.");

        // Accept JavaScript confirmation if displayed
        try {

            WebDriverWait alertWait =
                    new WebDriverWait(driver, Duration.ofSeconds(5));

            alertWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            String alertMessage = driver.switchTo().alert().getText();

            System.out.println("Logout confirmation: " + alertMessage);

            driver.switchTo().alert().accept();

            System.out.println("Logout confirmation accepted.");

        } catch (org.openqa.selenium.TimeoutException e) {

            System.out.println("No logout confirmation alert appeared.");
        }

        // IMPORTANT:
        // The button remains visible after logout.
        // Its text changes from the logged-in user's name to Login.
        freshWait.until(driver -> {

            try {

                WebElement button = driver.findElement(accountMenu);

                return button.isDisplayed()
                        && button.getText().trim().contains("Login");

            } catch (StaleElementReferenceException |
                     org.openqa.selenium.NoSuchElementException e) {

                return false;
            }
        });

        System.out.println("Administrator successfully logged out.");

        // Inspect the public website after logout
        inspectPageAfterLogout();

        System.out.println("========== END LOGOUT ==========");
    }

    // ==========================================
    // VERIFY ADMIN ROLE
    // ==========================================

    public boolean isAdminRoleDisplayed() {

        System.out.println("\n========== FINAL ADMIN ROLE DIAGNOSTIC ==========");

        try {
            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(15));

            // Confirm that the page has loaded.
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // Find the account menu.
            List<WebElement> userMenus =
                    driver.findElements(By.cssSelector("button.user-pill"));

            System.out.println("Account menu buttons found: " + userMenus.size());

            if (userMenus.isEmpty()) {
                System.out.println("ERROR: No button.user-pill found.");

                System.out.println("Visible buttons on page:");

                for (WebElement button : driver.findElements(By.tagName("button"))) {
                    if (button.isDisplayed()) {
                        System.out.println(button.getText());
                        System.out.println(button.getAttribute("outerHTML"));
                    }
                }

                return false;
            }

            WebElement userMenu = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button.user-pill")
                    )
            );

            System.out.println("ACCOUNT MENU HTML:");
            System.out.println(userMenu.getAttribute("outerHTML"));

            // Click the account menu.
            userMenu.click();

            System.out.println("Account menu click attempted.");

            // Give the page a moment to update.
            Thread.sleep(1500);

            System.out.println("\nVISIBLE BUTTONS AFTER ACCOUNT MENU CLICK:");

            boolean adminPanelFound = false;

            List<WebElement> buttons =
                    driver.findElements(By.tagName("button"));

            for (WebElement button : buttons) {

                if (button.isDisplayed()) {

                    String buttonText = button.getText().trim();

                    System.out.println("BUTTON: " + buttonText);
                    System.out.println("HTML: " + button.getAttribute("outerHTML"));

                    if (buttonText.contains("Admin Panel")) {
                        adminPanelFound = true;
                    }
                }
            }

            System.out.println("\nAdmin Panel found: " + adminPanelFound);
            System.out.println("========== END ADMIN ROLE DIAGNOSTIC ==========");

            return adminPanelFound;

        } catch (Exception e) {

            System.out.println("DIAGNOSTIC ERROR: " + e.getMessage());
            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // INSPECT ADMIN DASHBOARD NAVIGATION
    // ==========================================

    public void inspectNavigation() {

        System.out.println("\n========== INSPECTING ADMIN NAVIGATION ==========");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        WebDriverWait freshWait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        freshWait.until(ExpectedConditions.urlContains("#dashboard"));
        freshWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        ));

        System.out.println("\n========== VISIBLE NAVIGATION ELEMENTS ==========");

        for (WebElement element : driver.findElements(
                By.cssSelector("button, a, [role='button'], [role='tab']")
        )) {
            try {
                if (element.isDisplayed()) {
                    System.out.println(
                            "TEXT: " + element.getText().trim()
                                    + " | TAG: " + element.getTagName()
                                    + " | HTML: " + element.getAttribute("outerHTML")
                    );
                }
            } catch (StaleElementReferenceException ignored) {
                // The dashboard may re-render while the navigation is inspected.
            }
        }

        System.out.println("========== END ADMIN NAVIGATION INSPECTION ==========");
    }

    // ==========================================
    // GET PAGE TEXT
    // ==========================================

    public String getPageText() {

        return driver.findElement(
                By.tagName("body")
        ).getText();
    }
}
