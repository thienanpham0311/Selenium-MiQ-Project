package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.ExtentManager;
import utils.ScreenShotUtil;

import java.lang.reflect.Method;

public class BaseTest {

    public static WebDriver driver;
    protected static ExtentReports extent = ExtentManager.getReporter();

    protected ExtentTest test;

    @BeforeMethod
    public void setUp(Method method) {
        test = extent.createTest(method.getName());

        ChromeOptions options = new ChromeOptions();

        // Chạy Guest Mode
        options.addArguments("--guest");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }


    @AfterMethod
    public void tearDown(ITestResult result) {

        if (result.getStatus() == ITestResult.SUCCESS) {

            String path = ScreenShotUtil.takeScreenshot(
                    driver,
                    result.getMethod().getMethodName() + "_PASS"
            );

            test.pass("Passed");

            try {
                test.addScreenCaptureFromPath(path);
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if (result.getStatus() == ITestResult.FAILURE) {

            String path = ScreenShotUtil.takeScreenshot(
                    driver,
                    result.getMethod().getMethodName() + "_FAIL"
            );

            test.fail(result.getThrowable());

            try {
                test.addScreenCaptureFromPath(path);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

        driver.quit();

        extent.flush();
    }
}