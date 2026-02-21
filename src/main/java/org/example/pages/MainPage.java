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

    /** Кнопка подтверждения cookies (“да все привыкли”) */
    private final By cookieAcceptButton = By.id("rcc-confirm-button");

    /** Контейнер хедера (нужен для ожидания загрузки верхней навигации) */
    private final By header = By.cssSelector("div.Header_Header__214zg");

    /** Верхняя кнопка “Заказать” в хедере */
    private final By orderTopButton =
            By.xpath(".//div[contains(@class,'Header_Nav')]//button[text()='Заказать']");

    /** Нижняя кнопка “Заказать” в блоке окончания страницы */
    private final By orderBottomButton =
            By.xpath(".//div[contains(@class,'Home_FinishButton')]//button[text()='Заказать']");

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 10);
    }

    public void open(String url) {
        driver.get(url);
    }

    public void acceptCookiesIfPresent() {
        if (!driver.findElements(cookieAcceptButton).isEmpty()) {
            driver.findElement(cookieAcceptButton).click();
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

    /**
     * Нажать на вопрос в блоке “Вопросы о важном” (FAQ) по индексу (0..7).
     * Индекс соответствует id элементов accordion__heading-{index} и accordion__panel-{index}.
     */
    public void clickFaqQuestion(int index) {
        WebElement questionEl = wait.until(ExpectedConditions.elementToBeClickable(faqQuestion(index)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", questionEl);
        questionEl.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(faqAnswer(index)));
    }

    /** Получить текст ответа FAQ по индексу (0..7). */
    public String getFaqAnswerText(int index) {
        return driver.findElement(faqAnswer(index)).getText();
    }

    /** Заголовок вопроса в FAQ по индексу. */
    private By faqQuestion(int index) {
        return By.id("accordion__heading-" + index);
    }

    /** Панель ответа в FAQ по индексу. */
    private By faqAnswer(int index) {
        return By.id("accordion__panel-" + index);
    }
}