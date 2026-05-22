package com.qaframework.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

/**
 * WaitUtils - centralises all wait strategies.
 *
 * WHY WAITS FIX FLAKY TESTS
 *
 * Flaky tests almost always fail because:
 *  1. The test acts on an element that isn't ready yet        -> use Explicit Wait
 *  2. The element becomes stale after a page update           -> use staleElementClick()
 *  3. Thread.sleep() waits too long or not long enough        -> replace with Fluent Wait
 *  4. The element is in the DOM but not visible/clickable yet -> use clickable wait
 *  5. JavaScript hasn't finished rendering                    -> use waitForPageLoad()
 *
 * WAIT HIERARCHY
 *
 *  Implicit Wait (set once in DriverManager)
 *   -> fallback for simple presence checks
 *
 *  Explicit Wait (WebDriverWait)
 *   -> for visibility, clickability - USE THIS MOST OF THE TIME
 *
 *  Fluent Wait
 *   -> for elements that appear/disappear intermittently (spinners, lazy loads)
 *      polls every N ms and ignores specific exceptions during polling
 *
 *  NEVER USE: Thread.sleep() in production tests - it's the #1 cause of flakiness
 */
public class WaitUtils {

    // Read timeout values from config
    private static final long EXPLICIT_TIMEOUT  = ConfigReader.getLong("explicitWait");
    private static final long FLUENT_TIMEOUT    = ConfigReader.getLong("fluentWaitTimeout");
    private static final long FLUENT_POLLING_MS = ConfigReader.getLong("fluentWaitPolling");

    private WaitUtils() { /* Utility class */ }

    // 1. Explicit Waits

    /**
     * Waits until the element is VISIBLE on screen.
     * Use for: text fields, labels, images, error messages.
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits until the element is CLICKABLE (visible + enabled).
     * Use for: buttons, links, checkboxes, dropdowns.
     *
     * KEY FIX: Many flaky clicks happen because the element is visible
     * but still loading. waitForClickable() ensures it's truly ready.
     */
    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits until the element is PRESENT in the DOM (may not be visible).
     * Use for: hidden inputs, elements rendered off-screen.
     */
    public static WebElement waitForPresence(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Waits until the element DISAPPEARS from the screen.
     * Use for: loading spinners, modals, overlays.
     *
     * KEY FIX: Clicking through a spinner causes "element not interactable"
     * flakiness. Always wait for overlays to disappear before acting.
     */
    public static void waitForInvisibility(WebDriver driver, By locator) {
        new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits until the URL contains a specific string.
     * Use for: navigation checks after form submission or login.
     */
    public static void waitForUrlContains(WebDriver driver, String urlPart) {
        new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(ExpectedConditions.urlContains(urlPart));
    }

    /**
     * Waits until an element's text equals the expected value.
     * Use for: dynamic counters, status labels.
     */
    public static void waitForTextToBe(WebDriver driver, By locator, String expectedText) {
        new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(ExpectedConditions.textToBe(locator, expectedText));
    }

    //2. Fluent Wait 

    /**
     * FluentWait - polls every 500ms, ignores NoSuchElementException.
     *
     * Use for: elements that appear intermittently (lazy loading, animations,
     * async data loading, slow APIs updating the DOM).
     *
     * KEY FIX: Regular ExplicitWait gives up on first NoSuchElement.
     * FluentWait keeps retrying on a schedule — perfect for dynamic elements.
     */
    public static WebElement fluentWait(WebDriver driver, By locator) {
        Wait<WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(FLUENT_TIMEOUT))
                .pollingEvery(Duration.ofMillis(FLUENT_POLLING_MS))
                .ignoring(NoSuchElementException.class)   // retry if element not found yet
                .ignoring(StaleElementReferenceException.class); // retry on stale DOM

        return wait.until(d -> d.findElement(locator));
    }

    //3. Stale Element Handling

    /**
     * Retries a click up to 3 times if a StaleElementReferenceException occurs.
     *
     * KEY FIX for Stale Element Flakiness:
     * After a page update / AJAX call, the element reference in memory becomes
     * "stale" - it no longer points to the live DOM node.
     * The fix: re-locate the element fresh from the DOM before each retry.
     *
     * Example: clicking "Save" on a form that re-renders after validation.
     */
    public static void staleElementClick(WebDriver driver, By locator) {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                driver.findElement(locator).click();
                return; // success
            } catch (StaleElementReferenceException e) {
                if (attempt == maxAttempts) {
                    throw new RuntimeException(
                            "Element still stale after " + maxAttempts +
                            " attempts: " + locator, e);
                }
                System.out.println("Stale element on attempt " + attempt +
                        " - retrying: " + locator);
                sleepMillis(500); // small pause before re-locating
            }
        }
    }

    /**
     * Same stale-element protection for reading text.
     */
    public static String staleElementGetText(WebDriver driver, By locator) {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return driver.findElement(locator).getText();
            } catch (StaleElementReferenceException e) {
                if (attempt == maxAttempts) throw e;
                sleepMillis(500);
            }
        }
        return "";
    }

    //4. JavaScript Helpers

    /**
     * Waits for document.readyState === "complete".
     * Use after navigation, form submit, or page reload.
     *
     * KEY FIX: Without this, your test may interact with the old page
     * DOM while the new page is still loading.
     */
    public static void waitForPageLoad(WebDriver driver) {
        new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_TIMEOUT))
                .until(d -> ((JavascriptExecutor) d)
                        .executeScript("return document.readyState")
                        .equals("complete"));
    }

    /**
     * Scrolls the element into the visible viewport using JavaScript,
     * then clicks it.
     *
     * KEY FIX for "Element not interactable" flakiness:
     * If an element is off-screen, Selenium's click() throws an error.
     * JS scrollIntoView() brings it into view first.
     */
    public static void scrollAndClick(WebDriver driver, By locator) {
        WebElement element = waitForPresence(driver, locator);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        sleepMillis(300); // brief pause for scroll animation to complete
        waitForClickable(driver, locator).click();
    }

    /**
     * Clicks using JavaScript directly — bypasses Selenium's click mechanism.
     *
     * KEY FIX for "Element click intercepted" flakiness:
     * When another element (banner, overlay, tooltip) is on top of your target,
     * Selenium's regular click fails. JS click fires directly on the element.
     * Use only when waitForClickable() still fails.
     */
    public static void jsClick(WebDriver driver, By locator) {
        WebElement element = waitForPresence(driver, locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    //5. Overlay / Spinner Guard

    /**
     * Waits for a loading spinner/overlay to disappear before proceeding.
     *
     * KEY FIX: Many "element not clickable" errors happen because a
     * transparent loading overlay sits on top of the element. Always call
     * this after triggering an action that causes a loader to appear.
     *
     * Usage:
     *   loginPage.clickLogin();
     *   WaitUtils.waitForSpinnerToDisappear(driver);  // <- add this line
     *   // now safely interact with next element
     */
    public static void waitForSpinnerToDisappear(WebDriver driver) {
        // Adjust this locator to match your app's actual spinner element
        By spinnerLocator = By.cssSelector(".loading-spinner, .oxd-loading-spinner");
        try {
            waitForInvisibility(driver, spinnerLocator);
        } catch (TimeoutException e) {
            // Spinner may not appear for fast operations - that's fine
        }
    }

    //6. Utility

    /**
     * Safe sleep - use ONLY when absolutely necessary (e.g. animation pauses).
     * Prefer explicit/fluent waits in all other cases.
     */
    public static void sleepMillis(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
