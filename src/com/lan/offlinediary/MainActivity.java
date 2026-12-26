package com.lan.offlinediary;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.WindowManager;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private static final int REQ_FILE = 1001;
    private static final int REQ_EXPORT = 1002;
    private String pendingExportText;
    private static final String PREFS = "settings";
    private static final String KEY_SECURE = "flagSecure";
    private Object backCallback; // OnBackInvokedCallback on API 33+, kept as Object for older runtimes
    private boolean internalBackEnabled;

    private boolean secureEnabled() {
        // v1.7: default ON (privacy positioning), user can toggle off in settings.
        return getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_SECURE, true);
    }

    private void applySecureFlag(boolean enabled) {
        if (enabled) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applySecureFlag(secureEnabled());
        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try {
                    startActivityForResult(Intent.createChooser(intent, "选择备份文件"), REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });
        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void notifyExportResult(final String status) {
        if (webView != null) {
            webView.post(new Runnable() { public void run() {
                webView.evaluateJavascript(
                    "window.__exportResult&&window.__exportResult('" + status + "')", null);
            } });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE && fileCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                result = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        } else if (requestCode == REQ_EXPORT) {
            String text = pendingExportText;
            pendingExportText = null;
            if (resultCode != RESULT_OK || data == null || data.getData() == null) {
                notifyExportResult("cancel");
                return;
            }
            try {
                // SAF: user picked the location; no storage permission needed.
                try (OutputStream out = getContentResolver().openOutputStream(data.getData(), "wt")) {
                    if (out == null) throw new Exception("open failed");
                    out.write((text == null ? "" : text).getBytes(StandardCharsets.UTF_8));
                }
                notifyExportResult("ok");
            } catch (Exception e) {
                notifyExportResult("error");
            }
        }
    }

    // Fullscreen-gesture / button back: ask the page first. Internal views
    // (editor/settings/backup/dialog) consume it and return to the list;
    // only the list / setup / unlock screens let the app exit.
    private void handleBack() {
        if (webView == null) { finish(); return; }
        webView.evaluateJavascript(
            "(function(){return !!(window.__handleBack&&window.__handleBack());})()",
            new ValueCallback<String>() {
                @Override public void onReceiveValue(String value) {
                    if (!"true".equals(value)) finish();
                }
            });
    }

    // Predictive back (API 33+): register only while an internal view is
    // showing, so at the list the system keeps its exit animation.
    private void updateBackCallback() {
        if (Build.VERSION.SDK_INT < 33) return;
        if (internalBackEnabled && backCallback == null) {
            OnBackInvokedCallback cb = new OnBackInvokedCallback() {
                @Override public void onBackInvoked() { handleBack(); }
            };
            backCallback = cb;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
        } else if (!internalBackEnabled && backCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                (OnBackInvokedCallback) backCallback);
            backCallback = null;
        }
    }

    @Override
    protected void onDestroy() {
        internalBackEnabled = false;
        updateBackCallback();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }

    public class Bridge {
        /** Page reports whether an internal view/dialog is showing. */
        @JavascriptInterface
        public void setInternalBack(final boolean enabled) {
            runOnUiThread(new Runnable() { public void run() {
                internalBackEnabled = enabled;
                updateBackCallback();
            } });
        }

        @JavascriptInterface
        public boolean getSecureFlag() {
            return secureEnabled();
        }

        @JavascriptInterface
        public void setSecureFlag(final boolean enabled) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putBoolean(KEY_SECURE, enabled).apply();
            runOnUiThread(new Runnable() { public void run() {
                applySecureFlag(enabled);
            } });
        }

        /** v1.7 main backup path: SAF ACTION_CREATE_DOCUMENT, user chooses folder/name. */
        @JavascriptInterface
        public void exportBackup(final String text, final String filename) {
            runOnUiThread(new Runnable() { public void run() {
                pendingExportText = text;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/octet-stream");
                intent.putExtra(Intent.EXTRA_TITLE, filename);
                try {
                    startActivityForResult(intent, REQ_EXPORT);
                } catch (Exception e) {
                    pendingExportText = null;
                    notifyExportResult("error");
                }
            } });
        }

        /** Legacy v1.6 path (Downloads via MediaStore); kept as fallback, no longer primary. */
        @JavascriptInterface
        public void saveBackup(final String text) {
            runOnUiThread(new Runnable() { public void run() {
                try {
                    String name = "offline-diary-backup-" + System.currentTimeMillis() + ".json";
                    if (Build.VERSION.SDK_INT >= 29) {
                        ContentResolver resolver = getContentResolver();
                        ContentValues values = new ContentValues();
                        values.put(MediaStore.Downloads.DISPLAY_NAME, name);
                        values.put(MediaStore.Downloads.MIME_TYPE, "application/json");
                        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                        if (uri == null) throw new Exception("insert failed");
                        try (OutputStream out = resolver.openOutputStream(uri)) {
                            out.write(text.getBytes(StandardCharsets.UTF_8));
                        }
                    }
                } catch (Exception e) { }
            } });
        }
    }
}
