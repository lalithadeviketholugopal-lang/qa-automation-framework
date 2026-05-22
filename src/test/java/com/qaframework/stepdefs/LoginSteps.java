package com.qaframework.stepdefs;

import com.qaframework.pages.DashboardPage;
import com.qaframework.pages.LoginPage;
import com.qaframework.utils.ConfigReader;
import com.qaframework.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

/**
 * LoginSteps - Cucumber step definitions for login.feature.
 *
 * @Before / @After hooks handle browser lifecycle for BDD tests.
 * Screenshots are captured automatically on scenario failure via
 * the @After hook using Scenario.attach().
 */
public class LoginSteps {

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;

    //Hooks

    @Before
    public void setUp(Scenario scenario) {
        System.out.println("Starting scenario: " + scenario.getName());
        DriverManager.initDriver(ConfigReader.get("browser"));
        driver       = DriverManager.getDriver();
        loginPage    = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        driver.get(ConfigReader.get("baseUrl"));
    }

    @After
    public void tearDown(Scenario scenario) {
        // Automatically attach screenshot to Cucumber report on failure
        if (scenario.isFailed()) {
            byte[] screenshot = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png",
                    "Failure Screenshot: " + scenario.getName());
            System.out.println("Screenshot attached to report for: " + scenario.getName());
        }
        DriverManager.quitDriver();
    }

    //Step Definitions

    @Given("I am on the OrangeHRM login page")
    public void iAmOnTheOrangeHRMLoginPage() {
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page was not displayed at startup");
    }

    @Given("I am logged in as {string} with password {string}")
    public void iAmLoggedInAs(String username, String password) {
        loginPage.login(username, password);
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Pre-condition failed: could not log in as " + username);
    }

    @When("I enter username {string} and password {string}")
    public void iEnterUsernameAndPassword(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
    }

    @When("I leave the username and password fields empty")
    public void iLeaveFieldsEmpty() {
        // Do nothing - fields are empty by default
    }

    @When("I click the login button")
    public void iClickTheLoginButton() {
        loginPage.clickLoginButton();
    }

    @When("I click the user dropdown")
    public void iClickUserDropdown() {
        // Implemented via DashboardPage.logout() which handles dropdown + logout
    }

    @When("I click Logout")
    public void iClickLogout() {
        dashboardPage.logout();
    }

    @Then("I should be redirected to the dashboard")
    public void iShouldBeRedirectedToTheDashboard() {
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Expected dashboard but it was not displayed");
    }

    @Then("the dashboard header should display {string}")
    public void theDashboardHeaderShouldDisplay(String expectedHeader) {
        Assert.assertEquals(dashboardPage.getDashboardHeader(),
                expectedHeader,
                "Dashboard header mismatch");
    }

    @Then("I should see the error message {string}")
    public void iShouldSeeTheErrorMessage(String expectedMessage) {
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMessage,
                "Error message mismatch");
    }

    @Then("I should remain on the login page")
    public void iShouldRemainOnTheLoginPage() {
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Expected to remain on login page but was redirected");
    }

    @Then("I should be redirected to the login page")
    public void iShouldBeRedirectedToTheLoginPage() {
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Expected login page after logout but it was not displayed");
    }

    @Then("the login outcome should be {string}")
    public void theLoginOutcomeShouldBe(String outcome) {
        if ("success".equalsIgnoreCase(outcome)) {
            Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                    "Expected successful login but dashboard not displayed");
        } else {
            Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                    "Expected failed login but was redirected away");
        }
    }
}
