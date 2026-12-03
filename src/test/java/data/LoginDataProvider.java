package data;

import config.ConfigReader;
import org.testng.annotations.DataProvider;

public class LoginDataProvider {

    @DataProvider(name = "loginData")
    public Object[][] loginData() {

        return new Object[][]{

                {
                        ConfigReader.getProperty("dev.admin.username"),
                        ConfigReader.getProperty("dev.admin.password"),
                        true
                },

                {
                        "abc@gmail.com",
                        "123456",
                        false
                },

                {
                        "anpham@gmail.com",
                        "abc123",
                        false
                },

                {
                        "anp",
                        "gegegetest",
                        false
                }
        };
    }
}
