package com.yiligram.ui;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.View;
import java.lang.ref.WeakReference;
import org.telegram.messenger.LiteMode;
import org.telegram.ui.ActionBar.AlertDialog;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class SeriesBadge extends Drawable {
    private final WeakReference<View> host;
    private final String label;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mark = new Path();
    private final Camera camera = new Camera();
    private final int size, width;
    private int opacity = 255;

    public SeriesBadge(View view, String number, boolean compact) {
        host = new WeakReference<>(view);
        label = compact ? "" : "#" + (number.length() > 6 ? number.substring(0,3) + "…" + number.substring(number.length()-2) : number);
        size = dp(compact ? 17 : 22);
        paint.setTypeface(Typeface.create("monospace", Typeface.BOLD));
        paint.setTextSize(dp(11));
        width = compact ? size : size + dp(5) + (int)Math.ceil(paint.measureText(label));
        float r = size * .5f;
        mark.moveTo(-.92f*r,-.68f*r);
        mark.lineTo(-.36f*r,-.68f*r);
        mark.lineTo(0,-.17f*r);
        mark.lineTo(.64f*r,-.95f*r);
        mark.lineTo(.89f*r,-.61f*r);
        mark.lineTo(.22f*r,.23f*r);
        mark.lineTo(.22f*r,.67f*r);
        mark.lineTo(-.22f*r,.91f*r);
        mark.lineTo(-.22f*r,.23f*r);
        mark.close();
        setBounds(0,0,width,size);
    }

    @Override public int getIntrinsicWidth(){return width;}
    @Override public int getIntrinsicHeight(){return size;}
    @Override public void setAlpha(int a){opacity=a;}
    @Override public void setColorFilter(ColorFilter f){}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}

    @Override public void draw(Canvas canvas) {
        View view = host.get();
        boolean motion = view != null && view.isShown() && view.hasWindowFocus()
                && LiteMode.isEnabled(LiteMode.FLAG_CHAT_BACKGROUND)
                && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
        float phase = motion ? SystemClock.uptimeMillis()%4800L/4800f : 0f;
        float t = Math.min(1,phase*2);
        float angle = t*t*(3-2*t)*360;
        boolean red = NothingStyle.enabled;
        canvas.save();
        canvas.translate(getBounds().left,getBounds().top);
        if (!label.isEmpty()) {
            paint.setColor(red ? 0xffb91b17 : 0xff183c63);
            paint.setAlpha(opacity);
            canvas.drawRoundRect(0,0,width,size,size/2f,size/2f,paint);
            paint.setColor(Color.WHITE);
            paint.setAlpha(opacity);
            canvas.drawText(label,size,size/2f-(paint.ascent()+paint.descent())/2,paint);
        }
        canvas.translate(size*.5f,size*.5f);
        if (!label.isEmpty()) canvas.scale(.79f,.79f);
        float light = Math.abs((float)Math.cos(Math.toRadians(angle)));
        boolean front = Math.cos(Math.toRadians(angle)) >= 0;
        for(int i=-4;i<=4;i++) {
            camera.save();
            camera.rotateX(-10);
            camera.rotateY(angle);
            camera.translate(0,0,(front ? -i : i)*size*.029f);
            canvas.save();
            camera.applyToCanvas(canvas);
            camera.restore();
            int face = red ? (label.isEmpty()?0xfffa4134:0xffffe8d9) : Color.rgb(70+(int)(90*light),188+(int)(54*light),255);
            paint.setColor(i==4 ? face : (red ? 0xff9f1812 : 0xff2460bf));
            paint.setAlpha(opacity);
            canvas.drawPath(mark,paint);
            canvas.restore();
        }
        canvas.restore();
        if (motion) view.postInvalidateDelayed(t<1 ? 33 : Math.max(34,(long)((1-phase)*4800)));
    }

    public static CharSequence prefix(View view, CharSequence name, long id) {
        String serial = YiliBadges.number(id);
        if (serial==null || name==null) return name;
        SpannableStringBuilder result = new SpannableStringBuilder("\ufffc ");
        result.setSpan(new ImageSpan(new SeriesBadge(view,serial,true),ImageSpan.ALIGN_BASELINE),0,1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return result.append(name);
    }

    public static void show(View v,String serial) {
        new AlertDialog.Builder(v.getContext()).setTitle("YiliGram")
            .setMessage("YiliGram  •  #" + serial).setPositiveButton("OK",null).show();
    }
}
