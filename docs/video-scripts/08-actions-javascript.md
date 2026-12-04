# Actions and JavaScriptExecutor: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson08ActionsAndJavaScriptTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Actions and JavaScript** | Hover, drag, right-click and shortcuts need the Actions class. |
| 0:10 | Run hoverToOpenAMenu | moveToElement hovers, and the menu opens. |
| 0:22 | Run dragAndDrop | Click and hold, move to the drop zone, release. Nothing happens until perform. |
| 0:34 | Run keyboardKeysAndShortcuts | keyDown Control, press a, keyUp Control. |
| 0:46 | Run clickInterceptedByAnOverlay | A cookie banner covers the button. Selenium refuses the click, which is correct. |
| 0:58 | Run javascriptClickIgnoresTheOverlay | A JavaScript click goes straight through. It passes, but no user could do it. |
| 1:12 | Text overlay: **Interview tip** | Use JavascriptExecutor to read values and scroll, not to fake clicks. |
| 1:22 | Closing card | Actions for gestures. JavaScript for what WebDriver can't see. Try it yourself: `mvn test -Dtest=Lesson08ActionsAndJavaScriptTest`. |

## Interview soundbite

> A JavaScript click ignores overlays a real user can't click through; fix the cause instead.
