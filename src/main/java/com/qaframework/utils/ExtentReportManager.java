package com.qaframework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/**
 * ExtentReportManager - thread-safe Extent Reports setup.
 *
 * Uses ThreadLocal<ExtentTest> so parallel tests each write to their
 * own test node without overwriting each other's results.
 *
 * Usage in BaseTest:
 *   @BeforeSuite  -> ExtentReportManager.initReport()
 *   @BeforeMethod -> ExtentReportManager.createTest(testName)
 *   @AfterMethod  -> ExtentReportManager.getTest().pass/fail/skip
 *   @AfterSuite   -> ExtentReportManager.flushReport()
 */
public class ExtentReportManager {

    private static ExtentReports extent;

    // ThreadLocal ensures parallel tests don't share the same ExtentTest node
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ExtentReportManager() { /* Utility class */ }

    /** Call once in @BeforeSuite to initialise the report file. */
    public static void initReport() {
        String reportPath = ConfigReader.get("reportPath");

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setDocumentTitle("QA Automation Report");
        sparkReporter.config().setReportName("Lalitha Devi - Test Execution Report");
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setEncoding("UTF-8");
        sparkReporter.config().setTimeStampFormat("dd-MMM-yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // System info shown in the report header
        extent.setSystemInfo("Framework",    "Selenium + TestNG + Cucumber");
        extent.setSystemInfo("Author",       "Lalitha Devi Gopal");
        extent.setSystemInfo("Environment",  "OrangeHRM Demo");
        extent.setSystemInfo("Browser",      ConfigReader.get("browser"));
    }

    /**
     * Call in @BeforeMethod to create a test node for the current test.
     * The test name and description are shown in the HTML report.
     */
    public static void createTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        testThread.set(test);
    }

    public static void createTest(String testName) {
        createTest(testName, "");
    }

    /** Returns the ExtentTest for the current thread. */
    public static ExtentTest getTest() {
        return testThread.get();
    }

    /** Call in @AfterSuite to write and close the HTML report file. */
    public static void flushReport() {
        if (extent != null) {
            extent.flush();
            System.out.println("Extent Report generated.");
        }
    }
}
