package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {

    private final By itemNames = By.cssSelector(".cart-item .item-name");
    private final By total = By.id("total");
    private final By firstName = By.id("first-name");
    private final By lastName = By.id("last-name");
    private final By postalCode = By.id("postal-code");
    private final By placeOrder = By.id("place-order");
    private final By checkoutError = By.id("checkout-error");
    private final By confirmation = By.cssSelector("#confirmation h2");

    public CartPage(WebDriver driver) {
        super(driver);
        visible(total);
    }

    public List<String> itemNames() {
        return driver.findElements(itemNames).stream().map(WebElement::getText).toList();
    }

    public String total() {
        return driver.findElement(total).getText();
    }

    public CartPage checkout(String first, String last, String postal) {
        type(firstName, first);
        type(lastName, last);
        type(postalCode, postal);
        click(placeOrder);
        return this;
    }

    public String confirmationMessage() {
        return visible(confirmation).getText();
    }

    public String errorMessage() {
        return visible(checkoutError).getText();
    }
}
