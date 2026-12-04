package lessons;

import framework.BaseTest;
import framework.Config;
import framework.DriverFactory;
import framework.pages.LoginPage;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.HasCapabilities;
import org.testng.ITestContext;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 10: cross-browser and headless.
 *
 *   mvn test -Dtest=Lesson10CrossBrowserHeadlessTest -Dbrowser=firefox
 *   mvn test -Dsuite=suites/cross-browser.xml      (same tests on Chrome AND Firefox)
 *   mvn test -Dheadless=false                      (watch the browser)
 *
 * One test, any browser: DriverFactory turns the browser name into the right
 * Options class (ChromeOptions, FirefoxOptions, EdgeOptions).
 */
public class Lesson10CrossBrowserHeadlessTest extends BaseTest {

    private String expectedBrowser(ITestContext context) {
        String fromXml = context.getCurrentXmlTest().getParameter("browser");
        return fromXml != null ? fromXml : Config.browser();
    }

    @Test(groups = "smoke")
    public void runsOnTheConfiguredBrowser(ITestContext context) {
        Capabilities caps = ((HasCapabilities) driver()).getCapabilities();
        String expected = Map.of("chrome", "chrome", "firefox", "firefox", "edge", "msedge")
                .get(expectedBrowser(context));

        assertEquals(caps.getBrowserName(), expected);
        System.out.printf("Running on %s %s%n", caps.getBrowserName(), caps.getBrowserVersion());
    }

    @Test
    public void sameJourneyOnEveryBrowser() {
        String welcome = new LoginPage(driver()).open().loginAs("standard_user", "secret123").welcomeText();
        assertEquals(welcome, "Welcome, Standard User");
    }

    @Test
    public void headlessStillHasAWindowSize() {
        // Headless browsers start small (800x600) unless you set a size: layouts and
        // "element not visible" bugs differ. DriverFactory always sets 1366x900.
        Dimension size = driver().manage().window().getSize();
        assertTrue(size.getWidth() >= 1200, "width " + size.getWidth());
    }

    @Test
    public void headlessUserAgent(ITestContext context) {
        String ua = (String) ((JavascriptExecutor) driver()).executeScript("return navigator.userAgent;");
        if (Config.headless() && expectedBrowser(context).equals("chrome")) {
            // Some sites block "HeadlessChrome": one reason headless can behave differently.
            assertTrue(ua.contains("HeadlessChrome"), ua);
        }
        assertTrue(ua.startsWith("Mozilla/5.0"), ua);
    }

    @Test
    public void optionsPerBrowser() {
        ChromeOptions chrome = (ChromeOptions) DriverFactory.options("chrome", true, false);
        FirefoxOptions firefox = (FirefoxOptions) DriverFactory.options("firefox", true, false);

        @SuppressWarnings("unchecked")
        List<String> chromeArgs = (List<String>) ((Map<String, Object>) chrome.asMap().get("goog:chromeOptions")).get("args");
        assertTrue(chromeArgs.contains("--headless=new"));
        assertEquals(firefox.getBrowserName(), "firefox");
    }
}
