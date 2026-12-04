package framework;

import framework.listeners.ScreenshotListener;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestContext;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;

import java.time.Duration;

/**
 * Every lesson test extends this class.
 *
 *   @BeforeSuite  start the demo app once
 *   @BeforeMethod open a fresh browser for EACH test (tests never share state)
 *   @AfterMethod  close it, even when the test failed
 *
 * The screenshot listener saves a PNG of the page whenever a test fails (lesson 09).
 */
@Listeners(ScreenshotListener.class)
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void startDemoApp() {
        DemoApp.baseUrl();
    }

    /**
     * A {@code <parameter name="browser" value="firefox"/>} in the suite XML wins over
     * config.properties, so one suite file can run the same tests on several browsers (lesson 10).
     */
    @BeforeMethod(alwaysRun = true)
    public void openBrowser(ITestContext context) {
        String browser = context.getCurrentXmlTest().getParameter("browser");
        if (browser == null || browser.isBlank()) browser = Config.browser();
        DriverManager.set(DriverFactory.create(browser, Config.headless(), false));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.get();
    }

    /** Opens a demo page: open("login.html"). */
    protected void open(String path) {
        driver().get(DemoApp.url(path));
    }

    protected WebDriverWait waitFor() {
        return new WebDriverWait(driver(), Duration.ofSeconds(Config.timeoutSeconds()));
    }

    protected WebElement visible(By locator) {
        return waitFor().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
