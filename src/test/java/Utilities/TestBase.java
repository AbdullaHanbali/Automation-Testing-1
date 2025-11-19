package Utilities;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;

import java.time.Duration;

public class TestBase {

    protected WebDriver driver;
    String url = JSONReader.getValue("config.json","url");

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setup(@Optional("chrome") String browser) {

        if(browser.equalsIgnoreCase("chrome")){

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--incognito");
            options.addArguments("--start-maximized");
            driver = new ChromeDriver(options);

        }

        else if(browser.equalsIgnoreCase("chrome-headless"))
        {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--incognito");
            options.addArguments("--start-maximized");
            options.addArguments("--headless=new");
            driver = new ChromeDriver(options);
        }
        else if(browser.equalsIgnoreCase("firefox"))
        {
            driver = new FirefoxDriver();
        }


        driver.get(url);
    }

    @AfterMethod(alwaysRun = true)
    public void teardown() {

        if (driver != null) {

            driver.quit();
        }
    }


    public void click(WebElement element){
        waitElementToBeVisible(element);
        element.click();
    }
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    protected void selectByVisibleText(WebElement element, String visibleText) {
        wait.until(ExpectedConditions.visibilityOf(element));
        Select dropdown = new Select(element);
        dropdown.selectByVisibleText(visibleText);
    }

    public String getText(WebElement element){
        waitElementToBeVisible(element);
        return element.getText();
    }

    public boolean isDisplayed(WebElement element){
        waitElementToBeVisible(element);
        return element.isDisplayed();
    }

    public void selectFromDropdown(WebElement element, String option) {
        Select select = new Select(element);
        select.selectByVisibleText(option);
    }

    public void scrollToElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(
                "arguments[0].scrollIntoView({ behavior: 'smooth', block: 'center' });", element);
    }

    public void click(WebElement element, String Message){
        waitElementToBeVisible(element);
        element.click();

        if (ExtentManager.getTest()!=null) {
            ExtentManager.getTest().log(Status.INFO, "Clicked On: "+Message);}
    }

    Utilities utils = new Utilities();

    public void sendKeys(WebElement element, String text){
        waitElementToBeVisible(element);
        element.clear();
        element.sendKeys(text);

    }

    protected void waitElementToBeVisible(WebElement element) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(element));
    }
}