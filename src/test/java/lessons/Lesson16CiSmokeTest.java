package lessons;

import framework.BaseTest;
import framework.Config;
import framework.pages.LoginPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 16 (bonus): Selenium in CI with GitHub Actions.
 *
 * The workflow is .github/workflows/selenium-tests.yml:
 *   - runs on every push and pull request (and by hand)
 *   - sets up Java 21 with Maven caching
 *   - runs headless Chrome (ubuntu runners already have Chrome)
 *   - uploads screenshots + reports as artifacts, even when tests fail
 *   - a matrix job runs lesson 10 on Firefox, another runs lesson 12 against a Grid container
 *
 * mvn test -Dsuite=suites/smoke.xml runs only the "smoke" group: a fast check for every push.
 */
public class Lesson16CiSmokeTest extends BaseTest {

    @Test(groups = "smoke")
    public void ciRunsHeadless() {
        // GitHub Actions sets CI=true. There is no screen on a CI machine.
        if ("true".equals(System.getenv("CI"))) assertTrue(Config.headless(), "CI must run headless");
    }

    @Test(groups = "smoke")
    public void criticalPathStillWorks() {
        String welcome = new LoginPage(driver()).open().loginAs("standard_user", "secret123").welcomeText();
        assertEquals(welcome, "Welcome, Standard User");
    }
}
