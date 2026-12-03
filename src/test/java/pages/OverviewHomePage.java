package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class OverviewHomePage extends BasePage {
    public OverviewHomePage(WebDriver driver) {
        super(driver);
    }
    private By userAvatar = By.cssSelector("span.avatar");
    private By accountName = By.cssSelector("div.account-name");
    private final By menuHangHoa =
            By.cssSelector("button[aria-label='Hàng hóa']");

    private final By menuDanhSachHangHoa =
            By.xpath("//span[contains(concat(' ', normalize-space(@class), ' '), ' reference-menu-label ')"
                    + " and normalize-space()='Danh sách hàng hóa']");

    public void clickAvatar() {
        waitForClickable(userAvatar);
        click(userAvatar);
    }

    public void clickMenuDanhSachHangHoa() {
        WebDriverWait pageLoadWait = new WebDriverWait(driver, Duration.ofSeconds(30));
        pageLoadWait.until(ExpectedConditions.visibilityOfElementLocated(menuHangHoa));
        pageLoadWait.until(currentDriver -> {
            hover(menuHangHoa);
            return ExpectedConditions.visibilityOfElementLocated(menuDanhSachHangHoa)
                    .apply(currentDriver);
        });
        waitForClickable(menuDanhSachHangHoa);
        click(menuDanhSachHangHoa);
    }

    public String getAccountName() {
        waitForVisible(accountName);
        return getText(accountName).lines().findFirst().orElse("");
    }


}
