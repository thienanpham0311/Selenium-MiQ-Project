package retry;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class Retry implements IRetryAnalyzer {

    private int retryCount = 0;
    private static final int MAX_RETRY = 2;

    @Override
    public boolean retry(ITestResult result) {

        if (retryCount < MAX_RETRY) {
            retryCount++;

            System.out.println("Retrying " + result.getName()
                    + " (" + retryCount + "/" + MAX_RETRY + ")");

            return true;
        }

        return false;
    }
}