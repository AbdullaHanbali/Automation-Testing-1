package Utilities;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import com.aventstack.extentreports.MediaEntityBuilder;
import org.openqa.selenium.WebDriver;
import com.aventstack.extentreports.model.Media;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import com.aventstack.extentreports.*;
import com.aventstack.extentreports.MediaEntityBuilder;
import java.io.File;
import java.io.IOException;

public class TestListener implements ITestListener {
    ExtentReports extent = ExtentManager.getReporterObject();
    ExtentTest test;


    @Override
    public void onTestStart(ITestResult result) {
        ExtentManager.startTest(result.getName(), result.getMethod().getDescription())
                .assignCategory(result.getMethod().getGroups())
                .assignAuthor("Abdullah Hanbali");
    }

    private String captureScreenshot(WebDriver driver, String testName) throws IOException {
        // Create screenshots directory if it doesn't exist
        String screenshotsDir = System.getProperty("user.dir") + "/Screenshots/";
        new File(screenshotsDir).mkdirs();
        
        // Take screenshot
        File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String screenshotName = testName + "_" + System.currentTimeMillis() + ".png";
        File destFile = new File(screenshotsDir + screenshotName);
        
        // Copy screenshot to destination
        FileUtils.copyFile(srcFile, destFile);
        System.out.println("Screenshot saved to: " + destFile.getAbsolutePath());
        
        // Return relative path for ExtentReport
        return "./Screenshots/" + screenshotName;
    }
    
    private void attachScreenshotToReport(WebDriver driver, String testName, Status status) {
        try {
            if (driver != null) {
                String relativePath = captureScreenshot(driver, testName);
                System.out.println("Adding screenshot to report: " + relativePath);
                
                // Add screenshot to the report
                Media media = MediaEntityBuilder
                    .createScreenCaptureFromPath(relativePath)
                    .build();
                    
                if (status == Status.FAIL) {
                    test.fail("Test failed. See screenshot below:", media);
                } else {
                    test.pass("Test passed. See screenshot below:", media);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to attach screenshot to report: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        test = ExtentManager.getTest();
        if (test == null) return;
        
        test.log(Status.PASS, "Test Passed");
        System.out.println("PASS");
        // No screenshot for passed tests as per user request
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("Test failed, attempting to capture screenshot...");
        test = ExtentManager.getTest();
        if (test == null) {
            System.err.println("ExtentTest instance is null. Cannot log failure.");
            return;
        }
        
        // Log the failure message
        String errorMessage = "Test Failed: " + (result.getThrowable() != null ? 
                result.getThrowable().getMessage() : "Unknown error");
        test.log(Status.FAIL, errorMessage);
        System.out.println("Failure message: " + errorMessage);
        
        try {
            Object testClass = result.getInstance();
            System.out.println("Test class instance: " + (testClass != null ? testClass.getClass().getName() : "null"));
            
            if (testClass == null || !(testClass instanceof TestBase)) {
                System.err.println("Test instance is not available or not an instance of TestBase");
                return;
            }
            
            WebDriver driver = ((TestBase) testClass).driver;
            System.out.println("WebDriver instance: " + (driver != null ? "found" : "null"));
            
            if (driver == null) {
                test.warning("WebDriver instance is null. Cannot take screenshot.");
                return;
            }
            
            // Get the project root directory
            String projectPath = System.getProperty("user.dir");
            System.out.println("Project path: " + projectPath);
            
            // Create Screenshots directory if it doesn't exist
            File screenshotsDir = new File(projectPath + File.separator + "Screenshots");
            System.out.println("Screenshots directory: " + screenshotsDir.getAbsolutePath());
            
            if (!screenshotsDir.exists()) {
                boolean dirCreated = screenshotsDir.mkdirs();
                System.out.println("Screenshots directory created: " + dirCreated);
            }
            
            // Take screenshot
            System.out.println("Taking screenshot...");
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String screenshotName = result.getName() + "_" + System.currentTimeMillis() + ".png";
            File destFile = new File(screenshotsDir, screenshotName);
            
            System.out.println("Source file: " + srcFile.getAbsolutePath());
            System.out.println("Destination file: " + destFile.getAbsolutePath());
            
            try {
                // Copy screenshot to destination
                FileUtils.copyFile(srcFile, destFile);
                System.out.println("Screenshot saved to: " + destFile.getAbsolutePath());
                
                // Add screenshot to report using relative path
                String relativePath = "./Screenshots/" + screenshotName;
                System.out.println("Adding screenshot to report: " + relativePath);
                
                // Add screenshot to the report
                test.fail("Test failed. See screenshot below:", 
                        MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
                
            } catch (IOException e) {
                System.err.println("Failed to save screenshot: " + e.getMessage());
                test.warning("Failed to save screenshot: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("Error in onTestFailure: " + e.getMessage());
            e.printStackTrace();
            if (test != null) {
                test.warning("Error capturing screenshot: " + e.getMessage());
            }
        }
    }


    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentManager.getTest().log(Status.SKIP, "Test Skipped");

    }

    @Override
    public void onFinish(ITestContext context) {

        extent.flush();
    }
}