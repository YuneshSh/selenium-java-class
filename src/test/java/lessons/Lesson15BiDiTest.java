package lessons;

import framework.BaseTest;
import framework.Config;
import framework.DemoApp;
import framework.DriverFactory;
import framework.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.bidi.log.ConsoleLogEntry;
import org.openqa.selenium.bidi.log.JavascriptLogEntry;
import org.openqa.selenium.bidi.log.LogLevel;
import org.openqa.selenium.bidi.module.LogInspector;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.BytesValue;
import org.openqa.selenium.bidi.network.Header;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.bidi.network.ProvideResponseParameters;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 15: Selenium 4 + WebDriver BiDi.
 *
 * Classic WebDriver is request/response: the test asks, the browser answers.
 * BiDi (bidirectional) keeps a WebSocket open, so the BROWSER can push events
 * to the test: console messages, JavaScript errors, network requests.
 * It is a W3C standard, so the same code works in Chrome, Edge and Firefox
 * (the older CDP/DevTools API is Chromium-only and tied to the Chrome version).
 *
 * Turn it on with options.enableBiDi() (see DriverFactory).
 */
public class Lesson15BiDiTest extends BaseTest {

    /** Same as BaseTest, but with BiDi switched on. Overriding replaces the parent @BeforeMethod. */
    @Override
    @BeforeMethod(alwaysRun = true)
    public void openBrowser(ITestContext context) {
        DriverManager.set(DriverFactory.create(Config.browser(), Config.headless(), true));
    }

    @Test(groups = "smoke")
    public void captureConsoleLog() throws Exception {
        try (LogInspector logs = new LogInspector(driver())) {
            CompletableFuture<ConsoleLogEntry> entry = new CompletableFuture<>();
            logs.onConsoleEntry(entry::complete);

            open("console.html");
            driver().findElement(By.id("log-info")).click();

            // The page also logs nothing else on load, so the first entry is ours.
            ConsoleLogEntry log = entry.get(5, TimeUnit.SECONDS);
            assertEquals(log.getText(), "User clicked the log button");
            assertEquals(log.getLevel(), LogLevel.INFO);
        }
    }

    @Test
    public void captureConsoleErrors() throws Exception {
        try (LogInspector logs = new LogInspector(driver())) {
            List<ConsoleLogEntry> errors = new CopyOnWriteArrayList<>();
            logs.onConsoleEntry(e -> {
                if (e.getLevel() == LogLevel.ERROR) errors.add(e);
            });

            open("console.html");
            driver().findElement(By.id("log-error")).click();

            waitFor().until(d -> !errors.isEmpty());
            assertEquals(errors.get(0).getText(), "Something went wrong");
        }
    }

    @Test
    public void failOnUncaughtJavaScriptErrors() throws Exception {
        try (LogInspector logs = new LogInspector(driver())) {
            CompletableFuture<JavascriptLogEntry> jsError = new CompletableFuture<>();
            logs.onJavaScriptException(jsError::complete);

            open("console.html");
            driver().findElement(By.id("throw-error")).click();

            assertTrue(jsError.get(5, TimeUnit.SECONDS).getText().contains("Boom: unhandled error"));
        }
    }

    @Test
    public void listenToNetworkRequests() {
        try (Network network = new Network(driver())) {
            List<String> urls = new CopyOnWriteArrayList<>();
            network.onBeforeRequestSent(request -> urls.add(request.getRequest().getUrl()));

            open("console.html");
            waitFor().until(d -> urls.stream().anyMatch(u -> u.endsWith("/api/products")));
            assertTrue(urls.stream().anyMatch(u -> u.endsWith("/console.html")), urls.toString());
        }
    }

    @Test(groups = "smoke")
    public void mockAnApiResponse() {
        try (Network network = new Network(driver())) {
            // Stop matching requests before they are sent...
            network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                    .urlStringPattern(DemoApp.url("api/products")));
            // ...and answer them ourselves. The server never sees them.
            network.onBeforeRequestSent(request -> {
                if (!request.isBlocked()) return;
                network.provideResponse(new ProvideResponseParameters(request.getRequest().getRequestId())
                        .statusCode(200)
                        .headers(List.of(new Header("Content-Type", new BytesValue(BytesValue.Type.STRING, "application/json"))))
                        .body(new BytesValue(BytesValue.Type.STRING, "[{\"id\": 99, \"name\": \"Mocked Hat\", \"price\": 1}]")));
            });

            open("console.html");
            waitFor().until(ExpectedConditions.textToBe(By.id("first-product"), "Mocked Hat"));
            assertEquals(driver().findElement(By.id("product-count")).getText(), "1");
        }
    }

    @Test
    public void simulateAServerError() {
        try (Network network = new Network(driver())) {
            network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                    .urlStringPattern(DemoApp.url("api/products")));
            network.onBeforeRequestSent(request -> {
                if (!request.isBlocked()) return;
                network.provideResponse(new ProvideResponseParameters(request.getRequest().getRequestId())
                        .statusCode(500).reasonPhrase("Internal Server Error"));
            });

            // Does the UI handle a failing backend gracefully? Hard to test without mocking.
            open("console.html");
            waitFor().until(ExpectedConditions.textToBe(By.id("api-error"), "Could not load products: Server error 500"));
        }
    }
}
