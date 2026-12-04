package lessons;

import framework.BaseTest;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import java.util.Set;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 07: things that live OUTSIDE the normal page.
 *
 *   alerts   driver.switchTo().alert()          accept(), dismiss(), getText(), sendKeys()
 *   frames   driver.switchTo().frame(...)       defaultContent() to go back to the top page
 *   windows  driver.switchTo().window(handle)   every tab/window has a handle (a string id)
 */
public class Lesson07AlertsFramesWindowsTest extends BaseTest {

    @Test
    public void acceptAnAlert() {
        open("windows.html");
        driver().findElement(By.id("js-alert")).click();

        Alert alert = waitFor().until(ExpectedConditions.alertIsPresent());
        assertEquals(alert.getText(), "Order saved!");
        alert.accept();

        assertEquals(driver().findElement(By.id("dialog-result")).getText(), "Alert closed");
    }

    @Test
    public void dismissAConfirm() {
        open("windows.html");
        driver().findElement(By.id("js-confirm")).click();

        waitFor().until(ExpectedConditions.alertIsPresent()).dismiss(); // = Cancel
        assertEquals(driver().findElement(By.id("dialog-result")).getText(), "You clicked Cancel");
    }

    @Test
    public void typeIntoAPrompt() {
        open("windows.html");
        driver().findElement(By.id("js-prompt")).click();

        Alert prompt = waitFor().until(ExpectedConditions.alertIsPresent());
        prompt.sendKeys("Ava");
        prompt.accept();
        assertEquals(driver().findElement(By.id("dialog-result")).getText(), "Hello, Ava");
    }

    @Test(groups = "smoke")
    public void workInsideAnIframe() {
        open("windows.html");

        // Switch by id/name, by index, or by WebElement. Elements inside are invisible until you switch.
        waitFor().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("payment-frame")));
        driver().findElement(By.id("card-number")).sendKeys("4242 4242 4242 4242");
        driver().findElement(By.id("pay")).click();
        assertEquals(driver().findElement(By.id("frame-msg")).getText(), "Payment accepted");

        driver().switchTo().defaultContent(); // back to the top page
        assertEquals(driver().findElement(By.tagName("h1")).getText(), "Alerts, frames and windows");
    }

    @Test
    public void nestedFrames() {
        open("windows.html");

        driver().switchTo().frame("payment");          // by name
        WebElement inner = driver().findElement(By.id("help-frame"));
        driver().switchTo().frame(inner);               // by WebElement
        assertEquals(driver().findElement(By.id("help-text")).getText(), "Need help? Call 011 234 5678");

        driver().switchTo().parentFrame();              // one level up only
        assertEquals(driver().findElement(By.id("frame-title")).getText(), "Secure payment");
        driver().switchTo().defaultContent();
    }

    @Test
    public void switchToANewTab() {
        open("windows.html");
        String original = driver().getWindowHandle();

        driver().findElement(By.id("open-tab")).click();
        waitFor().until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> handles = driver().getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(original)) driver().switchTo().window(handle);
        }
        waitFor().until(ExpectedConditions.titleIs("Terms and help - ClickShop"));
        assertEquals(driver().findElement(By.id("page-heading")).getText(), "Terms and conditions");

        driver().close();                         // closes ONLY the current tab
        driver().switchTo().window(original);     // Selenium does not switch back for you
        assertEquals(driver().getTitle(), "Alerts, frames and windows - ClickShop");
    }

    @Test
    public void popupWindow() {
        open("windows.html");
        String original = driver().getWindowHandle();

        driver().findElement(By.id("open-popup")).click();
        waitFor().until(ExpectedConditions.numberOfWindowsToBe(2));
        String popup = driver().getWindowHandles().stream().filter(h -> !h.equals(original)).findFirst().orElseThrow();

        driver().switchTo().window(popup);
        waitFor().until(ExpectedConditions.textToBe(By.id("page-heading"), "Help centre"));
        driver().close();
        driver().switchTo().window(original);
    }

    @Test
    public void openANewTabFromTheTest() {
        open("windows.html");
        String first = driver().getWindowHandle();

        driver().switchTo().newWindow(WindowType.TAB); // Selenium 4: opens AND switches
        open("login.html");

        assertNotEquals(driver().getWindowHandle(), first);
        assertEquals(driver().getWindowHandles().size(), 2);
        assertTrue(driver().getTitle().startsWith("Login"));
    }
}
