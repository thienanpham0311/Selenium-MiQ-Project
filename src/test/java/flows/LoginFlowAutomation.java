package flows;

import pages.LoginPage;
import pages.OverviewHomePage;

public class LoginFlowAutomation
{
    private LoginPage loginPage;
    private OverviewHomePage overviewHomePage;


    public LoginFlowAutomation(
            OverviewHomePage overviewHomePage,
            LoginPage loginPage
    ){
        this.overviewHomePage = overviewHomePage;
        this.loginPage = loginPage;
    }

    public void login(
            String username,
            String password
    ) {

        //autoHomePage.clickSignInSignUp();

        loginPage.setAccount(username);

        loginPage.setPassword(password);

        loginPage.clickDnQly();

    }
    public void loginUsingData(
            String username,
            String password
    ) {
        login(username, password);
    }

}
