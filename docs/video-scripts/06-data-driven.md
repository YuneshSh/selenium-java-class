# Data-driven testing: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson06DataDrivenTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Data-driven testing** | One test, many rows of data. That's data-driven testing. |
| 0:10 | Code: `@DataProvider` returning Object[][] | A DataProvider returns rows. Each row becomes one test run with its own result. |
| 0:22 | login-cases.csv | The invalid logins live in a CSV file, so anyone can add a case without touching Java. |
| 0:34 | Run invalidLoginsShowTheRightError | Five rows, five runs: wrong password, unknown user, locked user, and empty fields. |
| 0:46 | Run everyInStockProductCanBeAdded (JSON → record) | JSON maps straight into a Java record with Jackson. |
| 0:58 | Code: `@Parameters` + testng.xml | Parameters is different: single values from testng.xml, like the environment. |
| 1:12 | Text overlay: **Interview tip** | DataProvider runs a test many times. Parameters passes config once. |
| 1:22 | Closing card | Separate the data from the steps. Try it yourself: `mvn test -Dtest=Lesson06DataDrivenTest`. |

## Interview soundbite

> @DataProvider runs a test once per data row; @Parameters reads single values from testng.xml.
