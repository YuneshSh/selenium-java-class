package lessons;

import framework.BaseTest;
import framework.DriverManager;
import framework.pages.ShopPage;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotSame;

/**
 * Lesson 11: parallel runs and a ThreadLocal driver.
 *
 * testng.xml:  <suite parallel="classes" thread-count="4">   classes side by side
 *              parallel="methods" | "tests" | "instances"     other levels
 * Here:        @Test(threadPoolSize = 3, invocationCount = 3)  one method on 3 threads
 *              @DataProvider(parallel = true)                  data rows on several threads
 *
 * Each thread gets its OWN browser because BaseTest stores the driver in
 * DriverManager's ThreadLocal. A plain static WebDriver would be shared and break.
 */
public class Lesson11ParallelThreadLocalTest extends BaseTest {

    /** thread name -> browser session id, filled by the parallel tests */
    private static final Map<String, String> SESSIONS = new ConcurrentHashMap<>();

    @Test(threadPoolSize = 3, invocationCount = 3, groups = "parallel")
    public void eachThreadHasItsOwnBrowser() {
        String sessionId = ((RemoteWebDriver) DriverManager.get()).getSessionId().toString();
        SESSIONS.put(Thread.currentThread().getName() + "#" + sessionId, sessionId);

        // Each browser has its own sessionStorage, so carts never mix.
        ShopPage shop = new ShopPage(driver()).open().addToCart("Backpack");
        assertEquals(shop.cartCount(), 1);
    }

    @Test(dependsOnMethods = "eachThreadHasItsOwnBrowser")
    public void threeDifferentBrowserSessions() {
        Set<String> unique = Set.copyOf(SESSIONS.values());
        assertEquals(unique.size(), 3, "3 invocations = 3 separate browsers: " + SESSIONS.keySet());
    }

    @DataProvider(name = "products", parallel = true)
    public Object[][] products() {
        return new Object[][]{{"Backpack"}, {"Bike Light"}, {"Fleece Jacket"}, {"Onesie"}};
    }

    @Test(dataProvider = "products", groups = "parallel")
    public void addEachProductInParallel(String product) {
        ShopPage shop = new ShopPage(driver()).open().addToCart(product);
        assertEquals(shop.cartCount(), 1, product);
    }

    @Test
    public void threadLocalGivesEachThreadItsOwnValue() throws Exception {
        ThreadLocal<Object> local = new ThreadLocal<>();
        Object mine = new Object();
        local.set(mine);

        Object[] fromOtherThread = new Object[1];
        Thread other = new Thread(() -> {
            local.set(new Object());
            fromOtherThread[0] = local.get();
        });
        other.start();
        other.join();

        assertNotSame(fromOtherThread[0], mine);
        assertEquals(local.get(), mine, "the other thread did not overwrite ours");
    }
}
