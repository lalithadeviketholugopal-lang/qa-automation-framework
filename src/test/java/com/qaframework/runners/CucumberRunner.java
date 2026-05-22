package com.qaframework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * CucumberRunner - entry point for BDD test execution.
 *
 * Run all scenarios:   mvn test -Dtest=CucumberRunner
 * Run @smoke only:     mvn test -Dtest=CucumberRunner -Dcucumber.filter.tags="@smoke"
 * Run @regression:     mvn test -Dtest=CucumberRunner -Dcucumber.filter.tags="@regression"
 * Exclude @negative:   mvn test -Dtest=CucumberRunner -Dcucumber.filter.tags="not @negative"
 *
 * parallel = true -> runs Scenario Outline rows in parallel threads.
 */
@CucumberOptions(
    features  = "src/test/resources/features",
    glue      = "com.qaframework.stepdefs",
    tags      = "@smoke or @regression",            // default tags to run
    plugin    = {
        "pretty",                                   // readable console output
        "html:target/cucumber-reports/report.html", // Cucumber HTML report
        "json:target/cucumber-reports/report.json", // for CI integration
        "rerun:target/rerun.txt"                    // records failed scenarios for rerun
    },
    monochrome = true                               // clean console output
)
public class CucumberRunner extends AbstractTestNGCucumberTests {

    /**
     * parallel = true -> each Scenario runs in its own thread.
     * ThreadLocal in DriverManager ensures each thread has its own browser.
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
