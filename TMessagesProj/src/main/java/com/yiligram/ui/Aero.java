package com.yiligram.ui;

import android.graphics.*;
import android.view.View;
import java.io.InputStream;
import org.telegram.messenger.*;
import org.telegram.ui.ActionBar.Theme;
import static org.telegram.messenger.AndroidUtilities.dp;

/** Photo sources (CC0): commons.wikimedia.org/wiki/File:Frutiger_Aero_(1).jpg
 * and commons.wikimedia.org/wiki/File:Frutiger_Aero_Bubbles_And_Grass.jpg. */
public final class Aero {
    public static volatile boolean on, meadow;
    public static final Typeface normal=Typeface.create("sans-serif",0);
    public static final Typeface bold=Typeface.create("sans-serif-medium",0);
    private static volatile Bitmap photo;
    private static int generation;
    public static void configure(boolean enable,boolean grass){
        on=enable;meadow=grass;
        int token=++generation;
        if(!enable){photo=null;return;}
        Utilities.globalQueue.postRunnable(()->{
            try(InputStream in=ApplicationLoader.applicationContext.getAssets().open(grass?"aero_meadow.jpg":"aero_lagoon.jpg")){
                BitmapFactory.Options opts=new BitmapFactory.Options();
                opts.inPreferredConfig=Bitmap.Config.RGB_565;
                Bitmap result=BitmapFactory.decodeStream(in,null,opts);
                AndroidUtilities.runOnUIThread(()->{
                    if(token!=generation)return;
                    photo=result;
                    if(org.telegram.ui.LaunchActivity.getLastFragment()!=null){
                        View root=org.telegram.ui.LaunchActivity.getLastFragment().getFragmentView();
                        if(root!=null)root.invalidate();
                    }
                });
            }catch(java.io.IOException ex){FileLog.e(ex);}
        });
    }
    private static final class Tools {
        final Paint p=new Paint(3);
        final RectF rect=new RectF();
        final Matrix matrix=new Matrix();
        final LinearGradient[] shades={
            gradient(0xffa4efff,0xff38bee7,0xff078abd,0xff126798,0xff40c4e7),
            gradient(0xfffcffff,0xffdcf7ff,0xffb6e8fa,0xffa3ddfd,0xffe6fbff),
            gradient(0xfffaffed,0xffe6ffb1,0xffc7f782,0xffa0e35a,0xffe0ffab),
            gradient(0xfaffffff,0xf2eefaff,0xf0dcf3fc,0xf2d1edfa,0xfaffffff),
            gradient(0xffc6fdff,0xff6ed2ff,0xff0a9fd0,0xff006aa9,0xff77ebff),
            gradient(0xffecffb8,0xffa4e935,0xff61b919,0xff3b9102,0xffb1fa4a),
            gradient(0xff569dec,0xff80dfff,0xff83e7fa,0xff2e9fb7,0xff61c879),
            gradient(0xfffffede,0xffffda77,0xffffae23,0xffda700a,0xffffe576)
        };
        static LinearGradient gradient(int... colors){
            return new LinearGradient(0,0,0,1,colors,new float[]{0,.39f,.46f,.83f,1},Shader.TileMode.CLAMP);
        }
        void fill(int type,float top,float height,int alpha){
            matrix.setScale(1,Math.max(1,height));matrix.postTranslate(0,top);
            shades[type].setLocalMatrix(matrix);
            p.setShader(shades[type]);p.setStyle(Paint.Style.FILL);p.setAlpha(alpha);
        }
        void plain(int color){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);}
    }
    private static final ThreadLocal<Tools> pool=new ThreadLocal<Tools>(){
        protected Tools initialValue(){return new Tools();}
    };
    public static void wallpaper(Canvas c,int w,int h){
        if(w<=0||h<=0)return;
        Tools t=pool.get();Bitmap image=photo;
        if(image!=null){
            float scale=Math.max(w/(float)image.getWidth(),h/(float)image.getHeight());
            float x=(w-image.getWidth()*scale)/2,y=(h-image.getHeight()*scale)/2;
            t.rect.set(x,y,w-x,h-y);t.plain(Color.WHITE);c.drawBitmap(image,null,t.rect,t.p);
        }else{t.fill(6,0,h,255);c.drawRect(0,0,w,h,t.p);}
        c.drawColor(0x18025283);
    }
    public static void pane(Canvas c,float l,float top,float r,float b,float radius,int style){
        if(r<=l||b<=top)return;
        Tools t=pool.get();
        t.fill(style,top,b-top,255);
        c.drawRoundRect(l,top,r,b,radius,radius,t.p);
        t.plain(0xbbffffff);t.p.setStyle(Paint.Style.STROKE);t.p.setStrokeWidth(dp(1));
        c.drawRoundRect(l+1,top+1,r-1,b-1,radius,radius,t.p);
    }
    public static void bubble(Canvas c,Path path,Rect bounds,boolean out,boolean selected,int opacity){
        Tools t=pool.get();
        t.fill(out?2:1,bounds.top,bounds.height(),opacity);
        c.drawPath(path,t.p);
        if(selected){t.plain(0x380074ad);t.p.setAlpha(opacity/5);c.drawPath(path,t.p);}
        t.plain(out?0xff508b26:0xff2788b0);t.p.setAlpha(opacity*3/4);
        t.p.setStrokeWidth(dp(1));t.p.setStyle(Paint.Style.STROKE);c.drawPath(path,t.p);
        c.save();c.clipPath(path);
        t.plain(0xffffffff);t.p.setAlpha(opacity*2/3);
        t.rect.set(bounds.left+dp(8),bounds.top+dp(3),bounds.right-dp(8),bounds.top+dp(10));
        c.drawOval(t.rect,t.p);c.restore();
    }
    public static void bar(Canvas c,int w,int h){
        pane(c,-2,-2,w+2,h,0,0);
        Tools t=pool.get();t.plain(0x32ffffff);
        t.rect.set(-w*.1f,-h*.87f,w*1.1f,h*.53f);c.drawOval(t.rect,t.p);
        for(int i=0;i<8;i++){
            float r=dp(3+i%4*2),x=w*(.58f+i*.052f),y=h*(.2f+.17f*((3*i)%4));
            t.plain(0x47ffffff);t.p.setStyle(Paint.Style.STROKE);t.p.setStrokeWidth(dp(1));c.drawCircle(x,y,r,t.p);
            t.plain(0x70ffffff);c.drawCircle(x-r*.35f,y-r*.4f,r*.25f,t.p);
        }
    }
    public static void row(Canvas c,int w,int h){
        pane(c,dp(5),dp(1),w-dp(5),h-dp(1),dp(11),3);
    }
    public static void toggle(Canvas c,int w,int h,float progress){
        float r=Math.min(w*.24f,h*.46f),cx=r+progress*(w-2*r);
        pane(c,0,h/2f-r,w,h/2f+r,r,progress>.5?5:0);
        pane(c,cx-r+2,h/2f-r+2,cx+r-2,h/2f+r-2,r,3);
    }
    public static void gem(Canvas c,int w,int h,int style){
        float r=Math.min(w,h)*.39f;
        pane(c,w/2f-r,h/2f-r,w/2f+r,h/2f+r,r,style);
    }
}
