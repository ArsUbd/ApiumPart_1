// java
package com.eot.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.lang3.ArrayUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

/*
 Detailed inline comments added to explain each step of this helper class.
 Purpose:
  - Detect connected Android devices via ADB
  - Query installed browser package versions on a device
  - Configure the appropriate WebDriver binary using WebDriverManager
 Notes / examples:
  - adb devices output example:
      List of devices attached
      emulator-5554	device
  - dumpsys package com.android.chrome | grep versionName may return lines like:
      versionName=96.0.4664.45
  - This class assumes adb is available on PATH and that the host is Unix-like for `grep`.
    On Windows adapt the shell command or remove `| grep` and parse locally.
*/

public class DriverUtils {

    /*
     setPathForChromeDriverFromMachine
     - Uses WebDriverManager to download or locate a chromedriver binary appropriate for the current JVM OS.
     - Sets the system property "webdriver.chrome.driver" so other libraries (Selenium/Appium) can locate it.
     - Returns the absolute path to the chromedriver binary for visibility/logging.
     Example usage:
       String path = DriverUtils.setPathForChromeDriverFromMachine();
    */
    public static String setPathForChromeDriverFromMachine() {
        // Ensure WebDriverManager resolves and downloads a matching chromedriver
        WebDriverManager.chromedriver()
                .setup();
        // Get the resolved path to the downloaded chromedriver binary
        String chromeDriverPath = WebDriverManager.chromedriver()
                .getDownloadedDriverPath();
        System.out.println("ChromeDriver path: " + chromeDriverPath);

        // Set system property consumed by Selenium/Appium clients
        System.setProperty("webdriver.chrome.driver",
                chromeDriverPath);
        return chromeDriverPath;
    }

    /*
     setDriverForConnectedDevice
     - Given a browser name (chrome, firefox, safari, edge) this method:
         1) queries connected devices and browser versions (via getBrowserVersionsFor)
         2) selects the highest major version available among devices
         3) instructs WebDriverManager to resolve the matching driver binary for that major version
     - Throws RuntimeException if no devices are connected.
     Example: setDriverForConnectedDevice("chrome") will call chromedriver().browserVersion("96").setup()
    */
    private static void setDriverForConnectedDevice(String browserName) {
        int[] versionNamesArr = getBrowserVersionsFor(browserName);
        if (versionNamesArr.length > 0) {
            // Pick the highest major version among detected devices
            int highestBrowserVersion = Arrays.stream(versionNamesArr)
                    .max()
                    .getAsInt();
            String message = "Setting up ChromeDriver for Chrome version " + highestBrowserVersion + " on device";
            System.out.println(message);

            // Use WebDriverManager to resolve the specific driver binary for the major browser version.
            // Each branch uses the appropriate WebDriverManager API for the vendor.
            switch (browserName) {
                case "chrome":
                    WebDriverManager.chromedriver()
                            .browserVersion(String.valueOf(highestBrowserVersion))
                            .setup();
                    break;
                case "firefox":
                    WebDriverManager.firefoxdriver()
                            .browserVersion(String.valueOf(highestBrowserVersion))
                            .setup();
                    break;
                case "safari":
                    WebDriverManager.safaridriver()
                            .browserVersion(String.valueOf(highestBrowserVersion))
                            .setup();
                    break;
                case "edge":
                    WebDriverManager.edgedriver()
                            .browserVersion(String.valueOf(highestBrowserVersion))
                            .setup();
                    break;
                default:
                    // Defensive: if an unsupported browser string is passed, fail fast.
                    throw new RuntimeException("Unsupported browserName: " + browserName);
            }
        } else {
            // No devices detected or no browser found on devices
            throw new RuntimeException("No devices connected");
        }
    }

    // Convenience wrappers for specific browsers to improve readability at call sites.
    public static void setChromeDriverForConnectedDevice() {
        setDriverForConnectedDevice("chrome");
    }

    public static void setFirefoxDriverForConnectedDevice() {
        setDriverForConnectedDevice("firefox");
    }

    public static void setSafariDriverForConnectedDevice() {
        setDriverForConnectedDevice("safari");
    }

    public static void setEdgeDriverForConnectedDevice() {
        setDriverForConnectedDevice("edge");
    }

    /*
     getBrowserVersionsFor
     - Queries connected devices (via getConnectedDeviceUdids)
     - For the first device in the list it runs an adb shell dumpsys command to get package version information
     - Parses output lines that contain "versionName=" and extracts the major version (before the first dot)
     - Returns an int[] containing the parsed major versions (empty array if none found)
     Important details:
      - The method currently queries only the first device (deviceUdids.get(0)).
        If multiple devices need to be supported iterate over all device UDIDs.
      - The parsing assumes output lines like "versionName=96.0.4664.45" and extracts "96".
    */
    private static int[] getBrowserVersionsFor(final String browserName) {
        ArrayList<String> deviceUdids = getConnectedDeviceUdids();
        CommandPrompt cmd = new CommandPrompt();
        String resultStdOut = null;

        // Query the browser package version on the first device detected.
        // Example command executed:
        // adb -s emulator-5554 shell dumpsys package com.android.chrome | grep versionName
        resultStdOut = getBrowserVersionsOnDevice(cmd,
                browserName,
                deviceUdids.get(0));
        int[] versionNamesArr = {};
        if (resultStdOut != null && resultStdOut.contains("versionName=")) {
            // Split the output into lines and parse each "versionName=" occurrence
            String[] foundVersions = resultStdOut.split("\n");
            for (String foundVersion : foundVersions) {
                // Defensive: guard against empty lines
                if (foundVersion.trim().isEmpty()) {
                    continue;
                }
                // Example foundVersion: "versionName=96.0.4664.45"
                // Extract the text after '=' and before the first '.' to get the major version ("96")
                String version = foundVersion.split("=")[1].split("\\.")[0];
                String format = String.format("Found " + browserName + " version - '%s' on device", version);
                System.out.println(format);

                // Add parsed major version to the int array using Apache Commons ArrayUtils
                versionNamesArr = ArrayUtils.add(versionNamesArr,
                        Integer.parseInt(version));
            }
        } else {
            System.out.println(String.format(browserName + " not found on device"));
        }
        return versionNamesArr;
    }

    /*
     getConnectedDeviceUdids
     - Runs `adb devices` and parses the output to build a list of connected device UDIDs.
     - Returns an ArrayList of UDID strings.
     Behavior and parsing notes:
      - Example adb devices output:
            List of devices attached
            emulator-5554	device
            emulator-5556	device
      - The method skips the first header line and parses subsequent lines splitting on whitespace or tabs.
      - Throws RuntimeException when no devices are found or if adb invocation fails.
    */
    private static ArrayList<String> getConnectedDeviceUdids() {
        ArrayList<String> udids = new ArrayList<>();
        CommandPrompt cmd = new CommandPrompt();
        String resultStdOut = null;
        try {
            // runCommandThruProcess executes the shell command and returns stdout as a String
            resultStdOut = cmd.runCommandThruProcess("adb devices");
            // Split output into lines
            String[] devices = resultStdOut.split("\n");
            // Start from index 1 to skip the header line "List of devices attached"
            for (int cnt = 1; cnt < devices.length; cnt++) {
                // Defensive: skip empty lines
                if (devices[cnt].trim().isEmpty()) {
                    continue;
                }
                // The line typically looks like: "emulator-5554\tdevice"
                // Split by whitespace or tab and take the first token as the UDID
                udids.add(resultStdOut.split("\n")[cnt].split("[ /\\t]")[0]);
            }
        } catch (IOException e) {
            // Print stack trace for debugging and rethrow as runtime exception to abort test setup
            e.printStackTrace();
            throw new RuntimeException("Error getting list of devices" + e.getMessage());
        }
        if (udids.size() == 0) {
            // No devices connected — surface as runtime exception to be handled by caller/test infra
            throw new RuntimeException("No devices connected");
        }
        return udids;
    }

    /*
     getBrowserVersionsOnDevice
     - Executes an adb shell command on a specific device UDID to retrieve package details for the browser.
     - Uses the provided CommandPrompt helper to run the command through a shell and capture stdout.
     - Returns the raw stdout; callers must parse lines containing "versionName=".
     Example command executed:
       adb -s emulator-5554 shell dumpsys package com.android.chrome | grep versionName
     Note:
       - The `| grep versionName` part relies on shell piping and grep being available on the device host.
       - On Windows, the shell quoting and grep may not be available; adjust to run without grep and parse locally.
    */
    private static String getBrowserVersionsOnDevice(CommandPrompt cmd, final String browserName, String deviceUdid) {
        String resultStdOut;
        try {
            resultStdOut = cmd.runCommandThruProcess("adb -s " + deviceUdid + " shell dumpsys package com.android." + browserName + " | grep versionName");
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Error getting " + browserName + " version from device - " + e.getMessage());
        }
        return resultStdOut;
    }

    /*
     setPathForFirefoxDriverFromMachine
     - Same concept as setPathForChromeDriverFromMachine but for geckodriver (Firefox).
     - Uses WebDriverManager.firefoxdriver() to resolve and download an appropriate binary.
     - Sets system property "webdriver.firefox.driver".
    */
    public static String setPathForFirefoxDriverFromMachine() {
        WebDriverManager.firefoxdriver()
                .setup();
        String firefoxDriverPath = WebDriverManager.firefoxdriver()
                .getDownloadedDriverPath();
        System.out.println("FirefoxDriver path: " + firefoxDriverPath);
        System.setProperty("webdriver.firefox.driver",
                firefoxDriverPath);
        return firefoxDriverPath;
    }
}
