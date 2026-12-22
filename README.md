# justwebpackager
It simply packages the web application from the folder containing index.html into a native package  
supports cross‑compilation for different operating systems and different architectures. This allows, for example, to build applications for arm64 Linux from a computer running on x86_64  
It also blocks all browser hotkeys by default. However, it allows you to enable them all at once or individually using flags.

## export templates
* electron - Generates an electron project with an electron-builder configured for Windows and Linux.
* android - It generates an Android Studio project with support starting from Android 4.4 up to Android 17. However, keep in mind that on Android 4.4, the web app will run in a very old WebView.

## environmental variables
### for android build
```bash
export JAVA_HOME=/path/to/you/android-studio/jbr
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
```
