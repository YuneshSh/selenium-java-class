package lessons;

import framework.BaseTest;
import framework.Config;
import framework.DriverFactory;
import framework.pages.LoginPage;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 12: Selenium Grid and RemoteWebDriver.
 *
 * Start a Grid with Docker, then point the tests at it:
 *   docker compose -f docker-compose.grid.yml up -d           Grid UI: http://localhost:4444
 *   mvn test -Dtest=Lesson12SeleniumGridTest -DgridUrl=http://localhost:4444 -DappHost=host.docker.internal
 *
 * appHost: the browser now runs INSIDE Docker, where "localhost" means the container.
 * host.docker.internal is how a container reaches your machine.
 *
 * Without -DgridUrl the Grid tests are SKIPPED (not failed), so `mvn test` works anywhere.
 */
public class Lesson12SeleniumGridTest extends BaseTest {

    private void requireGrid() {
        if (Config.gridUrl().isBlank()) throw new SkipException("No gridUrl set: start a Grid to run this test (see class comment)");
    }

    @Test
    public void sameOptionsWorkLocallyOrRemotely() {
        // RemoteWebDriver sends these capabilities to the Grid; the Grid picks a matching node.
        MutableCapabilities caps = DriverFactory.options("chrome", true, false);
        assertEquals(caps.getBrowserName(), "chrome");
        assertTrue(driver() instanceof RemoteWebDriver, "ChromeDriver IS a RemoteWebDriver talking to a local chromedriver");
    }

    @Test(groups = "grid")
    public void gridIsReady() throws Exception {
        requireGrid();
        HttpResponse<String> status = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(Config.gridUrl() + "/status")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(status.statusCode(), 200);
        // "ready" turns false while every slot is busy (this test's own browser may hold the only one),
        // so check that at least one node is UP instead.
        assertTrue(status.body().matches("(?s).*\"availability\":\\s*\"UP\".*"), status.body());
    }

    @Test(groups = "grid")
    public void runsOnARemoteNode() {
        requireGrid();
        Capabilities caps = ((HasCapabilities) driver()).getCapabilities();
        assertNotNull(((RemoteWebDriver) driver()).getSessionId());
        System.out.printf("Grid session on %s %s (%s)%n", caps.getBrowserName(), caps.getBrowserVersion(), caps.getPlatformName());
    }

    @Test(groups = "grid")
    public void loginThroughTheGrid() {
        requireGrid();
        String welcome = new LoginPage(driver()).open().loginAs("standard_user", "secret123").welcomeText();
        assertEquals(welcome, "Welcome, Standard User");
    }
}
