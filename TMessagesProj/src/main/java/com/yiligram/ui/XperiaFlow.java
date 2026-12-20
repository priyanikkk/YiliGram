package com.yiligram.ui;

import android.graphics.*;

/** Chat backdrop. Geometry is normalized so rotation and keyboard resizing reuse the same paths. */
final class XperiaFlow {
    static final Typeface title = Typeface.create("sans-serif-light", Typeface.NORMAL);
    private static final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path[] waves = new Path[32];
    private static final Shader day = gradient(0xff163d83,0xff197fc5,0xff219eaf);
    private static final Shader night = gradient(0xff07142e,0xff142e54,0xff05313d);
    private static final Shader light = new LinearGradient(0,0,1000,0,
        new int[]{0xff59efff,0xffe1fbff,0xffb7adff,0xff77deff},null,Shader.TileMode.CLAMP);

    private static Shader gradient(int a,int b,int c) {
        return new LinearGradient(0,0,360,1000,new int[]{a,b,c},null,Shader.TileMode.CLAMP);
    }

    static {
        for (int i=0;i<waves.length;i++) {
            float t=i/31f;
            Path path=waves[i]=new Path();
            path.moveTo(-20,260+330*t);
            path.cubicTo(330,720-180*t,590,160+630*t,1020,550-310*t);
        }
    }

    static void draw(Canvas canvas,int width,int height,boolean dark) {
        canvas.save();
        canvas.scale(width/1000f,height/1000f);
        brush.setShader(dark ? night : day);
        brush.setAlpha(255);
        brush.setStyle(Paint.Style.FILL);
        canvas.drawRect(0,0,1000,1000,brush);
        brush.setShader(light);
        brush.setStyle(Paint.Style.STROKE);
        for (int i=0;i<waves.length;i++) {
            brush.setAlpha((dark?1:2)*(i==0 || i==31 ? 60 : 11+i%6));
            brush.setStrokeWidth(i%8==0 ? 1.8f : .8f);
            canvas.drawPath(waves[i],brush);
        }
        canvas.restore();
    }
}
