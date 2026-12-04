package framework;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

/**
 * Creates a WebDriver for the configured browser (lessons 10 and 12).
 *
 * Selenium 4.6+ ships Selenium Manager: it finds or downloads the right
 * chromedriver / geckodriver / msedgedriver for you. No WebDriverManager,
 * no System.setProperty("webdriver.chrome.driver", ...).
 */
public final class DriverFactory {

    /** Every browser downloads here (lesson 13). */
    public static final Path DOWNLOAD_DIR = Path.of("target", "downloads").toAbsolutePath();

    private DriverFactory() {
    }

    public static WebDriver create() {
        return create(Config.browser(), Config.headless(), false);
    }

    /**
     * @param bidi true to open a WebDriver BiDi connection (lesson 15)
     */
    public static WebDriver create(String browser, boolean headless, boolean bidi) {
        MutableCapabilities options = options(browser, headless, bidi);
        WebDriver driver;
        String grid = Config.gridUrl();
        if (!grid.isBlank()) {
            try {
                // RemoteWebDriver sends the same commands over HTTP to a Grid (lesson 12).
                driver = new RemoteWebDriver(URI.create(grid).toURL(), options);
                if (bidi) driver = new Augmenter().augment(driver);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Bad gridUrl: " + grid, e);
            }
        } else {
            driver = switch (browser) {
                case "chrome" -> new ChromeDriver((ChromeOptions) options);
                case "firefox" -> new FirefoxDriver((FirefoxOptions) options);
                case "edge" -> new EdgeDriver((EdgeOptions) options);
                default -> throw new IllegalArgumentException("Unknown browser: " + browser);
            };
        }
        if (!headless) driver.manage().window().setSize(new Dimension(1366, 900));
        // Implicit wait stays at 0: we use explicit waits everywhere (lesson 03).
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return driver;
    }

    public static MutableCapabilities options(String browser, boolean headless, boolean bidi) {
        return switch (browser) {
            case "chrome" -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1366,900", "--disable-search-engine-choice-screen");
                // CHROME_BIN lets you point at a specific Chrome build (optional).
                String bin = System.getenv("CHROME_BIN");
                if (bin != null && !bin.isBlank()) o.setBinary(bin);
                if ("root".equals(System.getProperty("user.name"))) o.addArguments("--no-sandbox");
                o.setExperimentalOption("prefs", Map.of(
                        "download.default_directory", DOWNLOAD_DIR.toString(),
                        "download.prompt_for_download", false));
                if (bidi) o.enableBiDi();
                yield o;
            }
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                o.addArguments("-width=1366", "-height=900");
                o.addPreference("browser.download.folderList", 2);
                o.addPreference("browser.download.dir", DOWNLOAD_DIR.toString());
                o.addPreference("browser.download.useDownloadDir", true);
                o.addPreference("browser.helperApps.neverAsk.saveToDisk", "text/csv,application/json");
                if (bidi) o.enableBiDi();
                yield o;
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1366,900");
                o.setExperimentalOption("prefs", Map.of(
                        "download.default_directory", DOWNLOAD_DIR.toString(),
                        "download.prompt_for_download", false));
                if (bidi) o.enableBiDi();
                yield o;
            }
            default -> throw new IllegalArgumentException("Unknown browser: " + browser + " (use chrome, firefox or edge)");
        };
    }
}
