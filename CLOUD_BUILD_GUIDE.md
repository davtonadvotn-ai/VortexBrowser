# Build Vortex Browser APK in the cloud (no Android Studio)

This project includes a GitHub Actions workflow that builds the Android APK on GitHub's hosted runner.

## What you need
- A GitHub account.
- A browser and internet connection.
- No Android Studio, local Android SDK, Java, or Gradle installation.

## Steps
1. Sign in to https://github.com/.
2. Create a new repository. For the simplest free build route, choose **Public** and do not add a README, license, or .gitignore.
3. On the new repository page, choose **Add file → Upload files**.
4. Extract this ZIP on your computer, open the extracted `VortexBrowser_CloudBuild` folder, select all its contents (including the hidden `.github` folder), and upload them to the repository's main page.
   - If `.github` is hidden by Windows, enable **View → Show → Hidden items** in File Explorer.
5. Commit the uploaded files to the `main` branch.
6. Open the repository's **Actions** tab. The workflow named **Build Vortex Browser APK** should start automatically. If it does not, select it and press **Run workflow**.
7. Wait for the job to finish successfully.
8. Open the completed workflow run. At the bottom, under **Artifacts**, download `VortexBrowser-debug-apk`.
9. Extract the downloaded artifact ZIP. It contains the APK. Transfer the APK to your Android phone and install it. Android may ask you to allow installation from that browser/file manager.

## Important
- GitHub Actions runs the build remotely. Public repositories generally receive free standard hosted-runner usage, subject to GitHub's current limits and policies.
- A debug APK is for testing/sideloading, not a Play Store release.
- Keep the repository public only if you are comfortable making its source code public. Do not upload passwords, signing keys, or private data.
- This is a native Android WebView browser starter, not an Android Auto browser. Android Auto does not allow unrestricted web browsing while moving; this project does not bypass those restrictions.
- The ad filter is a small starter domain list, not a complete EasyList-compatible filter engine.
- The project has not been built or tested on a real device in this environment.
