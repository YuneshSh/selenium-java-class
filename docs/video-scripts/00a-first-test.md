# Setup and your first test: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson00aFirstTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Your first Selenium test** | Selenium drives a real browser from code. Let's write the smallest possible test: open a page, log in, check the result. |
| 0:10 | Diagram: Java test → chromedriver → Chrome | Your Java code sends commands over the W3C WebDriver protocol to chromedriver, and chromedriver controls Chrome. Selenium Manager downloads the right driver for you. |
| 0:22 | Code: `new ChromeDriver(options)` and `--headless=new` | We create a ChromeDriver with options. Headless means no window, which is how CI runs. |
| 0:34 | Code: `driver.get`, `findElement`, `sendKeys`, `click` | get opens the page. findElement finds the username field, sendKeys types, click presses Log in. |
| 0:46 | Code: `WebDriverWait` + `textToBe` | The welcome text comes from an API call, so we wait for it instead of sleeping. |
| 0:58 | Terminal: `mvn test -Dtest=Lesson00aFirstTest` | Four tests, four passes. Each one starts and quits its own browser. |
| 1:12 | Text overlay: **Interview tip** | close closes one window. quit ends the whole session and the driver. Always quit in teardown. |
| 1:22 | Closing card | Every later lesson hides this setup in BaseTest. Now you know what it does. Try it yourself: `mvn test -Dtest=Lesson00aFirstTest`. |

## Interview soundbite

> close() closes one window; quit() ends the session and stops the driver. Always quit in teardown.
