package lessons;

import framework.BaseTest;
import framework.DriverManager;
import framework.listeners.ScreenshotListener;
import lessons.demo.AlwaysFailsDemo;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Reporter;
import org.testng.TestListenerAdapter;
import org.testng.TestNG;
import org.testng.annotations.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 09: screenshots, listeners and reports.
 *
 *   TakesScreenshot          the whole visible page (OutputType.FILE, BYTES or BASE64)
 *   WebElement screenshot    just one element (Selenium 4)
 *   Listeners                code that TestNG calls on events: start, pass, fail, skip
 *                            framework/listeners/ScreenshotListener   PNG on every failure
 *                            framework/listeners/ExtentReportListener target/extent-report.html
 *   Built-in reports         target/surefire-reports/index.html and emailable-report.html
 */
public class Lesson09ScreenshotsAndReportsTest extends BaseTest {

    private static final byte[] PNG_MAGIC = {(byte) 0x89, 'P', 'N', 'G'};

    @Test(groups = "smoke")
    public void fullPageScreenshot() throws Exception {
        open("shop.html");
        visible(By.cssSelector(".product-card"));

        File tmp = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.FILE);
        Path saved = Path.of("target", "screenshots", "shop-page.png");
        Files.createDirectories(saved.getParent());
        Files.copy(tmp.toPath(), saved, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        assertTrue(isPng(Files.readAllBytes(saved)));
        Reporter.log("Saved " + saved.toAbsolutePath()); // shows in TestNG's HTML report
    }

    @Test
    public void elementScreenshotIsSmaller() {
        open("shop.html");
        WebElement card = visible(By.cssSelector(".product-card"));

        byte[] page = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
        byte[] element = card.getScreenshotAs(OutputType.BYTES);

        assertTrue(isPng(element));
        assertTrue(element.length < page.length, "one card is smaller than the whole page");
    }

    @Test
    public void base64ForEmbeddingInReports() {
        open("login.html");
        String base64 = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BASE64);
        assertTrue(isPng(Base64.getDecoder().decode(base64)));
    }

    @Test
    public void listenerTakesAScreenshotWhenATestFails() throws Exception {
        Path expected = ScreenshotListener.DIR.resolve("AlwaysFailsDemo.failsOnPurpose.png");
        Files.deleteIfExists(expected);

        // Run a deliberately failing test class with TestNG's Java API.
        // (It uses this thread's DriverManager slot, so keep ours aside and put it back.)
        WebDriver ours = DriverManager.get();
        TestListenerAdapter results = new TestListenerAdapter();
        TestNG testng = new TestNG(false);
        testng.setTestClasses(new Class[]{AlwaysFailsDemo.class});
        testng.setUseDefaultListeners(false);
        testng.addListener(results);
        testng.run();
        DriverManager.set(ours);

        assertEquals(results.getFailedTests().size(), 1, "the demo test failed, as planned");
        assertTrue(Files.exists(expected), "screenshot saved at " + expected.toAbsolutePath());
        assertTrue(isPng(Files.readAllBytes(expected)));
    }

    private static boolean isPng(byte[] bytes) {
        if (bytes.length < 4) return false;
        for (int i = 0; i < 4; i++) if (bytes[i] != PNG_MAGIC[i]) return false;
        return true;
    }
}
