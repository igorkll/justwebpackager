package !{{%% PACKAGE_ID %%}}!;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;

import android.graphics.Color;
import android.os.Build;

import android.view.Window;
import android.view.WindowManager;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;

import android.webkit.WebViewClient;
import android.webkit.WebResourceResponse;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;

public class MainActivity extends Activity {
    private boolean isFullscreen = false;

    private FrameLayout rootLayout;
    private WebView webView;

    // Текущий полноэкранный view от WebView
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;

    private String fetchJsHook = """
setInterval(() => {
alert("test")
}, 1000);
    """;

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

        rootLayout = new FrameLayout(this);
        // фон, чтобы не мигало чёрным, если что-то перерисовывается
        rootLayout.setBackgroundColor(Color.parseColor("#!{{%% BG_COLOR_RGB %%}}!"));

        webView = new WebView(createWebViewContext());
        rootLayout.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                // Если уже что-то показываем — корректно отменяем старое
                if (customView != null) {
                    // Уже в фуллскрине — новый запрос перебивает старый.
                    // Убираем старый view, ставим новый.
                    // Старый callback не трогаем: WebView уже переключился на новый.
                    rootLayout.removeView(customView);
                    customView = view;
                    customViewCallback = callback;
                    rootLayout.addView(customView, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    ));
                    return;
                }

                customView = view;
                customViewCallback = callback;

                // Кладём view поверх WebView
                rootLayout.addView(customView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                ));

                // Прячем WebView, чтобы он не рисовался под/вместо
                webView.setVisibility(View.GONE);

                applyFullscreenMode();
            }

            @Override
            public void onHideCustomView() {
                hideCustomViewInternal();
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                if (!{{%% ANDROID_BYPASS_FETCH_RESTRICTIONS %%}}! && url.equals("file:///android_asset/web_dir/index.html")) {
                    return addJsHook(url, fetchJsHook);
                }

                return super.shouldInterceptRequest(view, url);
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

        setContentView(rootLayout);

        if (!{{%% FULLSCREEN %%}}!) {
            applyFullscreenMode();
        }

        if (!{{%% ANDROID_BYPASS_FETCH_RESTRICTIONS %%}}!) {
            webView.addJavascriptInterface(
                new AssertBridge(this),
                "AndroidAssets"
            );
        }

        webView.loadUrl("file:///android_asset/web_dir/index.html");
    }

    private WebResourceResponse addJsHook(String url, String jshook) {
        try {
            InputStream inputStream = getAssets().open("web_dir/index.html");
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            byte[] buffer = new byte[1024 * 8];
            while (true) {
                int readed = inputStream.read(buffer);
                if (readed <= 0) break;
                outputStream.write(buffer, 0, readed);
            }

            inputStream.close();

            String html = outputStream.toString("UTF-8");

            html = html.replaceFirst(
                "(?i)<head[^>]*>",
                "$0" + "<script>" + jshook + "</script>"
            );

            return new WebResourceResponse(
                "text/html",
                "UTF-8",
                new ByteArrayInputStream(html.getBytes("UTF-8"))
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Убирает полноэкранный view, возвращает WebView и системные бары.
     * Обязательно вызывать customViewCallback.onCustomViewHidden() —
     * это единственный способ сообщить WebView, что фуллскрин закончился.
     */
    private void hideCustomViewInternal() {
        if (customView == null) return;

        rootLayout.removeView(customView);
        customView = null;

        webView.setVisibility(View.VISIBLE);

        WebChromeClient.CustomViewCallback cb = customViewCallback;
        customViewCallback = null;

        exitFullscreenMode();

        if (cb != null) {
            cb.onCustomViewHidden();
        }
    }

    @Override
    public void onBackPressed() {
        // Back во время фуллскрина должен выходить из него, а не закрывать app
        if (customView != null) {
            hideCustomViewInternal();
            return;
        }
        super.onBackPressed();
    }

    private Context createWebViewContext() {
        final ApplicationInfo appInfo = new ApplicationInfo(getApplicationInfo());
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
        if (isFullscreen) return;
        isFullscreen = true;

        Window window = getWindow();
        View decor = window.getDecorView();

        if (Build.VERSION.SDK_INT >= 30) {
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
        if (!isFullscreen) return;
        isFullscreen = false;

        Window window = getWindow();
        View decor = window.getDecorView();

        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(true);

            decor.post(() -> {
                android.view.WindowInsetsController controller =
                        decor.getWindowInsetsController();
                if (controller != null) {
                    controller.setSystemBarsBehavior(
                            android.view.WindowInsetsController.BEHAVIOR_DEFAULT
                    );
                    controller.show(
                            android.view.WindowInsets.Type.statusBars() |
                            android.view.WindowInsets.Type.navigationBars()
                    );
                }
            });
        } else {
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }
}