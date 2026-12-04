# Selenium with Java Class

Runnable, heavily commented **Selenium 4 + Java + TestNG** examples for every topic that comes up in test automation interviews. Each lesson teaches one feature: read the comments in the test class, run it, change it, break it, and run it again.

Everything runs against a small **demo shop** that ships inside the repo (plain HTML pages served by the JDK's built-in web server), so there is nothing else to install and every test works offline.

---

## Quick start

You need **Java 21**, **Maven 3.9+** and **Google Chrome**. (Firefox or Edge are optional.)

```bash
git clone https://github.com/YuneshSh/selenium-java-class.git
cd selenium-java-class

mvn test                                          # every lesson, headless Chrome, 4 classes in parallel
mvn test -Dtest=Lesson03WaitsTest                 # one lesson
mvn test -Dtest=Lesson03WaitsTest#fluentWait      # one test method
mvn test -Dsuite=suites/smoke.xml                 # only tests in the "smoke" group
mvn test -Dheadless=false                         # watch the browser
mvn test -Dbrowser=firefox                        # another browser (chrome | firefox | edge)

mvn compile exec:java                             # start the demo app: http://localhost:3200
```

> **Drivers?** Nothing to download. Selenium 4.6+ includes **Selenium Manager**, which finds your browser and fetches the matching chromedriver / geckodriver / msedgedriver automatically.

> **IDE:** open the folder in IntelliJ IDEA (or VS Code with the Java and TestNG extensions) and click the green run arrow next to any test.

After a run, open:

| Report | What it shows |
|--------|---------------|
| `target/extent-report.html` | Extent report: every test, status, timings, screenshots of failures |
| `target/surefire-reports/index.html` | TestNG's own HTML report |
| `target/screenshots/` | a PNG for every failed test |

---

## Project structure

```
├── pom.xml                          # Selenium, TestNG, Extent Reports, Jackson + Surefire
├── testng.xml                       # default suite: all lessons, parallel by class
├── suites/
│   ├── smoke.xml                    # only groups = "smoke"
│   ├── cross-browser.xml            # same tests on Chrome and Firefox
│   └── parallel-methods.xml         # parallel="methods"
├── docker-compose.grid.yml          # Selenium Grid (hub + Chrome + Firefox nodes), lesson 12
├── src/main/
│   ├── java/demo/DemoServer.java    # the demo app (JDK HttpServer, ~200 lines)
│   └── resources/demo-app/          # its pages: login, shop, cart, forms, waits, frames, ...
├── src/test/
│   ├── java/framework/
│   │   ├── BaseTest.java            # browser per test, demo app per suite
│   │   ├── Config.java              # -Dkey > ENV_VAR > config.properties
│   │   ├── DriverFactory.java       # Chrome / Firefox / Edge / Grid, headless, BiDi
│   │   ├── DriverManager.java       # ThreadLocal<WebDriver>
│   │   ├── DemoApp.java             # starts the demo app on a free port
│   │   ├── pages/                   # page objects: Login, Account, Shop (PageFactory), Cart
│   │   ├── listeners/               # screenshot on failure, Extent report, retry analyzer
│   │   └── data/TestData.java       # CSV and JSON readers
│   ├── java/lessons/                # ONE TEST CLASS PER LESSON
│   └── resources/
│       ├── config.properties        # browser, headless, timeout, baseUrl, gridUrl
│       ├── data/                    # login-cases.csv, products.json
│       └── files/sample.txt         # used by the upload lesson
├── .github/workflows/selenium-tests.yml   # CI: Chrome, Firefox and Grid jobs
└── docs/video-scripts/              # narration script for an explainer video per lesson
```

### How a lesson works

Every lesson is one test class that extends `BaseTest`, so a fresh browser opens before each test and closes after it:

```java
public class Lesson03WaitsTest extends BaseTest {

    @Test
    public void waitForAnElementThatAppearsLater() {
        open("waits.html");
        driver().findElement(By.id("start-loading")).click();

        WebElement result = waitFor().until(ExpectedConditions.visibilityOfElementLocated(By.id("result")));
        assertEquals(result.getText(), "Hello World!");
    }
}
```

Lesson 00a is the exception: it creates `new ChromeDriver()` by hand, so you see what `BaseTest` hides.

## The demo app

| Page | What is on it | Used in |
|------|---------------|---------|
| `login.html`, `account.html` | login form, server session cookie, `locked_user` | 00a, 01, 04, 05, 06, 13 |
| `shop.html`, `cart.html` | products from `/api/products`, sort, filter, custom dropdown, dynamic ids, checkout | 01, 02, 05, 06, 11 |
| `forms.html` | text, textarea, select, multi-select, radios, checkboxes, validation | 02 |
| `locators.html` | table without ids, dynamic ids, links, relative layout | 01 |
| `waits.html` | late elements, disabled buttons, spinners, re-rendered lists, slow API | 03 |
| `windows.html`, `frame.html` | alert / confirm / prompt, iframe, nested iframe, new tab, popup | 07 |
| `interactions.html` | hover menu, tooltip, double / right click, drag and drop, keyboard, slider, overlay, lazy load | 08 |
| `files.html` | file upload, server and browser downloads | 13 |
| `flaky.html` | random delays, short-lived toast, sliding button | 14 |
| `console.html` | console.log / error, uncaught error, data from an API | 15 |

Users: `standard_user` / `secret123`, `admin` / `admin123`, `locked_user` / `secret123` (locked).

## Lesson map

| # | Lesson | Test class | Video script |
|---|--------|------------|--------------|
| 00a | Setup and your first test | [`Lesson00aFirstTest`](src/test/java/lessons/Lesson00aFirstTest.java) | [00a](docs/video-scripts/00a-first-test.md) |
| 00b | Project structure, Maven and config | [`Lesson00bProjectStructureTest`](src/test/java/lessons/Lesson00bProjectStructureTest.java) | [00b](docs/video-scripts/00b-project-structure.md) |
| 01 | Locators | [`Lesson01LocatorsTest`](src/test/java/lessons/Lesson01LocatorsTest.java) | [01](docs/video-scripts/01-locators.md) |
| 02 | Interactions: inputs, dropdowns, checkboxes | [`Lesson02InteractionsTest`](src/test/java/lessons/Lesson02InteractionsTest.java) | [02](docs/video-scripts/02-interactions.md) |
| 03 | Waits | [`Lesson03WaitsTest`](src/test/java/lessons/Lesson03WaitsTest.java) | [03](docs/video-scripts/03-waits.md) |
| 04 | TestNG essentials | [`Lesson04TestNgEssentialsTest`](src/test/java/lessons/Lesson04TestNgEssentialsTest.java) | [04](docs/video-scripts/04-testng-essentials.md) |
| 05 | Page Object Model | [`Lesson05PageObjectModelTest`](src/test/java/lessons/Lesson05PageObjectModelTest.java) + [`pages/`](src/test/java/framework/pages) | [05](docs/video-scripts/05-page-object-model.md) |
| 06 | Data-driven testing | [`Lesson06DataDrivenTest`](src/test/java/lessons/Lesson06DataDrivenTest.java) | [06](docs/video-scripts/06-data-driven.md) |
| 07 | Alerts, frames and windows | [`Lesson07AlertsFramesWindowsTest`](src/test/java/lessons/Lesson07AlertsFramesWindowsTest.java) | [07](docs/video-scripts/07-alerts-frames-windows.md) |
| 08 | Actions and JavaScriptExecutor | [`Lesson08ActionsAndJavaScriptTest`](src/test/java/lessons/Lesson08ActionsAndJavaScriptTest.java) | [08](docs/video-scripts/08-actions-javascript.md) |
| 09 | Screenshots, listeners and reports | [`Lesson09ScreenshotsAndReportsTest`](src/test/java/lessons/Lesson09ScreenshotsAndReportsTest.java) + [`listeners/`](src/test/java/framework/listeners) | [09](docs/video-scripts/09-screenshots-reports.md) |
| 10 | Cross-browser and headless | [`Lesson10CrossBrowserHeadlessTest`](src/test/java/lessons/Lesson10CrossBrowserHeadlessTest.java) | [10](docs/video-scripts/10-cross-browser-headless.md) |
| 11 | Parallel runs and ThreadLocal | [`Lesson11ParallelThreadLocalTest`](src/test/java/lessons/Lesson11ParallelThreadLocalTest.java) | [11](docs/video-scripts/11-parallel-threadlocal.md) |
| 12 | Selenium Grid and RemoteWebDriver | [`Lesson12SeleniumGridTest`](src/test/java/lessons/Lesson12SeleniumGridTest.java) | [12](docs/video-scripts/12-selenium-grid.md) |
| 13 | Uploads, downloads and cookies | [`Lesson13FilesAndCookiesTest`](src/test/java/lessons/Lesson13FilesAndCookiesTest.java) | [13](docs/video-scripts/13-files-cookies.md) |
| 14 | Flaky tests and retries | [`Lesson14FlakyTestsTest`](src/test/java/lessons/Lesson14FlakyTestsTest.java) | [14](docs/video-scripts/14-flaky-tests.md) |
| 15 | Selenium 4 BiDi: console and network | [`Lesson15BiDiTest`](src/test/java/lessons/Lesson15BiDiTest.java) | [15](docs/video-scripts/15-bidi.md) |
| 16 | Bonus: CI with GitHub Actions | [`selenium-tests.yml`](.github/workflows/selenium-tests.yml), [`Lesson16CiSmokeTest`](src/test/java/lessons/Lesson16CiSmokeTest.java) | [16](docs/video-scripts/16-ci-github-actions.md) |

---

## Interview questions & answers

### General

**What is Selenium?**
An open-source project for automating browsers. Its main part, **Selenium WebDriver**, is a library (Java, Python, C#, JavaScript, Ruby) that drives real browsers through the W3C WebDriver standard. The project also includes **Selenium Grid** (run tests on many machines and browsers) and **Selenium IDE** (a record-and-playback browser extension).

**What are the limitations of Selenium?**
It only automates browsers: no desktop apps, no native mobile apps (that is Appium), no CAPTCHA or OTP by design. It has no built-in test runner, assertions or reports, so you add TestNG or JUnit, and a reporting library. It cannot touch OS dialogs such as the file picker or print dialog. Image comparison and performance testing need other tools.

**Selenium vs Playwright vs Cypress?**
Selenium: W3C standard, every major browser, many languages, huge ecosystem and Grid; you build waits and reporting yourself. Playwright: one library with auto-waiting, network mocking, traces and its own runner; Chromium, Firefox and WebKit; JavaScript/TypeScript, Python, Java, .NET. Cypress: runs inside the browser, great developer experience, JavaScript only, limited multi-tab and cross-origin support. Many companies still run large Selenium suites, so it remains the most asked-about tool in interviews.

**Why TestNG with Selenium?**
Selenium only drives the browser. TestNG adds what a test suite needs: annotations for setup and teardown, assertions (hard and soft), groups, priorities and dependencies, `@DataProvider` for data-driven tests, parallel execution, listeners, retry, and XML suite files to choose what runs.

### Setup and first test (00a)

**What happens when you call `driver.get(url)`?**
Your Java code sends an HTTP request (W3C WebDriver protocol) to the driver process, for example chromedriver. The driver tells Chrome to navigate, waits for the page's `load` event (the default page load strategy is `normal`), and replies. Only then does `get()` return. It does not wait for content that JavaScript loads later, which is why explicit waits exist.

**Explain the Selenium WebDriver architecture.**
Four parts: the client library (your test code and Selenium's Java bindings), the protocol (W3C WebDriver: JSON over HTTP, plus WebDriver BiDi over WebSocket in Selenium 4), the browser driver (chromedriver, geckodriver, msedgedriver, safaridriver), which is a small server made by the browser vendor, and the real browser. With Grid, a hub sits between your code and the drivers.

**What changed in Selenium 4?**
Full W3C WebDriver compliance (the old JSON Wire Protocol is gone), relative locators, element screenshots, `switchTo().newWindow()`, a rewritten Grid 4 with Docker support, Chrome DevTools access, WebDriver BiDi, and Selenium Manager (4.6+), which downloads drivers automatically.

**`driver.close()` vs `driver.quit()`?**
`close()` closes the current window or tab only; the session stays alive if other windows are open. `quit()` closes every window and ends the session, which also stops the driver process. Always call `quit()` in teardown (`@AfterMethod(alwaysRun = true)`), or you leak browser and driver processes.

**Do you still need WebDriverManager or `System.setProperty("webdriver.chrome.driver", ...)`?**
Not since Selenium 4.6. Selenium Manager, bundled with Selenium, detects the installed browser version and downloads the matching driver into a cache (`~/.cache/selenium`). You can still set a driver path when you need to pin one, for example on a machine without internet access.

### Project structure, Maven and config (00b)

**Why use Maven for a Selenium project?**
It manages dependencies (Selenium, TestNG, reporting) with exact versions in `pom.xml`, gives a standard folder layout (`src/main`, `src/test`), and runs tests the same way everywhere with `mvn test`, including in CI. Gradle does the same job with a different syntax.

**What does the Surefire plugin do?**
It is the Maven plugin that runs unit tests during the `test` phase. With TestNG on the classpath it runs TestNG, either from `testng.xml` (`suiteXmlFiles`) or by class name with `-Dtest=ClassName#method`. It also writes `target/surefire-reports`.

**How do you run one suite, class, method or group from the command line?**
Suite: `mvn test -Dsuite=suites/smoke.xml` (here the pom reads that property into `suiteXmlFiles`). Class: `mvn test -Dtest=Lesson03WaitsTest`. Method: `-Dtest=Lesson03WaitsTest#fluentWait`. Group: a suite file with `<groups><run><include name="smoke"/></run></groups>`, or `-Dgroups=smoke` when not using a suite file.

**How do you avoid hard-coding URLs, browsers and credentials?**
Keep them in a config file (`config.properties`) and let system properties and environment variables override it, so the same code runs locally, in CI and against different environments: `mvn test -Dbrowser=firefox -DbaseUrl=https://staging...`. Secrets come from environment variables or a vault in CI, never from the repo.

**What goes in `testng.xml`?**
Which tests run (packages, classes, methods, groups), how they run (`parallel`, `thread-count`), listeners, and `<parameter>` values that tests read with `@Parameters`. A project usually has several: full regression, smoke, cross-browser.

### Locators (01)

**What locator strategies does Selenium support?**
Eight: `By.id`, `By.name`, `By.className`, `By.tagName`, `By.linkText`, `By.partialLinkText`, `By.cssSelector` and `By.xpath`. Selenium 4 adds relative locators (`above`, `below`, `toLeftOf`, `toRightOf`, `near`) on top of them.

**Which locator do you prefer, and why?**
A unique, stable id or a dedicated test attribute like `data-testid`, because they do not change when the design changes. Then `name`, then a short CSS selector. XPath when I need to match visible text or walk the DOM (parent, sibling). I avoid generated ids, long absolute paths and anything based on layout or styling classes.

**CSS selector vs XPath?**
CSS is shorter, usually a little faster and familiar to developers, but it cannot select by text or go up to a parent. XPath can match text (`text()`, `contains()`, `normalize-space()`), go in any direction with axes (`parent`, `ancestor`, `following-sibling`), and is the fallback for awkward DOMs. Both work in every browser.

**Absolute vs relative XPath?**
Absolute starts at the root: `/html/body/div[2]/form/input[1]`. It breaks on any layout change. Relative starts anywhere with `//` and uses attributes or text: `//input[@id='username']`. Always use relative XPath.

**How do you handle dynamic ids like `btn-7731-save`?**
Match only the stable part: CSS `[id^='btn-']`, `[id$='-save']`, `[id*='save']`, or XPath `contains(@id,'save')` / `starts-with(@id,'btn-')`. Better, locate by something stable nearby (text, label, `data-*` attribute), or ask developers to add a `data-testid`.

**`findElement` vs `findElements`?**
`findElement` returns the first match or throws `NoSuchElementException`. `findElements` returns a list, which is empty when nothing matches; it never throws. Use `findElements(...).isEmpty()` to check that something is absent.

### Interactions (02)

**How do you work with a dropdown?**
For a real `<select>`, wrap it: `new Select(element)`, then `selectByVisibleText`, `selectByValue` or `selectByIndex`; read it with `getFirstSelectedOption()` or `getOptions()`. Multi-selects add `getAllSelectedOptions()` and `deselect...` methods. The `Select` class throws `UnexpectedTagNameException` for anything that is not a `<select>`.

**How do you handle a dropdown that is not a `<select>`?**
Treat it like any other widget: click the trigger to open it, wait for the options, then click the option by its text, for example `//li[text()='Clothing']`. Some also accept typing plus Enter.

**`getText()` vs `getDomProperty("value")` vs `getDomAttribute()`?**
`getText()` returns the visible text of an element, which is empty for inputs. `getDomProperty("value")` returns the current live value of an input, including what was typed. `getDomAttribute("x")` returns the attribute as written in the HTML. The old `getAttribute()` mixed both and is deprecated in Selenium 4.

**`isDisplayed()`, `isEnabled()`, `isSelected()`?**
Displayed: visible on the page (not `display:none`, hidden or zero size). Enabled: not disabled, so it can be used (a read-only input is still enabled). Selected: a checkbox, radio button or option is chosen.

**How do you clear a field and type into it?**
`element.clear()` then `element.sendKeys("text")`. `sendKeys` appends to what is already there. If `clear()` does not work (some JavaScript frameworks ignore it), select all with `Keys.CONTROL + "a"` and type over it.

**How do you click a checkbox only if it is not already checked?**
Check the state first: `if (!box.isSelected()) box.click();`. A click toggles, so blindly clicking can uncheck it.

### Waits (03)

**Why do tests need waits?**
Modern pages load content with JavaScript after the `load` event. Selenium does not know when your app is "ready", so looking for an element too early throws `NoSuchElementException`, or you read text before it updates. Waits poll until a condition is true or a timeout is reached.

**Implicit vs explicit vs fluent wait?**
Implicit: one global setting; every `findElement` retries until the element exists or the timeout ends. It only waits for presence, not visibility or clickability. Explicit: `WebDriverWait` + `ExpectedConditions` waits for a specific condition on a specific element. Fluent: an explicit wait where you also set the polling interval, the exceptions to ignore and the timeout message (`WebDriverWait` is a `FluentWait` with defaults).

**Why should you not mix implicit and explicit waits?**
The Selenium docs warn that mixing them causes unpredictable wait times: an explicit wait calls `findElement`, which itself waits up to the implicit timeout on each poll, so timeouts add up and failures take much longer. Pick explicit waits and keep the implicit wait at 0.

**What is wrong with `Thread.sleep()`?**
It always waits the full time, even if the page was ready after 100 ms, which makes suites slow, and it is still flaky when the page is slower than the sleep. A wait for a condition is both faster and more reliable.

**What causes `StaleElementReferenceException`, and how do you fix it?**
The element you found was removed from the DOM or replaced, typically after a re-render, a page refresh or navigation. Your `WebElement` points at a node that no longer exists. Fix: find the element again after the change, wait for the change with `stalenessOf(old)` first, or locate elements right before using them (page objects with `By` locators or PageFactory proxies).

**Name some useful `ExpectedConditions`.**
`visibilityOfElementLocated`, `elementToBeClickable`, `invisibilityOfElementLocated`, `presenceOfElementLocated`, `textToBe` / `textToBePresentInElement`, `urlContains`, `titleIs`, `alertIsPresent`, `frameToBeAvailableAndSwitchToIt`, `numberOfWindowsToBe`, `stalenessOf`, `attributeToBe`. For anything else, pass a lambda: `wait.until(d -> ...)`.

### TestNG essentials (04)

**What is the order of TestNG annotations?**
`@BeforeSuite` → `@BeforeTest` → `@BeforeClass` → `@BeforeMethod` → `@Test` → `@AfterMethod` → `@AfterClass` → `@AfterTest` → `@AfterSuite`. `@BeforeMethod` / `@AfterMethod` run around every test; parent class configuration runs before the child's.

**Hard assert vs soft assert?**
`Assert.assertEquals` (hard) throws on the first failure and the test stops there. `SoftAssert` records failures and keeps going; `softAssert.assertAll()` at the end fails the test with every problem listed. Forget `assertAll()` and the test passes even with failures. Use soft asserts to check many fields of one page.

**How do you control test order?**
Tests should be independent, but when needed: `priority` (lower runs first; default 0), `dependsOnMethods` / `dependsOnGroups` (run after, and skip if the dependency failed), or `preserve-order` in `testng.xml`. Without them TestNG orders methods alphabetically.

**What are groups for?**
Tagging tests (`groups = {"smoke", "regression"}`) and choosing which to run from the XML or command line, without moving code. Configuration methods need `alwaysRun = true` to run when you filter by group.

**How do you skip or disable a test?**
`@Test(enabled = false)` removes it from the run. `throw new SkipException("reason")` skips it at runtime (shown as skipped), for example when an environment is missing. A failed `dependsOnMethods` dependency also causes a skip.

**Other useful `@Test` attributes?**
`timeOut` (fail if slower), `invocationCount` (run N times) with `threadPoolSize`, `expectedExceptions`, `description`, `dataProvider`, `retryAnalyzer`, `alwaysRun`.

### Page Object Model (05)

**What is the Page Object Model?**
A design pattern where each page (or component) of the app has a class holding its locators and the actions a user can take there, like `loginAs(user, pass)`. Tests call those methods and assert on results. When the UI changes, you update one page class instead of every test.

**What should and should not be in a page object?**
Should: locators (private), waits, user actions, and getters that return what the page shows. Methods return the next page object to allow chaining. Should not: assertions (keep those in tests, so pages stay reusable), test data, or `WebDriver` creation.

**What is PageFactory, and is it still recommended?**
`PageFactory.initElements(driver, this)` fills `@FindBy` fields with lazy proxies that find the element each time you use it. It is still in Selenium, but the Selenium team no longer recommends it as best practice: it hides when lookups happen, does not wait, makes stale and timing problems harder to debug, and its `@CacheLookup` causes stale elements. Many teams use plain `By` fields with explicit waits instead. This repo shows both.

**Page Object vs Page Factory?**
Page Object Model is the design pattern. PageFactory is one optional Selenium helper for building page objects with annotations. You can follow POM without PageFactory.

**How do you share common code between pages?**
A `BasePage` with the driver, a `WebDriverWait`, and helpers like `click(By)` and `type(By, text)` that wait first. Components that appear on many pages (header, cart badge, modal) become their own small classes.

### Data-driven testing (06)

**What is a `@DataProvider`?**
A method that returns test data as `Object[][]` (or `Iterator<Object[]>`). Each row becomes one run of the test method, with the values passed as parameters, and each run is reported separately. Link them with `@Test(dataProvider = "name")`.

**`@DataProvider` vs `@Parameters`?**
`@Parameters` reads single values from `testng.xml` (environment, browser) and runs the test once. `@DataProvider` supplies many rows from code, files or a database and runs the test once per row.

**Where can test data come from?**
Inline arrays, CSV files, JSON (Jackson or Gson), Excel (Apache POI), a database (JDBC), or an API. Keep data outside the code when non-programmers maintain it or it changes often.

**How do you run data provider rows in parallel?**
`@DataProvider(parallel = true)`. The pool size is set by `data-provider-thread-count` in `testng.xml` (default 10). Each row needs its own browser, which a `ThreadLocal` driver gives you.

**Can a data provider live in another class?**
Yes: `@Test(dataProvider = "users", dataProviderClass = UserData.class)`. The provider method must then be `static` (or the class must have a no-arg constructor).

### Alerts, frames and windows (07)

**How do you handle JavaScript alerts?**
`Alert alert = wait.until(ExpectedConditions.alertIsPresent());` then `getText()`, `accept()` (OK), `dismiss()` (Cancel) or `sendKeys()` for a prompt. While an alert is open, other commands fail with `UnhandledAlertException`.

**How do you work inside an iframe?**
Switch into it with `driver.switchTo().frame(...)` by index, name/id, or `WebElement` (or `frameToBeAvailableAndSwitchToIt`). Elements inside are not found until you switch. Return with `switchTo().defaultContent()` (top page) or `switchTo().parentFrame()` (one level up). Nested frames need one switch per level.

**How do you switch to a new tab or window?**
Save `getWindowHandle()`, do the click, wait with `numberOfWindowsToBe(2)`, loop over `getWindowHandles()` and switch to the handle that is not the original. After `close()`, switch back explicitly; Selenium does not.

**What is `switchTo().newWindow()`?**
Selenium 4 API that opens a new tab (`WindowType.TAB`) or window (`WindowType.WINDOW`) and switches to it in one call.

**Can Selenium handle browser authentication pop-ups or OS dialogs?**
OS dialogs (file picker, print, download prompt) are outside the browser, so no: avoid them with `sendKeys` on file inputs and download preferences. Basic auth can be passed in the URL (`https://user:pass@host`) or, with BiDi/CDP, through the network authentication handler.

### Actions and JavaScriptExecutor (08)

**What is the Actions class used for?**
Gestures that `click()` and `sendKeys()` cannot do: hover (`moveToElement`), double click, right click (`contextClick`), drag and drop, click-and-hold, key combinations (`keyDown`/`keyUp`), and scrolling (`scrollToElement`, Selenium 4). You chain steps and call `perform()`.

**`build()` vs `perform()`?**
`build()` compiles the chain into an `Action`; `perform()` builds and executes it. In Selenium 4 `perform()` already builds, so you rarely call `build()` yourself.

**When do you use JavascriptExecutor?**
To read things WebDriver does not expose (`document.readyState`, scroll position, values from app JavaScript), to scroll, to set up state, or to remove an element that blocks a test (a cookie banner). It returns Java types: `Long`, `Double`, `String`, `Boolean`, `List`, `Map`, `WebElement`.

**Why is a JavaScript click risky?**
`arguments[0].click()` fires the click event even if the element is hidden, disabled-looking or covered by another element. A real user could not do that, so the test can pass while the feature is broken for users. Fix the real cause (wait, scroll, close the overlay) and use a JS click only when you know why.

**What does `ElementClickInterceptedException` mean?**
Another element (overlay, banner, spinner, sticky header) is on top of the click point. Wait for the overlay to disappear, close it, or scroll the element into a clear area.

### Screenshots, listeners and reports (09)

**How do you take a screenshot?**
Cast the driver: `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)` (or `BYTES`, `BASE64`) and copy the file somewhere. Selenium 4 can also screenshot one element: `element.getScreenshotAs(...)`. Firefox can take full-page screenshots with `getFullPageScreenshotAs`.

**How do you take a screenshot only when a test fails?**
A TestNG listener. `ITestListener.onTestFailure` is the classic place; `IInvokedMethodListener.afterInvocation` runs right after the test method and before `@AfterMethod` closes the browser, which is safer. Register it with `@Listeners` on a base class, in `testng.xml`, or via `META-INF/services`.

**What TestNG listeners do you know?**
`ITestListener` (test start, pass, fail, skip), `ISuiteListener` (suite start and end), `IInvokedMethodListener` (before and after every method, including configuration), `IRetryAnalyzer` (retry), `IAnnotationTransformer` (change annotations at runtime, for example add a retry analyzer to every test), `IReporter` (custom reports).

**Which reports have you used?**
TestNG's built-in `index.html` and `emailable-report.html`, Extent Reports (HTML dashboard with screenshots and categories), and Allure (rich reports with steps and history). In CI the report and screenshots are uploaded as build artifacts.

**How do you log useful information during a test?**
`Reporter.log()` for the TestNG report, a logger (SLF4J/Log4j2) for console and files, and the report library's API (`extentTest.info()`) for steps. Log the data used and the URL at failure time.

### Cross-browser and headless (10)

**How do you run the same tests on different browsers?**
Make the browser a parameter (`-Dbrowser=firefox`, or `<parameter name="browser">` per `<test>` in `testng.xml`) and use a factory that maps the name to `ChromeOptions`, `FirefoxOptions` or `EdgeOptions`. Run the `<test>` blocks with `parallel="tests"`, or use a Grid or cloud provider (BrowserStack, Sauce Labs, LambdaTest).

**What is headless mode, and why use it?**
The browser runs without a visible window. It is faster to start, uses less memory and works on servers without a display, which is why CI uses it. Chrome: `--headless=new`; Firefox: `-headless`.

**Why can a test pass headed and fail headless?**
Different default window size (800x600 unless you set it), so responsive layouts hide elements; a different user agent (`HeadlessChrome`) that some sites treat differently; and timing differences. Always set a window size, and re-run headed when debugging.

**What are Options/Capabilities?**
Settings sent to the driver when the session starts: browser name and version, platform, headless, window size, download folder, proxy, page load strategy, accept insecure certs, BiDi. Selenium 4 uses typed classes (`ChromeOptions`) instead of `DesiredCapabilities`.

**What is a page load strategy?**
When `get()` returns: `normal` (default, after `load`), `eager` (after `DOMContentLoaded`, skips images) or `none` (immediately). `eager` can speed up heavy pages, but then you rely on explicit waits even more.

### Parallel runs and ThreadLocal (11)

**How do you run tests in parallel with TestNG?**
In `testng.xml` set `parallel="methods" | "classes" | "tests" | "instances"` and `thread-count`. Also `@Test(threadPoolSize, invocationCount)` and `@DataProvider(parallel = true)`. On the Maven side Surefire can fork JVMs, and a Grid gives you more browsers.

**Why is a static WebDriver a problem in parallel tests?**
All threads share the one field: test A's `@BeforeMethod` replaces the driver test B is using, clicks go to the wrong browser, and one test's `quit()` kills another test's session. Results become random.

**What does ThreadLocal do?**
`ThreadLocal<WebDriver>` keeps a separate value per thread. Each test thread calls `set()` with its own browser and `get()` returns that thread's browser only. Call `remove()` after `quit()`, because thread pools reuse threads and would otherwise keep a stale driver.

**What makes a test safe to run in parallel?**
No shared mutable state: its own browser, its own test data (unique users or records), no dependence on order, no static fields written by tests, and no shared files with the same name.

**`parallel="methods"` vs `parallel="classes"`?**
Methods: any two test methods can run at the same time, even from one class, so instance fields shared by tests in a class break. Classes: each class runs on one thread and its methods run in order, while different classes run side by side. Classes is the safer default.

### Selenium Grid and RemoteWebDriver (12)

**What is Selenium Grid?**
A server that runs your tests on remote browsers. Tests talk to one URL; the Grid routes each new session to a node with the requested browser, version and platform. It gives you parallel runs across machines and browsers you do not have locally.

**What are the components of Grid 4?**
Router (entry point), Distributor (picks a node), Session Map (session to node), New Session Queue, Event Bus (internal messaging), and Nodes (run the browsers). In **standalone** mode all run in one process; in **hub and node** mode the hub combines router, distributor, session map and queue.

**What is RemoteWebDriver?**
The class that sends WebDriver commands to a remote URL: `new RemoteWebDriver(new URL("http://grid:4444"), options)`. `ChromeDriver` and friends extend it; they just talk to a driver on your own machine.

**How do you run a Grid with Docker?**
Use the official `selenium/hub` and `selenium/node-chrome` / `node-firefox` images (or `selenium/standalone-chrome`) with Docker Compose. Give nodes `shm_size: 2gb` so Chrome does not crash. Port 4444 is the Grid; port 7900 shows a node's screen in the browser (noVNC).

**What changes when tests run on a Grid?**
`localhost` now means the node, so the app URL must be reachable from the node (`host.docker.internal`, a real host name, or the same Docker network). File uploads need `LocalFileDetector`, downloads land on the node, and a little network latency is added to every command.

### Uploads, downloads and cookies (13)

**How do you upload a file?**
Call `sendKeys(absolutePath)` on the `<input type="file">`, then submit. Never click it: the OS file dialog is outside the browser. On a Grid, set `LocalFileDetector` so the file is copied to the node first. If the input is hidden, make it visible with JavaScript or use the app's own upload component.

**How do you test a file download?**
Set the browser's download folder and turn off the prompt through Options (Chrome prefs `download.default_directory`, Firefox `browser.download.dir`), click the link, then poll the folder until the file exists and is complete (no `.crdownload`). Read and check its content. For a plain link, you can also fetch the URL with an HTTP client and check the response.

**How do you work with cookies?**
`driver.manage().getCookies()`, `getCookieNamed(name)`, `addCookie(new Cookie(...))`, `deleteCookieNamed(name)`, `deleteAllCookies()`. You must be on a page of the cookie's domain before adding one. WebDriver can read `HttpOnly` cookies that page JavaScript cannot.

**How do you skip the login screen in most tests?**
Log in once (UI or API), save the session cookie (or token), and in other tests open the domain, add the cookie and go straight to the page. It is faster and keeps tests focused on what they test; keep a few real UI login tests.

**How do you clear browser state between tests?**
The cleanest way is a new browser per test (what `BaseTest` does). Within a session: `deleteAllCookies()`, and clear `localStorage` / `sessionStorage` with JavaScript.

### Flaky tests and retries (14)

**What is a flaky test?**
A test that passes and fails on the same code without any change. It erodes trust: people re-run until green and start ignoring real failures.

**What are common causes of flakiness in Selenium?**
`Thread.sleep()` or missing waits, animations and transitions, stale elements after re-renders, overlays and spinners, shared test data or order dependence, parallel tests sharing state, environment slowness, third-party scripts, and brittle locators.

**How do you fix flaky tests?**
Reproduce it (run it many times: `invocationCount`), read the screenshot and logs, find the cause, then fix it: wait for the right condition, make the data unique, isolate the test, stabilise the locator. Quarantine it with a ticket if it cannot be fixed right away.

**How do you retry failed tests in TestNG?**
Implement `IRetryAnalyzer` (return `true` while attempts are below the maximum) and attach it with `@Test(retryAnalyzer = ...)`, or to every test with an `IAnnotationTransformer`. Surefire can also re-run failures with `-Dsurefire.rerunFailingTestsCount=2`.

**Are retries a good idea?**
Only as a temporary safety net for known, tracked flakiness, such as an unstable test environment. A retry hides real intermittent bugs (race conditions) as easily as test problems. Report retried tests separately and keep fixing the causes.

**How do you wait for an animation to finish?**
`elementToBeClickable` is true while the element is still moving. Wait for a stable state instead: the element's position is the same on two polls, a CSS class that marks the end of the animation, or `invisibilityOf` the loading overlay. Turning off animations in the test environment helps too.

### Selenium 4 BiDi: console and network (15)

**What is WebDriver BiDi?**
A W3C standard, bidirectional version of WebDriver. Classic WebDriver is request and response over HTTP; BiDi keeps a WebSocket open, so the browser can push events to the test: console logs, JavaScript errors, network requests and responses, DOM changes. Enable it with `options.enableBiDi()`.

**BiDi vs Chrome DevTools Protocol (CDP)?**
CDP is Chrome's internal debugging protocol: powerful, but Chromium-only and versioned, so Selenium's `selenium-devtools-vNNN` packages are tied to Chrome versions. BiDi is a cross-browser standard (Chrome, Edge, Firefox) and is replacing CDP use in Selenium.

**How do you capture browser console errors?**
With BiDi, `new LogInspector(driver).onConsoleEntry(...)` and `onJavaScriptException(...)`. Many teams fail a test, or log a warning, when the page throws an uncaught JavaScript error.

**How can you mock or block a network request in Selenium?**
With BiDi's network module: `addIntercept` for a URL pattern at the `BEFORE_REQUEST_SENT` phase, then in `onBeforeRequestSent` answer with `provideResponse` (status, headers, body), `failRequest`, or `continueRequest`. That lets you test error states and edge cases without changing the backend.

**What else can BiDi do?**
Basic authentication handlers, listening to responses (status codes, timings), browsing context events (navigation, new tabs), running preload scripts, DOM mutation handlers, and emulation. Support grows with each Selenium and browser release.

### CI with GitHub Actions (16)

**How do you run Selenium tests in CI?**
On every push and pull request: check out the code, set up Java (with Maven cache), run `mvn test` headless, and upload reports and screenshots as artifacts even when tests fail. GitHub's Ubuntu runners include Chrome and Firefox; Selenium Manager gets the drivers.

**Why must CI tests run headless?**
CI machines have no display. Headless browsers need no screen (an alternative is a virtual display like Xvfb). They are also faster and use less memory.

**How do you keep CI fast?**
Run a smoke group on every push and the full regression nightly or before release, run in parallel (threads, a matrix of jobs, or a Grid), cache dependencies, skip the UI for setup (API or cookies), and keep each test short and independent.

**How do you run tests against several browsers in CI?**
A job matrix (`strategy.matrix.browser: [chrome, firefox]`) or separate jobs, passing `-Dbrowser=${{ matrix.browser }}`. A Selenium Grid service container or a cloud grid covers browsers the runner does not have.

**What do you do when a test fails only in CI?**
Download the screenshots and reports, compare environment differences (window size, headless, timing, data, time zone, network), run locally headless with the same settings, and add logging. Re-run with traces or a video if your setup records them.

---

## Practice ideas

1. Add a `ProductPage` and a test that opens a product from the shop.
2. Write a data provider that reads `forms.html` cases (valid and invalid emails) from CSV.
3. Add an `IAnnotationTransformer` that attaches `RetryAnalyzer` to every test, then remove `retryAnalyzer` from lesson 14.
4. Run `suites/cross-browser.xml` and add Edge as a third `<test>` block.
5. Start the Grid with Docker and watch your tests live at http://localhost:7900.
6. Add Allure next to Extent Reports and compare the two reports.

## Useful links

- [Selenium documentation](https://www.selenium.dev/documentation/)
- [WebDriver BiDi in Selenium](https://www.selenium.dev/documentation/webdriver/bidi/)
- [TestNG documentation](https://testng.org/)
- [Selenium Grid with Docker](https://github.com/SeleniumHQ/docker-selenium)
- Companion courses: [Playwright class](https://github.com/YuneshSh/playwright-class) and [SQL & database testing class](https://github.com/YuneshSh/sql-db-testing-class)
- Free practice portal: [grow.jobbit.me](https://grow.jobbit.me)
