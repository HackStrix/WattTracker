# WattTracker

WattTracker is an open-source Android application designed to provide accurate, unthrottled battery charging statistics. Unlike many commercial applications that estimate charging speeds or stop monitoring when the screen turns off, WattTracker utilizes a Foreground Service to continuously poll your device's battery hardware. This allows you to log the true maximum wattage and charging curve of high-speed chargers (such as USB-PD PPS chargers) while the screen is completely off.

## Features

* **Continuous Background Monitoring:** Uses a persistent Foreground Service to log data even when the device is asleep.
* **Accurate Wattage Calculation:** Polls instantaneous current and voltage directly from the hardware sensors. Includes dynamic scaling to accommodate OEM-specific sensor reporting (such as Samsung devices reporting in milliamperes instead of microamperes).
* **Session Logging:** Organizes your charging tests into discrete sessions stored locally using a Room Database.
* **Graph Visualization:** Built with Jetpack Compose, the dashboard plots a real-time line graph of your charging curve alongside maximum, minimum, and average wattage statistics.

## Prerequisites

To build and run this project, you will need:
* A physical Android device running Android 8.0 (API level 26) or higher. (Emulators will not provide realistic charging data).
* A USB cable to connect your device to your computer.
* USB Debugging enabled in your device's Developer Options.

## Build and Deploy Instructions

### Option 1: Using Android Studio (Recommended)

This is the most straightforward method, as Android Studio automatically handles the Android SDK paths and Gradle dependencies.

1. Download and install **Android Studio**.
2. Launch Android Studio, click **Open**, and select the root directory of this repository.
3. Allow the IDE a moment to sync the Gradle project and download dependencies.
4. Plug your Android device into your computer. If prompted on the device screen, allow USB debugging.
5. Select your device from the target dropdown menu in the top toolbar.
6. Click the green **Run** button (Shift + F10) to compile and install the application directly to your device.

### Option 2: Using the Command Line (macOS/Linux)

If you prefer to build from the terminal without a full IDE, you can use the included Gradle Wrapper. 

**Dependencies:**
* Java Development Kit (JDK) 17.
* Android Command Line Tools (SDK).

**Steps:**

1. Ensure the `ANDROID_HOME` environment variable is set and points to your Android SDK installation directory. Alternatively, you can create a `local.properties` file in the root of the project with the following line:
   ```
   sdk.dir=/path/to/your/android/sdk
   ```
2. Ensure your active Java version is set to Java 17. On macOS/Linux, you can export it in your current terminal session:
   ```bash
   export JAVA_HOME=/path/to/your/java17
   ```
   *(For Homebrew users on macOS: `export JAVA_HOME=/opt/homebrew/opt/openjdk@17`)*
3. Connect your Android device via USB and ensure it is authorized for debugging.
4. From the root directory of the project, execute the Gradle wrapper to build and install the debug APK:
   ```bash
   ./gradlew installDebug
   ```

## Usage

1. Open the **Battery Monitor** app on your device.
2. Grant the requested Notification Permission (required by modern Android versions to keep the background service alive).
3. Tap **Start Session**.
4. Plug in your charger, turn off the screen, and let the device charge.
5. Return to the app later to view the recorded data and the generated charging graph.

## License

This project is licensed under the MIT License - see the LICENSE file for details.
