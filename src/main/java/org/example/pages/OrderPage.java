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
    private final By confirmHeader = By.xpath(".//div[contains(@class,'Order_ModalHeader')][contains(.,'Хотите оформить заказ')]");
    private final By confirmYesButton = By.xpath(".//div[contains(@class,'Order_Modal')]//button[text()='Да']");

    // ===== Успешное окно =====
    private final By successHeader = By.xpath(".//div[contains(@class,'Order_ModalHeader')][contains(.,'Заказ оформлен')]");

    public void fillStep1(String firstName, String lastName, String address, String metroQuery, String phone) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(addressInput).sendKeys(address);

        WebElement metro = driver.findElement(metroInput);
        metro.click();
        metro.sendKeys(metroQuery);
        wait.until(ExpectedConditions.elementToBeClickable(metroFirstOption)).click();

        driver.findElement(phoneInput).sendKeys(phone);

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(nextButton)));

        // Ждём открытия второго шага
        wait.until(ExpectedConditions.visibilityOfElementLocated(dateInput));
    }

    public void fillStep2AndConfirm(String date, String rentalPeriodText, boolean black, boolean grey, String comment) {
        // 1) дата
        WebElement dateEl = wait.until(ExpectedConditions.visibilityOfElementLocated(dateInput));
        dateEl.click();
        dateEl.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        dateEl.sendKeys(date);

        // 2) закрыть календарь, чтобы не перекрывал dropdown
        closeDatePickerIfOpen();

        // 3) срок аренды
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownControl));
        safeClick(dropdown);

        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(rentalOption(rentalPeriodText)));
        safeClick(option);

        // 4) цвет
        if (black) safeClick(wait.until(ExpectedConditions.elementToBeClickable(colorBlackCheckbox)));
        if (grey) safeClick(wait.until(ExpectedConditions.elementToBeClickable(colorGreyCheckbox)));

        // 5) комментарий
        wait.until(ExpectedConditions.visibilityOfElementLocated(commentInput)).sendKeys(comment);

        // 6) заказать
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(orderButton)));

        // 7) подтверждение "Да"
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmHeader));
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton)));

        // 8) дальше: либо успех появится, либо подтвердительная модалка останется (это уже сигнал проблемы/бага)
        wait.until(d -> !d.findElements(successHeader).isEmpty() || !d.findElements(confirmHeader).isEmpty());
    }

    public boolean isSuccessShown() {
        return !driver.findElements(successHeader).isEmpty();
    }

    public String getSuccessHeaderText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successHeader)).getText();
    }

    public String getConfirmHeaderTextIfPresent() {
        if (driver.findElements(confirmHeader).isEmpty()) return "";
        return driver.findElement(confirmHeader).getText();
    }

    private void closeDatePickerIfOpen() {
        // иногда календарь не показывается — тогда ок
        if (driver.findElements(datePicker).isEmpty()) {
            return;
        }
        // ESC закрывает datepicker
        driver.findElement(dateInput).sendKeys(Keys.ESCAPE);
        // клик в пустое место на всякий случай
        ((JavascriptExecutor) driver).executeScript("document.body.click();");
        // ждём исчезновения
        wait.until(ExpectedConditions.invisibilityOfElementLocated(datePicker));
    }

    private void safeClick(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}