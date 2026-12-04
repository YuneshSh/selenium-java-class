package lessons;

import framework.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 08: the Actions class (mouse and keyboard gestures) and JavascriptExecutor.
 *
 * Actions builds a chain of low-level input steps; nothing happens until perform().
 * JavascriptExecutor runs JS in the page. Use it for reading values or scrolling,
 * not to fake user clicks: a JS click ignores overlays a real user could not click through.
 */
public class Lesson08ActionsAndJavaScriptTest extends BaseTest {

    private Actions actions() {
        return new Actions(driver());
    }

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver();
    }

    @Test(groups = "smoke")
    public void hoverToOpenAMenu() {
        open("interactions.html");

        actions().moveToElement(driver().findElement(By.id("account-menu"))).perform();
        waitFor().until(ExpectedConditions.elementToBeClickable(By.id("menu-orders"))).click();

        assertEquals(driver().findElement(By.id("hover-result")).getText(), "Orders opened");
    }

    @Test
    public void hoverShowsATooltip() {
        open("interactions.html");
        actions().moveToElement(driver().findElement(By.id("info-icon"))).perform();
        assertEquals(visible(By.id("tooltip")).getText(), "Free shipping over $50");
    }

    @Test
    public void doubleClickAndRightClick() {
        open("interactions.html");

        actions().doubleClick(driver().findElement(By.id("dbl"))).perform();
        assertEquals(driver().findElement(By.id("click-result")).getText(), "Double clicked");

        actions().contextClick(driver().findElement(By.id("ctx-area"))).perform();
        visible(By.id("ctx-copy")).click();
        assertEquals(driver().findElement(By.id("click-result")).getText(), "Copy chosen");
    }

    @Test
    public void dragAndDrop() {
        open("interactions.html");
        WebElement box = driver().findElement(By.id("draggable"));
        WebElement zone = driver().findElement(By.id("drop-zone"));

        // dragAndDrop(box, zone) does the same in one call. The long form shows each step.
        actions().clickAndHold(box).moveByOffset(10, 0).moveToElement(zone).release().perform();

        assertEquals(zone.getText(), "Dropped!");
    }

    @Test
    public void keyboardKeysAndShortcuts() {
        open("interactions.html");
        WebElement input = driver().findElement(By.id("key-input"));

        input.sendKeys("hello", Keys.ENTER);
        assertEquals(driver().findElement(By.id("submitted")).getText(), "hello");

        // Hold Control, press "a", release Control.
        actions().click(input).keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL).perform();
        assertEquals(driver().findElement(By.id("key-result")).getText(), "Control+a");

        input.sendKeys(Keys.ESCAPE);
        assertEquals(input.getDomProperty("value"), "");
    }

    @Test
    public void moveASliderWithArrowKeys() {
        open("interactions.html");
        WebElement slider = driver().findElement(By.id("volume"));

        slider.sendKeys(Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT);
        assertEquals(driver().findElement(By.id("volume-value")).getText(), "53");
    }

    @Test
    public void scrollToAnElement() {
        open("interactions.html");

        actions().scrollToElement(driver().findElement(By.id("bottom"))).perform();
        waitFor().until(ExpectedConditions.textToBe(By.id("lazy-content"), "Lazy content loaded"));
    }

    @Test
    public void clickInterceptedByAnOverlay() {
        open("interactions.html");
        WebElement covered = driver().findElement(By.id("covered-btn"));

        // A real click hits the cookie banner on top. Selenium tells you so.
        assertThrows(ElementClickInterceptedException.class, covered::click);

        // RIGHT fix: do what a user would do (close or remove the banner), then click.
        js().executeScript("document.getElementById('cookie-overlay').remove()");
        covered.click();
        assertEquals(driver().findElement(By.id("covered-result")).getText(), "Covered button clicked");
    }

    @Test
    public void javascriptClickIgnoresTheOverlay() {
        open("interactions.html");
        WebElement covered = driver().findElement(By.id("covered-btn"));

        // Works, but no user could do this: use it only when you know why.
        js().executeScript("arguments[0].click();", covered);
        assertEquals(driver().findElement(By.id("covered-result")).getText(), "Covered button clicked");
    }

    @Test
    public void javascriptReturnsValues() {
        open("interactions.html");

        String title = (String) js().executeScript("return document.title;");
        Long width = (Long) js().executeScript("return window.innerWidth;");
        Boolean ready = (Boolean) js().executeScript("return document.readyState === 'complete';");

        assertEquals(title, "Mouse and keyboard - ClickShop");
        assertTrue(width > 0);
        assertTrue(ready);

        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        Long scrollY = (Long) js().executeScript("return Math.round(window.scrollY);");
        assertTrue(scrollY > 1000, "scrolled to " + scrollY);
    }
}
