package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ProductPage extends BasePage {
    private String originalCost;
    private String originalPrice;

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    private final By productSiuDenMan14Pro = By.xpath(
            "//button[contains(concat(' ', normalize-space(@class), ' '), ' record-toggle ')"
                    + " and normalize-space()='siu đen màn 14pro']"
    );

    private final By buttonThemHangHoa = By.xpath(
            "//button[@type='button' and @data-primary='true'"
                    + " and normalize-space()='Thêm hàng hóa']"
    );

    public void clickThemHangHoa() {
        waitForClickable(buttonThemHangHoa);
        click(buttonThemHangHoa);
    }

    private final By buttonChinhSua = By.xpath(
            "//div[contains(concat(' ', normalize-space(@class), ' '), ' record-preview-actions ')]"
                    + "//button[@type='button' and normalize-space()='Chỉnh sửa']"
    );

    public void clickChinhSua() {
        WebElement editButton = wait.until(currentDriver ->
                currentDriver.findElements(buttonChinhSua).stream()
                        .filter(element -> element.isDisplayed() && element.isEnabled())
                        .findFirst()
                        .orElse(null)
        );
        editButton.click();
    }

    private final By inputName = By.cssSelector("input[name='name']");
    private final By inputSearch = By.cssSelector("input[aria-label='Tìm tên hàng, mã sản phẩm...']");
    private final By inputStock = By.cssSelector("input[name='stock'][type='number']");
    private final By inputCost = By.cssSelector("input[name='cost'][type='number']");
    private final By inputPrice = By.cssSelector("input[name='price'][type='number']");
    private final By buttonLuuThongTin = By.xpath(
            "//button[@type='submit' and normalize-space()='Lưu thông tin']"
    );

    private final By buttonHuyXoa = By.xpath(
            "//button[@type='button' and normalize-space()='Hủy']"
    );
    private final By buttonXacNhanXoa = By.xpath(
            "//button[@type='button' and not(@aria-label) and normalize-space()='Xóa hàng']"
    );
    private final By deleteSuccessMessage = By.xpath(
            "//div[@role='status' and contains(concat(' ', normalize-space(@class), ' '), ' toast ')]"
                    + "/span[normalize-space()='Đã đưa hàng vào mục Đã xóa']"
    );

    public void clickDeleteProduct(String name) {
        By deleteButton = By.cssSelector("button[aria-label='Xóa " + name + "']");
        waitForClickable(deleteButton);
        click(deleteButton);
        waitForVisible(buttonXacNhanXoa);
    }

    public void cancelDeleteProduct() {
        waitForClickable(buttonHuyXoa);
        click(buttonHuyXoa);
        waitForInvisible(buttonXacNhanXoa);
    }

    public void confirmDeleteProduct() {
        waitForClickable(buttonXacNhanXoa);
        click(buttonXacNhanXoa);
    }

    public String getDeleteSuccessMessage() {
        waitForVisible(deleteSuccessMessage);
        return getText(deleteSuccessMessage);
    }

    public boolean isProductDisplayed(String name) {
        By editButton = By.cssSelector("button[aria-label='Sửa " + name + "']");
        return isDisplayed(editButton);
    }

    public void searchProduct(String name) {
        waitForClickable(inputSearch);
        type(inputSearch, name);
        find(inputSearch).sendKeys(Keys.ENTER);
    }

    public void clickEditProduct(String name) {
        By editButton = By.cssSelector("button[aria-label='Sửa " + name + "']");
        waitForClickable(editButton);
        click(editButton);
        waitForVisible(inputName);
    }

    public String getProductName() {
        waitForVisible(inputName);
        return getAttribute(inputName, "value");
    }

    public void setProductName(String name) {
        waitForClickable(inputName);
        type(inputName, name);
    }

    public void setStock(String stock) {
        waitForClickable(inputStock);
        type(inputStock, stock);
    }

    public String getCost() {
        waitForVisible(inputCost);
        return getAttribute(inputCost, "value");
    }

    public String getPrice() {
        waitForVisible(inputPrice);
        return getAttribute(inputPrice, "value");
    }

    public void recordOriginalPrices() {
        originalCost = getCost();
        originalPrice = getPrice();
    }

    public String getOriginalCost() {
        return originalCost;
    }

    public String getOriginalPrice() {
        return originalPrice;
    }

    public void editPrices(String cost, String price) {
        waitForClickable(inputCost);
        type(inputCost, cost);
        waitForClickable(inputPrice);
        type(inputPrice, price);
    }

    public void restoreOriginalPrices() {
        editPrices(originalCost, originalPrice);
    }

    public void saveInformation() {
        waitForClickable(buttonLuuThongTin);
        click(buttonLuuThongTin);
        waitForInvisible(inputCost);
    }

    public void openProductForEditing() {
        waitForVisible(productSiuDenMan14Pro);
        if (!"true".equals(getAttribute(productSiuDenMan14Pro, "aria-expanded"))) {
            clickProductSiuDenMan14Pro();
        }
        clickChinhSua();
        waitForVisible(inputCost);
    }

    public void clickProductSiuDenMan14Pro() {
        waitForClickable(productSiuDenMan14Pro);
        click(productSiuDenMan14Pro);
    }
}
