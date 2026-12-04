# Cross-browser and headless: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson10CrossBrowserHeadlessTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Cross-browser and headless** | Same test, any browser. With or without a window. |
| 0:10 | DriverFactory.java switch: chrome / firefox / edge | A factory turns a browser name into ChromeOptions, FirefoxOptions or EdgeOptions. |
| 0:22 | Terminal: `-Dbrowser=firefox` | Change the browser from the command line. |
| 0:34 | suites/cross-browser.xml | Or run two test blocks in parallel, one per browser. |
| 0:46 | Run headlessStillHasAWindowSize | Headless starts at 800 by 600 unless you set a size. Layouts change, and tests break. |
| 0:58 | Run headlessUserAgent | Headless Chrome announces itself in the user agent. |
| 1:12 | Text overlay: **Interview tip** | Passes headed, fails headless? Check window size, user agent and timing. |
| 1:22 | Closing card | One test, every browser. Try it yourself: `mvn test -Dtest=Lesson10CrossBrowserHeadlessTest`. |

## Interview soundbite

> If a test passes headed but fails headless, check the window size, the user agent and timing.
