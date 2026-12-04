package framework;

import org.openqa.selenium.WebDriver;

/**
 * One WebDriver per thread (lesson 11).
 *
 * With a plain "static WebDriver driver" two parallel tests share one browser
 * and click over each other. ThreadLocal gives every test thread its own copy.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver get() {
        WebDriver driver = DRIVER.get();
        if (driver == null) throw new IllegalStateException("No driver for this thread. Did the test extend BaseTest?");
        return driver;
    }

    public static boolean has() {
        return DRIVER.get() != null;
    }

    public static void set(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove(); // always remove, or the thread leaks the old driver
            }
        }
    }
}
