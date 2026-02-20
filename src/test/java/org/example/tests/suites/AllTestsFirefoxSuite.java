package org.example.tests.suites;

import org.example.tests.FaqDropdownTest;
import org.example.tests.OrderFlowTest;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        FaqDropdownTest.class,
        OrderFlowTest.class
})
public class AllTestsFirefoxSuite {

    @BeforeClass
    public static void setBrowser() {
        System.setProperty("browser", "FIREFOX");
    }
}