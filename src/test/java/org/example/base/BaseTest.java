package org.example.base;

import org.example.util.DriverFactory;
import org.junit.After;
import org.junit.Before;
import org.openqa.selenium.WebDriver;

public abstract class BaseTest {

    protected WebDriver driver;

    @Before
    public void setUp() {
        String browserProp = System.getProperty("browser", "CHROME").toUpperCase();
        DriverFactory.Browser browser = DriverFactory.Browser.valueOf(browserProp);

        driver = DriverFactory.create(browser);

        // можно раскрыть окно, чтобы меньше ловить перехват кликов
        driver.manage().window().maximize();
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}