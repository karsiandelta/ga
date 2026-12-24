package com.karsiandelta.hierro.dos;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/** Hierro para Dos: abre siempre la versión publicada en la web, así los cambios llegan sin reinstalar. */
public class MainActivity extends Activity {
    private static final String HOST = "karsiandelta.github.io";
    private static final String RUTA = "/ga/hierro/";
    private static final String INICIO = "https://" + HOST + RUTA;
    private static final int ELEGIR_FOTO = 7;
    /** Al volver tras este tiempo se recarga, para no quedarse en una versión antigua. */
    private static final long RECARGA_MS = 10 * 60 * 1000L;

    private WebView web;
    private ValueCallback<Uri[]> pendiente;
    private long pausadaEn = 0;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        int fondo = getColor(R.color.fondo);
        FrameLayout raiz = new FrameLayout(this);
        raiz.setBackgroundColor(fondo);

        web = new WebView(this);
        web.setBackgroundColor(fondo);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setSupportZoom(false);
        s.setTextZoom(100);
        s.setAllowFileAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String p = u.getPath();
                if ("https".equals(u.getScheme()) && HOST.equals(u.getHost()) && p != null && p.startsWith(RUTA)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadUrl("file:///android_asset/sin-conexion.html");
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (pendiente != null) pendiente.onReceiveValue(null);
                pendiente = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("image/*");
                try {
                    startActivityForResult(Intent.createChooser(i, "Elegir foto"), ELEGIR_FOTO);
                } catch (Exception e) {
                    pendiente.onReceiveValue(null);
                    pendiente = null;
                }
                return true;
            }
        });
        raiz.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(raiz);

        boolean claro = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat barras = WindowCompat.getInsetsController(getWindow(), raiz);
        barras.setAppearanceLightStatusBars(claro);
        barras.setAppearanceLightNavigationBars(claro);
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, in) -> {
            Insets i = in.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        web.loadUrl(INICIO);
    }

    @Override
    protected void onActivityResult(int pedido, int resultado, Intent datos) {
        super.onActivityResult(pedido, resultado, datos);
        if (pedido != ELEGIR_FOTO || pendiente == null) return;
        pendiente.onReceiveValue(resultado == RESULT_OK && datos != null && datos.getData() != null
                ? new Uri[]{datos.getData()} : null);
        pendiente = null;
    }

    /** Atrás: cierra la hoja abierta (la web la apunta en su historial); si no hay ninguna, sale. */
    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack() && web.getUrl() != null && web.getUrl().startsWith(INICIO)) web.goBack();
        else finish();
    }

    @Override
    protected void onPause() {
        pausadaEn = SystemClock.elapsedRealtime();
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web == null) return;
        web.onResume();
        if (pausadaEn > 0 && pendiente == null && SystemClock.elapsedRealtime() - pausadaEn > RECARGA_MS) web.loadUrl(INICIO);
    }

    @Override
    protected void onDestroy() {
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }
}
