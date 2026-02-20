package org.example.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class OrderPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public OrderPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 10);
    }

    // ===== ШАГ 1: "Для кого самокат" =====
    private final By firstNameInput = By.xpath(".//input[@placeholder='* Имя']");
    private final By lastNameInput = By.xpath(".//input[@placeholder='* Фамилия']");
    private final By addressInput = By.xpath(".//input[@placeholder='* Адрес: куда привезти заказ']");
    private final By metroInput = By.xpath(".//input[@placeholder='* Станция метро' and contains(@class,'select-search__input')]");
    private final By phoneInput = By.xpath(".//input[@placeholder='* Телефон: на него позвонит курьер']");
    private final By nextButton = By.xpath(".//div[contains(@class,'Order_NextButton')]//button[text()='Далее']");
    private final By metroFirstOption = By.xpath(".//div[contains(@class,'select-search__select')]//li[contains(@class,'select-search__row')][1]");

    // ===== ШАГ 2: "Про аренду" =====
    private final By dateInput = By.xpath(".//input[@placeholder='* Когда привезти самокат']");

    // контейнер календаря react-datepicker (когда открыт)
    private final By datePicker = By.cssSelector(".react-datepicker");

    private final By dropdownControl = By.xpath(".//div[contains(@class,'Dropdown-control')]");

    private By rentalOption(String exactText) {
        return By.xpath(".//div[contains(@class,'Dropdown-menu')]//div[text()='" + exactText + "']");
    }

    private final By colorBlackCheckbox = By.id("black");
    private final By colorGreyCheckbox = By.id("grey");
    private final By commentInput = By.xpath(".//input[@placeholder='Комментарий для курьера']");

    private final By orderButton = By.xpath(".//div[contains(@class,'Order_Buttons')]//button[text()='Заказать']");

    // ===== Модалка подтверждения =====
    private final By confirmModal = By.xpath(".//div[contains(@class,'Order_Modal')]");
    private final By confirmYesButton = By.xpath(".//div[contains(@class,'Order_Modal')]//button[text()='Да']");

    // ===== Успешное окно =====
    private final By successModalHeader = By.xpath(".//div[contains(@class,'Order_ModalHeader')]");

    public void fillStep1(String firstName, String lastName, String address, String metroQuery, String phone) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(addressInput).sendKeys(address);

        WebElement metro = driver.findElement(metroInput);
        metro.click();
        metro.sendKeys(metroQuery);
        wait.until(ExpectedConditions.elementToBeClickable(metroFirstOption)).click();

        driver.findElement(phoneInput).sendKeys(phone);

        driver.findElement(nextButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(dateInput));
    }

    public void fillStep2(String date, String rentalPeriodText, boolean black, boolean grey, String comment) {
        // 1) Вводим дату
        WebElement dateEl = wait.until(ExpectedConditions.visibilityOfElementLocated(dateInput));
        dateEl.click();
        dateEl.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        dateEl.sendKeys(date);

        // 2) Закрываем datepicker, чтобы он не перекрывал dropdown
        closeDatePicker();

        // 3) Срок аренды (клик “без перехвата”)
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownControl));
        safeClick(dropdown);

        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(rentalOption(rentalPeriodText)));
        safeClick(option);

        // 4) Цвет
        if (black) safeClick(wait.until(ExpectedConditions.elementToBeClickable(colorBlackCheckbox)));
        if (grey) safeClick(wait.until(ExpectedConditions.elementToBeClickable(colorGreyCheckbox)));

        // 5) Комментарий
        wait.until(ExpectedConditions.visibilityOfElementLocated(commentInput)).sendKeys(comment);

        // 6) Заказать -> Да
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(orderButton)));

        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmModal));
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton)));
    }

    public String getSuccessHeaderText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successModalHeader)).getText();
    }

    /**
     * Закрывает календарь react-datepicker, если он открыт.
     * Делает ESC + клик по body и ждёт исчезновения .react-datepicker.
     */
    private void closeDatePicker() {
        // Если календарь не открылся — ничего не делаем
        if (driver.findElements(datePicker).isEmpty()) {
            return;
        }

        // ESC часто закрывает календарь
        driver.findElement(dateInput).sendKeys(Keys.ESCAPE);

        // На всякий случай клик “в пустое место” через JS
        ((JavascriptExecutor) driver).executeScript("document.body.click();");

        // Ждём, что календарь исчезнет (или хотя бы перестанет быть видимым)
        wait.until(ExpectedConditions.invisibilityOfElementLocated(datePicker));
    }

    /**
     * Клик с подстраховкой от ElementClickInterceptedException:
     * 1) scrollIntoView
     * 2) обычный click
     * 3) если перехватили — JS click
     */
    private void safeClick(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}