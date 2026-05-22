package com.qaframework.retry;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * RetryListener — automatically attaches RetryAnalyzer to EVERY test method.
 *
 * WHY THIS IS BETTER than @Test(retryAnalyzer = RetryAnalyzer.class):
 *  -> You don't need to add retryAnalyzer to every single @Test annotation.
 *  -> New tests automatically get retry behaviour.
 *  -> One place to enable/disable retries for the whole suite.
 *
 * HOW TO ACTIVATE:
 *  Add this to testng.xml:
 *  <listeners>
 *      <listener class-name="com.qaframework.retry.RetryListener"/>
 *  </listeners>
 *
 * IAnnotationTransformer lets us modify @Test annotations at runtime,
 * before TestNG actually runs the tests.
 */
public class RetryListener implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation,
                          Class testClass,
                          Constructor testConstructor,
                          Method testMethod) {

        // Attach RetryAnalyzer to every @Test method automatically
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
