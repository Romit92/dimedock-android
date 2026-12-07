package app.dimedock;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.webkit.WebViewAssetLoader;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
  private WebView web;
  private String pending = null;
  private ValueCallback<Uri[]> chooser = null;

  @SuppressLint("SetJavaScriptEnabled")
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
        .addPathHandler("/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
    web = new WebView(this);
    web.setBackgroundColor(0xFF05090D);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(false);
    web.addJavascriptInterface(new Object() {
      @JavascriptInterface public String takeShare() { String p = pending; pending = null; return p; }
      @JavascriptInterface public void shareText(String text, String title) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, text);
        i.putExtra(Intent.EXTRA_SUBJECT, title);
        startActivity(Intent.createChooser(i, title));
      }
    }, "KharchaNative");
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (chooser != null) chooser.onReceiveValue(null);
        chooser = cb;
        try {
          startActivityForResult(p.createIntent(), 77);
        } catch (Exception e) { chooser = null; return false; }
        return true;
      }
    });
    web.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        return loader.shouldInterceptRequest(r.getUrl());
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        String sc = u.getScheme();
        if ("https".equals(sc) && "appassets.androidplatform.net".equals(u.getHost())) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException e) { /* app not installed */ }
        return true;
      }
    });
    setContentView(web);
    handle(getIntent());
    web.loadUrl("https://appassets.androidplatform.net/index.html");
  }

  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    handle(i);
    web.evaluateJavascript("window.__checkShare && window.__checkShare()", null);
  }

  private void handle(Intent i) {
    if (i == null || !Intent.ACTION_SEND.equals(i.getAction())) return;
    try {
      JSONObject o = new JSONObject();
      o.put("title", i.getStringExtra(Intent.EXTRA_SUBJECT) == null ? "" : i.getStringExtra(Intent.EXTRA_SUBJECT));
      o.put("text", i.getStringExtra(Intent.EXTRA_TEXT) == null ? "" : i.getStringExtra(Intent.EXTRA_TEXT));
      Uri u = i.getParcelableExtra(Intent.EXTRA_STREAM);
      if (u != null) {
        ContentResolver cr = getContentResolver();
        String mime = cr.getType(u);
        InputStream in = cr.openInputStream(u);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        o.put("mime", mime == null ? "image/png" : mime);
        o.put("b64", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
      }
      pending = o.toString();
    } catch (Exception e) { pending = null; }
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    super.onActivityResult(req, res, data);
    if (req != 77 || chooser == null) return;
    chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
    chooser = null;
  }

  @Override public void onBackPressed() {
    if (web.canGoBack()) web.goBack(); else super.onBackPressed();
  }
}
