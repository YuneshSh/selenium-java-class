# Flaky tests and retries: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson14FlakyTestsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Flaky tests** | Green, red, green, same code. A flaky test is worse than no test. |
| 0:10 | flaky.html: random delay | This message appears after a random delay. Thread.sleep of one second passes about a third of the time. |
| 0:22 | Run randomDelayIsStableWithAnExplicitWait | An explicit wait passes every time, three runs in a row. |
| 0:34 | Run waitForAnimationToFinish | The button slides in. Clickable is true while it's still moving. We wait until it stops. |
| 0:46 | RetryAnalyzer.java | A retry analyzer re-runs a failed test, up to twice. |
| 0:58 | Run passesOnRetry | First attempt fails, retry passes. The report shows both. |
| 1:12 | Text overlay: **Interview tip** | Retries hide real bugs too. Fix the cause, retry as a last resort. |
| 1:22 | Closing card | Wait for conditions, isolate tests, then trust green. Try it yourself: `mvn test -Dtest=Lesson14FlakyTestsTest`. |

## Interview soundbite

> Fix the cause of flakiness first; use IRetryAnalyzer only as a tracked, temporary safety net.
