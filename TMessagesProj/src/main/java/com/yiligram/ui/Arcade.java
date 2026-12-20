package com.yiligram.ui;

import android.app.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static org.telegram.messenger.AndroidUtilities.dp;

final class Arcade extends View implements Runnable {
    final int mode;
    final Random random=new Random();
    final Paint ink=new Paint(3);
    final ArrayList<Integer> snake=new ArrayList<>();
    final boolean[] cells=new boolean[144];
    final TextView label;
    boolean over,paused;
    int score,dx,dy,target,x,y,shape;
    final int[][] pieces={{0,1,12,13},{0,1,2},{0,12,24},{0,12,13},{0,1,12}};
    static void open(Activity a,int type){
        LinearLayout body=new LinearLayout(a);body.setOrientation(1);body.setPadding(dp(16),dp(12),dp(16),0);
        TextView title=new TextView(a);title.setGravity(Gravity.CENTER);title.setTextSize(17);title.setTextColor(0xffc7e9ff);
        body.setBackgroundColor(0xff111624);body.addView(title,-1,dp(54));
        Arcade board=new Arcade(a,type,title);body.addView(board,-1,dp(258));
        LinearLayout controls=new LinearLayout(a);body.addView(controls,-1,dp(54));
        String[] names=type==1?new String[]{"←","↻","↓","→"}:new String[]{"←","↑","↓","→"};
        if(type!=2)for(int i=0;i<4;i++){
            int action=i;Button b=new Button(a);b.setText(names[i]);b.setOnClickListener(v->board.key(action));
            controls.addView(b,new LinearLayout.LayoutParams(0,-1,1));
        }else{Button b=new Button(a);b.setText("Нажимай на цветные клетки");controls.addView(b,-1,-1);b.setEnabled(false);}
        new AlertDialog.Builder(a).setView(body).setPositiveButton("Закрыть",null).show();
    }
    Arcade(Activity a,int type,TextView t){super(a);mode=type;label=t;setOnClickListener(v->{if(over)reset();else if(mode!=2){paused=!paused;update();}});reset();}
    void reset(){
        snake.clear();snake.add(77);snake.add(76);Arrays.fill(cells,false);dx=1;dy=0;score=0;over=paused=false;spawn();update();
    }
    void spawn(){
        if(mode==0&&snake.size()==144){over=true;return;}
        do{target=random.nextInt(144);}while(mode==0&&snake.contains(target));
        x=4;y=0;shape=random.nextInt(pieces.length);if(mode==1&&!fits(x,y,shape))over=true;
    }
    boolean fits(int col,int row,int piece){
        for(int p:pieces[piece])if(col<0||col+p%12>=12||row+p/12>=12||cells[row*12+col+p])return false;
        return true;
    }
    void key(int k){
        if(over){reset();removeCallbacks(this);postDelayed(this,1500);return;}if(paused)return;
        if(mode==0){
            int a=k==0?-1:k==3?1:0,b=k==1?-1:k==2?1:0;
            if(snake.get(0)+a+12*b!=snake.get(1)){dx=a;dy=b;}
        }else{
            int next=k==1?(shape==1?2:shape==2?1:shape==3?4:shape==4?3:0):shape;
            int col=x+(k==0?-1:k==3?1:0);
            if(fits(col,y,next)){x=col;shape=next;}
            if(k==2)drop();update();
        }
    }
    void drop(){
        if(fits(x,y+1,shape)){y++;return;}
        for(int p:pieces[shape])cells[y*12+x+p]=true;
        score++;
        for(int i=11;i>=0;i--){
            boolean full=true;
            for(int j=0;j<12;j++)full&=cells[i*12+j];
            if(full){System.arraycopy(cells,0,cells,12,i*12);Arrays.fill(cells,0,12,false);score+=12;i++;}
        }
        spawn();
    }
    public void run(){
        if(!isAttachedToWindow()||!YiliLab.on(2))return;
        if(!paused&&!over&&hasWindowFocus()){
            if(mode==0){
                int head=snake.get(0),to=head+dx+12*dy;
                if(to<0||to>=144||head%12+dx<0||head%12+dx>=12||snake.contains(to))over=true;
                else{snake.add(0,to);if(to==target){score++;spawn();}else snake.remove(snake.size()-1);}
            }else if(mode==1)drop();else over=true;
            update();
        }
        if(!over)postDelayed(this,mode==0?325:mode==1?530:1500);
    }
    void update(){
        if(score>YiliLab.opt("high"+mode))YiliLab.prefs().edit().putInt("high"+mode,score).apply();
        label.setText(over?"Ещё раз • нажми на поле":paused?"Пауза":"Счёт "+score+"   ·   Рекорд "+YiliLab.opt("high"+mode)+(score>=5?"  🏆":""));
        invalidate();
    }
    protected void onAttachedToWindow(){super.onAttachedToWindow();postDelayed(this,1500);}
    protected void onDetachedFromWindow(){removeCallbacks(this);super.onDetachedFromWindow();}
    float unit(){return Math.min(getWidth(),getHeight())/12f;}
    public boolean onTouchEvent(MotionEvent e){
        if(mode!=2||over){
            if(over&&e.getAction()==MotionEvent.ACTION_UP){reset();removeCallbacks(this);postDelayed(this,1500);return true;}
            return super.onTouchEvent(e);
        }
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            float d=unit();int col=(int)((e.getX()-getWidth()/2f)/d+6),row=(int)((e.getY()-getHeight()/2f)/d+6);
            if(col==target%12&&row==target/12){score++;spawn();removeCallbacks(this);postDelayed(this,Math.max(500,1500-score*25));update();}
        }
        return true;
    }
    protected void onDraw(Canvas c){
        float d=unit();c.translate(getWidth()/2f-6*d,getHeight()/2f-6*d);
        for(int i=0;i<144;i++){
            boolean hot=mode!=1&&i==target;
            boolean fill=mode==0?snake.contains(i):cells[i];
            if(mode==1)for(int p:pieces[shape])fill|=i==y*12+x+p;
            ink.setColor(hot?0xffff785d:fill?0xff61e7ca:0xff232c40);
            float l=i%12*d,t=i/12*d;c.drawRoundRect(l+1,t+1,l+d-1,t+d-1,d*.2f,d*.2f,ink);
        }
    }
}
