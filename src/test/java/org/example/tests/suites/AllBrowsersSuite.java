package org.example.tests.suites;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        AllTestsChromeSuite.class,
        AllTestsFirefoxSuite.class
})
public class AllBrowsersSuite {
}