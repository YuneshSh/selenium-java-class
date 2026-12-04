# Uploads, downloads and cookies: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson13FilesAndCookiesTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Files and cookies** | Selenium can't touch the operating system's file dialog. So we don't open it. |
| 0:10 | Run uploadAFile | sendKeys the file's full path into the file input. No dialog at all. |
| 0:22 | DriverFactory prefs: download.default_directory | For downloads, tell the browser where to save, with no prompt. |
| 0:34 | Run downloadAFile | Click, then poll the folder until the file is there, and check its content. |
| 0:46 | Run readCookiesAfterLogin | The server set an HttpOnly session cookie. JavaScript can't read it. WebDriver can. |
| 0:58 | Run reuseALoginWithACookie | A brand-new browser, the saved cookie, and we're logged in without the login form. |
| 1:12 | Text overlay: **Interview tip** | Open a page on the cookie's domain before adding the cookie. |
| 1:22 | Closing card | Upload with sendKeys, download with prefs, skip logins with cookies. Try it yourself: `mvn test -Dtest=Lesson13FilesAndCookiesTest`. |

## Interview soundbite

> Upload with sendKeys(path) on the file input; never click it. Add cookies only after opening the domain.
