
package com.stiv.englishreplyassistant;
import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;

public class ReplyAccessibilityService extends AccessibilityService {
    private WindowManager wm;
    private Button bubble;
    private ScrollView panel;
    private LinearLayout panelBody;
    private String lastMessage="";
    private long lastUpdate=0;
    private static final Set<String> CHAT_APPS=new HashSet<>(Arrays.asList(
        "com.whatsapp","com.whatsapp.w4b","com.facebook.orca","com.instagram.android",
        "org.telegram.messenger","com.facebook.katana","com.snapchat.android"));
    private static final Set<String> IGNORE=new HashSet<>(Arrays.asList(
        "type a message","message","send","online","typing...","active now","search","chats","calls","status","camera","voice message","attach","emoji","gif","sticker","seen","delivered","today","yesterday"));

    @Override public void onServiceConnected(){
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        showBubble();
    }
    @Override public void onInterrupt(){}
    @Override public void onDestroy(){ removeView(bubble); removeView(panel); super.onDestroy(); }

    private void removeView(View v){ if(v!=null&&wm!=null){ try{wm.removeView(v);}catch(Exception ignored){} } }

    private WindowManager.LayoutParams overlayParams(int w,int h,int gravity,int x,int y){
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity=gravity; p.x=x; p.y=y; return p;
    }
    private void showBubble(){
        if(bubble!=null||wm==null) return;
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)) return;
        bubble=new Button(this); bubble.setText("EN"); bubble.setTextColor(Color.WHITE); bubble.setTextSize(14);
        GradientDrawable bg=new GradientDrawable(); bg.setShape(GradientDrawable.OVAL); bg.setColor(Color.rgb(13,148,136));
        bubble.setBackground(bg);
        int size=(int)(56*getResources().getDisplayMetrics().density);
        try{ wm.addView(bubble,overlayParams(size,size,Gravity.BOTTOM|Gravity.END,24,360)); }catch(Exception e){ bubble=null; return; }
        bubble.setOnClickListener(v->{ if(panel==null) showPanel(); else { removeView(panel); panel=null; } });
    }
    private TextView tv(String text,float sp,int color,boolean bold){
        TextView t=new TextView(this); t.setText(text); t.setTextSize(sp); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(24,12,24,12); return t;
    }
    private void showPanel(){
        if(wm==null) return;
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){
            Toast.makeText(this,"Age 'Display over other apps' permission dao",Toast.LENGTH_LONG).show(); return;
        }
        panelBody=new LinearLayout(this); panelBody.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg=new GradientDrawable(); bg.setColor(Color.WHITE); bg.setCornerRadius(36);
        panelBody.setBackground(bg); panelBody.setPadding(16,16,16,24);
        panel=new ScrollView(this); panel.addView(panelBody);
        int width=(int)(getResources().getDisplayMetrics().widthPixels*0.92);
        int height=(int)(getResources().getDisplayMetrics().heightPixels*0.55);
        WindowManager.LayoutParams p=overlayParams(width,height,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0,120);
        p.flags=WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        try{ wm.addView(panel,p); }catch(Exception e){ panel=null; return; }
        fillPanel();
    }
    private void fillPanel(){
        if(panelBody==null) return;
        panelBody.removeAllViews();
        String msg=lastMessage.isEmpty()?"Chat open koro, ami last English message ta porar chesta korbo.":lastMessage;
        panelBody.addView(tv("Se bolche:",13,Color.GRAY,true));
        panelBody.addView(tv(msg,17,Color.BLACK,true));
        panelBody.addView(tv("Bangla mane / short form:",13,Color.GRAY,true));
        panelBody.addView(tv(Suggestions.explain(msg),15,Color.DKGRAY,false));
        panelBody.addView(tv("Ekta reply select koro — auto type hoye jabe:",13,Color.GRAY,true));
        for(final Suggestions.Reply r:Suggestions.forMessage(msg)){
            Button b=new Button(this);
            b.setText(r.en+"\n"+r.bn); b.setAllCaps(false); b.setTextSize(15);
            b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(16,8,16,8); b.setLayoutParams(lp);
            b.setOnClickListener(v->autoType(r.en));
            panelBody.addView(b);
        }
        Button close=new Button(this); close.setText("Bondho koro"); close.setAllCaps(false);
        close.setOnClickListener(v->{ removeView(panel); panel=null; });
        panelBody.addView(close);
    }
    private void autoType(String text){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        AccessibilityNodeInfo edit=root==null?null:findEditable(root);
        boolean ok=false;
        if(edit!=null){
            edit.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            Bundle args=new Bundle();
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);
            ok=edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args);
            if(!ok){
                ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                if(cm!=null) cm.setPrimaryClip(ClipData.newPlainText("reply",text));
                ok=edit.performAction(AccessibilityNodeInfo.ACTION_PASTE);
            }
        }
        if(!ok){
            ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            if(cm!=null) cm.setPrimaryClip(ClipData.newPlainText("reply",text));
            Toast.makeText(this,"Reply box khuje pelam na, copy kore dilam — paste koro",Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this,"Auto type hoye geche, ekhon Send chap dao",Toast.LENGTH_SHORT).show();
        }
        removeView(panel); panel=null;
    }
    private AccessibilityNodeInfo findEditable(AccessibilityNodeInfo node){
        if(node==null) return null;
        if(node.isEditable()&&node.isVisibleToUser()) return node;
        for(int i=0;i<node.getChildCount();i++){
            AccessibilityNodeInfo found=findEditable(node.getChild(i));
            if(found!=null) return found;
        }
        return null;
    }
    private void collectTexts(AccessibilityNodeInfo node,List<String> out){
        if(node==null) return;
        CharSequence t=node.getText();
        if(t!=null&&!node.isEditable()){
            String s=t.toString().trim();
            if(s.length()>1&&!IGNORE.contains(s.toLowerCase(Locale.US))
               &&!s.matches("\\d{1,2}:\\d{2}\\s*(AM|PM|am|pm)?")
               &&!s.matches("\\d{1,2}/\\d{1,2}/\\d{2,4}")){
                if(out.isEmpty()||!out.get(out.size()-1).equals(s)) out.add(s);
            }
        }
        for(int i=0;i<node.getChildCount();i++) collectTexts(node.getChild(i),out);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event==null||event.getPackageName()==null) return;
        String pkg=event.getPackageName().toString();
        if(pkg.equals(getPackageName())) return;
        if(!CHAT_APPS.contains(pkg)) return;
        long now=System.currentTimeMillis();
        if(now-lastUpdate<700) return;
        lastUpdate=now;
        if(bubble==null) showBubble();
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null) return;
        List<String> texts=new ArrayList<>();
        collectTexts(root,texts);
        if(texts.isEmpty()) return;
        // Last long-ish text is usually the latest message; skip short names/labels when possible.
        String candidate=texts.get(texts.size()-1);
        for(int i=texts.size()-1;i>=0;i--){
            String s=texts.get(i);
            if(s.length()>=3&&(s.contains(" ")||s.length()>=8)){ candidate=s; break; }
        }
        if(!candidate.equals(lastMessage)){
            lastMessage=candidate;
            if(panel!=null) fillPanel();
        }
    }
}
