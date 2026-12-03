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

public class EditProductPrice extends BaseTest{
    private LoginPage loginPage;
    private OverviewHomePage overviewHomePage;
    private ProductPage productPage;
    private LoginFlowAutomation loginFlowAutomation;
    @BeforeMethod
    public void prepareLoginFlow() {

        loginPage = new LoginPage(driver);
        productPage = new ProductPage(driver);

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

    @Test
    public void testOpenDanhSachHangHoa() {
        String env = ConfigReader.getProperty("env");
        String username = ConfigReader.getProperty(env + ".admin.username");
        String password = ConfigReader.getProperty(env + ".admin.password");

        loginFlowAutomation.login(username, password);
        overviewHomePage.clickMenuDanhSachHangHoa();
        productPage.openProductForEditing();

        productPage.recordOriginalPrices();
        test.info("Original cost: " + productPage.getOriginalCost()
                + ", original price: " + productPage.getOriginalPrice());

        productPage.editPrices("15000", "20000");
        productPage.saveInformation();
        productPage.openProductForEditing();
        assertEquals(productPage.getCost(), "15000", "Updated cost");
        assertEquals(productPage.getPrice(), "20000", "Updated price");

        productPage.restoreOriginalPrices();
        productPage.saveInformation();

        productPage.openProductForEditing();
        assertEquals(productPage.getCost(), productPage.getOriginalCost(), "Restored cost");
        assertEquals(productPage.getPrice(), productPage.getOriginalPrice(), "Restored price");
    }


}
