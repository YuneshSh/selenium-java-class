# Waits: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson03WaitsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Waits** | Most flaky Selenium tests have one cause: they don't wait for the page. |
| 0:10 | Run withoutAWaitItFails | The result appears after two seconds. Looking right away throws NoSuchElementException. |
| 0:22 | Run waitForAnElementThatAppearsLater | An explicit wait polls until the element is visible, then continues immediately. |
| 0:34 | Run waitUntilClickable and waitForASpinnerToDisappear | Wait for clickable. Wait for the spinner to disappear. Wait for exact text. |
| 0:46 | Run staleElementAfterReRender | The list re-rendered. Our old element points at a node that's gone: stale. Find it again. |
| 0:58 | Run fluentWait | A fluent wait sets the timeout, the polling interval and which exceptions to ignore. |
| 1:12 | Text overlay: **Interview tip** | Don't mix implicit and explicit waits, and never use Thread.sleep. |
| 1:22 | Closing card | Wait for a condition, not for time. Try it yourself: `mvn test -Dtest=Lesson03WaitsTest`. |

## Interview soundbite

> Use explicit waits for a specific condition; don't mix them with implicit waits; never Thread.sleep().
