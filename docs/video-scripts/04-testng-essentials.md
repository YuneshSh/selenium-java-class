# TestNG essentials: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson04TestNgEssentialsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **TestNG essentials** | Selenium drives the browser. TestNG runs the tests: setup, order, groups and asserts. |
| 0:10 | Annotation ladder: BeforeSuite → BeforeMethod → Test → AfterMethod → AfterSuite | Before suite, before test, before class, before method, the test, then the afters in reverse. |
| 0:22 | Run lifecycleOrder | beforeClass ran once. beforeMethod runs before every test. |
| 0:34 | Run login and runsOnlyIfLoginPassed | dependsOnMethods: if login fails, the next test is skipped, not failed. |
| 0:46 | Run softAssertCollectsEveryFailure | A soft assert keeps going and reports every failure at assertAll. Forget assertAll and nothing fails. |
| 0:58 | Code: priority, groups, timeOut, invocationCount, expectedExceptions | priority sets order, groups tag tests, timeOut fails slow tests, invocationCount repeats. |
| 1:12 | Text overlay: **Interview tip** | Hard asserts stop at the first failure. Soft asserts collect them all. |
| 1:22 | Closing card | Annotations for lifecycle, attributes for control, XML for selection. Try it yourself: `mvn test -Dtest=Lesson04TestNgEssentialsTest`. |

## Interview soundbite

> Hard asserts stop at the first failure; SoftAssert collects every failure and needs assertAll().
