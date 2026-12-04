package lessons;

import framework.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 02: typing, clicking, dropdowns, checkboxes and radio buttons.
 *
 * Reading values: getText() = visible text, getDomProperty("value") = what is in an input now,
 * getDomAttribute("x") = the attribute written in the HTML. (getAttribute is deprecated.)
 */
public class Lesson02InteractionsTest extends BaseTest {

    @Test
    public void typeClearAndReadInputs() {
        open("forms.html");
        WebElement bio = driver().findElement(By.id("bio"));

        assertEquals(bio.getDomProperty("value"), "Prefilled text that the test must clear first.");
        bio.clear(); // sendKeys APPENDS, so clear first
        bio.sendKeys("I test things.");
        assertEquals(bio.getDomProperty("value"), "I test things.");
    }

    @Test
    public void elementState() {
        open("forms.html");

        WebElement code = driver().findElement(By.id("readonly-code"));
        assertTrue(code.isDisplayed());
        assertTrue(code.isEnabled(), "read-only is NOT disabled");
        assertEquals(code.getDomAttribute("readonly"), "true");
        assertTrue(driver().findElement(By.id("int-ui")).isSelected(), "checked by default");
    }

    @Test(groups = "smoke")
    public void selectDropdown() {
        open("forms.html");
        Select country = new Select(driver().findElement(By.id("country")));

        country.selectByVisibleText("Sri Lanka");
        assertEquals(country.getFirstSelectedOption().getText(), "Sri Lanka");

        country.selectByValue("uk");
        assertEquals(country.getFirstSelectedOption().getText(), "United Kingdom");

        country.selectByIndex(2);
        assertEquals(country.getFirstSelectedOption().getDomProperty("value"), "in");

        List<String> options = country.getOptions().stream().map(WebElement::getText).toList();
        assertEquals(options.size(), 6);
        assertFalse(country.isMultiple());
        assertFalse(driver().findElement(By.cssSelector("#country option[value='au']")).isEnabled());
    }

    @Test
    public void multiSelect() {
        open("forms.html");
        Select skills = new Select(driver().findElement(By.id("skills")));

        assertTrue(skills.isMultiple());
        skills.selectByValue("java");
        skills.selectByVisibleText("Selenium");
        assertEquals(skills.getAllSelectedOptions().size(), 2);

        skills.deselectByValue("java");
        assertEquals(skills.getAllSelectedOptions().get(0).getText(), "Selenium");
        skills.deselectAll();
        assertTrue(skills.getAllSelectedOptions().isEmpty());
    }

    @Test
    public void radioButtonsAndCheckboxes() {
        open("forms.html");

        WebElement mid = driver().findElement(By.id("exp-mid"));
        mid.click();
        assertTrue(mid.isSelected());
        driver().findElement(By.id("exp-senior")).click();
        assertFalse(mid.isSelected(), "radios in one group: only one stays selected");

        WebElement ui = driver().findElement(By.id("int-ui"));
        ui.click(); // a click TOGGLES a checkbox: check the state before clicking
        assertFalse(ui.isSelected());
    }

    @Test
    public void customDropdownWithoutSelect() {
        open("shop.html");
        visible(By.cssSelector(".product-card"));

        // Not a <select>, so the Select class cannot help: click to open, then click the option.
        driver().findElement(By.cssSelector("#category-filter .trigger")).click();
        driver().findElement(By.xpath("//div[@id='category-filter']//li[text()='Clothing']")).click();

        assertEquals(driver().findElement(By.cssSelector("#category-filter .trigger")).getText(), "Clothing");
        assertEquals(driver().findElements(By.cssSelector(".product-card")).size(), 3);
    }

    @Test(groups = "smoke")
    public void fillAndSubmitTheWholeForm() {
        open("forms.html");

        driver().findElement(By.id("full-name")).sendKeys("Ava Perera");
        driver().findElement(By.id("email")).sendKeys("ava@example.com");
        new Select(driver().findElement(By.id("country"))).selectByVisibleText("Sri Lanka");
        driver().findElement(By.id("exp-junior")).click();
        driver().findElement(By.id("int-api")).click();
        driver().findElement(By.id("terms")).click();
        driver().findElement(By.id("submit")).click();

        String summary = visible(By.id("summary")).getText();
        assertTrue(summary.contains("\"fullName\": \"Ava Perera\""), summary);
        assertTrue(summary.contains("\"country\": \"lk\""), summary);
        assertTrue(summary.contains("\"experience\": \"junior\""), summary);
    }

    @Test
    public void validationMessage() {
        open("forms.html");

        driver().findElement(By.id("full-name")).sendKeys("Ava Perera");
        driver().findElement(By.id("email")).sendKeys("not-an-email");
        driver().findElement(By.id("submit")).click();

        waitFor().until(ExpectedConditions.textToBe(By.id("form-error"), "Enter a valid email"));
    }
}
