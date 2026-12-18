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

            getWindow().setStatusBarColor(Color.parseColor("#!{{%% BG_COLOR_RGB %%}}!"));
            getWindow().setNavigationBarColor(Color.parseColor("#!{{%% BG_COLOR_RGB %%}}!"));
        }

        if (!{{%% FULLSCREEN %%}}!) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        }

        WebView webView = new WebView(createWebViewContext());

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
}