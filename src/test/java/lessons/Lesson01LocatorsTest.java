package lessons;

import framework.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import java.util.List;

import static org.openqa.selenium.support.locators.RelativeLocator.with;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 01: the 8 locator strategies + Selenium 4 relative locators.
 *
 * Preference order: id > name > CSS (incl. data-testid) > XPath (when you need text or axes).
 * Avoid long absolute paths like /html/body/div[2]/div/table/tr[3]: one layout change breaks them.
 */
public class Lesson01LocatorsTest extends BaseTest {

    @Test(groups = "smoke")
    public void idNameAndClassName() {
        open("login.html");

        WebElement byId = driver().findElement(By.id("username"));
        WebElement byName = driver().findElement(By.name("username"));

        assertEquals(byId, byName, "same element, two locators");
        assertEquals(driver().findElement(By.className("error-message")).getDomAttribute("id"), "error");
    }

    @Test
    public void tagNameAndFindElements() {
        open("locators.html");

        // findElements returns a List (maybe empty), findElement returns one or throws.
        List<WebElement> rows = driver().findElements(By.cssSelector("#team tbody tr"));
        assertEquals(rows.size(), 4);
        assertEquals(driver().findElements(By.tagName("table")).size(), 1);
    }

    @Test
    public void linkTextAndPartialLinkText() {
        open("locators.html");

        assertTrue(driver().findElement(By.linkText("Course repository on GitHub"))
                .getDomAttribute("href").contains("selenium-java-class"));
        assertEquals(driver().findElement(By.partialLinkText("all products")).getDomAttribute("href"), "shop.html");
    }

    @Test
    public void cssSelectors() {
        open("login.html");

        // tag#id, .class, [attribute], [attr^=starts], [attr$=ends], [attr*=contains], parent > child
        assertEquals(driver().findElement(By.cssSelector("[data-testid='login-button']")).getText(), "Log in");
        assertEquals(driver().findElement(By.cssSelector("input[type='password']")).getDomAttribute("id"), "password");
        assertEquals(driver().findElement(By.cssSelector("form#login-form > button")).getText(), "Log in");
        assertEquals(driver().findElement(By.cssSelector("input[placeholder^='standard']")).getDomAttribute("id"), "username");
    }

    @Test
    public void dynamicIdsNeedPartialMatches() {
        open("locators.html");

        // The id "btn-7731-save" has a generated number: match the stable parts only.
        driver().findElement(By.cssSelector("button[id^='btn-'][id$='-save']")).click();
        assertEquals(driver().findElement(By.id("action-result")).getText(), "save clicked");

        driver().findElement(By.xpath("//button[contains(@id,'-cancel')]")).click();
        assertEquals(driver().findElement(By.id("action-result")).getText(), "cancel clicked");
    }

    @Test
    public void xpathWithTextAndAxes() {
        open("locators.html");

        // Find the row by the person's NAME, then go to the Edit button in the same row.
        driver().findElement(By.xpath("//td[text()='Ben Silva']/following-sibling::td/button")).click();
        assertEquals(driver().findElement(By.id("edit-result")).getText(), "Editing Ben Silva");

        // ancestor:: walks up. Count everyone in Colombo.
        List<WebElement> colombo = driver().findElements(By.xpath("//td[normalize-space()='Colombo']/ancestor::tr"));
        assertEquals(colombo.size(), 2);
    }

    @Test
    public void relativeLocators() {
        open("locators.html");

        // Selenium 4: find an element by its position relative to another one.
        WebElement subscribe = driver().findElement(with(By.tagName("button")).toRightOf(By.id("newsletter-email")));
        assertEquals(subscribe.getText(), "Subscribe");

        open("login.html");
        WebElement belowUsername = driver().findElement(with(By.tagName("input")).below(By.id("username")));
        assertEquals(belowUsername.getDomAttribute("id"), "password");
    }

    @Test
    public void findElementThrowsFindElementsDoesNot() {
        open("login.html");

        assertThrows(NoSuchElementException.class, () -> driver().findElement(By.id("does-not-exist")));
        assertTrue(driver().findElements(By.id("does-not-exist")).isEmpty());
    }

    @Test
    public void searchInsideAnElement() {
        open("shop.html");
        WebElement card = visible(By.cssSelector(".product-card[data-id='2']"));

        // card.findElement searches only INSIDE the card. In XPath, start with "." for the same effect.
        assertEquals(card.findElement(By.className("product-name")).getText(), "Bike Light");
        assertEquals(card.findElement(By.xpath(".//p[@class='price']")).getText(), "$9.99");
    }
}
