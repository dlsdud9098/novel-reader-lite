package app.novelreader.lite;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/** 노벨피아를 가볍게 보는 웹뷰. 소설 읽기와 로그인만 남기고 광고·추적·부가 서비스는 막는다. */
public class MainActivity extends Activity {
    static final String TAG = "NovelReader";
    static final String HOME = "https://novelpia.com/plus";

    /** 아예 받지 않는 주소(광고·추적·번역·노벨챗·북). 로그인 관련 주소는 넣지 않는다. */
    static final String[] BLOCK_HOSTS = {
        "googletagmanager.com", "google-analytics.com", "googleadservices.com",
        "doubleclick.net", "googlesyndication.com", "cueknow.co.kr", "ad4989.co.kr",
        "dnh523js9661q.cloudfront.net", "translate.google.com", "translate.googleapis.com",
        "creativecdn.com", "fwmrm.net",
        // 웹 글꼴(휴대폰 기본 글꼴로 대신 그린다)
        "fonts.googleapis.com", "fonts.gstatic.com",
        "connect.facebook.net", "clarity.ms", "criteo.com", "criteo.net",
        "chatple.novelpia.com", "chat.novelpia.com", "book.novelpia.com",
    };
    /** 주소 안에 이 글자가 있으면 막는다. */
    static final String[] BLOCK_PARTS = {
        "t1.daumcdn.net/kas/", "images.novelpia.com/img/new/fonts/", "/dotlottie", ".lottie", "lottie-player", "facebook.com/tr",
    };
    /** 숨긴 배너·팝업·이벤트용 이미지. 화면에 안 보이니 받지도 않는다. */
    static final String[] BLOCK_IMAGES = {
        "images.novelpia.com/upload/banner/", "images.novelpia.com/upload/event/",
        "images.novelpia.com/img/new/banner/", "images.novelpia.com/img/new/modal/",
        "images.novelpia.com/img/new/event/", "images.novelpia.com/img/modal_img_",
        "images.novelpia.com/img/new/plus/modal_img_", "icon_novelchat", "/img/new/so_btn",
        "gplay_btn", "main_layer_app", "/img/new/icon/platinum.gif", "/img/new/icon/rsp_", "sub_icon_goods", "sub_emoticon_shop", "sub_icon_fanart",
    };
    /** 1x1 투명 GIF */
    static final byte[] EMPTY_GIF = {71,73,70,56,57,97,1,0,1,0,-128,0,0,0,0,0,0,0,0,33,-7,4,1,0,0,0,0,44,0,0,0,0,1,0,1,0,0,2,2,68,1,0,59};

    /** 이 화면으로는 이동하지 않는다(소설과 무관한 부가 서비스). */
    static final String[] BLOCK_PAGES = {
        "chatple.novelpia.com", "chat.novelpia.com", "book.novelpia.com",
        "novelpia.com/novel_game", "novelpia.com/arena", "novelpia.com/event/novelgoods",
        "novelpia.com/openstore", "novelpia.com/proc/chatple_coupon",
        "novelpia.com/comic", "novelpia.com/mybook_comic", "novelpia.com/viewer_comic", "webtoon",
    };

    /** 막은 스크립트 대신 돌려주는 빈 함수들. 페이지 코드가 gtag() 등을 불러도 오류가 나지 않게. */
    static final byte[] JS_STUB = ("window.dataLayer=window.dataLayer||[];"
        + "window.gtag=window.gtag||function(){};"
        + "window.kakaoPixel=window.kakaoPixel||function(){return new Proxy({},{get:function(){return function(){}}})};"
        + "window.fbq=window.fbq||function(){};").getBytes(StandardCharsets.UTF_8);

    WebView web;
    String cleanJs = "";

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        // 디버그 빌드(DEBUG=1 ./build.sh)에서만 PC의 크롬 개발자 도구로 화면을 들여다볼 수 있다
        WebView.setWebContentsDebuggingEnabled(
            (getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setGeolocationEnabled(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        try (java.io.InputStream in = getAssets().open("clean.js")) {
            cleanJs = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            Log.e(TAG, "clean.js 읽기 실패", e);
        }
        web.setWebViewClient(new Client());
        if (saved != null) web.restoreState(saved);
        else web.loadUrl(HOME);
    }

    static boolean has(String url, String[] list) {
        for (String x : list) if (url.contains(x)) return true;
        return false;
    }

    static boolean blockedHost(Uri u) {
        String h = u.getHost();
        if (h == null) return false;
        for (String x : BLOCK_HOSTS) if (h.equals(x) || h.endsWith("." + x)) return true;
        return false;
    }

    static WebResourceResponse fetchWebp(String url) {
        try {
            java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
            if (c.getResponseCode() != 200) { c.disconnect(); return null; }
            java.util.Map<String, String> h = new java.util.HashMap<>();
            h.put("Access-Control-Allow-Origin", "*");
            h.put("Cache-Control", "max-age=2592000");
            return new WebResourceResponse("image/webp", null, 200, "OK", h, c.getInputStream());
        } catch (Exception e) {
            return null;
        }
    }

    class Client extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
            if (r.isForMainFrame()) return null;
            Uri u = r.getUrl();
            String url = u.toString();
            // 원본 PNG 표지(_ori.file, 약 450KB) 대신 같은 표지의 WebP판(_ori.wimg, 약 20KB)
            if ("images.novelpia.com".equals(u.getHost()) && url.endsWith("_ori.file")) {
                WebResourceResponse w = fetchWebp(url.substring(0, url.length() - 5) + ".wimg");
                if (w != null) return w;
            }
            if (has(url, BLOCK_IMAGES)) {
                return new WebResourceResponse("image/gif", null, new ByteArrayInputStream(EMPTY_GIF));
            }
            if (blockedHost(u) || has(url, BLOCK_PARTS)) {
                Log.d(TAG, "blocked " + url);
                String p = u.getPath() == null ? "" : u.getPath();
                boolean js = p.endsWith(".js") || url.contains("gtag/js") || url.contains("kp.js");
                return new WebResourceResponse(js ? "application/javascript" : "text/plain", "utf-8",
                    new ByteArrayInputStream(js ? JS_STUB : new byte[0]));
            }
            return null;
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            String url = r.getUrl().toString();
            String scheme = r.getUrl().getScheme();
            if ("http".equals(scheme) || "https".equals(scheme)) {
                // 홈·자유는 쓰지 않으니 그리로 가면 플러스를 연다
                String path = r.getUrl().getPath();
                if ("novelpia.com".equals(r.getUrl().getHost())
                        && (path == null || path.isEmpty() || "/".equals(path) || path.startsWith("/freestory"))) {
                    v.loadUrl(HOME);
                    return true;
                }
                if (has(url, BLOCK_PAGES)) {
                    Toast.makeText(MainActivity.this, "노벨리더에서 뺀 메뉴예요", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            }
            // intent:, naversearchapp:, kakaotalk: 등 다른 앱을 여는 주소
            Intent i = null;
            try {
                i = url.startsWith("intent:") ? Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                                              : new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                i.addCategory(Intent.CATEGORY_BROWSABLE);
                i.setComponent(null);
                i.setSelector(null);
                startActivity(i);
            } catch (Exception e) {
                String fb = i == null ? null : i.getStringExtra("browser_fallback_url");
                if (fb != null) v.loadUrl(fb);
            }
            return true;
        }

        @Override
        public void onPageStarted(WebView v, String url, Bitmap icon) {
            v.evaluateJavascript(cleanJs, null);
        }

        @Override
        public void onPageCommitVisible(WebView v, String url) {
            v.evaluateJavascript(cleanJs, null);
        }

        @Override
        public void onPageFinished(WebView v, String url) {
            v.evaluateJavascript(cleanJs, null);
            CookieManager.getInstance().flush();
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }
}
