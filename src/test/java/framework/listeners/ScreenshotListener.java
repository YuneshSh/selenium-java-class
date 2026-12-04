package framework.listeners;

import framework.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Saves a screenshot when a test fails (lesson 09).
 *
 * Why IInvokedMethodListener and not ITestListener.onTestFailure?
 * afterInvocation runs straight after the test method, BEFORE @AfterMethod
 * closes the browser, so the page is still there to photograph.
 */
public class ScreenshotListener implements IInvokedMethodListener {

    public static final Path DIR = Path.of("target", "screenshots");

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || result.getStatus() != ITestResult.FAILURE || !DriverManager.has()) return;
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        try {
            Path file = capture(DriverManager.get(), name);
            result.setAttribute("screenshot", file.toAbsolutePath().toString());
            Reporter.log("Screenshot: " + file.toAbsolutePath(), true);
        } catch (Exception e) {
            Reporter.log("Could not take a screenshot: " + e.getMessage(), true);
        }
    }

    public static Path capture(WebDriver driver, String name) throws IOException {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Files.createDirectories(DIR);
        Path file = DIR.resolve(name.replaceAll("[^A-Za-z0-9._-]", "_") + ".png");
        Files.write(file, png);
        return file;
    }
}
