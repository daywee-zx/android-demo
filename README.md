# Demo Android App

## Requirements

- Android Studio
- Android SDK
- Android Emulator or a physical Android device

## How to run

1. Clone this repository:
   ```bash
   git clone https://github.com/daywee-zx/android-demo.git
   ```
2. Open Android Studio.
3. Select **File → Open** and choose the cloned project folder.
4. Wait for Gradle Sync to finish.
5. Start an Android Emulator or connect a physical Android device.
6. Click the **Run** button (▶) in Android Studio.

The application will be built and launched on the selected device.

## Notes

- The application requires an internet connection to fetch posts from JSONPlaceholder.
- The app sends 100 GET requests and limits concurrent requests to 10.
