package lessons;

import framework.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

/**
 * Lesson 03: waits. Selenium does NOT wait for your app's JavaScript; you must.
 *
 *   implicit wait  one global timeout for findElement. Simple, but only waits for "exists".
 *   explicit wait  WebDriverWait + ExpectedConditions: wait for THIS condition on THIS element.
 *   fluent wait    an explicit wait where you also choose polling and which exceptions to ignore.
 *
 * Never mix implicit and explicit waits (timeouts can add up unpredictably). Never Thread.sleep().
 */
public class Lesson03WaitsTest extends BaseTest {

    @Test(groups = "smoke")
    public void waitForAnElementThatAppearsLater() {
        open("waits.html");
        driver().findElement(By.id("start-loading")).click();

        WebElement result = waitFor().until(ExpectedConditions.visibilityOfElementLocated(By.id("result")));
        assertEquals(result.getText(), "Hello World!");
    }

    @Test
    public void withoutAWaitItFails() {
        open("waits.html");
        driver().findElement(By.id("start-loading")).click();

        // The element appears after 2 s; looking right away throws.
        assertThrows(NoSuchElementException.class, () -> driver().findElement(By.id("result")));
    }

    @Test
    public void aTooShortWaitTimesOut() {
        open("waits.html");
        driver().findElement(By.id("start-loading")).click();

        WebDriverWait shortWait = new WebDriverWait(driver(), Duration.ofMillis(500));
        assertThrows(TimeoutException.class,
                () -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result"))));
    }

    @Test
    public void waitUntilClickable() {
        open("waits.html");
        driver().findElement(By.id("enable-trigger")).click();

        waitFor().until(ExpectedConditions.elementToBeClickable(By.id("enable-later"))).click();
        assertEquals(driver().findElement(By.id("enable-result")).getText(), "Clicked!");
    }

    @Test
    public void waitForASpinnerToDisappear() {
        open("waits.html");
        driver().findElement(By.id("save")).click();

        waitFor().until(ExpectedConditions.invisibilityOfElementLocated(By.id("busy")));
        assertEquals(driver().findElement(By.id("save-result")).getText(), "Saved");
    }

    @Test
    public void waitForText() {
        open("waits.html");
        driver().findElement(By.id("start-progress")).click();

        waitFor().until(ExpectedConditions.textToBe(By.id("progress"), "100%"));
    }

    @Test
    public void staleElementAfterReRender() {
        open("waits.html");
        WebElement firstItem = driver().findElement(By.cssSelector("#items li"));

        driver().findElement(By.id("refresh-list")).click();
        waitFor().until(ExpectedConditions.stalenessOf(firstItem));

        // The old reference points at a node that was removed from the page.
        assertThrows(StaleElementReferenceException.class, firstItem::getText);
        // Fix: find the element again.
        assertEquals(driver().findElements(By.cssSelector("#items li")).size(), 4);
    }

    @Test
    public void customConditionWithALambda() {
        open("waits.html");
        driver().findElement(By.id("refresh-list")).click();

        // Any function WebDriver -> value works. The wait ends when it returns non-null / true.
        List<WebElement> items = waitFor().until(d -> {
            List<WebElement> found = d.findElements(By.cssSelector("#items li"));
            return found.size() == 4 ? found : null;
        });
        assertEquals(items.get(3).getText(), "Dragon fruit");
    }

    @Test
    public void fluentWait() {
        open("waits.html");
        driver().findElement(By.id("call-api")).click();

        Wait<WebDriver> wait = new FluentWait<>(driver())
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .withMessage("the slow API never answered");

        String text = wait.until(d -> {
            String t = d.findElement(By.id("api-result")).getText();
            return t.startsWith("Waited") ? t : null;
        });
        assertEquals(text, "Waited 1500 ms");
    }

    @Test
    public void implicitWait() {
        open("waits.html");
        driver().manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        try {
            driver().findElement(By.id("start-loading")).click();
            // findElement now retries for up to 5 s before throwing NoSuchElementException.
            assertEquals(driver().findElement(By.id("result")).getText(), "Hello World!");
        } finally {
            driver().manage().timeouts().implicitlyWait(Duration.ZERO); // back to explicit-only
        }
    }
}
