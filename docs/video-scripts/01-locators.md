# Locators: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson01LocatorsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Locators** | Before Selenium can click anything, it has to find it. That's what locators do. |
| 0:10 | The 8 `By` strategies as tiles | id, name, className, tagName, linkText, partialLinkText, CSS and XPath. Prefer id or a data-testid. |
| 0:22 | Run cssSelectors | CSS selectors: attributes, starts-with, parent and child. Short and fast. |
| 0:34 | Run xpathWithTextAndAxes | XPath can match text and walk the page. Find Ben Silva's row, then the Edit button beside it. |
| 0:46 | Run dynamicIdsNeedPartialMatches | The id btn-7731-save changes on every build. Match only the stable parts. |
| 0:58 | Run relativeLocators | Selenium 4 relative locators: the button to the right of the email field. |
| 1:12 | Text overlay: **Interview tip** | findElement throws when nothing matches. findElements returns an empty list. |
| 1:22 | Closing card | Stable attribute first, CSS second, XPath when you need text or axes. Try it yourself: `mvn test -Dtest=Lesson01LocatorsTest`. |

## Interview soundbite

> Prefer a stable id or data-testid, then CSS; use XPath when you need text or to walk the DOM. Never absolute XPath.
