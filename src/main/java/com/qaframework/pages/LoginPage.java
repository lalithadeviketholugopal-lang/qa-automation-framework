package com.qaframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.qaframework.utils.WaitUtils;

/**
 * LoginPage - Page Object for OrangeHRM Login screen.
 *
 * Locators use stable attributes (name, CSS type selector) instead of
 * fragile XPaths like //div[3]/input - a key fix for locator-based flakiness.
 *
 * LOCATOR BEST PRACTICES (prevents flaky tests)
 *  By.id()            - most stable; unique and rarely changes
 *  By.name()          - stable for form fields
 *  By.cssSelector()   - fast and readable
 *  data-* attributes  - ask devs to add for QA; never changes with styling
 *  By.className()     - fragile if class names are auto-generated (React/Vue)
 *  By.xpath()         - avoid positional XPaths like //div[3]; breaks on UI change
 */
public class LoginPage extends BasePage {

    //Locators
    private final By usernameField  = By.name("username");
    private final By passwordField  = By.name("password");
    private final By loginButton    = By.cssSelector("button[type='submit']");
    private final By errorAlert     = By.cssSelector(".oxd-alert-content-text");
    private final By pageHeader     = By.cssSelector(".orangehrm-login-title");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    //Actions

    public void enterUsername(String username) {
    	WebElement field = WaitUtils.waitForVisibility(driver, usernameField);
        field.clear();
        field.sendKeys(username);
    }

    public void enterPassword(String password) {
    	WebElement field = WaitUtils.waitForVisibility(driver, passwordField);
        field.clear();
        field.sendKeys(password);
    }

    public void clickLoginButton() {
    	// Wait briefly for any re-render after typing to settle
        WaitUtils.sleepMillis(500);
        // Re-locate the button fresh each time - never use a cached reference
        WaitUtils.waitForClickable(driver, loginButton).click();
    }

    /**
     * Full login action - combines all steps.
     * Waits for spinner after clicking to handle slow logins.
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        waitForSpinner();   // <- prevents flakiness on slow-loading dashboards
        waitForPageLoad();  // <- ensures DOM is fully ready after redirect
    }

    //Assertions

    public String getErrorMessage() {
        return getText(errorAlert);
    }

    public boolean isLoginPageDisplayed() {
    	try {
            return driver.getCurrentUrl().contains("auth/login");
        } catch (Exception e) {
            return false;
        }
    }
}
