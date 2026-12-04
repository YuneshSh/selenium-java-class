package framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import framework.Config;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Writes target/extent-report.html (lesson 09). Registered in testng.xml, so it
 * sees every test in the suite. Thread-safe: tests may run in parallel.
 */
public class ExtentReportListener implements ITestListener {

    private static final ExtentReports EXTENT = create();
    private static final Map<ITestResult, ExtentTest> TESTS = new ConcurrentHashMap<>();

    private static ExtentReports create() {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report.html");
        spark.config().setDocumentTitle("Selenium with Java class");
        spark.config().setReportName("Test results");
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Browser", Config.browser());
        extent.setSystemInfo("Headless", String.valueOf(Config.headless()));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        return extent;
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + " > " + result.getMethod().getMethodName();
        ExtentTest test = EXTENT.createTest(name, result.getMethod().getDescription());
        test.assignCategory(result.getMethod().getGroups());
        TESTS.put(result, test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        test(result).pass("Passed in " + (result.getEndMillis() - result.getStartMillis()) + " ms");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = test(result);
        test.fail(result.getThrowable());
        Object shot = result.getAttribute("screenshot");
        if (shot != null) test.fail("Screenshot", MediaEntityBuilder.createScreenCaptureFromPath(shot.toString()).build());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        test(result).skip(result.wasRetried() ? "Retried (see the next attempt)" : String.valueOf(result.getThrowable()));
    }

    @Override
    public void onFinish(ITestContext context) {
        EXTENT.flush();
    }

    private ExtentTest test(ITestResult result) {
        return TESTS.computeIfAbsent(result, r -> EXTENT.createTest(r.getMethod().getMethodName()));
    }
}
