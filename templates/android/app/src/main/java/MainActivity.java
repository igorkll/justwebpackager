package !{{%% PACKAGE_ID %%}}!;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;

import android.graphics.Color;
import android.os.Build;

import android.graphics.Color;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.os.Build;

public class MainActivity extends Activity {
    boolean isFullscreen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();

            window.clearFlags(
                    WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS |
                            WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION
            );

            window.addFlags(
                    WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS
            );

            window.setStatusBarColor(Color.parseColor("#!{{%% BG_COLOR_RGB %%}}!"));
            window.setNavigationBarColor(Color.parseColor("#!{{%% BG_COLOR_RGB %%}}!"));
        }

        WebView webView = new WebView(createWebViewContext());

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                applyFullscreenMode();
            }

            @Override
            public void onHideCustomView() {
                exitFullscreenMode();
            }
        });

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        if (!{{%% DISABLE_WEB_SECURITY %%}}!) {
            settings.setAllowFileAccess(true);
            settings.setAllowContentAccess(true);
            settings.setAllowFileAccessFromFileURLs(true);
            settings.setAllowUniversalAccessFromFileURLs(true);
        }

        setContentView(webView);

        if (!{{%% FULLSCREEN %%}}!) {
            applyFullscreenMode();
        }

        webView.loadUrl("file:///android_asset/web_dir/index.html");
    }

    private Context createWebViewContext() {
        final ApplicationInfo appInfo =
            new ApplicationInfo(getApplicationInfo());

        // На современных Android используем текущий уровень API.
        // На старых устройствах сохраняем исходное поведение.
        if (Build.VERSION.SDK_INT >= 28) {
            appInfo.targetSdkVersion = Build.VERSION.SDK_INT;
        }

        return new ContextWrapper(this) {
            @Override
            public ApplicationInfo getApplicationInfo() {
                return appInfo;
            }
        };
    }

    private void applyFullscreenMode() {
        if (!isFullscreen) return;
        isFullscreen = true;

        Window window = getWindow();
        View decor = window.getDecorView();

        if (Build.VERSION.SDK_INT >= 30) {
            // Android 11+
            window.setDecorFitsSystemWindows(false);

            WindowManager.LayoutParams params = window.getAttributes();
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(params);

            decor.post(() -> {
                android.view.WindowInsetsController controller =
                        decor.getWindowInsetsController();

                if (controller != null) {
                    controller.setSystemBarsBehavior(
                            android.view.WindowInsetsController
                                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );

                    controller.hide(
                            android.view.WindowInsets.Type.statusBars() |
                            android.view.WindowInsets.Type.navigationBars()
                    );
                }
            });
        } else {
            // Android 4.4 – 10

            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams params = window.getAttributes();
                params.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(params);
            }

            decor.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        }
    }

    private void exitFullscreenMode() {
        if (isFullscreen) return;
        isFullscreen = false;
    }
}