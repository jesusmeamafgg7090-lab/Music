package com.nero.player;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import java.io.File;
import org.json.*;

public class MainActivity extends Activity {
  WebView w; ValueCallback<Uri[]> cb;
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.setBackgroundColor(0xff000000);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    w.addJavascriptInterface(this, "Android");
    w.setWebChromeClient(new WebChromeClient() {
      public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        if (cb != null) cb.onReceiveValue(null);
        cb = c;
        startActivityForResult(p.createIntent(), 1);
        return true;
      }
    });
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
    String perm = Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_AUDIO" : "android.permission.READ_EXTERNAL_STORAGE";
    if (checkSelfPermission(perm) != 0) requestPermissions(new String[]{perm}, 2);
  }
  public void onRequestPermissionsResult(int q, String[] p, int[] r) {
    w.evaluateJavascript("carregar()", null);
  }
  @JavascriptInterface public String musicas() {
    JSONArray a = new JSONArray();
    try (Cursor c = getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
        new String[]{"_data", "title"}, "is_music != 0", null, "title")) {
      while (c != null && c.moveToNext()) {
        String path = c.getString(0);
        a.put(new JSONObject().put("path", path).put("nome", c.getString(1))
          .put("url", Uri.fromFile(new File(path)).toString()));
      }
    } catch (Exception e) {}
    return a.toString();
  }
  @JavascriptInterface public String capa(String path) {
    try {
      MediaMetadataRetriever m = new MediaMetadataRetriever();
      m.setDataSource(path);
      byte[] img = m.getEmbeddedPicture();
      m.release();
      if (img != null) return "data:image/jpeg;base64," + Base64.encodeToString(img, Base64.NO_WRAP);
    } catch (Exception e) {}
    return "";
  }
  protected void onActivityResult(int q, int r, Intent d) {
    if (cb == null) return;
    cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r, d));
    cb = null;
  }
  public void onBackPressed() {
    w.evaluateJavascript("back()", v -> { if (!"true".equals(v)) moveTaskToBack(true); });
  }
}
