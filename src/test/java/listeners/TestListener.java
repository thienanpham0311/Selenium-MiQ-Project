package listeners;

import base.BaseTest;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.ScreenShotUtil;

public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {

        ScreenShotUtil.takeScreenshot(
                BaseTest.driver,
                result.getMethod().getMethodName()
        );

    }

}