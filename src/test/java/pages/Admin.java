
package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class Admin {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==========================================
    // LOCATORS
    // ==========================================

    private final By accountMenu =
            By.cssSelector("button.user-pill");

    private final By adminPanelButton =
            By.xpath(
                    "//button[contains(@class,'nav-dropdown-item')" +
                            " and contains(normalize-space(),'Admin Panel')]"
            );

    private final By usersButton =
            By.xpath(
                    "//button[contains(normalize-space(.), 'Users') " +
                            "and not(contains(normalize-space(.), 'Manage Users'))]"
            );

    private final By approvalsButton =
            By.xpath(
                    "//button[contains(normalize-space(.), 'Approvals')]"
            );

    private final By backToWebsiteButton =
            By.xpath(
                    "//button[contains(normalize-space(.), 'Back to Website')]"
            );

    private final By body =
            By.tagName("body");

    private final By approvalSearchInput =
            By.cssSelector(
                    "input[placeholder='Search by name or email...']"
            );

    private final By usersSearchInput =
            By.cssSelector(
                    "input[placeholder*='Search users']"
            );

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Admin(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(20)
        );
    }

    // ==========================================
    // CLICK WITH RETRY
    // ==========================================

    private void clickWithRetry(By locator) {

        int attempts = 0;

        while (attempts < 3) {

            try {

                WebElement element = wait.until(
                        ExpectedConditions.elementToBeClickable(locator)
                );

                element.click();

                return;

            } catch (StaleElementReferenceException e) {

                attempts++;

                System.out.println(
                        "Element became stale. Retrying click: " + attempts
                );
            }
        }

        throw new RuntimeException(
                "Could not click element after 3 attempts: " + locator
        );
    }

    // ==========================================
    // CHECK ADMIN DASHBOARD
    // ==========================================

    public boolean isDashboardDisplayed() {

        boolean usersVisible =
                !driver.findElements(usersButton).isEmpty();

        boolean approvalsVisible =
                !driver.findElements(approvalsButton).isEmpty();

        return usersVisible || approvalsVisible;
    }

    // ==========================================
    // OPEN ADMIN DASHBOARD
    // ==========================================

    public void openAdminDashboard() {

        System.out.println(
                "\n========== OPENING ADMIN DASHBOARD =========="
        );

        if (isDashboardDisplayed()) {

            System.out.println("Admin dashboard is already open.");

            return;
        }

        clickWithRetry(accountMenu);

        System.out.println("Account menu opened.");

        clickWithRetry(adminPanelButton);

        System.out.println("Admin Panel clicked.");

        wait.until(driver ->
                !driver.findElements(usersButton).isEmpty()
                        || !driver.findElements(approvalsButton).isEmpty()
        );

        System.out.println("Admin dashboard opened successfully.");

        System.out.println(
                "========== END ADMIN DASHBOARD =========="
        );
    }

    // ==========================================
    // OPEN USERS
    // ==========================================

    public void openUsers() {

        System.out.println(
                "\n========== OPENING USERS =========="
        );

        if (!isDashboardDisplayed()) {

            openAdminDashboard();
        }

        wait.until(
                ExpectedConditions.presenceOfElementLocated(body)
        );

        clickWithRetry(usersButton);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        usersSearchInput
                )
        );

        System.out.println("Users section opened successfully.");

        System.out.println(
                "========== END OPEN USERS =========="
        );
    }

    // ==========================================
    // INSPECT ADMIN NAVIGATION
    // ==========================================

    public void inspectNavigation() {

        System.out.println(
                "\n========== INSPECTING ADMIN NAVIGATION =========="
        );

        if (!isDashboardDisplayed()) {

            openAdminDashboard();
        }

        wait.until(
                ExpectedConditions.presenceOfElementLocated(body)
        );

        System.out.println(
                "\nCurrent URL: " + driver.getCurrentUrl()
        );

        System.out.println(
                "\n========== VISIBLE BUTTONS =========="
        );

        List<WebElement> buttons =
                driver.findElements(By.tagName("button"));

        for (WebElement button : buttons) {

            if (button.isDisplayed()) {

                System.out.println(
                        "BUTTON TEXT: [" + button.getText() + "]"
                );

                System.out.println(
                        "BUTTON HTML: " +
                                button.getAttribute("outerHTML")
                );
            }
        }

        System.out.println(
                "\n========== VISIBLE LINKS =========="
        );

        List<WebElement> links =
                driver.findElements(By.tagName("a"));

        for (WebElement link : links) {

            if (link.isDisplayed()) {

                System.out.println(
                        "LINK TEXT: [" + link.getText() + "]"
                );

                System.out.println(
                        "LINK HTML: " +
                                link.getAttribute("outerHTML")
                );
            }
        }

        System.out.println(
                "\nNavigation inspection complete."
        );

        System.out.println(
                "========== END INSPECTION =========="
        );
    }

    // ==========================================
    // OPEN APPROVALS
    // ==========================================

    public void openApprovals() {

        System.out.println(
                "\n========== OPENING APPROVALS =========="
        );

        if (!isDashboardDisplayed()) {

            openAdminDashboard();
        }

        clickWithRetry(approvalsButton);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        approvalSearchInput
                )
        );

        System.out.println(
                "Approvals page opened successfully."
        );

        System.out.println(
                "========== END APPROVALS =========="
        );
    }

    // ==========================================
    // APPROVE USER
    // ==========================================

    public void approveUser(String userEmail) {

        System.out.println(
                "\n========== APPROVING NEW USER =========="
        );

        System.out.println("User email: " + userEmail);

        openApprovals();

        WebElement searchField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        approvalSearchInput
                )
        );

        searchField.clear();
        searchField.sendKeys(userEmail);

        System.out.println(
                "Searching for: " + userEmail
        );

        By userRowLocator = By.xpath(
                "//tr[.//td[normalize-space()='" + userEmail + "']]"
        );

        WebElement userRow = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        userRowLocator
                )
        );

        System.out.println("User found in Approvals.");

        System.out.println(
                "User row: " + userRow.getText()
        );

        By approveButtonLocator = By.xpath(
                ".//button[contains(normalize-space(.), 'Approve')]"
        );

        WebElement approveButton =
                userRow.findElement(approveButtonLocator);

        wait.until(
                ExpectedConditions.elementToBeClickable(approveButton)
        );

        System.out.println(
                "Approve button found: " + approveButton.getText()
        );

        approveButton.click();

        System.out.println("Approve button clicked.");

        System.out.println(
                "========== END USER APPROVAL =========="
        );
    }

    // ==========================================
    // PROMOTE USER TO ADMIN
    // ==========================================

    public void promoteUserToAdmin(String userEmail) {

        System.out.println(
                "\n========== PROMOTING USER TO ADMIN =========="
        );

        try {

            // STEP 1: Open Users section

            openUsers();

            // STEP 2: Find search field

            WebElement search = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            usersSearchInput
                    )
            );

            // STEP 3: Search for user

            search.clear();
            search.sendKeys(userEmail);

            System.out.println(
                    "Searching for: " + userEmail
            );

            // STEP 4: Find user row

            By userRow = By.xpath(
                    "//tr[contains(.,'" + userEmail + "')]"
            );

            WebElement row = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            userRow
                    )
            );

            System.out.println("User row found.");

            System.out.println(
                    "User details: " + row.getText()
            );

            // STEP 5: Find dropdowns

            List<WebElement> dropdowns =
                    row.findElements(By.tagName("select"));

            System.out.println(
                    "Number of dropdowns: " + dropdowns.size()
            );

            if (dropdowns.size() < 2) {

                throw new RuntimeException(
                        "Expected at least 2 dropdowns, but found " +
                                dropdowns.size()
                );
            }

            // STEP 6: Select second dropdown (Role)

            WebElement roleDropdown = dropdowns.get(1);

            Select roleSelect = new Select(roleDropdown);

            System.out.println(
                    "Current role: " +
                            roleSelect.getFirstSelectedOption().getText()
            );

            roleSelect.selectByValue("admin");

            System.out.println("Admin role selected.");

            // STEP 7: Accept first confirmation alert

            wait.until(
                    ExpectedConditions.alertIsPresent()
            );

            Alert confirmationAlert =
                    driver.switchTo().alert();

            String confirmationMessage =
                    confirmationAlert.getText();

            System.out.println(
                    "Role confirmation: " + confirmationMessage
            );

            confirmationAlert.accept();

            System.out.println(
                    "Role confirmation accepted."
            );

            // STEP 8: Accept second success alert

            wait.until(
                    ExpectedConditions.alertIsPresent()
            );

            Alert successAlert =
                    driver.switchTo().alert();

            String successMessage =
                    successAlert.getText();

            System.out.println(
                    "Promotion result: " + successMessage
            );

            successAlert.accept();

            System.out.println(
                    "Success alert accepted."
            );

            // STEP 9: Verify success message

            if (!successMessage.toLowerCase().contains("successfully")) {

                throw new RuntimeException(
                        "Promotion was not confirmed: " +
                                successMessage
                );
            }

            // STEP 10: Verify selected role

            wait.until(driver -> {

                try {

                    WebElement refreshedRow =
                            driver.findElement(userRow);

                    List<WebElement> currentDropdowns =
                            refreshedRow.findElements(
                                    By.tagName("select")
                            );

                    if (currentDropdowns.size() < 2) {

                        return false;
                    }

                    Select currentRoleSelect =
                            new Select(currentDropdowns.get(1));

                    String selectedRole =
                            currentRoleSelect
                                    .getFirstSelectedOption()
                                    .getAttribute("value");

                    return "admin".equals(selectedRole);

                } catch (
                        NoSuchElementException |
                        StaleElementReferenceException e
                ) {

                    return false;
                }
            });

            System.out.println(
                    "SUCCESS: User role changed to Admin."
            );

            System.out.println(
                    "User email: " + userEmail
            );

        } catch (Exception e) {

            System.out.println(
                    "Promotion failed: " + e.getMessage()
            );

            throw new RuntimeException(
                    "Could not promote user to Admin.",
                    e
            );
        }

        System.out.println(
                "========== END USER PROMOTION =========="
        );
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    public void logout() {

        System.out.println(
                "\n========== ADMIN LOGOUT =========="
        );

        // STEP 1: Return to main website

        WebElement backButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        backToWebsiteButton
                )
        );

        backButton.click();

        System.out.println(
                "Returned to the main website."
        );

        // STEP 2: Open account menu

        WebElement menuButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        accountMenu
                )
        );

        menuButton.click();

        System.out.println(
                "Account menu opened."
        );

        // STEP 3: Locate Logout button

        By logoutButtonLocator = By.xpath(
                "//button[contains(@class,'nav-dropdown-item') " +
                        "and .//span[normalize-space()='Logout']]"
        );

        WebElement logout = wait.until(
                ExpectedConditions.elementToBeClickable(
                        logoutButtonLocator
                )
        );

        logout.click();

        System.out.println(
                "Logout button clicked."
        );

        // STEP 4: Accept confirmation

        Alert alert = wait.until(
                ExpectedConditions.alertIsPresent()
        );

        System.out.println(
                "Logout confirmation: " + alert.getText()
        );

        alert.accept();

        System.out.println(
                "Logout confirmation accepted."
        );

        // STEP 5: Verify logout

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        accountMenu
                )
        );

        System.out.println(
                "Administrator logout verified."
        );

        System.out.println(
                "========== END ADMIN LOGOUT =========="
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

            WebElement userPill = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            accountMenu
                    )
            );

            String displayedText = userPill.getText();

            System.out.println(
                    "Account menu text: " + displayedText
            );

            boolean isAdmin = displayedText
                    .toLowerCase()
                    .contains("admin");

            System.out.println(
                    "Admin role displayed: " + isAdmin
            );

            return isAdmin;

        } catch (Exception e) {

            System.out.println(
                    "Could not verify Admin role: " + e.getMessage()
            );

            return false;
        }
    }

    public void inspectLoggedInUserMenu() {

        System.out.println("\n========== INSPECTING LOGGED-IN USER ==========");

        WebElement userPill = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("button.user-pill")
                )
        );

        System.out.println("Account button HTML:");
        System.out.println(userPill.getAttribute("outerHTML"));

        userPill.click();

        System.out.println("\nVisible page text after opening account menu:");
        System.out.println(
                driver.findElement(By.tagName("body")).getText()
        );

        System.out.println("\nVisible buttons and links:");

        for (WebElement element :
                driver.findElements(By.cssSelector("button, a, [role='menuitem']"))) {

            if (element.isDisplayed()) {

                String text = element.getText().trim();

                if (!text.isEmpty()) {
                    System.out.println(
                            "TEXT: " + text
                                    + " | HTML: "
                                    + element.getAttribute("outerHTML")
                    );
                }
            }
        }

        System.out.println("========== END USER INSPECTION ==========");
    }

}
