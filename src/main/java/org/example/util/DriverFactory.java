package org.example.util;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class DriverFactory {

    public enum Browser {
        CHROME,
        FIREFOX
    }

    public static WebDriver create(Browser browser) {
        switch (browser) {
            case FIREFOX:
                return createFirefox();
            case CHROME:
            default:
                return createChrome();
        }
    }

    public static WebDriver createChrome() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless");
        return new ChromeDriver(options);
    }

    public static WebDriver createFirefox() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        // options.addArguments("-headless");
        return new FirefoxDriver(options);
    }
}