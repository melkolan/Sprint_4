package org.example.base;

import org.example.util.DriverFactory;
import org.junit.After;
import org.junit.Before;
import org.openqa.selenium.WebDriver;

public abstract class BaseTest {

    protected WebDriver driver;

    @Before
    public void setUp() {
        driver = DriverFactory.createChrome();
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}