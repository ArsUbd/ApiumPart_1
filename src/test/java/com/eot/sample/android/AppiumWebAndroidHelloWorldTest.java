// java
package com.eot.sample.android;

import com.eot.utils.DriverUtils; // Helper to set correct chromedriver binary for connected Android device(s)
import io.appium.java_client.AppiumDriver; // Main Appium client used to drive mobile sessions
import io.appium.java_client.android.options.UiAutomator2Options; // Typed options class for Android (Appium 2.x)
import io.appium.java_client.remote.MobileCapabilityType; // Common mobile capability keys (platformName, browserName, etc.)
import org.openqa.selenium.By; // Selenium locators (id, linkText, tagName, xpath, etc.)
import org.testng.ITestResult; // TestNG interface used in @AfterMethod for test status info
import org.testng.annotations.*; // TestNG lifecycle annotations: @BeforeSuite, @BeforeMethod, @Test, etc.

import java.lang.reflect.Method; // Used to obtain the current test method name for optional logging
import java.time.Duration; // For setting timeouts (implicit wait)
import java.util.Date; // For simple logging of start/end time

import static com.eot.sample.Hooks.*; // Project helper functions: startAppiumServer(), stopAppiumServer(), getAppiumServerUrl()

/*
 Detailed inline comments added throughout to explain each step.
 This test launches Chrome on an Android device/emulator via Appium and interacts
 with a sample web page (applitools helloworld) to demonstrate simple actions.
*/

public class AppiumWebAndroidHelloWorldTest {
    // Shared AppiumDriver instance used by each test method.
    // Created in @BeforeMethod to ensure a fresh session per test and quit in @AfterMethod.
    private AppiumDriver driver;

    // Runs once before all tests in the suite.
    // Typical use: start a local Appium server or validate a remote server is available.
    @BeforeSuite
    public void beforeAll() {
        // startAppiumServer() is expected to be implemented in com.eot.sample.Hooks.
        // Example behavior: spawn Appium process or validate remote Appium endpoint.
        startAppiumServer();
    }

    // Runs once after all tests in the suite to clean up resources.
    @AfterSuite
    public void afterAll() {
        // Stop the Appium server started in beforeAll().
        stopAppiumServer();
    }

    // Runs before each test method to prepare the environment and create a driver/session.
    @BeforeMethod
    public void beforeMethod(Method method) {
        // Optional helpful log to know which test is starting.
        System.out.println("Starting test: " + method.getName());

        // Ensure the correct ChromeDriver binary is selected for the connected Android device.
        // DriverUtils.setChromeDriverForConnectedDevice() typically inspects device Chrome version
        // and sets the system property "webdriver.chrome.driver" to a matching chromedriver executable.
        // Example: if device Chrome is 97.x, pick chromedriver_97.exe for Windows.
        DriverUtils.setChromeDriverForConnectedDevice();

        // Create and return a configured AppiumDriver targeting Chrome on Android.
        driver = setupMobileWeb();
    }

    // Runs after each test method to perform cleanup and release device resources.
    @AfterMethod
    public void afterMethod(ITestResult result) {
        // Optional: log test result (status is numeric per TestNG: SUCCESS=1, FAILURE=2, etc.).
        System.out.println("Test " + result.getMethod().getMethodName() + " finished with status " + result.getStatus());

        // Ensure the driver/session is quit to free the device/emulator for subsequent tests.
        if (null != driver) {
            System.out.println("Close the driver");
            driver.quit();
        }
    }

    // Example test: open a web page in Chrome on Android, click a specific link multiple times,
    // then click the first button on the page. Demonstrates basic navigation and element interaction.
    @Test()
    public void appiumWebTest() throws InterruptedException {
        // Log start time to help with debugging and measuring duration.
        System.out.println("Start time: " + new Date());

        // Navigate to the sample page. Because we set BROWSER_NAME = "Chrome" in capabilities,
        // driver.get(...) opens the URL in mobile Chrome.
        driver.get("https://applitools.com/helloworld");

        // Example interaction: click a link with exact link text "?diff1" five times.
        // Note: this locator is specific to the sample page; adjust the linkText to match your page.
        for (int stepNumber = 0; stepNumber < 5; stepNumber++) {
            // Find the anchor element by its link text and click it.
            // In production use prefer explicit waits (WebDriverWait) for element presence/clickability.
            driver.findElement(By.linkText("?diff1"))
                    .click();

            // Brief pause between clicks to allow the page to update.
            // This simple Thread.sleep is used for brevity; prefer explicit waits in real tests.
            Thread.sleep(1000);
        }

        // Find the first <button> element on the page and click it.
        // Example use-case: trigger a UI change or submit a form on the page.
        driver.findElement(By.tagName("button"))
                .click();

        // Log end time for simple duration metrics.
        System.out.println("End time: " + new Date());
    }

    // Factory method that configures and returns an AppiumDriver for Android mobile web (Chrome).
    private AppiumDriver setupMobileWeb() {
        // Appium 2.x recommended: use typed Options classes instead of DesiredCapabilities.
        UiAutomator2Options capabilities = new UiAutomator2Options();

        // Set platform name; example value: "Android".
        capabilities.setCapability(MobileCapabilityType.PLATFORM_NAME, "Android");

        // Target platform version on the device/emulator. Example: "11" or "12".
        capabilities.setCapability(MobileCapabilityType.PLATFORM_VERSION, "11");

        // Friendly device name. For emulators examples: "Pixel_5_API_30" or "Android".
        capabilities.setCapability(MobileCapabilityType.DEVICE_NAME, "Android");

        // Specify the automation engine for Android. Use "UiAutomator2" for modern Android automation.
        capabilities.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");

        // Tell Appium we want to automate a browser session (Chrome) rather than a native app.
        capabilities.setCapability(MobileCapabilityType.BROWSER_NAME, "Chrome");

        // Provide the chromedriver executable path matching the device's Chrome version.
        // DriverUtils.setChromeDriverForConnectedDevice() should set the system property "webdriver.chrome.driver".
        // Here we instruct Appium to use that binary when launching Chrome on the device.
        capabilities.setCapability("chromedriverExecutable", System.getProperty("webdriver.chrome.driver"));

        // Create the AppiumDriver pointed at the Appium server URL provided by getAppiumServerUrl().
        // Example server URL: new URL("http://127.0.0.1:4723/wd/hub")
        AppiumDriver driver = new AppiumDriver(getAppiumServerUrl(), capabilities);

        // Set a reasonable implicit wait to avoid tight NoSuchElementException churn.
        // Example: wait up to 60 seconds when locating elements before failing.
        driver.manage()
                .timeouts()
                .implicitlyWait(Duration.ofSeconds(60));

        // Return the configured driver to be used by the test.
        return driver;
    }
}
