# Parallel runs and ThreadLocal: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson11ParallelThreadLocalTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Parallel runs** | Two hundred tests at one minute each is over three hours. In parallel, it's much less. |
| 0:10 | testng.xml: `parallel="classes" thread-count="4"` | TestNG runs four classes at once. |
| 0:22 | Animation: static driver shared by 3 threads | With a static WebDriver, three tests share one browser and click over each other. |
| 0:34 | DriverManager.java: ThreadLocal | ThreadLocal gives every thread its own driver. |
| 0:46 | Run eachThreadHasItsOwnBrowser | Three invocations on three threads: three different browser sessions, three separate carts. |
| 0:58 | Run addEachProductInParallel | A parallel data provider runs rows side by side. |
| 1:12 | Text overlay: **Interview tip** | Call remove after quit. Thread pools reuse threads. |
| 1:22 | Closing card | Parallel needs isolation: own browser, own data. Try it yourself: `mvn test -Dtest=Lesson11ParallelThreadLocalTest`. |

## Interview soundbite

> A static WebDriver breaks in parallel; ThreadLocal<WebDriver> gives each thread its own browser.
