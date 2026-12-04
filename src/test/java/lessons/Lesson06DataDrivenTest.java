package lessons;

import framework.BaseTest;
import framework.data.TestData;
import framework.pages.LoginPage;
import framework.pages.ShopPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Lesson 06: data-driven tests. One test method, many rows of data.
 *
 *   @DataProvider  returns Object[][] (or Iterator<Object[]>): each row = one test run.
 *   @Parameters    reads single values from testng.xml (environment, browser, ...).
 * Data can live in code, CSV, JSON, Excel (Apache POI) or a database.
 */
public class Lesson06DataDrivenTest extends BaseTest {

    /** Rows written in code: quick to read, fine for a handful of cases. */
    @DataProvider(name = "validUsers")
    public Object[][] validUsers() {
        return new Object[][]{
                {"standard_user", "secret123", "Welcome, Standard User"},
                {"admin", "admin123", "Welcome, Admin"},
        };
    }

    @Test(dataProvider = "validUsers", groups = "smoke")
    public void validLogins(String username, String password, String expectedWelcome) {
        String welcome = new LoginPage(driver()).open().loginAs(username, password).welcomeText();
        assertEquals(welcome, expectedWelcome);
    }

    /** Rows from src/test/resources/data/login-cases.csv: testers can add cases without touching Java. */
    @DataProvider(name = "invalidLogins")
    public Iterator<Object[]> invalidLogins() {
        return TestData.csv("login-cases.csv").stream().map(row -> (Object[]) row).iterator();
    }

    @Test(dataProvider = "invalidLogins")
    public void invalidLoginsShowTheRightError(String username, String password, String expectedError) {
        LoginPage page = new LoginPage(driver()).open().loginExpectingError(username, password);
        assertEquals(page.errorMessage(), expectedError);
    }

    /** One browser for all JSON rows: the data provider feeds a list, the test loops. */
    @Test
    public void pricesMatchTheJsonFile() {
        List<Map<String, Object>> expected = TestData.jsonList("products.json");
        ShopPage shop = new ShopPage(driver()).open();

        assertEquals(shop.productCount(), expected.size());
        for (Map<String, Object> product : expected) {
            assertEquals(shop.priceOf((String) product.get("name")), product.get("price"), "price of " + product.get("name"));
        }
    }

    /** JSON straight into a Java record. */
    public record Product(String name, String price, boolean inStock) {
    }

    @DataProvider(name = "inStockProducts")
    public Object[][] inStockProducts() {
        return TestData.json("products.json", Product.class).stream()
                .filter(Product::inStock)
                .map(p -> new Object[]{p})
                .toArray(Object[][]::new);
    }

    @Test(dataProvider = "inStockProducts")
    public void everyInStockProductCanBeAdded(Product product) {
        ShopPage shop = new ShopPage(driver()).open().addToCart(product.name());
        assertEquals(shop.cartCount(), 1);
    }

    @Test
    @Parameters({"environment"})
    public void parameterFromTestngXml(@Optional("local") String environment) {
        assertTrue(List.of("local", "ci").contains(environment));
    }
}
