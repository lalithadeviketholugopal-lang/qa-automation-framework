package com.qaframework.tests;

import com.qaframework.pages.DashboardPage;
import com.qaframework.pages.LoginPage;
import com.qaframework.utils.ExcelReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * DataDrivenLoginTest - runs the same test with multiple data sets.
 *
 * Two data provider approaches shown:
 *  1. Inline data   - hardcoded 2D array (no external file)
 *  2. Excel data    - reads from LoginData.xlsx (true data-driven)
 *
 * Excel file format (src/test/resources/testdata/LoginData.xlsx):
 * 
 *    username       password     expected 
 * 
 *     Admin          admin123       success  
 *     wrong_user     wrong_pass     failure  
 *                                failure  
 * 
 */
public class DataDrivenLoginTest extends BaseTest {

    //1. Inline Data Provider

    @DataProvider(name = "loginDataInline")
    public Object[][] loginDataInline() {
        return new Object[][] {
            // { username,      password,    expected }
            { "Admin",          "admin123",  "success" },
            { "wrong_user",     "wrong_pass","failure" },
            { "",               "",          "failure" },
            { "Admin",          "wrongPass", "failure" },
        };
    }

    @Test(
        dataProvider = "loginDataInline",
        description = "Data-Driven login test - inline data",
        groups = {"regression"}
    )
    public void testLoginWithInlineData(String username, String password, String expected) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        if ("success".equalsIgnoreCase(expected)) {
            DashboardPage dashboardPage = new DashboardPage(driver);
            Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                    "Expected successful login but dashboard not displayed. " +
                    "User: " + username);
        } else {
            Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                    "Expected login failure but was redirected away. " +
                    "User: " + username);
        }
    }

    //2. Excel Data Provider

    @DataProvider(name = "loginDataExcel")
    public Object[][] loginDataExcel() {
        // Reads all rows from "LoginSheet" tab in LoginData.xlsx
        return ExcelReader.getTableArray("LoginData.xlsx", "LoginSheet");
    }

    @Test(
        dataProvider = "loginDataExcel",
        description = "Data-Driven login test - Excel data",
        groups = {"regression"}
    )
    public void testLoginWithExcelData(String username, String password, String expected) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        if ("success".equalsIgnoreCase(expected)) {
            DashboardPage dashboardPage = new DashboardPage(driver);
            Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                    "Expected success but dashboard not loaded. User: " + username);
        } else {
            Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                    "Expected failure but was redirected. User: " + username);
        }
    }
}
