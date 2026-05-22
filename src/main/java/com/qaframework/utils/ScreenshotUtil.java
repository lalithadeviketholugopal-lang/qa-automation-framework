package com.qaframework.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtil - captures full-page screenshots.
 *
 * Used in BaseTest's @AfterMethod to automatically take a screenshot
 * whenever a test fails. The screenshot is then embedded into the
 * Extent Report for easy debugging.
 *
 * KEY FIX for debugging flaky tests:
 * Without screenshots on failure, you're guessing what went wrong.
 * With screenshots, you can see exactly what the UI looked like when
 * the test failed - invalid state, missing element, wrong page, etc.
 */
public class ScreenshotUtil {

    private static final String SCREENSHOT_DIR =
            ConfigReader.get("screenshotPath");

    private ScreenshotUtil() { /* Utility class */ }

    /**
     * Takes a screenshot and saves it to the screenshots folder.
     *
     * @param driver   - the active WebDriver
     * @param testName - used as the filename prefix
     * @return absolute path to the saved screenshot file
     */
    public static String takeScreenshot(WebDriver driver, String testName) {
        // Ensure the output directory exists
        File screenshotDir = new File(SCREENSHOT_DIR);
        if (!screenshotDir.exists()) {
            screenshotDir.mkdirs();
        }

        // Timestamped filename avoids overwriting previous failures
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName  = SCREENSHOT_DIR + testName + "_" + timestamp + ".png";

        try {
            // Capture the screenshot from the WebDriver
            File screenshot = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            // Copy to our output path
            Files.copy(screenshot.toPath(), Paths.get(fileName));
            System.out.println("Screenshot saved: " + fileName);
            return fileName;

        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
            return null;
        }
    }
}
