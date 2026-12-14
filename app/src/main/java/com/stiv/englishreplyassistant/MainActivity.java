
package com.stiv.englishreplyassistant;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.webkit.*;
import android.widget.*;
public class MainActivity extends Activity {
    private WebView webView;
    private static final String APP_URL="https://muse.ai/s/english-reply-assistant-share-xrn6xrxl1xfxcxqoxl/kK4JncGdKJDfbcklmuX0QmWRC_C9F_Qqu9QuC_Q8ISU";
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.rgb(13,148,136)); bar.setPadding(16,16,16,16);
        Button setup=new Button(this); setup.setText("Auto Reply Setup"); setup.setAllCaps(false);
        setup.setOnClickListener(v->showSetup());
        TextView title=new TextView(this); title.setText("  English Reply Assistant");
        title.setTextColor(Color.WHITE); title.setTextSize(17);
        ImageView logo=new ImageView(this); logo.setImageResource(R.drawable.ic_logo);
        int ls=(int)(40*getResources().getDisplayMetrics().density);
        bar.addView(logo,new LinearLayout.LayoutParams(ls,ls));
        bar.addView(title); bar.addView(setup);
        root.addView(bar);
        webView=new WebView(this);
        root.addView(webView,new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,0,1));
        setContentView(root);
        WebSettings s=webView.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        if(savedInstanceState!=null) webView.restoreState(savedInstanceState);
        else webView.loadUrl(APP_URL);
    }
    private void showSetup(){
        new AlertDialog.Builder(this)
            .setTitle("Auto message pora + auto type setup")
            .setMessage("1) Age 'Display over other apps' permission dao, jate chat er upore EN bubble ta vase.\n\n2) Tarpor Accessibility settings e giye 'English Reply Assistant' ON koro. Ete app ta chat screen er last English message pore reply suggest korte parbe, ar suggestion select korle reply box e auto type kore dibe.\n\nSend button ta tumi nije chap diba.")
            .setPositiveButton("1. Overlay permission",(d,w)->{
                if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){
                    Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:"+getPackageName()));
                    startActivity(i);
                } else Toast.makeText(this,"Overlay permission already deya ache",Toast.LENGTH_SHORT).show();
            })
            .setNeutralButton("2. Accessibility ON koro",(d,w)->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
            .setNegativeButton("Pore",null)
            .show();
    }
    @Override protected void onSaveInstanceState(Bundle out){ super.onSaveInstanceState(out); webView.saveState(out); }
    @Override public void onBackPressed(){ if(webView.canGoBack()) webView.goBack(); else super.onBackPressed(); }
}
