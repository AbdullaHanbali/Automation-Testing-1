package Utilities;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.JavascriptExecutor;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Utilities {

    public void highlightElement(WebElement element, WebDriver driver) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(
                "arguments[0].setAttribute('style', arguments[1]);",
                element, "border: 2px solid red; background-color: yellow;");
    }

    public String takeScreenshot(WebDriver driver, String screenshotName) {
        try {
            // Create the Screenshots directory if it doesn't exist
            String screenshotsDir = System.getProperty("user.dir") + "/Screenshots/";
            File directory = new File(screenshotsDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Create the screenshot
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            
            // Generate a timestamp for unique filenames
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String screenshotPath = screenshotsDir + screenshotName + "_" + timeStamp + ".png";
            
            // Save the screenshot
            File destFile = new File(screenshotPath);
            FileUtils.copyFile(srcFile, destFile);
            
            return screenshotPath;
        } catch (Exception e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
            return "Screenshot capture failed: " + e.getMessage();
        }
    }

    public void sleep(int time){
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}