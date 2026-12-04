# Selenium 4 BiDi: console and network: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson15BiDiTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **WebDriver BiDi** | Classic WebDriver only answers questions. BiDi lets the browser talk back. |
| 0:10 | Diagram: HTTP request/response vs WebSocket events | BiDi keeps a WebSocket open, so the browser pushes events: console logs, errors, network traffic. |
| 0:22 | Code: `options.enableBiDi()` | One line turns it on, in Chrome, Edge and Firefox. |
| 0:34 | Run captureConsoleLog and failOnUncaughtJavaScriptErrors | LogInspector catches console messages and uncaught JavaScript errors. |
| 0:46 | Run mockAnApiResponse | Intercept the products API and answer it ourselves. The page shows a Mocked Hat. |
| 0:58 | Run simulateAServerError | Return a 500 and check that the page shows a friendly error. |
| 1:12 | Text overlay: **Interview tip** | CDP is Chromium-only and versioned. BiDi is the W3C standard. |
| 1:22 | Closing card | Listen to the browser, and control the network. Try it yourself: `mvn test -Dtest=Lesson15BiDiTest`. |

## Interview soundbite

> WebDriver BiDi is a cross-browser W3C standard for events like console logs and network interception; CDP is Chromium-only.
