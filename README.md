# Vortex Browser — Glass Lagoon starter

A Kotlin Android WebView browser starter with a custom glass/lagoon-inspired interface and a small browser-only ad-domain deny-list.

## Open in Android Studio
1. Install Android Studio with Android SDK Platform 35 and a JDK 17 runtime.
2. Extract this ZIP.
3. In Android Studio choose **Open** and select the `VortexBrowser` folder.
4. Allow Gradle sync to finish.
5. Connect an Android phone with USB debugging enabled, or create an emulator.
6. Press **Run**.

## Build an APK
In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
The debug APK is normally created under `app/build/outputs/apk/debug/`.

## Important limitations
- This is a phone browser starter, not an Android Auto browser. Android Auto does not permit unrestricted web browsing while driving, and this project does not attempt to bypass those rules.
- The ad filter is a small starter domain list, not a comprehensive ad blocker. A production filter needs regularly updated filter lists, rule parsing, exceptions, and careful testing.
- Some websites may not work perfectly in WebView. Third-party cookies are disabled by default and can affect some sign-in flows.
- The browser deliberately allows only HTTP/HTTPS page navigation and disables pop-up windows.
- Do not use the browser while driving. Configure and use it only when safely parked.
