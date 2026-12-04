package lessons.demo;

import framework.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * NOT part of the normal suite (testng.xml lists the "lessons" package only, not "lessons.demo").
 * Lesson 09 runs it on purpose to prove that a failure produces a screenshot.
 */
public class AlwaysFailsDemo extends BaseTest {

    @Test
    public void failsOnPurpose() {
        open("login.html");
        Assert.assertEquals(driver().getTitle(), "A title this page does not have");
    }
}
