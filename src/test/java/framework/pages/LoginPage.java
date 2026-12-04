package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page object WITHOUT PageFactory: private By locators + methods named after
 * what a user does. Tests never see a locator (lesson 05).
 */
public class LoginPage extends BasePage {

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.cssSelector("[data-testid='login-button']");
    private final By error = By.id("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        openPath("login.html");
        return this;
    }

    /** Happy path: returns the NEXT page, so tests read like a story. */
    public AccountPage loginAs(String user, String pass) {
        submit(user, pass);
        wait.until(ExpectedConditions.urlContains("account.html"));
        return new AccountPage(driver);
    }

    /** Unhappy path: stays on this page. */
    public LoginPage loginExpectingError(String user, String pass) {
        submit(user, pass);
        wait.until(ExpectedConditions.textMatches(error, java.util.regex.Pattern.compile(".+")));
        return this;
    }

    public String errorMessage() {
        return driver.findElement(error).getText();
    }

    private void submit(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
    }
}
