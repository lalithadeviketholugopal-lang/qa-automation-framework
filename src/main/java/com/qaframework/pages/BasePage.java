package com.qaframework.pages;

import com.qaframework.utils.WaitUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;

/**
 * BasePage - parent class for all Page Object Model (POM) classes.
 *
 * Every page class (LoginPage, DashboardPage, etc.) extends BasePage.
 * This keeps all shared interactions (click, type, getText, waits) in one place.
 *
 * ALL interactions use WaitUtils instead of raw driver.findElement()
 * to prevent flaky tests from timing issues.
 */
public abstract class BasePage {

    protected WebDriver driver;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        // Initialise @FindBy annotations in subclasses (optional)
        PageFactory.initElements(driver, this);
    }

    //Core Interactions (with built-in waits)

    /** Waits for element to be visible, then types text. */
    protected void type(By locator, String text) {
        WaitUtils.waitForVisibility(driver, locator).clear();
        WaitUtils.waitForVisibility(driver, locator).sendKeys(text);
    }

    /** Waits for element to be clickable, then clicks. */
    protected void click(By locator) {
        WaitUtils.waitForClickable(driver, locator).click();
    }

    /** Scrolls element into view and clicks — fixes "not interactable" flakiness. */
    protected void scrollAndClick(By locator) {
        WaitUtils.scrollAndClick(driver, locator);
    }

    /** JS click - use when regular click is intercepted by overlays. */
    protected void jsClick(By locator) {
        WaitUtils.jsClick(driver, locator);
    }

    /** Retry-safe click for elements that may go stale. */
    protected void staleClick(By locator) {
        WaitUtils.staleElementClick(driver, locator);
    }

    /** Waits for visibility and returns the element's text. */
    protected String getText(By locator) {
        return WaitUtils.waitForVisibility(driver, locator).getText().trim();
    }

    /** Returns text safely — retries if element is stale. */
    protected String getTextSafe(By locator) {
        return WaitUtils.staleElementGetText(driver, locator).trim();
    }

    /** Checks if an element is currently visible. */
    protected boolean isDisplayed(By locator) {
        try {
            return WaitUtils.waitForVisibility(driver, locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    /** Waits for a spinner/overlay to disappear before proceeding. */
    protected void waitForSpinner() {
        WaitUtils.waitForSpinnerToDisappear(driver);
    }

    /** Waits for page JS to fully load. */
    protected void waitForPageLoad() {
        WaitUtils.waitForPageLoad(driver);
    }

    /** Returns the current page title. */
    protected String getPageTitle() {
        return driver.getTitle();
    }

    /** Returns the current URL. */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
