// java
package com.sample.tests;

import com.sample.pages.LoginPage;
import com.sample.pages.SideMenuPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

public class SideMenuTest {
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void shouldVerifySideMenuContainsExpectedItems() {
        loginPage.open("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        loginPage.setUsername("Admin");
        loginPage.setPassword("admin123");
        loginPage.clickLogin();

        // wait for dashboard / side menu to render
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        SideMenuPage sideMenu = new SideMenuPage(driver);

        List<String> expected = Arrays.asList(
                "Search",
                "Admin",
                "PIM",
                "Leave",
                "Time",
                "Recruitment",
                "My Info",
                "Performance",
                "Dashboard",
                "Directory",
                "Maintenance",
                "Claim",
                "Buzz"
        );

        List<String> missing = sideMenu.findMissingItems(expected);
        Assert.assertTrue(missing.isEmpty(), "Missing side menu items: " + missing);
    }
}
