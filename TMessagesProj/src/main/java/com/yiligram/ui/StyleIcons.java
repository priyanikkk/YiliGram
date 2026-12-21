package com.yiligram.ui;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import org.telegram.messenger.R;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class StyleIcons extends Drawable {
    public static final Typeface body=Typeface.create("sans-serif-condensed",Typeface.NORMAL);
    public static final Typeface strong=Typeface.create("sans-serif-condensed",Typeface.BOLD);
    private final Paint stroke=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final class Pearl extends Drawable {
        final int shade;
        Pearl(int id){ shade = id==R.drawable.ic_ab_back ? 5 : new int[]{4,5,7}[(id & Integer.MAX_VALUE)%3]; }
        public void draw(Canvas c){
            if (Aero.on) Aero.gem(c,getBounds().width(),getBounds().height(),shade);
        }
        public void setAlpha(int a){}
        public void setColorFilter(ColorFilter f){}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    private final Path path;
    private final boolean back;
    private final boolean dots;
    private StyleIcons(String data,int id){
        back=id==R.drawable.ic_ab_back;
        dots=id==R.drawable.ic_ab_other;
        path=androidx.core.graphics.PathParser.createPathFromPathData(data);
        stroke.setStyle(dots?Paint.Style.FILL:Paint.Style.STROKE);
        stroke.setStrokeWidth(1.65f);
        stroke.setColor(Color.WHITE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setStrokeCap(Paint.Cap.ROUND);
    }
    public static boolean apply(ImageView view,int id){
        if (Aero.on && id!=0) {
            view.setBackground(new Pearl(id));
            return false;
        }
        if (view.getBackground() instanceof Pearl) view.setBackground(null);
        if(!NothingStyle.xperia||id==0)return false;
        String s;
        if(id==R.drawable.ic_ab_back)s="M20 4 L4 12 L20 20 Z";
        else if(id==R.drawable.ic_ab_other)s="M10.5 3h3v3h-3z M10.5 10.5h3v3h-3z M10.5 18h3v3h-3z";
        else if(id==R.drawable.ic_ab_done)s="M3 13L9 19L21 5";
        else if(id==R.drawable.msg_search)s="M17 10A7 7 0 1 1 3 10A7 7 0 1 1 17 10 M15 15L22 22";
        else if(id==R.drawable.msg_edit)s="M4 16L16 4L20 8L8 20L3 21Z M13 7L17 11";
        else if(id==R.drawable.msg_contacts)s="M3 3H21V21H3Z M15 9A3 3 0 1 1 9 9A3 3 0 1 1 15 9 M6 18Q12 10 18 18";
        else if(id==R.drawable.msg_settings)s="M3 6H21M3 12H21M3 18H21 M7 4V8M16 10V14M10 16V20";
        else if(id==R.drawable.msg_delete)s="M4 6H20M9 3H15M6 6L7 21H17L18 6M10 10V17M14 10V17";
        else if(id==R.drawable.msg_discussion)s="M3 4H21V17H11L6 21V17H3ZM7 9H17M7 12H14";
        else if(id==R.drawable.msg_info)s="M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12 M12 11V17M12 7V8";
        else return false;
        StyleIcons icon=new StyleIcons(s,id);
        icon.setAutoMirrored(icon.back);
        view.setImageDrawable(icon);
        return true;
    }
    public void draw(Canvas c){
        Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
        if(back&&org.telegram.messenger.LocaleController.isRTL){c.translate(24,0);c.scale(-1,1);}
        c.drawPath(path,stroke);c.restore();
    }
    public int getIntrinsicWidth(){return dp(24);}
    public int getIntrinsicHeight(){return dp(24);}
    public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    public void setAlpha(int a){stroke.setAlpha(a);invalidateSelf();}
    public void setColorFilter(ColorFilter f){stroke.setColorFilter(f);invalidateSelf();}
}
