package com.neonid.neonriftaftershock;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity – capa Java.
 * - Ciclo de vida Android
 * - Superficie (placeholder hasta integrar SDL3)
 * - WebViews ocultos para los puentes Supabase y GameRelay
 * - Comunicación asíncrona JSON con C++ (JNI)
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "NeonRift";

    static {
        System.loadLibrary("neonrift");
    }

    // Native methods (implementados en C++)
    public native void nativeOnCreate();
    public native void nativeOnResume();
    public native void nativeOnPause();
    public native void nativeOnDestroy();
    public native void nativeOnSurfaceReady(int width, int height);
    public native String nativeProcessBridgeMessage(String bridgeId, String jsonMessage);

    private WebView supabaseBridge;
    private WebView gameRelayBridge;
    private FrameLayout rootLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        rootLayout = new FrameLayout(this);
        setContentView(rootLayout);

        // Crear WebViews ocultos (puentes)
        createHiddenBridges();

        // Avisar a C++
        nativeOnCreate();

        Log.i(TAG, "MainActivity onCreate – Neon Rift native bootstrap");
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void createHiddenBridges() {
        // Supabase bridge
        supabaseBridge = new WebView(this);
        supabaseBridge.setVisibility(View.GONE);
        configureBridgeWebView(supabaseBridge, "supabase");
        rootLayout.addView(supabaseBridge, new FrameLayout.LayoutParams(1, 1));

        // GameRelay bridge
        gameRelayBridge = new WebView(this);
        gameRelayBridge.setVisibility(View.GONE);
        configureBridgeWebView(gameRelayBridge, "gamerelay");
        rootLayout.addView(gameRelayBridge, new FrameLayout.LayoutParams(1, 1));

        // Cargar los HTML de puente (assets)
        supabaseBridge.loadUrl("file:///android_asset/bridge/supabase.html");
        gameRelayBridge.loadUrl("file:///android_asset/bridge/gamerelay.html");
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureBridgeWebView(WebView webView, final String bridgeId) {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                Log.i(TAG, "Bridge " + bridgeId + " loaded: " + url);
            }
        });

        // Interfaz JS → Java (los mensajes van a C++ vía native)
        webView.addJavascriptInterface(new BridgeJavascriptInterface(bridgeId), "NeonBridge");
    }

    /**
     * Interfaz expuesta a los HTML de puente.
     * Los mensajes llegan como JSON y se reenvían a C++ de forma asíncrona.
     */
    private class BridgeJavascriptInterface {
        private final String bridgeId;

        BridgeJavascriptInterface(String bridgeId) {
            this.bridgeId = bridgeId;
        }

        @android.webkit.JavascriptInterface
        public void postMessage(String json) {
            // No bloquear el hilo UI; enviar a C++
            final String message = json;
            runOnUiThread(() -> {
                // Por ahora solo log + llamada nativa; el motor C++ manejará el JSON
                String response = nativeProcessBridgeMessage(bridgeId, message);
                Log.d(TAG, "Bridge " + bridgeId + " → C++ : " + message.substring(0, Math.min(80, message.length())));
                if (response != null && !response.isEmpty()) {
                    // Respuesta opcional de vuelta al WebView (async)
                    injectResponseToBridge(bridgeId, response);
                }
            });
        }
    }

    private void injectResponseToBridge(String bridgeId, String jsonResponse) {
        WebView target = "supabase".equals(bridgeId) ? supabaseBridge : gameRelayBridge;
        if (target != null) {
            // Escapar para inyectar de forma segura
            String escaped = jsonResponse
                    .replace("\\", "\\\\")
                    .replace("'", "\\'")
                    .replace("\n", "\\n")
                    .replace("\r", "");
            target.evaluateJavascript("window.__neonOnNativeResponse && window.__neonOnNativeResponse('" + escaped + "');", null);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        nativeOnResume();
    }

    @Override
    protected void onPause() {
        nativeOnPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (supabaseBridge != null) {
            supabaseBridge.destroy();
            supabaseBridge = null;
        }
        if (gameRelayBridge != null) {
            gameRelayBridge.destroy();
            gameRelayBridge = null;
        }
        nativeOnDestroy();
        super.onDestroy();
    }
}
