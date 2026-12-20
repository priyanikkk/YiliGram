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
import android.widget.*;
import android.view.Gravity;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.messenger.R;
import static org.telegram.messenger.LocaleController.getString;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class SeriesBadge extends Drawable {
    private final WeakReference<View> host;
    private static Bitmap photo;
    private final String label;
    private final Paint paint = new Paint(3);
    private final Camera camera = new Camera();
    private final int size;
    private final boolean large;
    private final RectF disk;
    private final Shader rim, enamel;
    private long nextFrame;
    private int opacity = 255;

    public SeriesBadge(View view, String number, boolean compact) {
        this(view,number,compact ? 18 : 24);
    }

    private SeriesBadge(View view,String number,int diameter) {
        host = new WeakReference<>(view);
        large = diameter > 24;
        label = "#" + (number.length()>12 ? number.substring(0,5)+"…"+number.substring(number.length()-5) : number);
        size = dp(diameter);
        if (photo == null) {
            try (java.io.InputStream in = view.getContext().getAssets().open("yili_cat.png")) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 2;
                photo = BitmapFactory.decodeStream(in, null, options);
            } catch (java.io.IOException ignored) {}
        }
        float r = size*.46f;
        disk = new RectF(-r,-r,r,r);
        rim = new LinearGradient(0,-r,0,r,new int[]{0xffffedf7,0xffac547d,0xffffbddb,0xff8d496e},null,Shader.TileMode.CLAMP);
        enamel = new RadialGradient(-r*.3f,-r*.4f,r*1.6f,0xfffff8fc,0xffeda0c9,Shader.TileMode.CLAMP);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(size*.20f);
        if (paint.measureText(label)>size*.77f) paint.setTextSize(paint.getTextSize()*size*.77f/paint.measureText(label));
        setBounds(0,0,size,size);
    }

    @Override public int getIntrinsicWidth(){return size;}
    @Override public int getIntrinsicHeight(){return size;}
    @Override public void setAlpha(int a){opacity=a;}
    @Override public void setColorFilter(ColorFilter f){}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}

    @Override public void draw(Canvas canvas) {
        View view = host.get();
        boolean motion = view != null && view.isShown() && view.hasWindowFocus()
                && LiteMode.isEnabled(LiteMode.FLAG_CHAT_BACKGROUND)
                && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
        long now = SystemClock.uptimeMillis();
        float phase = motion ? now%6000L/6000f : 0f;
        float t = Math.min(1,phase*1.55f);
        float angle = t*t*(3-2*t)*360;
        boolean front = angle<90 || angle>270;
        canvas.save();
        canvas.translate(getBounds().exactCenterX(),getBounds().exactCenterY());
        int layers = large ? 16 : 3;
        paint.setAlpha(opacity);
        paint.setShader(rim);
        for (int i=-layers; i<=layers; i++) {
            camera.save();
            camera.setLocation(0,0,-Math.max(8,size/24f));
            camera.rotateX(-8);
            camera.rotateY(angle);
            camera.translate(0,0,(front ? -i : i)*size*.065f/layers);
            canvas.save();
            camera.applyToCanvas(canvas);
            camera.restore();
            canvas.drawOval(disk,paint);
            if (i==layers) {
                canvas.scale(.946f,.946f);
                paint.setShader(enamel);
                canvas.drawOval(disk,paint);
                paint.setShader(null);
                if (front && photo != null) {
                    canvas.save();
                    canvas.clipPath(circle());
                    canvas.drawBitmap(photo, crop, disk, paint);
                    canvas.restore();
                } else if (large) {
                    canvas.scale(-1,1);
                    paint.setColor(0xff793457);
                    canvas.drawText(label,0,-(paint.ascent()+paint.descent())/2,paint);
                }
            }
            canvas.restore();
        }
        canvas.restore();
        // The large badge shares the star field clock. Coalesce redraws during scrolling.
        if (!large && motion && now >= nextFrame) {
            long delay = t<1 ? 33 : Math.max(34,(long)((1-phase)*6000));
            nextFrame = now + delay - 2;
            view.postInvalidateDelayed(delay);
        }
    }

    private final Rect crop = new Rect(55,19,458,422);
    private final Path clip = new Path();
    private Path circle() {
        if (clip.isEmpty()) clip.addOval(disk, Path.Direction.CW);
        return clip;
    }

    public static CharSequence prefix(View view, CharSequence name, long id) {
        String serial = YiliBadges.number(id);
        if (serial==null || name==null) return name;
        SpannableStringBuilder result = new SpannableStringBuilder("\ufffc ");
        result.setSpan(new ImageSpan(new SeriesBadge(view,serial,true),ImageSpan.ALIGN_BASELINE),0,1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return result.append(name);
    }

    public static void show(View v,String serial,CharSequence owner) {
        android.content.Context context = v.getContext();
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(16),0,dp(16),dp(26));
        View stage = new View(context) {
            final SeriesBadge coin = new SeriesBadge(this,serial,148);
            final Paint stars = new Paint(3);
            @Override protected void onDraw(Canvas c) {
                boolean animate = LiteMode.isEnabled(LiteMode.FLAG_CHAT_BACKGROUND)
                    && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
                double tick = animate ? SystemClock.uptimeMillis()*.002 : 0;
                stars.setColor(Theme.isCurrentThemeDark()?0xffffcce6:0xffae477c);
                for (int i=1;i<=54;i++) {
                    float x=getWidth()*((i*73)%101)/101f, y=getHeight()*((i*i*31)%103)/103f;
                    float glow=(float)(.5+.5*Math.sin(tick+i));
                    stars.setAlpha(45+(int)(140*glow));
                    float r=dp(1+i%4)*(.55f+glow*.45f);
                    c.drawOval(x-r,y-r*.14f,x+r,y+r*.14f,stars);
                    c.drawOval(x-r*.14f,y-r,x+r*.14f,y+r,stars);
                }
                c.translate((getWidth()-coin.size)/2f,(getHeight()-coin.size)/2f);
                coin.draw(c);
                if (animate && isShown() && hasWindowFocus()) postInvalidateDelayed(33);
            }
        };
        body.addView(stage,-1,dp(212));
        TextView tag = row(body,getString(R.string.YiliCat)+" #"+serial,16,0xff501d3a);
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xffffdef0,0xffe6d9ff});
        pill.setCornerRadius(dp(24));
        tag.setBackground(pill);
        tag.setTextIsSelectable(true);
        row(body,owner,22,Theme.getColor(Theme.key_dialogTextBlack));
        row(body,getString(R.string.YiliCollectible),15,Theme.getColor(Theme.key_dialogTextGray));
        ScrollView scroll = new ScrollView(context);
        scroll.addView(body);
        new BottomSheet.Builder(context).setCustomView(scroll).show();
    }

    private static TextView row(LinearLayout body,CharSequence value,int sp,int color) {
        TextView text = new TextView(body.getContext());
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(sp);
        text.setGravity(Gravity.CENTER);
        text.setPadding(dp(14),dp(6),dp(14),dp(6));
        if (sp>15) text.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2,-2);
        lp.topMargin = dp(sp==22?16:4);
        body.addView(text,lp);
        return text;
    }
}
