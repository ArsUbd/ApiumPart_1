// java
// language: java
package com.eot.sample;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

/*
 Hooks.java
 Central helper to start/stop a local Appium server and provide its URL to tests.
 Detailed inline comments added to explain each step and common examples.
*/
public class Hooks {
    // Holder for the local Appium service instance created by AppiumDriverLocalService.
    // Will be initialized when startAppiumServer() successfully starts a local server.
    private static AppiumDriverLocalService localAppiumServer;

    // Fallback URL string used when a local Appium server isn't running.
    // Default points to localhost on port 4723 (common Appium default).
    private static String APPIUM_SERVER_URL = "http://localhost:4723/";

    /*
     startAppiumServer()
     Responsible for creating and starting a local Appium server instance using AppiumServiceBuilder.
     - Uses any free port by default to avoid conflicts if another Appium server is already running.
     - Attempts to point to a local project Appium main.js when Appium is installed as an npm dependency:
       ./node_modules/appium/build/lib/main.js
       This is useful when tests are run in CI or on developer machines where Appium is installed per-project.
     - Adds simple server flags (insecure features and relaxed security) to allow adb_shell usage and broader behavior.
     - Stores the resulting AppiumDriverLocalService in localAppiumServer and updates APPIUM_SERVER_URL on success.
    */
    public static void startAppiumServer() {
        System.out.println(String.format("Start local Appium server"));
        try {
            // Create a builder for the Appium service which lets us configure CLI arguments, log file, etc.
            AppiumServiceBuilder serviceBuilder = new AppiumServiceBuilder();

            // Use any available free port. Example: if 4723 is taken, builder will bind to another free port.
            // This avoids errors when multiple test runs or other Appium instances are present.
            serviceBuilder.usingAnyFreePort();

            // Try to locate a project-local Appium entry point (main.js).
            // Example path when Appium installed via npm inside the repo:
            // ./node_modules/appium/build/lib/main.js
            File appiumMain = new File("./node_modules/appium/build/lib/main.js");

            // If the local main.js exists, instruct the builder to use it so we run the local Appium version.
            if (appiumMain.exists()) {
                serviceBuilder.withAppiumJS(appiumMain);
            } else {
                // If not found, print an informative message.
                // In that case AppiumDriverLocalService will attempt to start Appium using system/global installation.
                System.out.println("Appium main.js not found at " + appiumMain.getAbsolutePath() +
                        " — attempting to start Appium without explicit JS (may require global appium).");
            }

            // Configure where Appium server logs will be written.
            // Example: ./target/appium_logs.txt (useful for debugging CI runs).
            serviceBuilder.withLogFile(new File("./target/appium_logs.txt"));

            // Add an insecure flag to allow certain adb_shell commands (example use-case).
            // GeneralServerFlag.ALLOW_INSECURE takes a string indicating which insecure features to enable.
            serviceBuilder.withArgument(GeneralServerFlag.ALLOW_INSECURE, "adb_shell");

            // Relaxed security flag allows additional Appium features that may be blocked by default.
            serviceBuilder.withArgument(GeneralServerFlag.RELAXED_SECURITY);

            // Build the AppiumDriverLocalService from the configured builder.
            // This prepares the server but does not yet start the external process.
            localAppiumServer = AppiumDriverLocalService.buildService(serviceBuilder);

            // Start the Appium server process.
            // This will spawn Appium (using configured main.js or global binary) and bind to the selected port.
            // Example runtime behaviour:
            //  - If using a project-local Appium, Node will run the specified main.js
            //  - The created AppiumDriverLocalService exposes getUrl() to query the bound address/port
            localAppiumServer.start();

            // After start(), verify the server is running before proceeding.
            // isRunning() returns true when the process is up and responding.
            if (localAppiumServer != null && localAppiumServer.isRunning()) {
                // Update the fallback APPIUM_SERVER_URL to the actual URL used by the running server.
                // Example value: http://127.0.0.1:4725/ (the port may differ due to usingAnyFreePort()).
                APPIUM_SERVER_URL = localAppiumServer.getUrl().toString();
                System.out.println(String.format("Appium server started on url: '%s'",
                        APPIUM_SERVER_URL));
            } else {
                // If the service did not start successfully, print a concise diagnostic message.
                System.out.println("Appium service did not start or stopped immediately.");
            }
        } catch (Exception e) {
            // If any exception occurs while building or starting the service, catch it and print the message.
            // Common causes: missing Node/Appium runtime, port binding issues, permission problems.
            System.out.println("Failed to start local Appium server: " + e.getMessage());
            // Ensure the localAppiumServer reference does not point to a half-initialized instance.
            localAppiumServer = null;
        }
    }

    /*
     stopAppiumServer()
     Stops the local Appium server if it was started by startAppiumServer().
     - Calls stop() on the AppiumDriverLocalService which attempts to terminate the external process.
     - Clears the localAppiumServer reference after stopping.
     - Prints simple status messages for diagnostics.
    */
    public static void stopAppiumServer() {
        if (null != localAppiumServer) {
            System.out.println(String.format("Stopping the local Appium server running on: '%s'",
                    localAppiumServer.getUrl()
                            .toString()));
            // Attempt to stop the server process gracefully.
            localAppiumServer.stop();

            // Report whether the service is still running (should be false after successful stop()).
            System.out.println("Is Appium server running? " + localAppiumServer.isRunning());

            // Clear the reference to allow GC and to indicate there's no active local server.
            localAppiumServer = null;
        } else {
            // Nothing to stop — helpful message for clarity when stop is called without a prior start.
            System.out.println("No local Appium server instance to stop.");
        }
    }

    /*
     getAppiumServerUrl()
     Returns a java.net.URL that tests can use to connect to the Appium server.
     Behavior:
      - If a localAppiumServer was started and is running, return its URL.
      - Otherwise return a URL constructed from APPIUM_SERVER_URL (fallback string).
    */
    public static URL getAppiumServerUrl() {
        // If local server is not running, fall back to the APPIUM_SERVER_URL string.
        if (localAppiumServer == null || !localAppiumServer.isRunning()) {
            System.out.println("Appium local server is not running. Using fallback URL: " + APPIUM_SERVER_URL);
            try {
                // Convert the fallback string to a URL. If the string is invalid, throw an IllegalStateException.
                return new URL(APPIUM_SERVER_URL);
            } catch (MalformedURLException e) {
                // This is a fatal misconfiguration — bubble up a clear error.
                throw new IllegalStateException("Invalid APPIUM_SERVER_URL: " + APPIUM_SERVER_URL, e);
            }
        }
        // If the local server is running, log and return its actual URL (including dynamic port).
        System.out.println("Appium server url: " + localAppiumServer.getUrl());
        return localAppiumServer.getUrl();
    }
}
