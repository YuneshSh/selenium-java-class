package framework.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to MAX_RETRIES more times (lesson 14).
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 * Use it for known, tracked flakiness only. A retry hides a real bug just as well.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    public static final int MAX_RETRIES = 2;
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < MAX_RETRIES) {
            attempt++;
            System.out.printf("Retrying %s (attempt %d of %d)%n", result.getName(), attempt + 1, MAX_RETRIES + 1);
            return true;
        }
        return false;
    }
}
