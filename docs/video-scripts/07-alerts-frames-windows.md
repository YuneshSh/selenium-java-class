# Alerts, frames and windows: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson07AlertsFramesWindowsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Alerts, frames and windows** | Some things live outside the normal page. You have to switch to them. |
| 0:10 | Run acceptAnAlert and typeIntoAPrompt | Wait for the alert, read its text, accept, dismiss, or type into a prompt. |
| 0:22 | Run workInsideAnIframe | An iframe is a page inside the page. Switch in, fill the card number, switch back to default content. |
| 0:34 | Run nestedFrames | Nested frames: switch twice in, parentFrame goes one level up. |
| 0:46 | Run switchToANewTab | A new tab gets a new handle. Save the original, switch to the other, close it, switch back. |
| 0:58 | Run openANewTabFromTheTest | Selenium 4 opens and switches to a new tab in one call. |
| 1:12 | Text overlay: **Interview tip** | After closing a tab, Selenium doesn't switch back for you. |
| 1:22 | Closing card | switchTo: alert, frame, window. Try it yourself: `mvn test -Dtest=Lesson07AlertsFramesWindowsTest`. |

## Interview soundbite

> Everything outside the page needs switchTo(): alert(), frame(), window(). After close(), switch back yourself.
