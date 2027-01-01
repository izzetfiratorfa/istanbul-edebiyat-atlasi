package com.norajans26a.edebiyatatlasi;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Locale;

/** İstanbul Edebiyat Atlası — siteyi tam ekran açan Android kabuğu (Norajans26A). */
public class MainActivity extends Activity {
    static final String SITE = "https://izzetfiratorfa.github.io/istanbul-edebiyat-atlasi/";
    static final String YOL = "/istanbul-edebiyat-atlasi";
    static final int KONUM_IZNI = 7;

    WebView web;
    TextToSpeech tts;
    boolean ttsHazir = false;
    String bekleyenMetin = null;
    String konumKaynak = null;
    GeolocationPermissions.Callback konumGeri = null;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#fbfaf6"));
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " EdebiyatAtlasiApp/1");
        web.addJavascriptInterface(new Kopru(), "AtlasApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return disariAc(r.getUrl());
            }
            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return disariAc(Uri.parse(url));
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (!bizim(Uri.parse(origin))) { cb.invoke(origin, false, false); return; }
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    konumKaynak = origin; konumGeri = cb;
                    requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, KONUM_IZNI);
                } else cb.invoke(origin, true, false);
            }
        });
        String hedef = SITE;
        Uri gelen = getIntent() != null ? getIntent().getData() : null;
        if (gelen != null && bizim(gelen)) hedef = gelen.toString();
        if (b != null) web.restoreState(b); else web.loadUrl(hedef);
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() { @Override public void onInit(int durum) {
            if (durum == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("tr", "TR"));
                tts.setSpeechRate(0.97f);
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String id) {}
                    @Override public void onDone(String id) { if ("son".equals(id)) jsCagir("window.atlasSesBitti && window.atlasSesBitti()"); }
                    @Override public void onError(String id) { jsCagir("window.atlasSesBitti && window.atlasSesBitti()"); }
                });
                ttsHazir = true;
                if (bekleyenMetin != null) { konus(bekleyenMetin); bekleyenMetin = null; }
            }
        }});
    }

    boolean bizim(Uri u) {
        return u != null && "https".equals(u.getScheme()) && "izzetfiratorfa.github.io".equals(u.getHost()) && (u.getPath() == null || u.getPath().isEmpty() || u.getPath().startsWith(YOL) || u.getPath().equals("/"));
    }

    boolean disariAc(Uri u) {
        if (bizim(u) && (u.getPath() != null && u.getPath().startsWith(YOL))) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException e) { }
        return true;
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        Uri u = i.getData();
        if (u != null && bizim(u)) web.loadUrl(u.toString());
    }

    @Override
    public void onRequestPermissionsResult(int kod, String[] izinler, int[] sonuc) {
        if (kod == KONUM_IZNI && konumGeri != null) {
            boolean ok = sonuc.length > 0 && sonuc[0] == PackageManager.PERMISSION_GRANTED;
            if (!ok && sonuc.length > 1) ok = sonuc[1] == PackageManager.PERMISSION_GRANTED;
            konumGeri.invoke(konumKaynak, ok, false);
            konumGeri = null; konumKaynak = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        web.destroy();
        super.onDestroy();
    }

    void jsCagir(final String js) { runOnUiThread(new Runnable() { @Override public void run() { web.evaluateJavascript(js, null); } }); }

    void konus(String metin) {
        tts.stop();
        // uzun metni cümle öbeklerine böl (TTS sınırı)
        String[] par = metin.split("(?<=[.!?…;])\\s+");
        StringBuilder sb = new StringBuilder();
        java.util.ArrayList<String> L = new java.util.ArrayList<>();
        for (String p : par) { if (sb.length() + p.length() > 3000) { L.add(sb.toString()); sb.setLength(0); } sb.append(p).append(' '); }
        if (sb.length() > 0) L.add(sb.toString());
        for (int i = 0; i < L.size(); i++) {
            Bundle pr = new Bundle();
            tts.speak(L.get(i), i == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, pr, i == L.size() - 1 ? "son" : "p" + i);
        }
    }

    File paylasDosyasi(String ad) {
        File d = new File(getCacheDir(), "paylas");
        d.mkdirs();
        String temiz = ad.replaceAll("[^A-Za-z0-9._-]", "_");
        if (temiz.isEmpty()) temiz = "atlas.png";
        return new File(d, temiz);
    }

    /** Sayfadaki JavaScript'in çağırdığı köprü: window.AtlasApp */
    class Kopru {
        @JavascriptInterface public void speak(String metin) {
            if (metin == null) return;
            if (ttsHazir) konus(metin); else bekleyenMetin = metin;
        }
        @JavascriptInterface public void stopSpeaking() { if (tts != null) tts.stop(); bekleyenMetin = null; }
        @JavascriptInterface public void keepScreenOn(final boolean acik) {
            runOnUiThread(new Runnable() { @Override public void run() { if (acik) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } });
        }
        @JavascriptInterface public void vibrate(int ms) {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v == null) return;
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(Math.min(ms, 800), VibrationEffect.DEFAULT_AMPLITUDE)); else v.vibrate(Math.min(ms, 800));
        }
        @JavascriptInterface public void shareText(String baslik, String url) {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, baslik);
            i.putExtra(Intent.EXTRA_TEXT, baslik + "\n" + url);
            startActivity(Intent.createChooser(i, "Paylaş"));
        }
        @JavascriptInterface public void shareImage(String base64, String ad, String metin) {
            try {
                File f = paylasDosyasi(ad);
                FileOutputStream o = new FileOutputStream(f);
                o.write(Base64.decode(base64, Base64.DEFAULT));
                o.close();
                Uri u = Uri.parse("content://com.norajans26a.edebiyatatlasi.paylas/" + Uri.encode(f.getName()));
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("image/png");
                i.putExtra(Intent.EXTRA_STREAM, u);
                i.putExtra(Intent.EXTRA_TEXT, metin);
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(i, "Kartı paylaş"));
            } catch (Exception e) { }
        }
        @JavascriptInterface public void saveText(String ad, String metin) {
            try {
                File f = paylasDosyasi(ad);
                FileOutputStream o = new FileOutputStream(f);
                o.write(metin.getBytes("UTF-8"));
                o.close();
                Uri u = Uri.parse("content://com.norajans26a.edebiyatatlasi.paylas/" + Uri.encode(f.getName()));
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("application/json");
                i.putExtra(Intent.EXTRA_STREAM, u);
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(i, "Pasaportu kaydet"));
            } catch (Exception e) { }
        }
    }
}
