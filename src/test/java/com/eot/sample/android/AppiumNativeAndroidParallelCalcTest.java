// java
package com.eot.sample.android;

import io.appium.java_client.AppiumDriver; // Appium client for driving mobile sessions
import io.appium.java_client.android.options.UiAutomator2Options; // Options class for Android (Appium 2.x)
import io.appium.java_client.remote.MobileCapabilityType; // Standard capability keys (platformName, udid, etc.)
import org.openqa.selenium.By; // Locator helpers (id, xpath, etc.)
import org.testng.ITestResult; // TestNG result object used in @AfterMethod
import org.testng.annotations.*; // TestNG lifecycle annotations: @BeforeSuite, @DataProvider, @Test, etc.

import java.lang.reflect.Method; // Used to inspect test method metadata (optional logging)
import java.net.URL; // Represents Appium server URL
import java.util.Date; // Simple timestamp logging
import java.util.HashMap; // Used to map UDID -> AppiumDriver for parallel runs

import static com.eot.sample.Hooks.*; // Project helpers: startAppiumServer(), stopAppiumServer(), getAppiumServerUrl()

/*
 Detailed inline comments throughout this file explain each step of the parallel Android
 native calculator test. This class demonstrates:
  - How devices can be provided via a TestNG DataProvider for parallel execution
  - Creating one AppiumDriver instance per device/UDID and storing it in a map
  - Basic test actions on a calculator app (tapping digits and op_add)
  - Proper cleanup in @AfterMethod
 Note: The examples below assume Appium 2.x and UiAutomator2 for Android automation.
*/

public class AppiumNativeAndroidParallelCalcTest {

    // Map that holds a driver per device UDID.
    // Key: device UDID string (e.g., "emulator-5554")
    // Value: created AppiumDriver instance for that UDID
    // This allows parallel tests to reference the correct driver for each device.
    private final HashMap<String, AppiumDriver> drivers = new HashMap<>();

    /*
     DataProvider supplies device/test parameters for each test invocation.
     - Name: "device-provider"
     - parallel = true enables TestNG to run provider iterations in parallel (subject to thread config).
     Each row in the returned Object[][] corresponds to the signature used by the test method:
      { udid, num1, num2 }
     Example: {"emulator-5554", 2, 5} will instruct the test to run on emulator-5554 and press digits 2 and 5.
    */
    @DataProvider(name = "device-provider", parallel = true)
    public Object[][] provide() {
        return new Object[][]{
                {"emulator-5554", 2, 5},
                {"emulator-5556", 3, 6}
        };
    }

    // Runs once before the entire suite: ensure Appium server is running.
    @BeforeSuite
    public void beforeAll() {
        // startAppiumServer() is expected to be implemented in com.eot.sample.Hooks.
        // Example behavior: spawn a local Appium process or verify a remote server endpoint.
        startAppiumServer();
    }

    // Runs once after the entire suite: stop the Appium server to free resources.
    @AfterSuite
    public void afterAll() {
        stopAppiumServer();
    }

    /*
     Runs before each test method invocation. The TestNG framework will call this method
     for each test provided by the DataProvider. The argument signature here is flexible;
     the code expects the test arguments in an Object[] matching the test method parameters.
     The typical order used by the test is: (Method method, ITestResult testResult, String udid, int num1, int num2)
     We extract the UDID (device identifier) from the provided arguments and create a driver for it.
    */
    @BeforeMethod
    public void beforeMethod(Object[] testArgs) {
        // Extract the test method metadata and UDID from testArgs for logging and driver creation.
        String methodName = ((Method) testArgs[0]).getName(); // test method reference passed first
        String udid = (String) testArgs[2]; // UDID expected at index 2 per test signature

        log(String.format("Running test '%s' on '%s'", methodName, udid));

        log(String.format("Create AppiumDriver for - %s", udid));
        // Create the AppiumDriver for this UDID and store it in the drivers map.
        AppiumDriver driver = createAppiumDriver(getAppiumServerUrl(), udid);
        drivers.put(udid, driver);
        log(String.format("Created AppiumDriver for - %s", udid));
    }

    /*
     Runs after each test method. Responsible for:
      - Logging results
      - Quitting the AppiumDriver associated with the UDID used for the test invocation
     The method expects the same Object[] shape as passed to @BeforeMethod so it can extract UDID and result.
    */
    @AfterMethod
    public void afterMethod(Object[] testArgs) {
        // For debugging: print the raw testArgs representation (concise).
        log(testArgs.toString());

        String methodName = ((Method) testArgs[0]).getName();
        ITestResult result = ((ITestResult) testArgs[1]);
        log(String.format("Test '%s' result: '%s'", methodName, result.toString()));

        // Extract UDID and any other bookkeeping values (systemPort example at index 3).
        String udid = (String) testArgs[2];
        Integer systemPort = (Integer) testArgs[3];

        // Retrieve the driver created in @BeforeMethod for this UDID.
        AppiumDriver driver = drivers.get(udid);

        try {
            if (null != driver) {
                // Quit the driver to end the session and free device resources.
                driver.quit();
                // Optionally remove from map to avoid memory retention for long-running suites.
                drivers.remove(udid);
            }

            // Example placeholder: log visual validation results or other per-device artifacts.
            log(String.format("Visual Validation Results for - %s:%s", udid, systemPort));
        } catch (Exception e) {
            // Log exceptions concisely for troubleshooting.
            log("Exception - " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Any additional cleanup could go here (files, uploads, etc.).
        }
    }

    /*
     The actual test method executed for each DataProvider row.
     Signature: (Method method, ITestResult testResult, String udid, int num1, int num2)
     - 'method' and 'testResult' are common TestNG parameters that provide metadata/status.
     - 'udid' identifies which device to use for this invocation.
     - 'num1' and 'num2' are the calculator digits to tap and then perform an add operation.
     The test uses drivers.get(udid) to fetch the correct AppiumDriver instance created in @BeforeMethod.
    */
    @Test(dataProvider = "device-provider", threadPoolSize = 2)
    public void runTest(Method method, ITestResult testResult, String udid, int num1, int num2) {
        log(String.format("Running test on %s, method=%s", udid, method.getName()));
        log(String.format("drivers.size()=%d", drivers.size()));

        // Get the AppiumDriver associated with this UDID.
        AppiumDriver driver = drivers.get(udid);
        try {
            // Example interaction with a simple calculator app:
            // Tap the first digit button (resource-id assumed to be digit_<n>)
            // Example: if num1 == 2, id will be "digit_2"
            driver.findElement(By.id("digit_" + num1))
                    .click();

            // Tap the add operator button. Common example id: "op_add"
            driver.findElement(By.id("op_add"))
                    .click();

            // Tap the second digit button
            driver.findElement(By.id("digit_" + num2))
                    .click();

            // Optionally tap equals button (e.g., "eq") and assert result — omitted here for brevity.
            // driver.findElement(By.id("op_eq")).click();
            // String resultText = driver.findElement(By.id("result")).getText();
            // assertEquals(resultText, String.valueOf(num1 + num2));

        } catch (Exception e) {
            // Log the exception; in a real test rethrow or fail the test to surface the error.
            log(e.toString());
        } finally {
            // Defensive cleanup: ensure session is ended if something went wrong and driver still exists.
            if (null != driver) {
                driver.quit();
                drivers.remove(udid);
            }
        }
    }

    // Simple helper for timestamped logging to stdout.
    private void log(String message) {
        System.out.println(" ### " + new Date() + " ### " + message);
    }

    /*
     Factory method to create an AppiumDriver for a specific UDID.
     - Uses UiAutomator2Options (Appium 2.x recommended options)
     - Configures platformName, automation engine, UDID, app path and reset behavior
     - Returns a new AppiumDriver connected to the given appiumServerUrl
     Example app capability points to a local relative path inside the test resources.
    */
    private AppiumDriver createAppiumDriver(URL appiumServerUrl, String udid) {
        // Use typed options for Appium 2.x
        UiAutomator2Options capabilities = new UiAutomator2Options();

        // Specify the automation engine to use (UiAutomator2 for Android).
        capabilities.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");

        // Friendly device name (used mainly for logging/identification); the UDID is the authoritative device selector.
        capabilities.setCapability(MobileCapabilityType.DEVICE_NAME, "Android Emulator");

        // Platform details: tells Appium we are targeting Android and which OS version (optional).
        capabilities.setCapability(MobileCapabilityType.PLATFORM_NAME, "Android");
        capabilities.setCapability(MobileCapabilityType.PLATFORM_VERSION, "11");

        // The UDID is required to target a specific emulator or physical device.
        capabilities.setCapability(MobileCapabilityType.UDID, udid);

        // Path to the APK under test (relative path example). Appium will install this app on the device.
        capabilities.setCapability("app", "src/test/resources/sampleApps/AndroidCalculator.apk");

        // Reset behavior:
        // NO_RESET=false => do not keep app state (start fresh)
        // FULL_RESET=false => do not uninstall app after run
        capabilities.setCapability(MobileCapabilityType.NO_RESET, false);
        capabilities.setCapability(MobileCapabilityType.FULL_RESET, false);

        // Create and return a new AppiumDriver instance pointed at the server URL.
        return new AppiumDriver(appiumServerUrl, capabilities);
    }
}
