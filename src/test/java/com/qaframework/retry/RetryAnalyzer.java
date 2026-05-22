package com.qaframework.retry;

import com.qaframework.utils.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer - automatically re-runs failed tests.
 *
 * HOW IT WORKS:
 *  When a test fails, TestNG calls retry(). If retry() returns true,
 *  TestNG re-runs the test. We track the attempt count and stop
 *  retrying once maxRetryCount is reached.
 *
 * HOW TO USE (two ways):
 *  1. On a single test:
 *     @Test(retryAnalyzer = RetryAnalyzer.class)
 *
 *  2. On ALL tests automatically via RetryListener (preferred):
 *     Add <listener class-name="com.qaframework.retry.RetryListener"/>
 *     in testng.xml - no annotation needed on each test.
 *
 * CONFIG:
 *  Set maxRetryCount in config.properties.
 *  maxRetryCount=2 means: 1 original run + 2 retries = 3 total attempts.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attemptCount = 0;

    // Read max retries from config - default to 2 if config fails
    private static final int MAX_RETRY_COUNT = safeGetMaxRetry();

    private static int safeGetMaxRetry() {
        try {
            return ConfigReader.getInt("maxRetryCount");
        } catch (Exception e) {
            return 2; // Safe default
        }
    }

    /**
     * Called by TestNG on every test failure.
     *
     * @param result - the failed test result
     * @return true  -> TestNG retries the test
     *         false -> TestNG marks it as FAILED and moves on
     */
    @Override
    public boolean retry(ITestResult result) {
        if (attemptCount < MAX_RETRY_COUNT) {
            attemptCount++;
            System.out.printf("%n RETRY [%d/%d] -> %s%n",
                    attemptCount, MAX_RETRY_COUNT,
                    result.getName());
            return true;  // re-run
        }
        System.out.printf("%n GIVING UP after %d retries -> %s%n",
                MAX_RETRY_COUNT, result.getName());
        return false; // mark as failed
    }
}
