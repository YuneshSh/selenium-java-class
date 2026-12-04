# Project structure, Maven and config: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson00bProjectStructureTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **How the project is organised** | A real Selenium project is more than tests. Here's the structure every lesson uses. |
| 0:10 | pom.xml with Selenium, TestNG and Surefire highlighted | Maven's pom.xml pins Selenium and TestNG versions. The Surefire plugin runs TestNG when you type mvn test. |
| 0:22 | testng.xml | testng.xml decides what runs: packages, groups, parallel threads and listeners. |
| 0:34 | config.properties, then `-Dbrowser=firefox` | Settings live in config.properties. A system property or environment variable overrides them, so CI can change the browser without code changes. |
| 0:46 | Folder tree: framework vs lessons | framework holds BaseTest, the driver factory, page objects and listeners. lessons holds one test class per topic. |
| 0:58 | Terminal: `mvn test -Dsuite=suites/smoke.xml` | Run everything, one class, one method, or just the smoke group. |
| 1:12 | Text overlay: **Interview tip** | Never hard-code URLs, browsers or passwords. Config file, overridden by the environment. |
| 1:22 | Closing card | Same code, any environment. That's the point of the structure. Try it yourself: `mvn test -Dtest=Lesson00bProjectStructureTest`. |

## Interview soundbite

> Never hard-code URLs, browsers or credentials: a config file, overridden by system properties and environment variables.
