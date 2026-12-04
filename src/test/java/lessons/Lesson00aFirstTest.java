package lessons;

import framework.Config;
import framework.DemoApp;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 00a: your first Selenium test, with no framework at all.
 *
 * How it works: your Java code -> (W3C WebDriver protocol over HTTP) -> chromedriver -> Chrome.
 * Selenium Manager (built into Selenium 4.6+) finds or downloads chromedriver for you.
 *
 * Every later lesson extends framework.BaseTest, which does the setup below for you.
 */
public class Lesson00aFirstTest {

    private WebDriver driver;

    @BeforeMethod
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) options.addArguments("--headless=new"); // no visible window (CI)
        if ("root".equals(System.getProperty("user.name"))) options.addArguments("--no-sandbox"); // only for Docker/root
        driver = new ChromeDriver(options); // starts chromedriver, which starts Chrome
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) driver.quit(); // quit() closes every window AND stops chromedriver
    }

    @Test(groups = "smoke")
    public void opensTheLoginPage() {
        driver.get(DemoApp.url("login.html")); // waits for the page "load" event

        assertEquals(driver.getTitle(), "Login - ClickShop");
        assertTrue(driver.getCurrentUrl().endsWith("/login.html"));
    }

    @Test
    public void navigatesBackForwardAndRefresh() {
        driver.get(DemoApp.url("index.html"));
        driver.navigate().to(DemoApp.url("login.html"));

        driver.navigate().back();
        assertEquals(driver.getTitle(), "ClickShop - Selenium practice app");

        driver.navigate().forward();
        driver.navigate().refresh();
        assertEquals(driver.getTitle(), "Login - ClickShop");
    }

    @Test(groups = "smoke")
    public void logsIn() {
        driver.get(DemoApp.url("login.html"));

        // findElement: locate ONE element. sendKeys: type. click: click.
        driver.findElement(By.id("username")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret123");
        driver.findElement(By.id("login-button")).click();

        // The next page loads data with fetch(), so WAIT for the text instead of sleeping.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.textToBe(By.id("welcome"), "Welcome, Standard User"));

        WebElement welcome = driver.findElement(By.id("welcome"));
        assertEquals(welcome.getText(), "Welcome, Standard User");
        assertTrue(driver.getCurrentUrl().endsWith("/account.html"));
    }

    @Test
    public void readsPageInformation() {
        driver.get(DemoApp.url("login.html"));

        String html = driver.getPageSource();
        String handle = driver.getWindowHandle();

        assertTrue(html.contains("id=\"login-form\""));
        assertTrue(handle != null && !handle.isBlank(), "every window has a handle (an id)");
        assertEquals(driver.findElement(By.tagName("h1")).getText(), "Log in");
    }
}
