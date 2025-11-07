// language: java
package com.eot.sample;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

public class Hooks {
    private static AppiumDriverLocalService localAppiumServer;
    private static String APPIUM_SERVER_URL = "http://localhost:4723/";

    public static void startAppiumServer() {
        System.out.println(String.format("Start local Appium server"));
        try {
            AppiumServiceBuilder serviceBuilder = new AppiumServiceBuilder();
            // Use any port, in case the default 4723 is already taken (maybe by another Appium server)
            serviceBuilder.usingAnyFreePort();

            File appiumMain = new File("./node_modules/appium/build/lib/main.js");
            if (appiumMain.exists()) {
                serviceBuilder.withAppiumJS(appiumMain);
            } else {
                System.out.println("Appium main.js not found at " + appiumMain.getAbsolutePath() +
                        " — attempting to start Appium without explicit JS (may require global appium).");
            }

            serviceBuilder.withLogFile(new File("./target/appium_logs.txt"));
            serviceBuilder.withArgument(GeneralServerFlag.ALLOW_INSECURE, "adb_shell");
            serviceBuilder.withArgument(GeneralServerFlag.RELAXED_SECURITY);

            // Appium 2.x / 3.x
            localAppiumServer = AppiumDriverLocalService.buildService(serviceBuilder);
            localAppiumServer.start();

            if (localAppiumServer != null && localAppiumServer.isRunning()) {
                APPIUM_SERVER_URL = localAppiumServer.getUrl().toString();
                System.out.println(String.format("Appium server started on url: '%s'",
                        APPIUM_SERVER_URL));
            } else {
                System.out.println("Appium service did not start or stopped immediately.");
            }
        } catch (Exception e) {
            System.out.println("Failed to start local Appium server: " + e.getMessage());
            localAppiumServer = null;
        }
    }

    public static void stopAppiumServer() {
        if (null != localAppiumServer) {
            System.out.println(String.format("Stopping the local Appium server running on: '%s'",
                    localAppiumServer.getUrl()
                            .toString()));
            localAppiumServer.stop();
            System.out.println("Is Appium server running? " + localAppiumServer.isRunning());
            localAppiumServer = null;
        } else {
            System.out.println("No local Appium server instance to stop.");
        }
    }

    public static URL getAppiumServerUrl() {
        if (localAppiumServer == null || !localAppiumServer.isRunning()) {
            System.out.println("Appium local server is not running. Using fallback URL: " + APPIUM_SERVER_URL);
            try {
                return new URL(APPIUM_SERVER_URL);
            } catch (MalformedURLException e) {
                throw new IllegalStateException("Invalid APPIUM_SERVER_URL: " + APPIUM_SERVER_URL, e);
            }
        }
        System.out.println("Appium server url: " + localAppiumServer.getUrl());
        return localAppiumServer.getUrl();
    }
}