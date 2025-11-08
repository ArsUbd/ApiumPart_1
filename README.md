# AppiumJavaSample
Sample project for running tests using Java/TestNG/Appium 

## Setting up your machine
### Prerequisites before running the script for Appium setup 
* Set `JAVA_HOME` as an environment variable

* Set `ANDROID_HOME` as an environment variable - pointing to the directory where Android SDK should be setup

* Execute the following scripts to setup your Mac [setupAndroidSDK.sh](setupAndroidSDK.sh) or Ubuntu [setup_linux.sh](setup_linux.sh) machine automatically 
> The above script will install all dependencies required for implementing / running tests on Android devices. To do the setup for iOS devices, run `appium-doctor` and see the list of dependencies that are missing, and install the same.

> You may be prompted for password or confirmations along the way 

## Running the tests
### Prerequisites:
* Start appium server manually (and update the url/port if not using the default)
* Have devices connected / emulators started. Accordingly, update the (.*Test.java) test file with the relevant information about the devices
* The device should have the Calculator app

### Tests
This project includes the following tests implemented for Android & iOS devices:

#### Android
* [AppiumNativeAndroidMessagesTest.java](src/test/java/com/eot/sample/android/AppiumNativeAndroidMessagesTest.java) - run an Appium test against the Messages app
* [AppiumNativeAndroidParallelCalcTest.java](src/test/java/com/eot/sample/android/AppiumNativeAndroidParallelCalcTest.java) - run 2 Appium tests, in parallel, using testng
* [AppiumWebAndroidHelloWorldTest.java](src/test/java/com/eot/sample/android/AppiumWebAndroidHelloWorldTest.java) - runs an appium test against a Chrome browser (mobile-web) in the connected device

#### iOS
* [AppiumNativeiOSHelloWorldTest.java](src/test/java/com/eot/sample/ios/AppiumNativeiOSHelloWorldTest.java) - run an Appium test against the Messages app
* [AppiumWebiOSHelloWorldTest.java](src/test/java/com/eot/sample/ios/AppiumWebiOSHelloWorldTest.java) - run 2 Appium tests, in parallel, using testng

# AppiumJavaSample

Comprehensive sample project for running mobile tests using Java, TestNG and Appium. This repository contains example native and web tests for Android (and skeletons for iOS), utilities to manage drivers and processes, and helpers to start/stop a local Appium server.

---

## Table of contents

- [Project Overview](#project-overview)
- [Repository structure](#repository-structure)
- [Prerequisites](#prerequisites)
    - [Windows-specific notes](#windows-specific-notes)
- [Setup — step by step](#setup--step-by-step)
    - [1\. Install required software](#1-install-required-software)
    - [2\. Configure environment variables](#2-configure-environment-variables)
    - [3\. Install Appium (local or global)](#3-install-appium-local-or-global)
    - [4\. Prepare Android SDK and device/emulator](#4-prepare-android-sdk-and-deviceemulator)
    - [5\. Build the project](#5-build-the-project)
- [Run tests](#run-tests)
    - [Start Appium server manually](#start-appium-server-manually)
    - [Start Appium programmatically (using `Hooks`)](#start-appium-programmatically-using-hooks)
    - [Run tests from command line (Maven)](#run-tests-from-command-line-maven)
    - [Run a single test class](#run-a-single-test-class)
    - [Run from IntelliJ IDEA](#run-from-intellij-idea)
- [Key classes and what they do](#key-classes-and-what-they-do)
- [Examples](#examples)
- [Troubleshooting and tips](#troubleshooting-and-tips)
- [Notes and best practices](#notes-and-best-practices)

---

## Project overview

`AppiumJavaSample` demonstrates how to run Appium tests written in Java and TestNG. It includes:

- Example native Android tests that interact with apps (e.g., calculator/messages).
- Utilities to start/stop a local Appium server programmatically.
- Helpers to run shell commands, query connected devices, and set up browser drivers.
- A minimal test framework using TestNG and Appium Java client.

The project is intended as a learning and starting point — adapt locators, app paths and device configuration to your environment.

---

## Repository structure

Important files and folders (high level):

- `pom.xml` — Maven build file and test dependencies.
- `src/test/java/com/eot/sample/android/` — Android test classes, e.g.:
    - `AppiumNativeAndroidMessagesTest.java` — example native flow (calculator/messages).
    - `AppiumNativeAndroidParallelCalcTest.java` — example parallel TestNG test.
    - `AppiumWebAndroidHelloWorldTest.java` — mobile-web (Chrome) example.
- `src/test/java/com/eot/sample/`:
    - `Hooks.java` — helpers to start/stop Appium server and to provide server URL.
- `src/test/java/com/eot/utils/`:
    - `CommandPrompt.java` — run shell commands / read output.
    - `DriverUtils.java` — detect devices, resolve browser driver binaries via WebDriverManager.
    - `Wait.java` — test-friendly sleep helper.
- `src/test/resources/sampleApps/` — example APKs (expect `AndroidCalculator.apk` or adjust path).
- `README.md` — this file.

---

## Prerequisites

General:

- Java JDK 11 or later (set `JAVA_HOME`).
- Maven (to build and run tests).
- Node.js and npm (for Appium if installed locally).
- Appium (either installed globally via npm or as a project dependency).
- Android SDK (platform-tools, build-tools and target platform).
- Connected Android device(s) or running emulator(s).
- `adb` (comes with Android SDK platform-tools) accessible in `PATH`.

Windows-specific notes:

- Use Windows Command Prompt or PowerShell. Some helper scripts in the repo assume a Unix-like shell; on Windows you may need to adapt commands or run Git Bash.
- Example Windows environment variable values:
    - `setx JAVA_HOME "C:\Program Files\Java\jdk-11.0.x"`
    - `setx ANDROID_HOME "C:\Users\YourUser\AppData\Local\Android\Sdk"`
    - Add `%ANDROID_HOME%\platform-tools` to your `PATH`.

---

## Setup — step by step

1. Install required software (JDK, Maven, Node):
    - Install JDK 11+ and set `JAVA_HOME`.
    - Install Maven and ensure `mvn` is on `PATH`.
    - Install Node.js and npm (if using Appium from npm).

2. Configure environment variables (Windows example):
    - Open an elevated Command Prompt or System Environment dialog and set:
        - `JAVA_HOME` -> JDK installation folder
        - `ANDROID_HOME` -> Android SDK root (or `ANDROID_SDK_ROOT`)
        - Append `%ANDROID_HOME%\platform-tools` to `PATH` (to make `adb` available)
    - Verify:
        - `java -version`
        - `mvn -v`
        - `adb devices`

3. Install Appium:
    - Global: `npm install -g appium`
    - Or project-local: add Appium as a dev dependency and run `npm install` in project root (if `package.json` present). `Hooks` will try `./node_modules/appium/build/lib/main.js` first.

4. Prepare Android SDK and emulator/device:
    - Use Android Studio SDK Manager or `sdkmanager` CLI to install:
        - `platform-tools`
        - a platform API matching your device/emulator
    - Create or start an emulator (or connect a physical device). Verify with `adb devices`.

5. Build the project:
    - From project root run:
        - `mvn clean test` (this runs tests; see Run tests section for options)
    - Or in IntelliJ import as Maven project.

---

## Run tests

Start with the Appium server and ensure devices/emulators are available.

Start Appium server manually:
- Example (global Appium):
    - `appium` (will by default bind to 0.0.0.0:4723)
- If port 4723 is occupied, specify `--port`:
    - `appium --port 4725`

Start Appium programmatically (using `Hooks`):
- The test `@BeforeSuite` calls `startAppiumServer()` from `Hooks`.
- `Hooks.startAppiumServer()` attempts to use `./node_modules/appium/build/lib/main.js` if available, else uses global Appium binary.
- If you prefer manual control, comment out or skip `startAppiumServer()` in test setup.

Run via Maven:
- Run whole test suite:
    - `mvn clean test`
- Run a single test class:
    - `mvn -Dtest=AppiumNativeAndroidMessagesTest test`
    - Or use TestNG XMLs if configured.

Run from IntelliJ IDEA:
- Open the project, let IntelliJ index dependencies.
- Right-click on a test class or method and choose Run.
- For parallel runs, use TestNG run configurations and provide `testng.xml` if present.

Notes on device configuration in tests:
- Several tests use example UDIDs like `emulator-5554`. Update device UDIDs in test classes (or pass via system properties) to target the correct device.
- APK path resolved in `createAppiumDriver(...)` points to:
    - `./src/test/resources/sampleApps/AndroidCalculator.apk`
    - Ensure the file exists or change the path in tests.

---

## Key classes and what they do

- `Hooks.java`
    - Controls starting/stopping a local Appium server (`startAppiumServer()` / `stopAppiumServer()`).
    - `getAppiumServerUrl()` returns the active Appium URL.

- `AppiumNativeAndroidMessagesTest.java` (and other tests)
    - TestNG tests demonstrating basic native app interactions with Appium.
    - Create `AppiumDriver`, interact with UI elements, handle common onboarding dialogs.

- `CommandPrompt.java`
    - Helper to run shell commands and return stdout; used by `DriverUtils` for `adb` commands.

- `DriverUtils.java`
    - Detects connected `adb` devices, extracts browser versions, and uses WebDriverManager to install browser drivers (chromedriver, geckodriver, etc).

- `Wait.java`
    - Simple utility to sleep the current thread for a specified number of seconds.

---

## Examples

Example: Run the calculator/messages test (CLI):
1. Start Appium (if not using `Hooks` start):
    - `appium`
2. Ensure an emulator or device is connected and the required APK is present at:
    - `src/test/resources/sampleApps/AndroidCalculator.apk`
3. Run the single test:
    - `mvn -Dtest=AppiumNativeAndroidMessagesTest test`

Example: Run a test from IntelliJ:
1. Open `src/test/java/com/eot/sample/android/AppiumNativeAndroidMessagesTest.java`
2. Edit UDID or device name if required.
3. Right-click the test method or class -> `Run`.

---

## Troubleshooting and tips

- adb not found: add `%ANDROID_HOME%\platform-tools` to `PATH`.
- Appium fails to start: check logs in `./target/appium_logs.txt` (if using `Hooks`) or console output of Appium.
- Port already in use: start Appium on a different port, or let `Hooks` use any free port. If you start Appium externally on a non-default port, update `getAppiumServerUrl()` usage or pass server URL via environment/system property.
- APK path issues: verify `src/test/resources/sampleApps/AndroidCalculator.apk` exists. Adjust `createAppiumDriver` if you keep the APK elsewhere.
- Locator mismatches: resource IDs differ across Android variants. Inspect the app (UIAutomatorViewer or Appium inspector) and update `By.id(...)` locators accordingly.
- ChromeDriver mismatch for mobile-web: `DriverUtils` helps pick the appropriate chromedriver via WebDriverManager, but ensure the device Chrome version is detectable and that `adb` is accessible.

---

## Notes and best practices

- Prefer explicit waits (WebDriverWait) over thread sleeps in production-quality tests.
- Keep device-specific configuration (UDID, platform version) externalized (system properties, environment variables, or a config file).
- For CI, install Appium in the CI agent and ensure Android SDK and emulators are available. `Hooks` can simplify starting Appium via local npm installation.
- Clean up sessions: tests call `driver.quit()` in `@AfterMethod` to release devices; ensure tests are robust to failures and always perform cleanup.

---

This `README.md` aims to be a single-source onboarding and runbook for the project. Adjust paths and device identifiers to match your local environment before running tests.
