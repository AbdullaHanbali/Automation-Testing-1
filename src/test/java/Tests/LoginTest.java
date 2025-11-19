package Tests;

import Pages.*;
import Utilities.TestBase;
import Utilities.Utilities;
import Utilities.JSONReader;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;


public class LoginTest extends TestBase {

    Login login = new Login(driver);
    Products products = new Products(driver);
    Cart cart = new Cart(driver);
    Checkout checkout = new Checkout(driver);
    Utilities utils = new Utilities();


    @BeforeMethod
    public void setUp() {
        login = new Login(driver);
        products = new Products(driver);
    }

    @Test
    public void validLoginTest() {
        utils.sleep(2000);

        //  login = new Login(driver); // bad code
        products = new Products(driver);

        login.login("standard_user", "secret_sauce");

        Assert.assertEquals(products.getAppLogoText(), "Swag Labs","Logo is not right");
    }

    @Test
    public void invalidLoginTest() {

        //   login = new Login(driver); // bad code

        login.login("standard_user", "WrongPass_secret_sauce");
        Assert.assertEquals(login.getErrorMessage(), "Epic sadface: Username and password do not match any user in this service","Logo is not right");
    }

    @Test
    public void locked_out_userLoginTest() {
        login.login("locked_out_user", "secret_sauce");
        Assert.assertEquals(login.getErrorMessage(),
                "Epic sadface: Sorry, this user has been locked out.",
                "Error Message In Not Correct");
    }


    String username = JSONReader.getNestedValue("testdata.json","login","username");
    String password = JSONReader.getNestedValue("testdata.json","login","password");
    String invalid_password = JSONReader.getNestedValue("testdata.json","invalidLogin","password");


    @Test
    public void validLoginTest_ReadFromJSON() {
        utils.sleep(2000);

        login.login(username, invalid_password);

        //utils.sleep(50000);
    }

    @Test
    public void invalidLoginTest_ReadFromJSON() {
        utils.sleep(2000);

        login.login(username, password);

        utils.sleep(2000);
    }




    @Test(enabled = false)
    public void validLoginTest_ReadFromJSON_ScrollToElement() {
        utils.sleep(2000);

        login.login(username, password);
        utils.sleep(2000);

        scrollToElement(products.linkedin);

        utils.sleep(5000);
    }



    @DataProvider(name = "loginData")
    public Object[][] getData() {
        return new Object[][]{
                {"standard_user", "secret_sauce"},
                {"locked_out_user", "secret_sauce"},
                {"problem_user", "secret_sauce"}
        };
    }

    @Test(dataProvider = "loginData", enabled = false)
    public void loginTest(String username, String password) {
        System.out.println("Logging in with:");
        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
        System.out.println("--------------------");
    }


    @Test(dataProvider = "loginData", enabled = false)
    public void validLoginTest_ReadFromJSON_2(String username, String password) {
        utils.sleep(2000);
        login.login(username, password);
        utils.sleep(2000);
    }








}