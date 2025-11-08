// java
package com.eot.sample.ios;

import io.appium.java_client.AppiumBy; // Mobile-specific locator strategies (accessibility id, etc.)
import io.appium.java_client.AppiumDriver; // The main Appium client used to control the device
import io.appium.java_client.ios.options.XCUITestOptions; // Options class for iOS / XCUITest
import io.appium.java_client.remote.MobileCapabilityType; // Standard mobile capability keys
import org.openqa.selenium.By; // Standard Selenium locators (xpath, tagName, etc.)
import org.testng.ITestResult; // TestNG result info in @AfterMethod
import org.testng.annotations.*; // TestNG annotations: @BeforeSuite, @BeforeMethod, @Test, etc.

import java.lang.reflect.Method; // Used to get the current test method name (optional logging)

import static com.eot.sample.Hooks.*; // Project helper functions: startAppiumServer(), stopAppiumServer(), getAppiumServerUrl()

/*
 Detailed inline comments added throughout to explain each step.
 This file implements a simple Appium iOS native test using a local .app file.
*/

public class AppiumNativeiOSHelloWorldTest {
    // Unique device identifier (UDID) for a physical device or simulator.
    // Example simulator UDID: F2D71DA6-ABD3-4311-A694-349FD64A5E7D
    private static final String UDID = "7B0FA5D8-1926-4461-A313-243BCE78A6CE";

    // Friendly device name. For simulators use names like "iPhone 14 Pro".
    private static final String DEVICE_NAME = "iPhone 14 Pro";

    // iOS platform version installed on the device or simulator.
    // Example: "16.2"
    private static final String PLATFORM_VERSION = "16.2";

    // The Appium driver instance used by each test method.
    // It's created in @BeforeMethod and quit in @AfterMethod to ensure a clean session per test.
    private AppiumDriver driver;

    // Runs once before the entire test suite. Start or ensure the Appium server is running.
    @BeforeSuite
    public void beforeAll() {
        // startAppiumServer() is defined in com.eot.sample.Hooks
        // Example behavior: spawn a local Appium process or validate a remote server endpoint.
        startAppiumServer();
    }

    // Runs once after the entire test suite. Stop the Appium server to free resources.
    @AfterSuite
    public void afterAll() {
        // stopAppiumServer() should gracefully shut down the Appium server started above.
        stopAppiumServer();
    }

    // Runs before each test method. Create a new Appium session for a clean state.
    @BeforeMethod
    public void beforeMethod(Method method) {
        // Optional: log the name of the test about to run for easier debugging.
        System.out.println("Starting test: " + method.getName());
        // Create a fresh driver instance configured by createAppiumDriver()
        driver = createAppiumDriver();
    }

    // Runs after each test method. Always attempt to quit the driver and release resources.
    @AfterMethod
    public void afterMethod(ITestResult result) {
        // Optional: log test result (status values: ITestResult.SUCCESS, FAILURE, SKIP)
        System.out.println("Test " + result.getMethod().getMethodName() + " finished with status " + result.getStatus());
        if (null != driver) {
            System.out.println("Close the driver");
            // Quit the Appium session — important to free the device/simulator.
            driver.quit();
        }
    }

    // Example test that exercises several native UI elements in the HelloWorldiOS app.
    @Test
    public void runIOSNativeAppTest() {
        // The app under test must be already installed by the 'app' capability supplied in createAppiumDriver().
        // Interact with elements using accessibility id (preferred) or XPath as fallback.

        // 1) Tap the element whose accessibility id is "Make the number below random."
        //    Example: a label or button that toggles the randomization behavior.
        driver.findElement(AppiumBy.accessibilityId("Make the number below random."))
                .click();

        // 2) Tap the checkbox with accessibility id "MakeRandomNumberCheckbox"
        //    Example usage: enable/disable random number generation.
        driver.findElement(AppiumBy.accessibilityId("MakeRandomNumberCheckbox"))
                .click();

        // 3) Tap another checkbox to simulate differences in the app
        //    Accessibility id "SimulateDiffsCheckbox" — toggles sample diffs for testing.
        driver.findElement(AppiumBy.accessibilityId("SimulateDiffsCheckbox"))
                .click();

        // 4) Click a button labeled "Click me!" using XPath pointing to XCUI static text element name.
        //    XPath example: //XCUIElementTypeStaticText[@name="Click me!"]
        //    Note: prefer accessibility ids over XPath for reliability and performance.
        driver.findElement(By.xpath("//XCUIElementTypeStaticText[@name=\"Click me!\"]"))
                .click();
    }

    // Factory method to configure and return a new AppiumDriver for iOS (XCUITest).
    private AppiumDriver createAppiumDriver() {
        // For Appium 2.x we use the typed Options classes (XCUITestOptions) rather than DesiredCapabilities.
        XCUITestOptions dc = new XCUITestOptions();

        // Set the platform name to iOS.
        // Example value: "iOS"
        dc.setCapability(MobileCapabilityType.PLATFORM_NAME, "iOS");

        // Specify the automation engine. Use "XCUITest" for modern iOS automation.
        dc.setCapability(MobileCapabilityType.AUTOMATION_NAME, "XCUITest");

        // Specify the target iOS version on the device/simulator (e.g. "16.2")
        dc.setCapability(MobileCapabilityType.PLATFORM_VERSION, PLATFORM_VERSION);

        // Provide the device name (simulator or physical device friendly name)
        dc.setCapability(MobileCapabilityType.DEVICE_NAME, DEVICE_NAME);

        // Provide the UDID (useful for real devices or targeted simulator instance)
        dc.setCapability(MobileCapabilityType.UDID, UDID);

        // Point to the .app file packaged with the tests. Use absolute path based on the project working directory.
        // Example resolves to: <project-root>/src/test/resources/sampleApps/HelloWorldiOS.app
        dc.setCapability("app", System.getProperty("user.dir") + "/src/test/resources/sampleApps" +
                "/HelloWorldiOS.app");

        // Alternative example: if you have a zipped app package, you could supply a .zip path instead:
        // dc.setCapability("app", System.getProperty("user.dir") + "/src/test/resources/sampleApps/eyes-ios-hello-world.zip");

        // Create and return a new AppiumDriver pointed at the Appium server URL provided by getAppiumServerUrl().
        // Example Appium server URL: new URL("http://127.0.0.1:4723/wd/hub")
        return new AppiumDriver(getAppiumServerUrl(), dc);
    }
}
