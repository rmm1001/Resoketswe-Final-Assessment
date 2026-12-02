
package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

public class DriverFactory {

    private static WebDriver driver;

    public static WebDriver getDriver() {

        // Reuse the existing browser session if one is already running.
        if (driver == null) {

            ChromeOptions options = new ChromeOptions();

            // Browser configuration
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--remote-allow-origins=*");

            // Enable headless mode only when requested by GitHub Actions.
            String headless = System.getenv("HEADLESS");

            if ("true".equalsIgnoreCase(headless)) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
            }

            // Start Chrome
            driver = new ChromeDriver(options);

            // Set default browser timeouts
            driver.manage().timeouts()
                    .implicitlyWait(Duration.ofSeconds(0));

            driver.manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(60));

            driver.manage().timeouts()
                    .scriptTimeout(Duration.ofSeconds(30));

            // Maximise the browser window when running locally.
            if (!"true".equalsIgnoreCase(headless)) {
                driver.manage().window().maximize();
            }

            System.out.println("Chrome browser started successfully.");
            System.out.println("Headless mode: " + headless);
            System.out.println("Current browser URL: " + driver.getCurrentUrl());
        }

        return driver;
    }

    public static void quitDriver() {

        if (driver != null) {

            try {
                driver.quit();
                System.out.println("Chrome browser closed successfully.");

            } catch (Exception e) {
                System.out.println("Could not close Chrome browser: "
                        + e.getMessage());

            } finally {
                driver = null;
            }
        }
    }
}
