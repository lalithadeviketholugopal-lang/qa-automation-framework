package com.qaframework.tests;

import com.qaframework.pages.DashboardPage;
import com.qaframework.pages.LoginPage;
import com.qaframework.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * LoginTest - functional tests for the Login page.
 *
 * NOTE: RetryAnalyzer is applied to ALL tests via RetryListener in testng.xml.
 * You do NOT need @Test(retryAnalyzer = RetryAnalyzer.class) on each method.
 *
 * Test groups:
 *  "smoke"      - critical path; must pass before full regression
 *  "regression" - full coverage suite
 *  "negative"   - invalid/boundary input tests
 */
public class LoginTest extends BaseTest {

    //Smoke Tests

    @Test(
        description = "Verify successful login with valid credentials",
        groups = {"smoke", "regression"},
        priority = 1
    )
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(
                ConfigReader.get("username"),
                ConfigReader.get("password")
        );

        DashboardPage dashboardPage = new DashboardPage(driver);
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Dashboard not displayed after valid login");
        Assert.assertTrue(dashboardPage.getDashboardHeader()
                .equalsIgnoreCase("Dashboard"),
                "Dashboard header text mismatch");
    }

    //Negative Tests

    @Test(
        description = "Verify error message with invalid credentials",
        groups = {"regression", "negative"},
        priority = 2
    )
    public void testInvalidCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("invalid_user", "wrong_pass");

        Assert.assertEquals(loginPage.getErrorMessage(),
                "Invalid credentials",
                "Error message mismatch for invalid login");
    }

    @Test(
        description = "Verify error when both fields are left empty",
        groups = {"regression", "negative"},
        priority = 3
    )
    public void testEmptyCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("", "");

        // OrangeHRM shows field-level "Required" messages
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Should remain on login page after empty submit");
    }

    @Test(
        description = "Verify valid username but wrong password is rejected",
        groups = {"regression", "negative"},
        priority = 4
    )
    public void testWrongPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(ConfigReader.get("username"), "WrongPass@99");

        Assert.assertEquals(loginPage.getErrorMessage(),
                "Invalid credentials",
                "Error message mismatch for wrong password");
    }

    //Logout Test

    @Test(
        description = "Verify user can log out successfully",
        groups = {"smoke", "regression"},
        priority = 5
    )
    public void testLogout() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(
                ConfigReader.get("username"),
                ConfigReader.get("password")
        );

        DashboardPage dashboardPage = new DashboardPage(driver);
        Assert.assertTrue(dashboardPage.isDashboardDisplayed());

        dashboardPage.logout();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Should be back on Login page after logout");
    }

    //Example: Manual Retry Annotation
    /*
     * If you want retry on a SPECIFIC test only (without RetryListener),
     * uncomment this and comment out the RetryListener in testng.xml:
     *
     * @Test(
     *     description = "Flaky test with explicit retry annotation",
     *     retryAnalyzer = com.qaframework.retry.RetryAnalyzer.class
     * )
     * public void testWithManualRetry() {
     *     // your test logic here
     * }
     */
}
