# Screenshots, listeners and reports: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson09ScreenshotsAndReportsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Screenshots and reports** | When a test fails at 3 AM in CI, a screenshot tells you why. |
| 0:10 | Run fullPageScreenshot | Cast the driver to TakesScreenshot and save the file. |
| 0:22 | Run elementScreenshotIsSmaller | Selenium 4 can photograph one element. |
| 0:34 | ScreenshotListener.java | A TestNG listener takes a screenshot whenever a test fails, before the browser closes. |
| 0:46 | Run listenerTakesAScreenshotWhenATestFails | We run a test that fails on purpose. The PNG is there. |
| 0:58 | target/extent-report.html in the browser | The Extent listener writes an HTML report with every test and its screenshot. |
| 1:12 | Text overlay: **Interview tip** | Name the listeners: ITestListener, ISuiteListener, IInvokedMethodListener, IRetryAnalyzer. |
| 1:22 | Closing card | Screenshot on failure, report for everyone. Try it yourself: `mvn test -Dtest=Lesson09ScreenshotsAndReportsTest`. |

## Interview soundbite

> Take screenshots on failure in a TestNG listener, before @AfterMethod quits the browser.
