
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
    private ImageButton bubble;
    private WindowManager.LayoutParams bubbleParams;
    private LinearLayout panel;
    private LinearLayout contentBody;
    private WindowManager.LayoutParams panelParams;
    private String lastMessage="";
    private long lastUpdate=0;
    private float textScale=1.0f;
    private static final Set<String> CHAT_APPS=new HashSet<>(Arrays.asList(
        "com.whatsapp","com.whatsapp.w4b","com.facebook.orca","com.instagram.android",
        "org.telegram.messenger","com.facebook.katana","com.snapchat.android"));
    private static final Set<String> IGNORE=new HashSet<>(Arrays.asList(
        "type a message","message","send","online","typing...","active now","search","chats","calls","status","camera","voice message","attach","emoji","gif","sticker","seen","delivered","today","yesterday"));

    private int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density); }
    private int screenW(){ return getResources().getDisplayMetrics().widthPixels; }
    private int screenH(){ return getResources().getDisplayMetrics().heightPixels; }

    @Override public void onServiceConnected(){ wm=(WindowManager)getSystemService(WINDOW_SERVICE); showBubble(); }
    @Override public void onInterrupt(){}
    @Override public void onDestroy(){ removeView(bubble); removeView(panel); super.onDestroy(); }
    private void removeView(View v){ if(v!=null&&wm!=null){ try{wm.removeView(v);}catch(Exception ignored){} } }

    private WindowManager.LayoutParams overlayParams(int w,int h,int x,int y){
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.START; p.x=x; p.y=y; return p;
    }

    private void showBubble(){
        if(bubble!=null||wm==null) return;
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)) return;
        bubble=new ImageButton(this);
        bubble.setImageResource(R.drawable.ic_logo);
        bubble.setScaleType(ImageView.ScaleType.FIT_CENTER);
        bubble.setPadding(dp(4),dp(4),dp(4),dp(4));
        GradientDrawable bg=new GradientDrawable(); bg.setShape(GradientDrawable.OVAL); bg.setColor(Color.WHITE);
        bg.setStroke(dp(2),Color.rgb(13,148,136));
        bubble.setBackground(bg);
        int size=dp(54);
        bubbleParams=overlayParams(size,size,screenW()-size-dp(12),(int)(screenH()*0.55));
        try{ wm.addView(bubble,bubbleParams); }catch(Exception e){ bubble=null; return; }
        bubble.setOnClickListener(v->{ if(panel==null) showPanel(); else { removeView(panel); panel=null; } });
        makeDraggable(bubble,bubbleParams,true);
    }

    // Drag a view by touch; if tapWhenStill, a tap (no real movement) still clicks.
    private void makeDraggable(final View view,final WindowManager.LayoutParams params,final boolean tapWhenStill){
        view.setOnTouchListener(new View.OnTouchListener(){
            float downX,downY; int startX,startY; boolean moved;
            @Override public boolean onTouch(View v,MotionEvent e){
                switch(e.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        downX=e.getRawX(); downY=e.getRawY(); startX=params.x; startY=params.y; moved=false; return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx=e.getRawX()-downX, dy=e.getRawY()-downY;
                        if(Math.abs(dx)>dp(8)||Math.abs(dy)>dp(8)) moved=true;
                        if(moved){
                            params.x=Math.max(0,Math.min(screenW()-dp(40),startX+(int)dx));
                            params.y=Math.max(0,Math.min(screenH()-dp(60),startY+(int)dy));
                            try{ wm.updateViewLayout(view,params); }catch(Exception ignored){}
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if(!moved&&tapWhenStill) v.performClick();
                        return true;
                }
                return false;
            }
        });
    }

    private TextView tv(String text,float sp,int color,boolean bold){
        TextView t=new TextView(this); t.setText(text); t.setTextSize(sp*textScale); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(14),dp(6),dp(14),dp(6)); return t;
    }
    private Button smallBtn(String text){
        Button b=new Button(this); b.setText(text); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setBackgroundColor(Color.TRANSPARENT);
        b.setPadding(dp(8),0,dp(8),0); b.setMinWidth(0); b.setMinimumWidth(0);
        return b;
    }

    private void showPanel(){
        if(wm==null) return;
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){
            Toast.makeText(this,"Age 'Display over other apps' permission dao",Toast.LENGTH_LONG).show(); return;
        }
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg=new GradientDrawable(); bg.setColor(Color.WHITE); bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1),Color.rgb(204,251,241));
        panel.setBackground(bg);

        // Header: logo + title (drag area) + A- A+ close
        LinearLayout header=new LinearLayout(this); header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable hbg=new GradientDrawable(); hbg.setColor(Color.rgb(13,148,136));
        hbg.setCornerRadii(new float[]{dp(18),dp(18),dp(18),dp(18),0,0,0,0});
        header.setBackground(hbg); header.setPadding(dp(10),dp(6),dp(6),dp(6));
        ImageView logo=new ImageView(this); logo.setImageResource(R.drawable.ic_logo);
        header.addView(logo,new LinearLayout.LayoutParams(dp(34),dp(34)));
        TextView title=new TextView(this); title.setText("  English Reply  ⠿");
        title.setTextColor(Color.WHITE); title.setTextSize(15); title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
        Button minus=smallBtn("A-"), plus=smallBtn("A+"), close=smallBtn("✕");
        minus.setOnClickListener(v->{ textScale=Math.max(0.8f,textScale-0.1f); fillPanel(); });
        plus.setOnClickListener(v->{ textScale=Math.min(1.4f,textScale+0.1f); fillPanel(); });
        close.setOnClickListener(v->{ removeView(panel); panel=null; });
        header.addView(minus); header.addView(plus); header.addView(close);
        panel.addView(header);

        ScrollView scroll=new ScrollView(this);
        contentBody=new LinearLayout(this); contentBody.setOrientation(LinearLayout.VERTICAL);
        contentBody.setPadding(dp(6),dp(6),dp(6),dp(6));
        scroll.addView(contentBody);
        panel.addView(scroll,new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,0,1));

        // Bottom bar: hint + resize handle
        LinearLayout bottom=new LinearLayout(this); bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL); bottom.setPadding(dp(12),dp(2),dp(4),dp(4));
        TextView hint=new TextView(this);
        hint.setText("Uporer bar dhore sorao, corner dhore boro/choto koro");
        hint.setTextSize(11); hint.setTextColor(Color.GRAY);
        bottom.addView(hint,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
        final TextView handle=new TextView(this); handle.setText("↘");
        handle.setTextSize(26); handle.setTextColor(Color.rgb(13,148,136));
        handle.setPadding(dp(14),dp(2),dp(14),dp(6));
        bottom.addView(handle);
        panel.addView(bottom);

        int width=(int)(screenW()*0.86);
        int height=(int)(screenH()*0.46);
        int x=(screenW()-width)/2;
        int y=Math.max(dp(40),screenH()-height-dp(150));
        panelParams=overlayParams(width,height,x,y);
        panelParams.flags=WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        try{ wm.addView(panel,panelParams); }catch(Exception e){ panel=null; return; }

        makeDraggable(header,panelParams,false);
        makeDraggable(title,panelParams,false);
        makeDraggable(logo,panelParams,false);
        // Resize by dragging the corner handle
        handle.setOnTouchListener(new View.OnTouchListener(){
            float downX,downY; int startW,startH;
            @Override public boolean onTouch(View v,MotionEvent e){
                switch(e.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        downX=e.getRawX(); downY=e.getRawY();
                        startW=panelParams.width; startH=panelParams.height; return true;
                    case MotionEvent.ACTION_MOVE:
                        panelParams.width=Math.max(dp(240),Math.min(screenW()-dp(16),startW+(int)(e.getRawX()-downX)));
                        panelParams.height=Math.max(dp(220),Math.min((int)(screenH()*0.85),startH+(int)(e.getRawY()-downY)));
                        try{ wm.updateViewLayout(panel,panelParams); }catch(Exception ignored){}
                        return true;
                }
                return false;
            }
        });
        fillPanel();
    }

    private void fillPanel(){
        if(contentBody==null) return;
        contentBody.removeAllViews();
        String msg=lastMessage.isEmpty()?"Chat open koro, ami last English message ta porar chesta korbo.":lastMessage;
        contentBody.addView(tv("Se bolche:",12,Color.GRAY,true));
        contentBody.addView(tv(msg,16,Color.BLACK,true));
        contentBody.addView(tv("Bangla mane / short form:",12,Color.GRAY,true));
        contentBody.addView(tv(Suggestions.explain(msg),14,Color.DKGRAY,false));
        contentBody.addView(tv("Ekta reply select koro — auto type hoye jabe:",12,Color.GRAY,true));
        for(final Suggestions.Reply r:Suggestions.forMessage(msg)){
            Button b=new Button(this);
            b.setText(r.en+"\n"+r.bn); b.setAllCaps(false); b.setTextSize(14*textScale);
            b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(10),dp(4),dp(10),dp(4)); b.setLayoutParams(lp);
            b.setOnClickListener(v->autoType(r.en));
            contentBody.addView(b);
        }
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
