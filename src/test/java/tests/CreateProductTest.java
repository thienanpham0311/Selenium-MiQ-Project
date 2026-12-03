package tests;

import base.BaseTest;
import config.ConfigReader;
import flows.LoginFlowAutomation;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.OverviewHomePage;
import pages.ProductPage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CreateProductTest extends BaseTest {
    private OverviewHomePage overviewHomePage;
    private ProductPage productPage;
    private LoginFlowAutomation loginFlowAutomation;

    @BeforeMethod
    public void prepareLoginFlow() {
        LoginPage loginPage = new LoginPage(driver);
        overviewHomePage = new OverviewHomePage(driver);
        productPage = new ProductPage(driver);
        loginFlowAutomation = new LoginFlowAutomation(overviewHomePage, loginPage);
        driver.get(ConfigReader.getBaseUrl());
    }

    @Test
    public void testCreateEditAndDeleteProductSuccessfully() {
        String env = ConfigReader.getProperty("env");
        String username = ConfigReader.getProperty(env + ".admin.username");
        String password = ConfigReader.getProperty(env + ".admin.password");

        loginFlowAutomation.login(username, password);
        overviewHomePage.clickMenuDanhSachHangHoa();
        productPage.clickThemHangHoa();

        String productName = "Điều Hoà Sharp 1HP Inverter";
        String editedName = productName + " [Edited]";

        productPage.setProductName(productName);
        productPage.editPrices("4200000", "7000000");
        productPage.setStock("50");
        productPage.saveInformation();

        productPage.searchProduct(productName);
        productPage.clickEditProduct(productName);
        assertEquals(productPage.getProductName(), productName);
        assertEquals(productPage.getCost(), "4200000");
        assertEquals(productPage.getPrice(), "7000000");

        productPage.setProductName(editedName);
        productPage.editPrices("4300000", "7100000");
        productPage.saveInformation();

        productPage.searchProduct(editedName);
        productPage.clickEditProduct(editedName);
        assertEquals(productPage.getProductName(), editedName);
        assertEquals(productPage.getCost(), "4300000");
        assertEquals(productPage.getPrice(), "7100000");
        productPage.saveInformation();

        productPage.searchProduct(editedName);
        productPage.clickDeleteProduct(editedName);
        productPage.cancelDeleteProduct();
        assertTrue(productPage.isProductDisplayed(editedName));

        productPage.clickDeleteProduct(editedName);
        productPage.confirmDeleteProduct();
        assertEquals(productPage.getDeleteSuccessMessage(), "Đã đưa hàng vào mục Đã xóa");
    }
}
