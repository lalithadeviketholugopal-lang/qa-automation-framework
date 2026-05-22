package com.qaframework.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverManager - manages WebDriver lifecycle using ThreadLocal.
 *
 * ThreadLocal ensures each test thread gets its own driver instance,
 * which is essential for parallel test execution and eliminates
 * flaky tests caused by shared state between threads.
 */
public class DriverManager {

    // ThreadLocal gives each thread its own WebDriver - no shared state
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    private DriverManager() {
        // Utility class - no instantiation
    }

    /** Returns the WebDriver for the current thread. */
    public static WebDriver getDriver() {
        return driverThread.get();
    }

    /**
     * Initialises a browser based on config.properties "browser" key.
     * Supports: chrome, firefox (headless by default for CI/CD).
     */
    public static void initDriver(String browser) {
        WebDriver driver;

        switch (browser.toLowerCase().trim()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--headless");      // CI-friendly
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "chrome-headed":
                // Use this locally when you want to see the browser
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver(getHeadedChromeOptions());
                break;

            default: // chrome (headless - for Jenkins/CI)
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver(getHeadlessChromeOptions());
                break;
        }

        driver.manage().window().maximize();

        // Implicit wait as a safety net - prefer explicit waits in tests
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));

        driverThread.set(driver);
    }

    /** Quits the browser and removes the driver from the thread. */
    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            driver.quit();
            driverThread.remove();   // Prevents memory leaks in thread pools
        }
    }

    //Private Helpers

    private static ChromeOptions getHeadlessChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--headless",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080",
                "--disable-extensions",
                "--disable-popup-blocking",
                //Flaky test fixes
                "--disable-infobars",           // Hides "Chrome is being controlled"
                "--disable-notifications",      // Suppresses browser popups
                "--remote-allow-origins=*"      // Avoids CORS errors in newer Chrome
        );
        return options;
    }

    private static ChromeOptions getHeadedChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--start-maximized",
                "--disable-infobars",
                "--disable-notifications",
                "--disable-popup-blocking",
                "--remote-allow-origins=*"
        );
        return options;
    }
}