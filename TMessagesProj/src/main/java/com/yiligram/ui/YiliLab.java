package com.yiligram.ui;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.telegram.messenger.*;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.voip.VoIPService;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.ActionBar.Theme;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class YiliLab implements NotificationCenter.NotificationCenterDelegate {
    static final String[] names={"Studio","Profile","Arcade","Music","Islands","Store","Atmosphere","Pet","Wrapped","Retro"};
    static SharedPreferences prefs(){return ApplicationLoader.applicationContext.getSharedPreferences("yili_lab_050",0);}
    static int opt(String k){return prefs().getInt(k,0);}
    static boolean on(int i){return (mask&(1<<i))!=0;}
    private static final Typeface condensed=Typeface.create("sans-serif-condensed",0);
    private static volatile int mask,accent,retro,font,weather,radius;
    private static YiliLab running;
    static final int[] colors={0xff1565c0,0xff7846bc,0xff007567,0xffb53459,0xffb95010,0xff465f71};
    static final int[] vintage={0xff24639d,0xff424a51,0xff105697,0xff263238,0xff00796b,0xff005ca3};
    static final Typeface[] fonts={null,Typeface.SERIF,Typeface.MONOSPACE,Typeface.create("sans-serif-light",0)};
    public static boolean custom(){return on(0)||on(9);}
    public static void reload(){
        frameIndex=opt("frame");accent=opt("accent");retro=opt("retro");font=opt("font");weather=opt("sky");radius=opt("radius");
        mask=opt("mask");
    }
    public static Typeface font(){
        if(on(9))return retro==5||retro==2?fonts[3]:retro==3?condensed:null;
        return on(0)?fonts[font]:null;
    }
    public static int radius(){return on(0)?(radius==1?6:radius==2?12:radius==3?20:17):on(9)?(retro==5?1:retro==3?5:12):SharedConfig.bubbleRadius;}
    public static int tint(int key,int original){
        if(!on(0)&&!on(9))return original;
        int color=on(9)?vintage[retro]:colors[accent];
        if(on(9)&&key==Theme.key_chat_outBubble)return androidx.core.graphics.ColorUtils.blendARGB(color,Theme.isCurrentThemeDark()?Color.BLACK:Color.WHITE,Theme.isCurrentThemeDark()?.42f:.82f);
        if(on(9)&&(key==Theme.key_chat_outBubbleGradient1||key==Theme.key_chat_outBubbleGradient2||key==Theme.key_chat_outBubbleGradient3))return 0;
        if(key==Theme.key_actionBarDefault || key==Theme.key_chats_actionBackground || key==Theme.key_chats_unreadCounter
            ||key==Theme.key_switchTrackChecked||key==Theme.key_checkbox)return color;
        if(key==Theme.key_actionBarDefaultTitle||key==Theme.key_actionBarDefaultIcon||key==Theme.key_actionBarDefaultSearch
            ||key==Theme.key_chats_actionIcon||key==Theme.key_chats_unreadCounterText)return Color.WHITE;
        if(key==Theme.key_actionBarDefaultSubtitle||key==Theme.key_actionBarDefaultSearchPlaceholder)return 0xddffffff;
        if(key==Theme.key_chat_messagePanelSend||key==Theme.key_dialogButton||key==Theme.key_windowBackgroundWhiteBlueHeader)
            return Theme.isCurrentThemeDark()?androidx.core.graphics.ColorUtils.blendARGB(color,Color.WHITE,.57f):color;
        if(on(9)&&key==Theme.key_windowBackgroundGray)return Theme.isCurrentThemeDark()?0xff101419:androidx.core.graphics.ColorUtils.blendARGB(color,Color.WHITE,.91f);
        return original;
    }

    private final Activity activity;
    private final FrameLayout root;
    private final int account;
    private final String owner;
    private static int frameIndex;
    private TextView island,pet;
    private View sky;
    private long downloadUntil,lastTap,recordStart;
    private int percent;
    private boolean right;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable tick=new Runnable(){public void run(){
        if(running!=YiliLab.this)return;
        if(account!=UserConfig.selectedAccount||!owner.equals("wrap."+UserConfig.getInstance(account).getClientUserId()+".")){resume(activity);return;}
        boolean hide=SharedConfig.isWaitingForPasscodeEnter||SharedConfig.appLocked||!activity.hasWindowFocus();
        if(pet!=null)pet.setVisibility(hide?View.GONE:View.VISIBLE);
        if(island!=null){
            String status=hide?"":status();
            if(!status.contentEquals(island.getText()))island.setText(status);
            if(!status.isEmpty()&&island.getVisibility()!=View.VISIBLE){
                island.setScaleX(.6f);island.animate().scaleX(1).setDuration(240).start();
            }
            island.setVisibility(status.isEmpty()?View.GONE:View.VISIBLE);
        }
        handler.postDelayed(this,800);
    }};
    private final Runnable walk=new Runnable(){public void run(){
        if(running!=YiliLab.this||pet==null)return;
        boolean sleeping=SystemClock.uptimeMillis()-lastTap>50000;
        pet.setText(sleeping?"💤":cat());
        if(!sleeping&&pet.isShown()&&motion()){
            right=!right;
            pet.animate().translationX(right?Math.max(0,root.getWidth()-dp(66)):0).setDuration(7200).start();
        }
        handler.postDelayed(this,9500);
    }};
    private String cat(){return new String[]{"🐈","🐈‍⬛","😺","😸"}[opt("pet")]+new String[]{"","🎀","👑"}[opt("hat")];}
    private void react(){
        lastTap=SystemClock.uptimeMillis();
        if(pet!=null){
            pet.setText("😻");
            TextView cat=pet;
            if(motion())cat.animate().translationY(-dp(15)).setDuration(170).withEndAction(()->cat.animate().translationY(0).setDuration(180).start()).start();
            handler.removeCallbacks(walk);handler.postDelayed(walk,1250);
        }
    }
    static boolean motion(){return (Build.VERSION.SDK_INT<26||android.animation.ValueAnimator.areAnimatorsEnabled())&&LiteMode.isEnabled(LiteMode.FLAG_CHAT_BACKGROUND);}
    public static void resume(Activity a){
        if(running!=null)pause(running.activity);
        reload();loadBanner();
        if(SharedConfig.appLocked||SharedConfig.isWaitingForPasscodeEnter)return;
        if((mask&((1<<1)|(1<<4)|(1<<6)|(1<<7)|(1<<8)))==0||a.isFinishing())return;
        running=new YiliLab(a);
        running.attach();
    }
    public static void pause(Activity a){
        YiliLab r=running;
        if(r==null||r.activity!=a)return;
        running=null;r.handler.removeCallbacksAndMessages(null);
        for(View v:new View[]{r.sky,r.pet,r.island})if(v!=null){v.animate().cancel();r.root.removeView(v);}
        NotificationCenter n=NotificationCenter.getInstance(r.account);
        n.removeObserver(r,NotificationCenter.fileLoadProgressChanged);
        n.removeObserver(r,NotificationCenter.messageReceivedByServer);
    }
    private YiliLab(Activity a){
        activity=a;root=a.findViewById(android.R.id.content);
        account=UserConfig.selectedAccount;owner="wrap."+UserConfig.getInstance(account).getClientUserId()+".";
    }
    private void attach(){
        NotificationCenter n=NotificationCenter.getInstance(account);
        if(on(6)){
            sky=new Sky(activity);root.addView(sky,-1,-1);
        }
        if(on(7)){
            pet=new TextView(activity);pet.setVisibility(View.GONE);pet.setTextSize(23);pet.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(62),dp(44),Gravity.LEFT|Gravity.BOTTOM);
            lp.bottomMargin=dp(94);root.addView(pet,lp);
            pet.setOnClickListener(v->react());
            pet.setOnLongClickListener(v->{pet.animate().cancel();handler.removeCallbacks(walk);root.removeView(pet);pet=null;return true;});
            lastTap=SystemClock.uptimeMillis();handler.postDelayed(walk,1100);pet.setText(cat());
        }
        if(on(4)){
            island=new TextView(activity);island.setTextColor(Color.WHITE);island.setTextSize(13);
            island.setMaxWidth(dp(208));island.setSingleLine();island.setEllipsize(android.text.TextUtils.TruncateAt.END);
            island.setGravity(Gravity.CENTER);island.setPadding(dp(13),0,dp(13),0);
            island.setBackground(Theme.createRoundRectDrawable(dp(18),0xef121217));
            island.setVisibility(View.GONE);
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,dp(34),Gravity.TOP|Gravity.CENTER_HORIZONTAL);
            if(opt("island")==1){lp.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;lp.bottomMargin=dp(106);}else lp.topMargin=AndroidUtilities.statusBarHeight+dp(55);root.addView(island,lp);
            island.setOnClickListener(v->{
                if(SharedConfig.appLocked||SharedConfig.isWaitingForPasscodeEnter)return;
                MediaController mc=MediaController.getInstance();
                MessageObject msg=mc.getPlayingMessageObject();
                if(msg!=null&&msg.currentAccount==account&&msg.isMusic()&&!mc.isRecordingAudio()&&VoIPService.getSharedInstance()==null&&SystemClock.uptimeMillis()>=downloadUntil){
                    if(mc.isMessagePaused())mc.playMessage(msg);else mc.pauseMessage(msg);
                }
            });
            island.setOnLongClickListener(v->{root.removeView(island);island=null;return true;});
            n.addObserver(this,NotificationCenter.fileLoadProgressChanged);
        }
        if(on(7)||on(8))n.addObserver(this,NotificationCenter.messageReceivedByServer);
        if(on(1)||on(4)||on(7)||on(8))handler.post(tick);
    }
    private String status(){
        long now=SystemClock.uptimeMillis();
        VoIPService call=VoIPService.getSharedInstance();
        if(call!=null)return "☎  "+time(call.getCallDuration());
        MediaController mc=MediaController.getInstance();
        if(mc.isRecordingAudio()){
            if(recordStart==0)recordStart=now;
            return "🔴  "+time(now-recordStart);
        }
        recordStart=0;
        if(now<downloadUntil)return "↓  "+percent+"%";
        MessageObject m=mc.getPlayingMessageObject();
        return m!=null&&m.currentAccount==account&&m.isMusic()?(mc.isMessagePaused()?"▶  ":"Ⅱ  ")+m.getMusicTitle():"";
    }
    private String time(long millis){return String.format(Locale.US,"%d:%02d",millis/60000,millis/1000%60);}
    public void didReceivedNotification(int id,int a,Object... args){
        if(a!=account||running!=this||SharedConfig.appLocked||SharedConfig.isWaitingForPasscodeEnter)return;
        if(id==NotificationCenter.fileLoadProgressChanged){
            if(args.length>2&&args[1] instanceof Number loaded&&args[2] instanceof Number total&&total.longValue()>5242880){
                percent=Math.min(100,(int)(100.0*loaded.doubleValue()/total.doubleValue()));
                downloadUntil=SystemClock.uptimeMillis()+1500;
            }
        }else if(args.length>3&&args[3] instanceof Number peer){
            if(pet!=null)react();
            if(on(8)&&args[2] instanceof TLRPC.Message msg&&msg.out){
                String base=owner+month()+".";
                SharedPreferences p=prefs();SharedPreferences.Editor ed=p.edit();
                increment(p,ed,base+"chat."+peer.longValue());
                increment(p,ed,base+"hour."+Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
                String text=msg.message;
                if(text!=null)for(int i=0;i<text.length();){
                    int cp=text.codePointAt(i);i+=Character.charCount(cp);
                    if(cp>=0x1f300&&cp<=0x1faff){increment(p,ed,base+"emoji."+cp);break;}
                }
                ed.apply();
            }
        }
    }
    static String month(){return new java.text.SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());}
    static void increment(SharedPreferences p,SharedPreferences.Editor e,String k){e.putInt(k,p.getInt(k,0)+1);}
    private static Bitmap artwork;
    private static int artworkAccount;
    private static String source;
    private static final RectF target=new RectF();
    static void banner(Activity a,android.net.Uri uri){
        String key="banner."+UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        String old=prefs().getString(key,null);
        String next=uri==null?null:uri.toString();
        prefs().edit().putString(key,next).apply();
        if(old!=null&&!old.equals(next)&&!prefs().getAll().containsValue(old)){
            try{a.getContentResolver().releasePersistableUriPermission(android.net.Uri.parse(old),Intent.FLAG_GRANT_READ_URI_PERMISSION);}
            catch(SecurityException ignored){}
        }
        loadBanner();
    }
    private static void loadBanner(){
        String key="banner."+UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        artworkAccount=UserConfig.selectedAccount;
        String next=on(1)?prefs().getString(key,null):null;
        if(Objects.equals(source,next))return;
        source=next;artwork=null;
        if(next==null)return;
        Utilities.globalQueue.postRunnable(()->{
            try{
                android.net.Uri uri=android.net.Uri.parse(next);
                ContentResolver resolver=ApplicationLoader.applicationContext.getContentResolver();
                BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
                try(java.io.InputStream in=resolver.openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
                if(opts.outWidth<=0||opts.outHeight<=0)return;
                opts.inJustDecodeBounds=false;opts.inSampleSize=1;
                while(Math.max(opts.outWidth,opts.outHeight)/(long)opts.inSampleSize>1280)opts.inSampleSize*=2;
                try(java.io.InputStream in=resolver.openInputStream(uri)){
                    Bitmap bitmap=BitmapFactory.decodeStream(in,null,opts);
                    AndroidUtilities.runOnUIThread(()->{if(next.equals(source))artwork=bitmap;});
                }
            }catch(Exception e){FileLog.e(e);}
        });
    }
    private static final Paint ring=new Paint(3);
    private static final int[] frames={0xff37dbc5,0xffff7058,0xffb492ff,0xffffc74c};
    public static void profile(Canvas c,View view,boolean banner){
        if(!on(1)||view.getWidth()==0)return;
        float w=view.getWidth(),h=view.getHeight();
        int color=frames[frameIndex];
        ring.setColor(color);
        if(banner){
            if(artwork!=null&&artworkAccount==UserConfig.selectedAccount){
                float scale=Math.max(w/artwork.getWidth(),h/artwork.getHeight());
                float x=(w-artwork.getWidth()*scale)/2,y=(h-artwork.getHeight()*scale)/2;
                target.set(x,y,w-x,h-y);ring.setAlpha(145);
                c.drawBitmap(artwork,null,target,ring);
                return;
            }
            ring.setStyle(Paint.Style.FILL);ring.setAlpha(36);
            c.drawCircle(w*.2f,h*.05f,w*.52f,ring);
            c.drawCircle(w*.87f,h*.12f,w*.42f,ring);
        }else if(Math.abs(w-h)<dp(6)){
            ring.setStyle(Paint.Style.STROKE);ring.setStrokeWidth(dp(2));
            c.drawCircle(w/2,h/2,w/2-dp(2),ring);
        }
    }
    public static void entrance(View view){
        if(!on(1)||!motion()||opt("nickname")==2)return;
        android.view.animation.Animation animation=opt("nickname")==0?
            new android.view.animation.AlphaAnimation(0,1):
            new android.view.animation.ScaleAnimation(.75f,1,.75f,1,1,.5f,1,.5f);
        animation.setDuration(450);view.startAnimation(animation);
    }
    static final class Sky extends View{
        final Paint paint=new Paint(3);
        final Path path=new Path();
        long tickHour;int hour;
        Sky(Context context){super(context);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        protected void onDraw(Canvas c){
            if(SharedConfig.appLocked||SharedConfig.isWaitingForPasscodeEnter)return;
            int mode=weather;
            if(mode==0){if(tickHour<SystemClock.uptimeMillis()){hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);tickHour=SystemClock.uptimeMillis()+60000;}int h=hour;mode=h<6?3:h<12?1:h<18?4:2;}
            boolean move=motion()&&hasWindowFocus();
            double t=move?SystemClock.uptimeMillis()/1000.:0;
            int w=getWidth(),h=getHeight();if(w==0||h==0)return;
            paint.setStrokeWidth(dp(1));
            if(mode==2){
                paint.setStyle(Paint.Style.STROKE);
                for(int k=0;k<12;k++){
                    path.reset();
                    for(int i=0;i<=40;i++){
                        float x=i/40f,y=(float)(h*(.2+.08*Math.sin(t*.38+x*6+k*.09)+k*.006));
                        if(i==0)path.moveTo(0,y);else path.lineTo(x*w,y);
                    }
                    paint.setStrokeWidth(dp(9));paint.setColor(k<6?0x0c15e7ad:0x0c8855ff);c.drawPath(path,paint);
                }
            }else{
                paint.setStyle(Paint.Style.FILL);
                for(int i=0;i<42;i++){
                    float x=(float)((i*.618%1)*w+dp(12)*Math.sin(i+t)),y=(float)((i*.371+t*(mode==1?.35:mode==3?0:.05)*(1+i%3*.15))%1*h);
                    if(mode==1){paint.setColor(0x6774bfea);c.drawLine(x,y,x-dp(3),y+dp(12),paint);}
                    else if(mode==4){paint.setColor(0x88de7825);c.drawOval(x,y,x+dp(5),y+dp(3),paint);}
                    else {paint.setColor(mode==3?0x99f4d296:0x90dbefff);c.drawCircle(x,y,dp(1+i%2),paint);}
                }
            }
            if(move)postInvalidateDelayed(55);
        }
    }
}
