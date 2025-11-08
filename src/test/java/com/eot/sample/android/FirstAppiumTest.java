// java
package com.eot.sample.android;

import com.eot.sample.Hooks; // Base class that provides helper methods like getAppiumServerUrl()
import io.appium.java_client.AppiumBy; // Appium-specific locator strategies (accessibilityId, etc.)
import io.appium.java_client.AppiumDriver; // Main Appium client used to control the device
import io.appium.java_client.android.options.UiAutomator2Options; // Typed options for Android UiAutomator2
import io.appium.java_client.remote.AndroidMobileCapabilityType; // Android-specific capability keys
import io.appium.java_client.remote.MobileCapabilityType; // Common mobile capability keys
import org.openqa.selenium.By; // Selenium locator helpers
import org.testng.annotations.Test; // TestNG annotation for test methods

/*
 Detailed inline comments added to explain each step of the test.
 This file implements a simple Appium test that launches the Android Messages app,
 navigates past possible dialogs, opens a new chat, and types a recipient name.
*/

public class FirstAppiumTest extends Hooks {
    // Driver instance used to interact with the Android device/emulator
    private AppiumDriver driver;

    @Test
    public void runMessagesTest() {
        // 1. Create an AppiumDriver with desired capabilities (UiAutomator2 for Android)
        //    We use UiAutomator2Options (Appium 2.x) rather than DesiredCapabilities.
        UiAutomator2Options capabilities = new UiAutomator2Options();

        // 1.1 Configure automation engine explicitly.
        //     Example: "UiAutomator2" is required for modern Android automation.
        capabilities.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");

        // 1.2 Set a friendly device name. For emulators use names like "Pixel_5_API_30".
        //     Example here: the developer's device/emulator is named "Arslan_Pixel5".
        capabilities.setCapability(MobileCapabilityType.DEVICE_NAME, "Arslan_Pixel5");

        // 1.3 Specify the platform name and version the test will run on.
        //     PLATFORM_NAME should be "Android". PLATFORM_VERSION helps target a specific OS level.
        capabilities.setCapability(MobileCapabilityType.PLATFORM_NAME, "Android");
        capabilities.setCapability(MobileCapabilityType.PLATFORM_VERSION, "16");

        // 1.4 Point to the application package and main activity to launch.
        //     These values tell Appium which app to start on the device.
        //     Example here targets the Google Messages app and its conversation list activity.
        capabilities.setCapability(AndroidMobileCapabilityType.APP_PACKAGE, "com.google.android.apps.messaging");
        capabilities.setCapability(AndroidMobileCapabilityType.APP_ACTIVITY, "com.google.android.apps.messaging.ui.ConversationListActivity");

        // 1.5 Reset behavior:
        //     NO_RESET=false -> do not keep app data between sessions (fresh state)
        //     FULL_RESET=false -> do not uninstall app after test
        //     Adjust based on whether you want a clean app state each run.
        capabilities.setCapability(MobileCapabilityType.NO_RESET, false);
        capabilities.setCapability(MobileCapabilityType.FULL_RESET, false);

        // 1.6 Create the AppiumDriver pointing at the Appium server provided by Hooks.getAppiumServerUrl().
        //     Example server URL: http://127.0.0.1:4723/wd/hub
        driver = new AppiumDriver(getAppiumServerUrl(), capabilities);
        System.out.println("Created AppiumDriver");

        // 2. Orchestrate the test scenario: interact with the app UI
        //    Wrap some interactions in a try/catch because dialog presence may vary across devices.
        try {
            // 2.1 Some devices/apps show a "terms" or "consent" popup with a button that has this id.
            //     Attempt to click it if present to proceed to the main UI.
            driver.findElement(By.id("com.google.android.apps.messaging:id/conversation_list_google_tos_popup_positive_button"))
                    .click();

            // 2.2 Another common dialog uses the Android system dialog id "android:id/button2" (e.g., "Cancel" or "No")
            //     Click to dismiss if it appears.
            driver.findElement(By.id("android:id/button2"))
                    .click();

            // 2.3 Some dialogs may have an "OK" or "Accept" button with id "android:id/button1".
            //     Click it as a fallback to clear dialogs.
            driver.findElement(By.id("android:id/button1"))
                    .click();
        } catch (Exception e) {
            // If any of those elements are not present, an exception will be thrown.
            // Catching it here allows the test to continue — useful when popups are conditional.
            System.out.println("Agree button not seen");
        }

        // 2.4 Open the "Start chat" action using accessibility id (preferred locator).
        //     Using accessibility id is faster and more reliable than XPath on Android.
        driver.findElement(AppiumBy.accessibilityId("Start chat"))
                .click();

        // 2.5 Toggle keyboard input mode (example accessibility id in this app). This can be required
        //     to switch between typing text vs numbers if the UI expects a number keypad by default.
        driver.findElement(AppiumBy.accessibilityId("Switch between entering text and numbers"))
                .click();

        // 2.6 Find the recipient text view and type the recipient name.
        //     Note: here an accessibility id was used, but often the resource-id is used for typing fields.
        //     Example: sending keys to search/recipient field to add a contact named "anand".
        driver.findElement(AppiumBy.accessibilityId("com.google.android.apps.messaging:id/recipient_text_view"))
                .sendKeys("anand");

        // 2.7 Wait a few seconds to observe the result or allow UI to update.
        //     In production use explicit waits (WebDriverWait) for element states instead of Thread.sleep().
        waitFor(5);

        // 3. Cleanup: quit the driver to end the session and free device resources.
        if (null != driver) {
            System.out.println("Close the driver");
            driver.quit();
        }
    }

    // Helper method: simple blocking wait used in examples.
    // In real tests prefer explicit waits for specific element conditions.
    private void waitFor(int numberOfSeconds) {
        try {
            System.out.println("Sleep for " + numberOfSeconds + " seconds");
            Thread.sleep(numberOfSeconds * 1000L);
        } catch (InterruptedException e) {
            // Restore interrupted status and print a concise message for debugging.
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }
    }
}
