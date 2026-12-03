package tests;
import base.BaseTest;
import config.ConfigReader;
import data.LoginDataProvider;
import flows.LoginFlowAutomation;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.OverviewHomePage;
import retry.Retry;

import static org.testng.Assert.assertEquals;

public class LoginTest extends BaseTest{
    private LoginPage loginPage;
    private OverviewHomePage overviewHomePage;
    private LoginFlowAutomation loginFlowAutomation;

    @BeforeMethod
    public void loginBeforeEachTest() {

        loginPage = new LoginPage(driver);

        overviewHomePage =
                new OverviewHomePage(driver);

        loginFlowAutomation =
                new LoginFlowAutomation(
                        overviewHomePage,
                        loginPage
                );

        driver.get(
                ConfigReader.getBaseUrl()
        );
    }
    @Test(
            dataProvider = "loginData",
            dataProviderClass = LoginDataProvider.class,
            retryAnalyzer = Retry.class
    )
    public void testLogin(
            String username,
            String password,
            boolean expected) {

        loginFlowAutomation.login(username, password);

        if (expected) {
            overviewHomePage.clickAvatar();
            assertEquals(overviewHomePage.getAccountName(), "Nguyễn Minh Anh");
        } else {
            assertEquals(loginPage.getLoginFailedMessage(), "Email hoặc mật khẩu chưa đúng.");
        }
    }

}
