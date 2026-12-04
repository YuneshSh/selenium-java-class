package lessons;

import framework.BaseTest;
import framework.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 04: TestNG essentials.
 *
 * Order of annotations for one class:
 *   @BeforeSuite > @BeforeTest > @BeforeClass > (@BeforeMethod > @Test > @AfterMethod) x N
 *   > @AfterClass > @AfterTest > @AfterSuite
 *
 * Test attributes: priority, groups, dependsOnMethods, enabled, timeOut,
 * invocationCount, expectedExceptions, description, retryAnalyzer, dataProvider.
 */
public class Lesson04TestNgEssentialsTest extends BaseTest {

    private final List<String> events = new ArrayList<>();
    private boolean loggedIn;

    @BeforeClass
    public void beforeClass() {
        events.add("beforeClass"); // once, before the first test in this class
    }

    @BeforeMethod
    public void beforeEachTest() {
        events.add("beforeMethod"); // runs AFTER BaseTest's @BeforeMethod (parent first)
    }

    @AfterClass
    public void afterClass() {
        events.clear(); // once, after the last test in this class
    }

    @Test(priority = 1, description = "Lifecycle: beforeClass ran once, beforeMethod before every test")
    public void lifecycleOrder() {
        assertEquals(events.get(0), "beforeClass");
        assertEquals(events.get(1), "beforeMethod");
    }

    @Test(priority = 2, groups = {"smoke", "login"})
    public void login() {
        new LoginPage(driver()).open().loginAs("standard_user", "secret123");
        loggedIn = true;
    }

    @Test(priority = 3, dependsOnMethods = "login")
    public void runsOnlyIfLoginPassed() {
        // If login() fails, TestNG SKIPS this test instead of failing it too.
        assertTrue(loggedIn);
    }

    @Test(priority = 4)
    public void hardAssertStopsAtTheFirstFailure() {
        open("login.html");
        // Assert.* throws immediately: the lines after a failed assert never run.
        Assert.assertEquals(driver().getTitle(), "Login - ClickShop");
        Assert.assertTrue(driver().findElement(By.id("username")).isDisplayed());
    }

    @Test(priority = 5)
    public void softAssertCollectsEveryFailure() {
        open("login.html");
        SoftAssert softly = new SoftAssert();

        softly.assertEquals(driver().getTitle(), "Login - ClickShop", "title");
        softly.assertTrue(driver().findElement(By.id("username")).isDisplayed(), "username visible");
        softly.assertTrue(driver().findElement(By.id("password")).isDisplayed(), "password visible");
        softly.assertEquals(driver().findElement(By.id("login-button")).getText(), "Log in", "button text");

        softly.assertAll(); // REQUIRED: reports every failed check at once. Forget it and nothing fails.
    }

    @Test(priority = 6, expectedExceptions = NoSuchElementException.class)
    public void expectedException() {
        open("login.html");
        driver().findElement(By.id("no-such-element"));
    }

    @Test(priority = 7, timeOut = 15_000)
    public void failsIfSlowerThanTheTimeOut() {
        open("index.html");
        assertEquals(driver().getTitle(), "ClickShop - Selenium practice app");
    }

    @Test(priority = 8, invocationCount = 2)
    public void runsTwice() {
        open("index.html");
        assertTrue(driver().getCurrentUrl().endsWith("index.html"));
    }

    @Test(enabled = false, description = "Disabled tests are not run and do not show in results")
    public void disabledTest() {
        Assert.fail("never runs");
    }
}
