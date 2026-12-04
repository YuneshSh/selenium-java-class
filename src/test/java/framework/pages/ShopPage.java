package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * The same idea WITH PageFactory: @FindBy fields are filled with lazy proxies.
 * Each time you touch a field, Selenium finds the element again, so re-rendered
 * lists do not go stale. Handy, but see the README for why many teams now prefer
 * plain By locators (lesson 05).
 */
public class ShopPage extends BasePage {

    @FindBy(css = ".product-card")
    private List<WebElement> cards;

    @FindBy(css = ".product-card .product-name")
    private List<WebElement> names;

    @FindBy(id = "sort")
    private WebElement sortDropdown;

    @FindBy(id = "search")
    private WebElement searchBox;

    @FindBy(id = "in-stock")
    private WebElement inStockOnly;

    public ShopPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public ShopPage open() {
        openPath("shop.html");
        return waitUntilLoaded();
    }

    public ShopPage waitUntilLoaded() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector(".product-card"), 0));
        return this;
    }

    public List<String> productNames() {
        return names.stream().map(WebElement::getText).toList();
    }

    public int productCount() {
        return cards.size();
    }

    public ShopPage sortBy(String visibleText) {
        new Select(sortDropdown).selectByVisibleText(visibleText);
        return this;
    }

    public ShopPage search(String term) {
        searchBox.clear();
        searchBox.sendKeys(term);
        return this;
    }

    public ShopPage showInStockOnly() {
        if (!inStockOnly.isSelected()) inStockOnly.click();
        return this;
    }

    /** Finds the card by the product's visible name, then the button inside it. */
    public ShopPage addToCart(String productName) {
        WebElement card = driver.findElement(By.xpath(
                "//div[contains(@class,'product-card')][.//h3[normalize-space()='" + productName + "']]"));
        card.findElement(By.cssSelector("button.add-to-cart")).click();
        return this;
    }

    public String priceOf(String productName) {
        return driver.findElement(By.xpath(
                "//h3[normalize-space()='" + productName + "']/following-sibling::p[@class='price']")).getText();
    }

    public CartPage openCart() {
        click(By.cssSelector("a[href='cart.html']"));
        return new CartPage(driver);
    }
}
