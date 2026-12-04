package lessons;

import framework.BaseTest;
import framework.listeners.RetryAnalyzer;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 14: flaky tests and how to fix them (not hide them).
 *
 * Common causes: fixed sleeps, missing waits, animations, stale elements, shared test
 * data, test order dependence, parallel tests sharing state, slow environments.
 *
 * Fix the cause first: wait for the right CONDITION, keep tests independent.
 * Retry (IRetryAnalyzer) is a last resort for known, tracked flakiness.
 */
public class Lesson14FlakyTestsTest extends BaseTest {

    /** The message appears after 200..2500 ms. Thread.sleep(1000) passes about a third of the time. */
    @Test(invocationCount = 3)
    public void randomDelayIsStableWithAnExplicitWait() {
        open("flaky.html");
        driver().findElement(By.id("random-delay-btn")).click();

        assertEquals(visible(By.id("late-message")).getText(), "Here I am!");
    }

    /** A toast that lives 1.5 s: wait for it to appear, then to go away. */
    @Test
    public void shortLivedToast() {
        open("flaky.html");
        driver().findElement(By.id("toast-btn")).click();

        assertEquals(visible(By.id("toast")).getText(), "Settings saved");
        waitFor().until(ExpectedConditions.invisibilityOfElementLocated(By.id("toast")));
    }

    /**
     * A button that slides in. "Clickable" is true while it is still moving, so a click
     * can land where the button WAS. Wait until it stops moving.
     */
    @Test
    public void waitForAnimationToFinish() {
        open("flaky.html");
        driver().findElement(By.id("slide-trigger")).click();

        WebElement offer = waitFor().until(stoppedMoving(By.id("offer-btn")));
        offer.click();
        assertEquals(driver().findElement(By.id("offer-result")).getText(), "Offer claimed");
    }

    /** Custom condition: the element's position is the same on two checks in a row. */
    private static ExpectedCondition<WebElement> stoppedMoving(By locator) {
        return new ExpectedCondition<>() {
            private Rectangle last;

            @Override
            public WebElement apply(WebDriver driver) {
                WebElement element = driver.findElement(locator);
                if (!element.isDisplayed()) return null;
                Rectangle now = element.getRect();
                boolean stable = now.equals(last);
                last = now;
                return stable ? element : null;
            }

            @Override
            public String toString() {
                return "element " + locator + " to stop moving";
            }
        };
    }

    // ---------------------------------------------------------------- retry

    private static final AtomicInteger ATTEMPTS = new AtomicInteger();

    /**
     * Fails on the first attempt and passes on the second, to show RetryAnalyzer.
     * In the report the first attempt shows as SKIPPED (retried), the second as PASSED.
     */
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void passesOnRetry() {
        int attempt = ATTEMPTS.incrementAndGet();
        open("index.html");
        assertTrue(attempt >= 2, "attempt " + attempt + " fails on purpose; the retry passes");
    }

    @Test(dependsOnMethods = "passesOnRetry")
    public void retryHappenedExactlyOnce() {
        assertEquals(ATTEMPTS.get(), 2);
    }
}
