// java
package com.eot.sample.ios;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.remote.MobileCapabilityType;
import org.openqa.selenium.By;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.util.Date;

import static com.eot.sample.Hooks.*;

/*
 Detailed inline comments added throughout to explain each step.
 This file implements a simple Appium iOS web test using Safari.
*/

public class AppiumWebiOSHelloWorldTest {
    // Device identifier (UDID) for a real device or simulator. Example for a simulator:
    // F2D71DA6-ABD3-4311-A694-349FD64A5E7D
    private static final String UDID = "F2D71DA6-ABD3-4311-A694-349FD64A5E7D";

    // Human-friendly device name. Example: "iPhone 12 Pro Max"
    private static final String DEVICE_NAME = "iPhone 12 Pro Max";

    // iOS version installed on the device/simulator. Example: "14.5"
    private static final String PLATFORM_VERSION = "14.5";

    // Appium driver instance that will control the device/browser
    private AppiumDriver driver;

    // Runs once before all tests in this suite: start the Appium server.
    @BeforeSuite
    public void beforeAll() {
        // startAppiumServer() is expected to be implemented in com.eot.sample.Hooks
        // Example behavior: spawn Appium process or ensure remote server is available.
        startAppiumServer();
    }

    // Runs once after all tests: stop the Appium server to free resources.
    @AfterSuite
    public void afterAll() {
        // stopAppiumServer() should gracefully stop the Appium server started earlier.
        stopAppiumServer();
    }

    // Runs before each test method: create a fresh driver to ensure clean session.
    @BeforeMethod
    public void beforeMethod(Method method) {
        // Optionally log which test is starting:
        System.out.println("Starting test: " + method.getName());
        // Create new Appium driver instance with desired capabilities
        driver = createAppiumDriver();
    }

    // Runs after each test method: quit the driver and handle cleanup.
    @AfterMethod
    public void afterMethod(ITestResult result) {
        // Optionally log test result:
        System.out.println("Test " + result.getMethod().getMethodName() + " finished with status " + result.getStatus());
        if (null != driver) {
            System.out.println("Close the driver");
            // Quit the session to release the device/simulator and resources
            driver.quit();
        }
    }

    // Example test: open a web page in Safari on iOS, click a link several times and click a button.
    @Test
    public void runIOSWebTest() throws InterruptedException {
        // Log start time to track test duration
        System.out.println("Start time: " + new Date());

        // Small sleep to let the device stabilize after session creation (not ideal for real tests).
        // Example: replace with explicit waits for production-grade tests.
        Thread.sleep(3000);

        // Navigate Safari to the example page. driver.get() works because we set BROWSER_NAME to "safari"
        driver.get("https://applitools.com/helloworld");

        // Example of interacting with the page: click a link by its text five times.
        // Note: link text shown as "?diff1" is specific to the example page; adjust for your page.
        for (int stepNumber = 0; stepNumber < 5; stepNumber++) {
            // Find the link with exact link text and click it.
            // If the element is not present, this will throw an exception; consider using explicit waits.
            driver.findElement(By.linkText("?diff1")).click();

            // Short pause between clicks to allow the page to update.
            Thread.sleep(1000);
        }

        // Find the first <button> element on the page and click it.
        // Example use-case: trigger a UI change or submit a form.
        driver.findElement(By.tagName("button")).click();

        // Explicit cleanup of the driver here is redundant with @AfterMethod but kept for clarity in this example.
        // In general prefer letting the @AfterMethod handle quitting the driver.
        driver.quit();

        // Log end time for easy troubleshooting and duration calculation.
        System.out.println("End time: " + new Date());
    }

    // Factory method to create an AppiumDriver configured for iOS Safari using XCUITest.
    private AppiumDriver createAppiumDriver() {
        // Historically Appium 1.x used DesiredCapabilities; Appium 2.x recommends Options classes.
        // Use XCUITestOptions for iOS XCUITest automation.

        XCUITestOptions dc = new XCUITestOptions();

        // Set the platform name to iOS. Example: "iOS"
        dc.setCapability(MobileCapabilityType.PLATFORM_NAME, "iOS");

        // Specify the automation engine; XCUITest is the standard for modern iOS automation.
        dc.setCapability(MobileCapabilityType.AUTOMATION_NAME, "XCUITest");

        // Set the target iOS version for the device or simulator.
        dc.setCapability(MobileCapabilityType.PLATFORM_VERSION, PLATFORM_VERSION);

        // The device name (simulator or physical device)
        dc.setCapability(MobileCapabilityType.DEVICE_NAME, DEVICE_NAME);

        // UDID is required for real devices; for simulators it's the simulator identifier.
        dc.setCapability(MobileCapabilityType.UDID, UDID);

        // Tell Appium we want to automate the browser (Safari)
        dc.setCapability(MobileCapabilityType.BROWSER_NAME, "safari");

        // Some setups require an app capability pointing to a Safari launcher app.
        // Example value used here: "io.appium.SafariLauncher". If using real device/simulator
        // with built-in Safari, this may not be necessary.
        dc.setCapability(MobileCapabilityType.APP, "io.appium.SafariLauncher");

        // getAppiumServerUrl() should return a valid URL object pointing to the running Appium server.
        // Example: new URL("http://127.0.0.1:4723/wd/hub")
        return new AppiumDriver(getAppiumServerUrl(), dc);
    }
}
