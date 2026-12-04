package lessons;

import framework.BaseTest;
import framework.Config;
import framework.DemoApp;
import org.openqa.selenium.By;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 00b: how the project is organised.
 *
 *   pom.xml                     dependencies (Selenium, TestNG) + plugins (Surefire runs TestNG)
 *   testng.xml                  which classes run, in parallel or not, with which listeners
 *   src/test/resources/config.properties   browser, headless, timeout, baseUrl
 *   src/test/java/framework     BaseTest, DriverFactory, page objects, listeners
 *   src/test/java/lessons       one test class per lesson
 *
 * Run it:  mvn test                         (whole suite from testng.xml)
 *          mvn test -Dtest=Lesson00bProjectStructureTest
 *          mvn test -Dsuite=suites/smoke.xml (only tests in the "smoke" group)
 *          mvn test -Dbrowser=firefox -Dheadless=false
 */
public class Lesson00bProjectStructureTest extends BaseTest {

    @Test
    public void configHasSensibleDefaults() {
        assertFalse(Config.browser().isBlank());
        assertTrue(Config.timeoutSeconds() > 0);
    }

    @Test
    public void systemPropertyOverridesTheFile() {
        // Same as running: mvn test -DmyKey=fromCommandLine
        System.setProperty("timeout", "42");
        try {
            assertEquals(Config.timeoutSeconds(), 42);
        } finally {
            System.clearProperty("timeout");
        }
    }

    @Test
    public void demoAppUrlIsBuiltFromConfig() {
        assertTrue(DemoApp.url("login.html").matches("http://[^/]+:\\d+/login\\.html"), DemoApp.url("login.html"));
    }

    @Test
    @Parameters("environment")
    public void readsAParameterFromTestngXml(@Optional("local") String environment) {
        // testng.xml: <parameter name="environment" value="ci"/>. @Optional gives the default.
        assertTrue(environment.equals("local") || environment.equals("ci"), environment);
    }

    @Test(groups = "smoke")
    public void homePageListsEveryPracticePage() {
        open("index.html");
        assertEquals(driver().findElements(By.cssSelector("main .card")).size(), 10);
    }
}
