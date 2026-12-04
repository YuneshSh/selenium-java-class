# CI with GitHub Actions: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson16CiSmokeTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Selenium in CI** | Tests that only run on your laptop don't protect anyone. |
| 0:10 | selenium-tests.yml: on push and pull_request | GitHub Actions runs the suite on every push and pull request. |
| 0:22 | Steps: checkout, setup-java with Maven cache, `mvn -B test` | Check out, set up Java 21 with a Maven cache, run the tests headless. |
| 0:34 | Firefox and Grid jobs | Separate jobs run lesson 10 on Firefox and lesson 12 against a Grid container. |
| 0:46 | upload-artifact step | Reports and screenshots are uploaded even when tests fail. |
| 0:58 | GitHub Actions run page: three green jobs | Three green jobs. A red one links straight to its screenshots. |
| 1:12 | Text overlay: **Interview tip** | Smoke on every push, full regression nightly. |
| 1:22 | Closing card | Push, test, trust. Try it yourself: `mvn test -Dtest=Lesson16CiSmokeTest`. |

## Interview soundbite

> CI runs headless on every push, uploads reports even on failure, and keeps a fast smoke group for quick feedback.
