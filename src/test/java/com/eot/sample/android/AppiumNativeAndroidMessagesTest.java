// java
package com.eot.sample.android;

import com.eot.utils.Wait; // Project helper for simple sleeps (example helper)
import io.appium.java_client.AppiumDriver; // Appium client to control device/emulator
import io.appium.java_client.android.options.UiAutomator2Options; // Typed options for Android (Appium 2.x)
import io.appium.java_client.remote.MobileCapabilityType; // Standard mobile capability keys
import org.openqa.selenium.By; // Standard Selenium locator helpers
import org.openqa.selenium.WebElement; // Representation of a UI element
import org.testng.ITestResult; // Provides test result info in @AfterMethod
import org.testng.annotations.*; // TestNG annotations: @BeforeSuite, @BeforeMethod, @Test, etc.

import java.io.File; // Used to resolve relative app path to an absolute path
import java.lang.reflect.Method; // Inspect test method metadata for logging
import java.net.URL; // Represents Appium server URL
import java.util.Date; // Simple timestamp logging
import java.util.List; // For safe element presence checks

import static com.eot.sample.Hooks.*; // Project helper functions: startAppiumServer(), stopAppiumServer(), getAppiumServerUrl()

/*
 Detailed inline comments are present throughout this file.
 This class launches the Android calculator sample app on an emulator/device,
 handles common onboarding popups safely, runs a simple calculation and cleans up.
*/

public class AppiumNativeAndroidMessagesTest {

    // Shared AppiumDriver instance used by each test method.
    // Created in @BeforeMethod for a fresh session and quit in @AfterMethod.
    private AppiumDriver driver;

    // Runs once before the entire test suite. Start or verify the Appium server.
    @BeforeSuite
    public void beforeAll() {
        // startAppiumServer() implemented in com.eot.sample.Hooks.
        // Example behavior: spawn a local Appium process or validate a remote endpoint.
        startAppiumServer();
    }

    // Runs once after the entire suite to free resources.
    @AfterSuite
    public void afterAll() {
        // stopAppiumServer() should gracefully stop the Appium server started above.
        stopAppiumServer();
    }

    // Runs before each test method to create a fresh Appium session.
    @BeforeMethod
    public void beforeMethod(Method method) {
        // Log which test is starting to help debugging.
        String methodName = method.getName();

        // Example UDID for an emulator. For a real device this would be the device's actual UDID.
        // Example: "emulator-5554" or a physical device id like "device_serial_1234"
        String udid = "emulator-5554";

        log(String.format("Running test '%s' on '%s'", methodName, udid));

        // Create the AppiumDriver configured for the given UDID.
        driver = createAppiumDriver(udid);

        // Handle typical onboarding/upgrade popups that may appear on first launch.
        // Separate method keeps setup tidy.
        handleUpgradePopup();
    }

    /*
     Safely handle possible upgrade/intro popups that can appear when the app launches.
     Important: use findElements(...) and check size rather than findElement(...) alone,
     because findElement throws if element is not present. This makes the code resilient.
    */
    private void handleUpgradePopup() {
        // Small wait to allow any modal/popups to appear. Prefer explicit waits in real tests.
        Wait.waitFor(1);

        // Example system dialog "OK" button id: "android:id/button1".
        // Use findElements to safely detect presence.
        List<WebElement> upgradeButtons = driver.findElements(By.id("android:id/button1"));
        if (upgradeButtons != null && !upgradeButtons.isEmpty()) {
            // Click the first matching element to dismiss the dialog.
            upgradeButtons.get(0).click();
            Wait.waitFor(1);
        }

        // Example in-app "Got it" tutorial overlay id used by some sample apps.
        // Replace id with the actual id used by your app under test.
        List<WebElement> gotItElements = driver.findElements(By.id("com.android2.calculator3:id/cling_dismiss"));
        if (gotItElements != null && !gotItElements.isEmpty()) {
            gotItElements.get(0).click();
            Wait.waitFor(1);
        }
    }

    // Runs after each test method to always attempt to quit the driver and free the device.
    @AfterMethod
    public void afterMethod(ITestResult result) {
        if (null != driver) {
            log("Close the driver");
            driver.quit();
        }
    }

    /*
     Example test:
     - Press digit buttons '3' and '5', press plus and then equals.
     - Note: resource ids used here are placeholders and must match the actual app under test.
       Example ids might be "digit_3", "digit_5", "op_add", "eq" depending on the calculator app.
    */
    @Test
    public void runMessagesTest() {
        int p1 = 3;
        int p2 = 5;

        // Compose locator strings dynamically for the digits.
        // Example id patterns to adapt: "digit3", "digit_3", "com.app:id/digit3" etc.
        driver.findElement(By.id("digit" + p1))
                .click();

        // Example operator id; adjust to match the app under test.
        driver.findElement(By.id("plus"))
                .click();

        driver.findElement(By.id("digit" + p2))
                .click();

        // Example equals button id; adjust if different.
        driver.findElement(By.id("equal"))
                .click();
    }

    // Simple helper for timestamped logging to stdout.
    private void log(String message) {
        System.out.println(" ### " + new Date() + " ### " + message);
    }

    /*
     Factory method to create an AppiumDriver for a given UDID.
     - Uses UiAutomator2Options (Appium 2.x recommended).
     - Sets standard capabilities and resolves the app path from a project-relative location.
     - Returns a connected AppiumDriver instance.

     Notes on the app path:
     - The code resolves a relative path inside the project: `src/test/resources/sampleApps/AndroidCalculator.apk`
     - Using new File(...).getAbsolutePath() converts this relative path to an absolute path
       (example Windows path: C:\path\to\project\src\test\resources\sampleApps\AndroidCalculator.apk).
     - Ensure the APK exists at that path before running tests.
    */
    private AppiumDriver createAppiumDriver(String udid) {
        log(String.format("Create AppiumDriver with appium server for device udid - '%s'", udid));

        // Appium 2.x typed options for Android
        UiAutomator2Options capabilities = new UiAutomator2Options();

        // Specify the automation engine explicitly.
        capabilities.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");

        // Friendly device name (used for logging). The actual device selection is done by UDID.
        capabilities.setCapability(MobileCapabilityType.DEVICE_NAME, "Android");

        // Target platform information
        capabilities.setCapability(MobileCapabilityType.PLATFORM_NAME, "Android");

        // Provide the UDID to target a specific emulator or physical device.
        // Example: "emulator-5554" or a real device serial
        capabilities.setCapability(MobileCapabilityType.UDID, udid);

        // Auto grant runtime permissions to avoid permission dialogs interfering with tests.
        capabilities.setCapability("autoGrantPermissions", true);

        // Resolve the APK path relative to the project directory.
        // Using File and getAbsolutePath ensures Appium receives an absolute path.
        // Example result on Windows: C:\workspace\project\src\test\resources\sampleApps\AndroidCalculator.apk
        File appFile = new File("./src/test/resources/sampleApps/AndroidCalculator.apk");
        capabilities.setCapability("app", appFile.getAbsolutePath());

        // Reset behavior:
        // FULL_RESET=true -> uninstall app after test session (useful for clean installs),
        // adjust these flags depending on test isolation requirements.
        capabilities.setCapability(MobileCapabilityType.FULL_RESET, true);

        // Obtain Appium server URL from Hooks helper. Example: http://127.0.0.1:4723
        URL appiumServerUrl = getAppiumServerUrl();

        // Create the AppiumDriver pointing at the Appium server.
        AppiumDriver appiumDriver = new AppiumDriver(appiumServerUrl, capabilities);

        log(String.format("Created AppiumDriver for - %s, appiumServer - %s", udid, appiumServerUrl));
        return appiumDriver;
    }
}
