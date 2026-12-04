package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AccountPage extends BasePage {

    private final By welcome = By.id("welcome");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public String welcomeText() {
        wait.until(ExpectedConditions.textMatches(welcome, java.util.regex.Pattern.compile("^Welcome.*")));
        return driver.findElement(welcome).getText();
    }

    public ShopPage goShopping() {
        click(By.id("go-shopping"));
        return new ShopPage(driver).waitUntilLoaded();
    }
}
