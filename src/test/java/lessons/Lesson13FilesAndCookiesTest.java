package lessons;

import framework.BaseTest;
import framework.Config;
import framework.DriverFactory;
import framework.DriverManager;
import framework.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 13: file upload, file download and cookies.
 *
 *   upload    sendKeys(absolutePath) on the <input type="file">. Never click it: the OS
 *             file dialog is outside the browser and Selenium cannot touch it.
 *   download  tell the browser where to save (DriverFactory prefs), click, then wait for the file.
 *   cookies   driver.manage().getCookies() / addCookie() / deleteCookieNamed()
 */
public class Lesson13FilesAndCookiesTest extends BaseTest {

    @Test(groups = "smoke")
    public void uploadAFile() {
        open("files.html");
        Path file = Path.of("src", "test", "resources", "files", "sample.txt").toAbsolutePath();

        // On a Grid the file is on YOUR machine, not the node: LocalFileDetector uploads it first.
        if (!Config.gridUrl().isBlank()) ((RemoteWebDriver) driver()).setFileDetector(new LocalFileDetector());

        driver().findElement(By.id("file-upload")).sendKeys(file.toString());
        driver().findElement(By.id("upload-button")).click();

        String result = visible(By.id("upload-result")).getText();
        assertTrue(result.startsWith("Uploaded sample.txt ("), result);
        assertEquals(driver().findElement(By.id("file-preview")).getText(), "Hello from the Selenium with Java class");
    }

    @Test
    public void downloadAFile() throws Exception {
        Path csv = DriverFactory.DOWNLOAD_DIR.resolve("orders.csv");
        Files.deleteIfExists(csv);

        open("files.html");
        driver().findElement(By.id("download-csv")).click();

        // Poll the folder until the file is there and fully written (no .crdownload).
        waitFor().withTimeout(Duration.ofSeconds(15)).until(d -> Files.exists(csv) && csv.toFile().length() > 0);
        String content = Files.readString(csv);
        assertTrue(content.startsWith("order_id,customer,total,status"), content);
        assertTrue(content.contains("1002,Ben,49.99,SHIPPED"), content);
    }

    @Test
    public void readCookiesAfterLogin() {
        new LoginPage(driver()).open().loginAs("standard_user", "secret123").welcomeText();

        Cookie session = driver().manage().getCookieNamed("session");
        assertNotNull(session, "the server set a session cookie");
        assertTrue(session.isHttpOnly(), "JavaScript cannot read it, but WebDriver can");
        assertEquals(session.getPath(), "/");
    }

    @Test
    public void reuseALoginWithACookie() {
        // 1. Log in once through the UI and keep the cookie.
        new LoginPage(driver()).open().loginAs("standard_user", "secret123").welcomeText();
        Cookie session = driver().manage().getCookieNamed("session");

        // 2. A brand-new browser: no cookies, not logged in.
        DriverManager.quit();
        DriverManager.set(DriverFactory.create());

        // 3. Cookies belong to a domain, so open a page on it first, then add the cookie.
        open("index.html");
        driver().manage().addCookie(new Cookie.Builder(session.getName(), session.getValue()).path("/").isHttpOnly(true).build());

        open("account.html");
        assertEquals(waitForWelcome(), "Welcome, Standard User");
    }

    @Test
    public void deletingTheCookieLogsYouOut() {
        new LoginPage(driver()).open().loginAs("standard_user", "secret123").welcomeText();

        driver().manage().deleteCookieNamed("session");
        assertNull(driver().manage().getCookieNamed("session"));

        open("account.html");
        waitFor().until(ExpectedConditions.urlContains("login.html"));
    }

    private String waitForWelcome() {
        WebElement welcome = driver().findElement(By.id("welcome"));
        waitFor().until(ExpectedConditions.textToBePresentInElement(welcome, "Welcome"));
        return welcome.getText();
    }
}
