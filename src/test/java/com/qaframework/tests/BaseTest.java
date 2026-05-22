package com.qaframework.tests;

import com.aventstack.extentreports.Status;
import com.qaframework.utils.ConfigReader;
import com.qaframework.utils.DriverManager;
import com.qaframework.utils.ExtentReportManager;
import com.qaframework.utils.ScreenshotUtil;
import com.qaframework.utils.WaitUtils;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest - parent class for ALL test classes.
 *
 * Handles:
 *  - WebDriver lifecycle (init before test, quit after)
 *  - Extent Report lifecycle (create node before, update after)
 *  - Screenshot on failure (embedded in Extent Report)
 *  - RetryListener is declared in testng.xml, not here
 *
 * Every test class extends BaseTest and uses 'driver' directly.
 */
public class BaseTest {

    // Protected so subclasses can access it without getDriver() call
    protected WebDriver driver;

    //Suite Level

    @BeforeSuite(alwaysRun = true)
    public void setUpReport() {
        ExtentReportManager.initReport();
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        ExtentReportManager.flushReport();
    }

    //Method Level

    /**
     * Runs before each test method.
     *
     * alwaysRun = true ensures this runs even if a group is excluded,
     * so the driver is always properly initialised.
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp(java.lang.reflect.Method method) {
        String testName = method.getName();
        String description = method.isAnnotationPresent(Test.class)
                ? method.getAnnotation(Test.class).description()
                : "";
        ExtentReportManager.createTest(testName, description);

        String browser = ConfigReader.get("browser");
        DriverManager.initDriver(browser);
        driver = DriverManager.getDriver();
        driver.get(ConfigReader.get("baseUrl"));

        // <- ADD THESE TWO LINES:
        WaitUtils.waitForPageLoad(driver);
        WaitUtils.waitForVisibility(driver,
                org.openqa.selenium.By.name("username")); // wait for login page to be ready

        ExtentReportManager.getTest().log(Status.INFO,
                "Browser launched: " + browser);
    }

    /**
     * Runs after each test method.
     *
     * ITestResult gives us pass/fail/skip status.
     * On failure: screenshot is taken and embedded in the Extent Report.
     * alwaysRun = true ensures browser always closes, even after assertion errors.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        switch (result.getStatus()) {
            case ITestResult.FAILURE:
                //Check driver is still alive before screenshotting
                String screenshotPath = null;
                if (driver != null && DriverManager.getDriver() != null) {
                    try {
                        screenshotPath = ScreenshotUtil.takeScreenshot(driver, result.getName());
                    } catch (Exception e) {
                        System.err.println("Screenshot skipped (driver already closed): " + e.getMessage());
                    }
                }
                ExtentReportManager.getTest().log(Status.FAIL,
                        "Test FAILED: " + result.getThrowable().getMessage());
                if (screenshotPath != null) {
                    try {
                        ExtentReportManager.getTest()
                                .addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
                    } catch (Exception e) {
                        System.err.println("Screenshot embed failed: " + e.getMessage());
                    }
                }
                break;
            case ITestResult.SKIP:
                ExtentReportManager.getTest().log(Status.SKIP,
                        "Test SKIPPED");
                break;
            case ITestResult.SUCCESS:
                ExtentReportManager.getTest().log(Status.PASS, "Test PASSED");
                break;
        }
        DriverManager.quitDriver();
    }
}
