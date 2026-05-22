package com.qaframework.pages;

import com.qaframework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * DashboardPage - Page Object for OrangeHRM Dashboard screen.
 *
 * Opened after a successful login. Used to verify successful navigation
 * and to trigger further test actions (navigate to modules, etc.).
 */
public class DashboardPage extends BasePage {

    //Locators
    private final By dashboardHeader    = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private final By userDropdown       = By.cssSelector(".oxd-userdropdown-tab");
    private final By logoutOption       = By.xpath("//a[text()='Logout']");
    private final By sideMenuToggle     = By.cssSelector(".oxd-main-menu-item--name");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    //Assertions

    /**
     * Confirms we're on the dashboard by waiting for the header.
     * Uses URL check + header visibility as dual confirmation to prevent
     * false positives from flaky navigation.
     */
    public boolean isDashboardDisplayed() {
        WaitUtils.waitForUrlContains(driver, "dashboard");
        return isDisplayed(dashboardHeader);
    }

    public String getDashboardHeader() {
        return getText(dashboardHeader);
    }

    //Actions

    /**
     * Logs out via the user dropdown menu.
     * Uses staleClick on logout option because the dropdown
     * re-renders when opened, causing stale element issues.
     */
    public void logout() {
        click(userDropdown);
        staleClick(logoutOption);
        waitForPageLoad();
    }

    /** Navigates to a module by menu item name (e.g. "PIM", "Leave"). */
    public void navigateToModule(String moduleName) {
        By menuItem = By.xpath(
                "//span[@class='oxd-main-menu-item--name' and text()='" + moduleName + "']");
        scrollAndClick(menuItem);
        waitForSpinner();
    }
}
