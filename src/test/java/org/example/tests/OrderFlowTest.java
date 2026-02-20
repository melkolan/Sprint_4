package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.MainPage;
import org.example.pages.OrderPage;
import org.example.util.Urls;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.assertTrue;

@RunWith(Parameterized.class)
public class OrderFlowTest extends BaseTest {

    private final boolean entryFromTop;

    private final String firstName;
    private final String lastName;
    private final String address;
    private final String metroQuery;
    private final String phone;

    private final String rentalPeriodText;
    private final boolean black;
    private final boolean grey;
    private final String comment;

    public OrderFlowTest(boolean entryFromTop,
                         String firstName, String lastName, String address, String metroQuery, String phone,
                         String rentalPeriodText, boolean black, boolean grey, String comment) {
        this.entryFromTop = entryFromTop;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.metroQuery = metroQuery;
        this.phone = phone;
        this.rentalPeriodText = rentalPeriodText;
        this.black = black;
        this.grey = grey;
        this.comment = comment;
    }

    @Parameterized.Parameters(name = "entryFromTop={0}, user={1} {2}, rent={6}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {true,  "Иван", "Иванов", "Москва, ул. Пушкина, д. 10", "Сокол", "+79990000001",
                        "двое суток", true, false, "Позвоните за 10 минут"},
                {false, "Иван", "Иванов", "Москва, ул. Пушкина, д. 10", "Сокол", "+79990000001",
                        "двое суток", true, false, "Позвоните за 10 минут"},

                {true,  "Пётр", "Петров", "Москва, пр-т Мира, д. 5", "Тверская", "+79990000002",
                        "семеро суток", false, true, "Оставьте у консьержа"},
                {false, "Пётр", "Петров", "Москва, пр-т Мира, д. 5", "Тверская", "+79990000002",
                        "семеро суток", false, true, "Оставьте у консьержа"},
        });
    }

    @Test
    public void shouldCreateOrderSuccessfully() {
        String date = LocalDate.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        MainPage mainPage = new MainPage(driver);
        mainPage.open(Urls.BASE_URL);
        mainPage.acceptCookiesIfPresent();

        if (entryFromTop) {
            mainPage.clickOrderTop();
        } else {
            mainPage.clickOrderBottom();
        }

        OrderPage orderPage = new OrderPage(driver);

        orderPage.fillStep1(firstName, lastName, address, metroQuery, phone);
        orderPage.fillStep2AndConfirm(date, rentalPeriodText, black, grey, comment);

        if (orderPage.isSuccessShown()) {
            String success = orderPage.getSuccessHeaderText();
            assertTrue("Ожидали успешное создание заказа, но получили: " + success,
                    success.contains("Заказ оформлен"));
        } else {
            String confirm = orderPage.getConfirmHeaderTextIfPresent();
            throw new AssertionError("Заказ не оформился (возможно баг в Chrome). На экране осталось: " + confirm);
        }
    }
}