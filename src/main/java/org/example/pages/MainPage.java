package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MainPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 10);
    }

    /*
     * ЭЛЕМЕНТЫ ГЛАВНОЙ СТРАНИЦЫ
     *
     * 1) Кнопка подтверждения куки
     *    By.id("rcc-confirm-button")
     *
     * 2) Header (контейнер)
     *    By.cssSelector("div.Header_Header__214zg")
     *
     * 3) Кнопка "Заказать" в хедере
     *    By.xpath(".//div[contains(@class,'Header_Nav')]//button[text()='Заказать']")
     *
     * 4) Кнопка "Статус заказа" в хедере
     *    By.xpath(".//div[contains(@class,'Header_Nav')]//button[text()='Статус заказа']")
     *
     * 5) Поле "Введите номер заказа" (инпут)
     *    By.xpath(".//input[@placeholder='Введите номер заказа']")
     *
     * 6) Кнопка "Go!" (в хедере)
     *    By.xpath(".//button[contains(@class,'Header_Button') and text()='Go!']")
     *
     * 7) Кнопка "Заказать" внизу страницы
     *    By.xpath(".//div[contains(@class,'Home_FinishButton')]//button[text()='Заказать']")
     *
     * 8) Вопрос в FAQ по индексу
     *    By.id("accordion__heading-" + index)
     *
     * 9) Ответ в FAQ по индексу
     *    By.id("accordion__panel-" + index)
     */

    private final By cookieAcceptButton = By.id("rcc-confirm-button");

    private final By header = By.cssSelector("div.Header_Header__214zg");

    private final By orderTopButton =
            By.xpath(".//div[contains(@class,'Header_Nav')]//button[text()='Заказать']");

    private final By orderStatusButton =
            By.xpath(".//div[contains(@class,'Header_Nav')]//button[text()='Статус заказа']");

    private final By orderNumberInput =
            By.xpath(".//input[@placeholder='Введите номер заказа']");

    private final By goButton =
            By.xpath(".//button[contains(@class,'Header_Button') and text()='Go!']");

    private final By orderBottomButton =
            By.xpath(".//div[contains(@class,'Home_FinishButton')]//button[text()='Заказать']");

    private By faqQuestion(int index) {
        return By.id("accordion__heading-" + index);
    }

    private By faqAnswer(int index) {
        return By.id("accordion__panel-" + index);
    }

    public void open(String url) {
        driver.get(url);
    }

    public void acceptCookiesIfPresent() {
        try {
            if (!driver.findElements(cookieAcceptButton).isEmpty()) {
                driver.findElement(cookieAcceptButton).click();
            }
        } catch (Exception ignored) {
        }
    }

    public void clickOrderTop() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(header));
        wait.until(ExpectedConditions.elementToBeClickable(orderTopButton)).click();
    }

    public void clickOrderBottom() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(orderBottomButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btn);
        btn.click();
    }

    public void clickFaqQuestion(int index) {
        WebElement question = wait.until(ExpectedConditions.elementToBeClickable(faqQuestion(index)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", question);
        question.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(faqAnswer(index)));
    }

    public String getFaqAnswerText(int index) {
        return driver.findElement(faqAnswer(index)).getText();
    }
}