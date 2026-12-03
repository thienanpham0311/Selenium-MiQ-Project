package pages;
import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage{
    public LoginPage(WebDriver driver) {
        super(driver);
    }
    private By account = By.cssSelector("input[id=login-email]");
    private By password = By.cssSelector("input[id=login-password]");
    private By dangNhapQly = By.cssSelector("button[value='overview']");
    private By dangNhapPOS = By.cssSelector("button[value='pos']");
    private By loginFailedMessage = By.cssSelector(".fui-MessageBarBody");

    public void setAccount(String accountLogin)
    {
        waitForVisible(account);
        type(account,accountLogin);
    }public void setPassword(String passwordLogin)
    {
        waitForVisible(password);
        type(password,passwordLogin);
    }
    public void clickDnQly()
    {
        waitForVisible(dangNhapQly);
        click(dangNhapQly);
    }
    public void clickDnPOS()
    {
        waitForVisible(dangNhapPOS);
        click(dangNhapPOS);
    }
    public String getLoginFailedMessage()
    {
        waitForVisible(loginFailedMessage);
        return getText(loginFailedMessage);
    }

}
