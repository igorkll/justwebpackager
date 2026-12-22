package com.justwebpackager.example;

import android.content.Context;
import android.webkit.JavascriptInterface;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import android.util.Base64;

public class JwpAssets {

    private final Context context;

    public JwpAssets(Context context) {
        this.context = context.getApplicationContext();
    }

    @JavascriptInterface
    public String readAsset(String path) {
        return Funcs.readAsset(context, path);
    }

    @JavascriptInterface
    public String readAssetBinary(String path) {
        byte[] data = Funcs.readAssetBytes(context, path);
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }
}