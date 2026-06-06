package com.calley;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

/**
 * BaseClass — parent of all test classes.
 *
 * Responsibilities:
 *  - Load data.properties
 *  - Launch / quit WebDriver (Chrome via WebDriverManager)
 *  - Set up ExtentReports before the suite and flush after
 *  - Capture screenshot on test failure
 *  - Expose shared helpers: getDriver(), getWait(), getProperty()
 */
public class BaseClass {

    // ------------------------------------------------------------------ fields
    protected static WebDriver driver;
    protected static WebDriverWait wait;
    protected static Properties prop;

    protected static ExtentReports extent;
    protected static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    // ------------------------------------------------------------------ suite hooks

    @BeforeSuite
    public void initReport() {
        // Load properties first — report path comes from it
        prop = loadProperties();

        String reportPath = prop.getProperty("report.path",
                "test-output/reports/CalleyReport.html");

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Calley Teams — Automation Report");
        spark.config().setReportName("Full Setup Test Suite");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "Calley Teams");
        extent.setSystemInfo("Environment", "Production");
        extent.setSystemInfo("Browser", prop.getProperty("browser", "chrome"));
        extent.setSystemInfo("Tester", "Automation Engineer");
    }

    @AfterSuite
    public void tearDownReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    // ------------------------------------------------------------------ method hooks

    @BeforeMethod
    public void setUp(java.lang.reflect.Method method) {
        // Create an ExtentTest node per test method
        ExtentTest test = extent.createTest(method.getName());
        extentTest.set(test);

        // Launch browser
        String browser = prop.getProperty("browser", "chrome").toLowerCase();
        if (browser.equals("chrome")) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-popup-blocking");

            // Check for headless mode setting
            boolean isHeadless = Boolean.parseBoolean(prop.getProperty("chrome.headless", "false"));
            if (isHeadless) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--window-size=1920,1080");
            }

            driver = new ChromeDriver(options);
        }
        // Add Firefox / Edge branches here if needed

        int implicitWait = Integer.parseInt(prop.getProperty("implicit.wait", "10"));
        int explicitWait = Integer.parseInt(prop.getProperty("explicit.wait", "20"));
        int pageLoad    = Integer.parseInt(prop.getProperty("page.load.timeout", "30"));

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoad));
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));

        extentTest.get().log(Status.INFO, "Browser launched: " + browser);
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String screenshotPath = captureScreenshot(result.getName());
            extentTest.get().fail(result.getThrowable());
            try {
                // Read absolute path for ExtentReports attachment
                File screenshotFile = new File(screenshotPath);
                extentTest.get().addScreenCaptureFromPath(screenshotFile.getAbsolutePath(),
                        "Failure Screenshot");
            } catch (Exception e) {
                extentTest.get().log(Status.WARNING,
                        "Could not attach screenshot: " + e.getMessage());
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            extentTest.get().pass("Test passed");
        } else if (result.getStatus() == ITestResult.SKIP) {
            extentTest.get().skip(result.getThrowable());
        }

        if (driver != null) {
            driver.quit();
        }
    }

    // ------------------------------------------------------------------ utilities

    /**
     * Loads data.properties from src/main/resources.
     */
    private static Properties loadProperties() {
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(
                "src/main/resources/data.properties")) {
            p.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Could not load data.properties", e);
        }
        return p;
    }

    /**
     * Captures a full-page screenshot and saves it to the configured folder.
     *
     * @param testName used as part of the filename
     * @return absolute path to the saved file
     */
    public String captureScreenshot(String testName) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String dir = prop.getProperty("screenshot.path", "test-output/screenshots/");
        
        // Ensure directory exists
        File screenDirectory = new File(dir);
        if (!screenDirectory.exists()) {
            screenDirectory.mkdirs();
        }
        
        String filePath = dir + testName + "_" + timestamp + ".png";

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);
            FileUtils.copyFile(src, destFile);
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
            return filePath;
        }
    }

    /**
     * Convenience accessor so page objects can read properties.
     */
    public static String getProperty(String key) {
        return prop.getProperty(key);
    }

    /**
     * Shared driver accessor for page objects.
     */
    public static WebDriver getDriver() {
        return driver;
    }

    /**
     * Shared wait accessor for page objects.
     */
    public static WebDriverWait getWait() {
        return wait;
    }
}
