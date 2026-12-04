# Page Object Model: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson05PageObjectModelTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Page Object Model** | When the login button changes, how many tests do you fix? With page objects, one class. |
| 0:10 | LoginPage.java: private By fields, `loginAs()` | Each page is a class. Locators are private, and methods say what a user does: loginAs. |
| 0:22 | ShopPage.java: `@FindBy` + `PageFactory.initElements` | The same with PageFactory: annotated fields, found fresh each time you use them. |
| 0:34 | Run buyTwoProducts | The test reads like a story: log in, go shopping, add two products, check out. |
| 0:46 | Run invalidLogin | Assertions stay in the test. Pages only report what they show. |
| 0:58 | Diagram: test → page objects → WebDriver | Tests talk to pages. Pages talk to WebDriver. |
| 1:12 | Text overlay: **Interview tip** | POM is the pattern. PageFactory is an optional helper, and many teams now skip it. |
| 1:22 | Closing card | Change the UI, change one page class. Try it yourself: `mvn test -Dtest=Lesson05PageObjectModelTest`. |

## Interview soundbite

> POM is a design pattern; PageFactory is an optional helper. Locators in pages, assertions in tests.
