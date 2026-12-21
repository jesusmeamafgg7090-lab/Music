package com.nero.player;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;

public class MainActivity extends Activity {
  WebView w; ValueCallback<Uri[]> cb;
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.setBackgroundColor(0xff000000);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    w.setWebChromeClient(new WebChromeClient() {
      public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        if (cb != null) cb.onReceiveValue(null);
        cb = c;
        Intent i = p.createIntent();
        String[] t = p.getAcceptTypes();
        if (t.length > 0 && t[0].length() > 0) i.setType(t[0]);
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
        startActivityForResult(i, 1);
        return true;
      }
    });
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
  }
  protected void onActivityResult(int q, int r, Intent d) {
    if (cb == null) return;
    Uri[] u = null;
    if (r == RESULT_OK && d != null) {
      if (d.getClipData() != null) {
        u = new Uri[d.getClipData().getItemCount()];
        for (int i = 0; i < u.length; i++) u[i] = d.getClipData().getItemAt(i).getUri();
      } else if (d.getData() != null) u = new Uri[]{d.getData()};
    }
    cb.onReceiveValue(u); cb = null;
  }
  public void onBackPressed() {
    w.evaluateJavascript("back()", v -> { if (!"true".equals(v)) moveTaskToBack(true); });
  }
}
