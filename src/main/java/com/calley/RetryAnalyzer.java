package com.calley;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer — retries a failed test up to MAX_RETRY times.
 *
 * Usage: annotate any @Test with retryAnalyzer = RetryAnalyzer.class
 * Example:
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 *   public void myTest() { ... }
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;
    private static final int MAX_RETRY = 1;   // retry once on failure

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            System.out.println("[RETRY] Retrying test: " + result.getName()
                    + " — attempt " + retryCount + " of " + MAX_RETRY);
            return true;
        }
        return false;
    }
}
