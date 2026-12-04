package lessons;

import framework.BaseTest;
import framework.pages.AccountPage;
import framework.pages.CartPage;
import framework.pages.LoginPage;
import framework.pages.ShopPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

/**
 * Lesson 05: Page Object Model.
 *
 * One class per page. Locators and waits live in the page; tests only call
 * methods like loginAs() and addToCart(). When the UI changes, you fix ONE page
 * class instead of fifty tests. Assertions stay in the tests.
 *
 * LoginPage/CartPage use plain By locators; ShopPage uses PageFactory + @FindBy.
 */
public class Lesson05PageObjectModelTest extends BaseTest {

    @Test(groups = "smoke")
    public void validLogin() {
        AccountPage account = new LoginPage(driver()).open().loginAs("standard_user", "secret123");
        assertEquals(account.welcomeText(), "Welcome, Standard User");
    }

    @Test
    public void invalidLogin() {
        LoginPage login = new LoginPage(driver()).open().loginExpectingError("standard_user", "wrong");
        assertEquals(login.errorMessage(), "Invalid username or password");
    }

    @Test
    public void sortProducts() {
        ShopPage shop = new ShopPage(driver()).open().sortBy("Price (low to high)");
        assertEquals(shop.productNames().get(0), "Onesie");
        assertEquals(shop.productNames().get(shop.productCount() - 1), "Fleece Jacket");
    }

    @Test
    public void searchAndFilter() {
        ShopPage shop = new ShopPage(driver()).open().showInStockOnly().search("b");
        assertEquals(shop.productNames(), List.of("Backpack", "Bike Light"));
    }

    @Test(groups = "smoke", description = "The whole journey, written as a story")
    public void buyTwoProducts() {
        ShopPage shop = new LoginPage(driver()).open()
                .loginAs("standard_user", "secret123")
                .goShopping()
                .addToCart("Backpack")
                .addToCart("Bike Light");
        assertEquals(shop.cartCount(), 2);

        CartPage cart = shop.openCart();
        assertEquals(cart.itemNames(), List.of("Backpack", "Bike Light"));
        assertEquals(cart.total(), "$39.98");

        cart.checkout("Ava", "Perera", "10100");
        assertEquals(cart.confirmationMessage(), "Thank you for your order!");
    }

    @Test
    public void checkoutNeedsAPostalCode() {
        CartPage cart = new ShopPage(driver()).open().addToCart("Onesie").openCart();
        cart.checkout("Ava", "Perera", "");
        assertEquals(cart.errorMessage(), "Postal code is required");
    }
}
