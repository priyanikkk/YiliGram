package com.yiligram.ui;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import org.json.JSONObject;
import org.json.JSONArray;
import org.telegram.messenger.*;
import org.telegram.messenger.MediaController;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.ThemeActivity;
import org.telegram.ui.LaunchActivity;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class LabActivity extends BaseFragment {
    private static final String[] descriptions={"Акцент, шрифт, форма сообщений и пресеты","Рамка аватара, баннер и музыка","Три игры и личные рекорды","Очередь, обложка, таймер и звук","Музыка, загрузки от 5 МБ, звонки и запись","Плагины, оформление и иконки","Погода и эффекты по времени суток","Кот на экране и реакции на отправку","Статистика отправки на этом устройстве","Шесть классических палитр Android и Metro"};
    private static final String[] keys={"accent","font","radius"};
    private static final int[] limits={6,4,4};
    private Activity a;
    private int scrollY;
    private static final Handler timer=new Handler(Looper.getMainLooper());
    private static final Runnable sleep=()->{
        MediaController mc=MediaController.getInstance();
        MessageObject track=mc.getPlayingMessageObject();
        if(YiliLab.on(3)&&track!=null&&track.isMusic())mc.pauseMessage(track);
    };
    public View createView(Context context){
        a=getParentActivity();
        actionBar.setTitle("YiliGram  0.5.0");
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setActionBarMenuOnItemClick(new org.telegram.ui.ActionBar.ActionBar.ActionBarMenuOnItemClick(){
            public void onItemClick(int id){if(id==-1)finishFragment();}
        });
        ScrollView scroll=new ScrollView(context);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout content=new LinearLayout(context);content.setOrientation(1);content.setPadding(dp(12),dp(12),dp(12),dp(104));
        scroll.addView(content);
        TextView hint=text(context,"Включите модуль и нажмите на его название для настройки. Оформление Studio и Retro переключается по очереди.",14,false);
        hint.setPadding(dp(8),dp(6),dp(8),dp(16));content.addView(hint);
        for(int i=0;i<10;i++){
            int id=i;
            LinearLayout row=new LinearLayout(context);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(16),dp(13),dp(14),dp(13));
            GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(18));bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));row.setBackground(bg);
            LinearLayout copy=new LinearLayout(context);copy.setOrientation(1);
            copy.addView(text(context,"Yili "+YiliLab.names[i],17,true));
            copy.addView(text(context,descriptions[i],13,false));
            row.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
            Switch toggle=new Switch(context);toggle.setChecked(YiliLab.on(i));toggle.setContentDescription(YiliLab.names[i]);
            row.addView(toggle,-2,dp(48));
            toggle.setOnCheckedChangeListener((v,checked)->{
                int mask=YiliLab.opt("mask");
                if(checked&&(id==0||id==9))mask&=~513;
                mask=checked?mask|(1<<id):mask&~(1<<id);
                YiliLab.prefs().edit().putInt("mask",mask).apply();
                if(id==3&&!checked)timer.removeCallbacks(sleep);
                refresh();
            });
            row.setOnClickListener(v->{if(!YiliLab.on(id))toggle.performClick();else open(id);});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);content.addView(row,lp);
        }
        scroll.post(()->scroll.scrollTo(0,scrollY));
        return fragmentView=scroll;
    }
    private TextView text(Context c,String s,int size,boolean title){
        TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        if(title)t.setTypeface(Typeface.DEFAULT_BOLD);else t.setAlpha(.73f);
        return t;
    }
    private void refresh(){
        if(fragmentView!=null)scrollY=fragmentView.getScrollY();
        YiliLab.reload();if(a instanceof LaunchActivity)YiliLab.resume(a);
        Theme.refreshThemeColors(true,true);
        if(getParentLayout()!=null)getParentLayout().rebuildFragments(INavigationLayout.REBUILD_FLAG_REBUILD_LAST);
    }
    private void toast(String text){Toast.makeText(a,text,Toast.LENGTH_SHORT).show();}
    private interface Pick{void select(int value);}
    private void menu(String name,String[] labels,Pick pick){
        new AlertDialog.Builder(a).setTitle(name).setItems(labels,(d,i)->pick.select(i)).setNegativeButton("Назад",null).show();
    }
    private void option(String name,String key,String... values){
        new AlertDialog.Builder(a).setTitle(name).setSingleChoiceItems(values,YiliLab.opt(key),(d,i)->{
            d.dismiss();YiliLab.prefs().edit().putInt(key,i).apply();refresh();
        }).show();
    }
    private void open(int id){
        switch(id){
            case 0:menu("Yili Studio",new String[]{"Цвет","Шрифт","Углы сообщений","Иконки","Нижняя панель","Экспорт пресета","Импорт пресета"},i->{
                switch(i){
                    case 0:option("Цвет","accent","Сапфир","Ирис","Мята","Малина","Янтарь","Графит");break;
                    case 1:option("Шрифт","font","По умолчанию","С засечками","Моноширинный","Тонкий");break;
                    case 2:option("Радиус","radius","17 dp","6 dp","12 dp","20 dp");break;
                    case 3:icons();break;
                    case 4:presentFragment(new com.exteragram.messenger.preferences.appearance.AppNavigationPreferencesActivity());break;
                    default:Intent file=new Intent(i==5?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
                        file.addCategory(Intent.CATEGORY_OPENABLE);file.setType("application/json");
                        if(i==5)file.putExtra(Intent.EXTRA_TITLE,"YiliStudio.json");
                        startActivityForResult(file,8700+i);
                }
            });break;
            case 1:menu("Yili Profile · на устройстве",new String[]{"Рамка и баннер","Эффект имени","Мой значок","Last.fm / stats.fm","Свой баннер","Вернуть стандартный баннер"},i->{
                if(i==0)option("Оформление","frame","Полярное сияние","Закат","Лаванда","Золото");
                if(i==1)option("Имя","nickname","Плавное появление","Увеличение","Без эффекта");
                if(i==2){String nr=YiliBadges.number(UserConfig.getInstance(currentAccount).getClientUserId());
                    if(nr==null)toast("Пока нет номерного значка");else SeriesBadge.show(fragmentView,nr,"YiliGram");}
                if(i==3)presentFragment(new com.exteragram.messenger.nowplaying.ui.SetupNowPlayingActivity());
                if(i==4)startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),8710);
                if(i==5)YiliLab.banner(a,null);
            });break;
            case 2:String[] games={"Змейка","Блоки","Реакция"};
                for(int k=0;k<3;k++)games[k]+="    ·    "+YiliLab.opt("high"+k)+(YiliLab.opt("high"+k)>=5?" 🏆":"");
                menu("Yili Arcade",games,i->Arcade.open(a,i));break;
            case 3:music();break;
            case 4:option("Капсула · удерживайте, чтобы скрыть","island","Сверху","Внизу");break;
            case 5:menu("Yili Store",new String[]{"Плагины и обновления","Репозитории плагинов","Темы","Иконки","Шрифты и эффекты"},i->{
                if(i==0)presentFragment(new com.exteragram.messenger.plugins.ui.PluginsActivity());
                if(i==1)try{presentFragment((BaseFragment)Class.forName("com.exteragram.messenger.plugins.catalog.ui.PluginRepositoriesActivity").getConstructor().newInstance());}
                    catch(ReflectiveOperationException ex){toast("Каталог недоступен в этой сборке");}
                if(i==2)presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_THEMES_BROWSER));
                if(i==3)icons();
                if(i==4)menu("Коллекции",new String[]{"Шрифты","Эффекты"},k->{
                    if(!YiliLab.on(k==0?0:6)){toast(k==0?"Включите Studio":"Включите Atmosphere");return;}
                    if(k==0)option("Шрифт","font","По умолчанию","С засечками","Моноширинный","Тонкий");else open(6);
                });
            });break;
            case 6:option("Yili Atmosphere","sky","По времени суток","Дождь","Северное сияние","Звёзды","Осень","Снег");break;
            case 7:menu("Yili Pet",new String[]{"Выбрать кота","Аксессуар"},i->{
                if(i==0)option("Кот","pet","Рыжий","Чёрный","Улыбка","Весельчак");else option("Аксессуар","hat","Без аксессуара","Бант","Корона");
            });break;
            case 8:wrapped();break;
            case 9:option("Yili Retro · палитры","retro","TouchWiz","Sense","Xperia Z","KitKat","Lollipop","Metro");break;
        }
    }
    private void icons(){presentFragment(new com.exteragram.messenger.icons.ui.IconPacksActivity());}
    @Override public void onActivityResultFragment(int code,int result,Intent data){
        super.onActivityResultFragment(code,result,data);
        if(code==8710&&currentAccount==UserConfig.selectedAccount&&result==Activity.RESULT_OK&&data!=null&&data.getData()!=null&&a!=null){
            try{
                a.getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);
                YiliLab.banner(a,data.getData());
            }catch(SecurityException ex){toast("Выберите локальное изображение");}
            return;
        }
        if((code!=8705&&code!=8706)||result!=Activity.RESULT_OK||data==null||data.getData()==null||a==null)return;
        ContentResolver resolver=a.getContentResolver();
        Utilities.globalQueue.postRunnable(()->{
            try{
                if(code==8705){
                    JSONObject json=new JSONObject();for(String k:keys)json.put(k,YiliLab.opt(k));
                    try(OutputStream out=resolver.openOutputStream(data.getData(),"wt")){out.write(json.toString().getBytes("UTF-8"));}
                }else{
                    ByteArrayOutputStream buf=new ByteArrayOutputStream();
                    try(InputStream in=resolver.openInputStream(data.getData())){int b;while((b=in.read())!=-1){if(buf.size()>=4096)throw new IOException();buf.write(b);}}
                    JSONObject json=new JSONObject(buf.toString("UTF-8"));
                    SharedPreferences.Editor ed=YiliLab.prefs().edit();
                    for(int i=0;i<keys.length;i++){int v=json.getInt(keys[i]);if(v<0||v>=limits[i])throw new IOException();ed.putInt(keys[i],v);}
                    ed.apply();
                }
                AndroidUtilities.runOnUIThread(()->{if(getParentActivity()!=null){toast("Готово");if(code==8706)refresh();}});
            }catch(Exception ex){AndroidUtilities.runOnUIThread(()->{if(getParentActivity()!=null)toast("Проверьте файл пресета");});}
        });
    }
    private void music(){
        MediaController mc=MediaController.getInstance();
        menu("Yili Music",new String[]{"Открыть проигрыватель","Очередь","Таймер сна","Системный эквалайзер","Скачать текущий трек","Визуализатор","Мои плейлисты","Добавить текущий трек"},i->{
            if(i==2){menu("Выключить музыку через",new String[]{"15 минут","30 минут","60 минут","Отменить"},k->{
                timer.removeCallbacks(sleep);if(k<3)timer.postDelayed(sleep,(15L<<k)*60000);toast(k<3?"Таймер включён":"Таймер выключен");});return;}
            if(i==3){try{a.startActivity(new Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL)
                .putExtra(android.media.audiofx.AudioEffect.EXTRA_PACKAGE_NAME,a.getPackageName()));}catch(ActivityNotFoundException ex){toast("В системе нет эквалайзера");}return;}
            if(i==6){playlists(null);return;}
            MessageObject current=mc.getPlayingMessageObject();
            if(current==null||!current.isMusic()||current.currentAccount!=currentAccount){toast("Сначала запустите трек в чате");return;}
            if(i==7){playlists(current);return;}
            if(i==5)visualize(mc);
            if(i==0)new com.exteragram.messenger.player.MusicPlayerSheet(a,null).show();
            if(i==4&&current.getDocument()!=null)FileLoader.getInstance(currentAccount).loadFile(current.getDocument(),current,FileLoader.PRIORITY_NORMAL,0);
            if(i==1){
                ArrayList<MessageObject> list=new ArrayList<>(mc.getPlaylist());
                String[] titles=new String[list.size()];for(int k=0;k<titles.length;k++)titles[k]=list.get(k).getMusicTitle();
                menu("Очередь",titles,k->mc.playMessage(list.get(k)));
            }
        });
    }
    private void playlists(MessageObject song){
        long accountId=getUserConfig().getClientUserId();
        if(accountId==0)return;
        if(song!=null&&(song.getId()<=0||song.scheduled||DialogObject.isEncryptedDialog(song.getDialogId()))){
            toast("Выберите опубликованный трек из обычного чата");return;
        }
        String prefix="playlist."+accountId+".";
        ArrayList<String> names=new ArrayList<>();
        for(String k:YiliLab.prefs().getAll().keySet())if(k.startsWith(prefix))names.add(k.substring(prefix.length()));
        Collections.sort(names);
        if(song!=null)names.add(0,"＋ Новый плейлист");
        if(names.isEmpty()){toast("Сначала добавьте трек во время воспроизведения");return;}
        menu("Мои плейлисты",names.toArray(new String[0]),index->{
            if(song!=null&&index==0){
                EditText title=new EditText(a);title.setSingleLine();title.setHint("Название");
                title.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(48)});
                new AlertDialog.Builder(a).setTitle("Новый плейлист").setView(title).setPositiveButton("Добавить",(d,i)->{
                    String name=title.getText().toString().trim();
                    if(!name.isEmpty())saveSong(prefix+name,song);
                }).setNegativeButton("Отмена",null).show();
                return;
            }
            String key=prefix+names.get(index);
            if(song!=null){saveSong(key,song);return;}
            menu(names.get(index),new String[]{"Выбрать трек","Удалить плейлист"},action->{
                if(action==1){
                    new AlertDialog.Builder(a).setMessage("Удалить плейлист с устройства?").setPositiveButton("Удалить",(d,i)->YiliLab.prefs().edit().remove(key).apply()).setNegativeButton("Назад",null).show();
                    return;
                }
                MessagesStorage db=MessagesStorage.getInstance(currentAccount);
                db.getStorageQueue().postRunnable(()->{
                    ArrayList<org.telegram.tgnet.TLRPC.Message> messages=new ArrayList<>();
                    try{
                        JSONArray tracks=new JSONArray(YiliLab.prefs().getString(key,"[]"));
                        for(int k=0;k<tracks.length();k++){
                            JSONArray ref=tracks.getJSONArray(k);
                            long dialog=ref.getLong(0);
                            if(DialogObject.isEncryptedDialog(dialog))continue;
                            org.telegram.tgnet.TLRPC.Message msg=db.getMessage(dialog,ref.getInt(1));
                            if(msg!=null){msg.dialog_id=dialog;messages.add(msg);}
                        }
                    }catch(Exception e){FileLog.e(e);}
                    AndroidUtilities.runOnUIThread(()->{
                        if(getParentActivity()==null||currentAccount!=UserConfig.selectedAccount||!YiliLab.on(3)||getUserConfig().getClientUserId()!=accountId||SharedConfig.appLocked)return;
                        ArrayList<MessageObject> list=new ArrayList<>();
                        for(var msg:messages){
                            MessageObject obj=new MessageObject(currentAccount,msg,false,false);
                            if(obj.isMusic())list.add(obj);
                        }
                        if(list.isEmpty()){toast("Треков нет в базе на устройстве");return;}
                        String[] titles=new String[list.size()];
                        for(int k=0;k<titles.length;k++)titles[k]=list.get(k).getMusicTitle();
                        menu(names.get(index),titles,k->{
                            ArrayList<MessageObject> queue=new ArrayList<>(list);
                            Collections.reverse(queue);
                            MediaController.getInstance().setPlaylist(queue,list.get(k),0L,false,null);
                        });
                    });
                });
            });
        });
    }
    private void saveSong(String key,MessageObject song){
        if(currentAccount!=UserConfig.selectedAccount||!YiliLab.on(3))return;
        try{
            JSONArray tracks=new JSONArray(YiliLab.prefs().getString(key,"[]"));
            for(int i=0;i<tracks.length();i++){
                JSONArray ref=tracks.getJSONArray(i);
                if(ref.getLong(0)==song.getDialogId()&&ref.getInt(1)==song.getId()){toast("Трек уже добавлен");return;}
            }
            if(tracks.length()>=250){toast("В плейлисте уже 250 треков");return;}
            tracks.put(new JSONArray().put(song.getDialogId()).put(song.getId()));
            YiliLab.prefs().edit().putString(key,tracks.toString()).apply();
            toast("Трек добавлен");
        }catch(org.json.JSONException e){toast("Не удалось прочитать плейлист");}
    }
    private static volatile Spectrum meter;
    public static boolean listening(){return meter!=null&&YiliLab.on(3);}
    public static void spectrum(float[] bands){
        Spectrum current=meter;
        if(current!=null){
            current.values=bands==null?null:bands.clone();
            current.postInvalidateOnAnimation();
        }
    }
    private static class Spectrum extends View {
        volatile float[] values;
        final Paint bars=new Paint(3);
        Spectrum(Activity a){super(a);bars.setColor(0xffc6ffeb);}
        protected void onAttachedToWindow(){super.onAttachedToWindow();meter=this;}
        protected void onDetachedFromWindow(){if(meter==this)meter=null;super.onDetachedFromWindow();}
        protected void onDraw(Canvas c){
            float[] snapshot=values;float dx=getWidth()/25f;
            for(int i=1;i<24;i++){
                int k=Math.abs(i-12)/2;
                float scale=snapshot!=null&&snapshot.length>k?snapshot[k]:0;
                float half=dp(2)+scale*getHeight()*.42f;
                c.drawRoundRect(dx*i,getHeight()/2f-half,dx*(i+.58f),getHeight()/2f+half,dx,dx,bars);
            }
        }
    }
    private void visualize(MediaController mc){
        LinearLayout box=new LinearLayout(a);box.setOrientation(1);box.setPadding(dp(18),dp(20),dp(18),dp(14));
        var info=mc.getAudioInfo();
        Bitmap cover=info==null?null:info.getCover();
        int tint=0xff286b70;
        if(cover!=null&&!cover.isRecycled()){
            ImageView image=new ImageView(a);image.setImageBitmap(cover);box.addView(image,-1,dp(175));
            if(Build.VERSION.SDK_INT<26||cover.getConfig()!=Bitmap.Config.HARDWARE)
                tint=cover.getPixel(cover.getWidth()/2,cover.getHeight()/3);
        }
        box.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{tint,0xff121522}));
        box.addView(new Spectrum(a),-1,dp(132));
        new AlertDialog.Builder(a).setView(box).setPositiveButton("Закрыть",null).show();
    }
    private void shareCard(String month,int total,String emoji,int[] values,int peak){
        File file=new File(a.getCacheDir(),"YiliWrapped-"+UUID.randomUUID()+".png");
        Utilities.globalQueue.postRunnable(()->{
            try(FileOutputStream out=new FileOutputStream(file)){
                Bitmap image=Bitmap.createBitmap(900,1060,Bitmap.Config.ARGB_8888);
                Canvas c=new Canvas(image);
                Paint p=new Paint(3);
                p.setShader(new LinearGradient(0,0,690,1060,0xff142538,0xff30204e,Shader.TileMode.CLAMP));
                c.drawRect(0,0,900,1060,p);p.setShader(null);
                p.setColor(0xff84e5cc);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(34);
                c.drawText("Yili Wrapped     /     "+month,64,100,p);
                p.setColor(Color.WHITE);p.setTextSize(total>999999?110:142);
                c.drawText(String.valueOf(total),60,302,p);
                p.setTextSize(37);c.drawText("сообщений отправлено",64,370,p);
                p.setColor(0x20ffffff);c.drawRoundRect(60,428,840,590,38,38,p);
                p.setColor(Color.WHITE);p.setTextSize(31);c.drawText("Частый эмодзи",98,522,p);
                p.setTextSize(74);c.drawText(emoji,696,537,p);
                p.setTextSize(32);c.drawText("Активность по часам",64,690,p);
                for(int i=0;i<24;i++){
                    p.setColor(values[i]==peak&&peak>0?0xffffaf82:0xff84e5cc);
                    float left=64+i*32.5f;
                    c.drawRoundRect(left,924-175f*values[i]/Math.max(1,peak),left+22,933,10,10,p);
                }
                p.setTextSize(25);p.setColor(0xffc7d7e5);
                c.drawText("00",64,982,p);c.drawText("12",454,982,p);c.drawText("23",804,982,p);
                image.compress(Bitmap.CompressFormat.PNG,100,out);image.recycle();
            }catch(IOException ex){return;}
            AndroidUtilities.runOnUIThread(()->{
                if(getParentActivity()==null)return;
                try{
                    android.net.Uri uri=androidx.core.content.FileProvider.getUriForFile(a,ApplicationLoader.getApplicationId()+".provider",file);
                    Intent send=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    a.startActivity(Intent.createChooser(send,"Поделиться"));
                }catch(RuntimeException ex){toast("Не удалось открыть меню отправки");}
            });
        });
    }
    private void wrapped(){
        String owner="wrap."+UserConfig.getInstance(currentAccount).getClientUserId()+".";
        String base=owner+YiliLab.month()+".";
        int count=0,max=0,emojiCount=0,best=0;long peer=0;
        String emoji="—";int[] hours=new int[24];
        for(Map.Entry<String,?> entry:YiliLab.prefs().getAll().entrySet()){
            if(!entry.getKey().startsWith(base))continue;
            String k=entry.getKey().substring(base.length());int n=(Integer)entry.getValue();
            if(k.startsWith("hour.")){hours[Integer.parseInt(k.substring(5))]=n;count+=n;max=Math.max(max,n);}
            if(k.startsWith("chat.")&&n>best){best=n;peer=Long.parseLong(k.substring(5));}
            if(k.startsWith("emoji.")&&n>emojiCount){emojiCount=n;emoji=new String(Character.toChars(Integer.parseInt(k.substring(6))));}
        }
        String chat="—";
        if(peer>0&&getMessagesController().getUser(peer)!=null)chat=UserObject.getUserName(getMessagesController().getUser(peer));
        else if(peer<0&&getMessagesController().getChat(-peer)!=null)chat=getMessagesController().getChat(-peer).title;
        StringBuilder graph=new StringBuilder();for(int n:hours)graph.append("▁▂▃▄▅▆▇█".charAt(7*n/Math.max(1,max)));
        String summary="Yili Wrapped · "+YiliLab.month()+"\n\nОтправлено: "+count+"\nЧастый эмодзи: "+emoji+"\n\n"+graph+"\n00                         23";
        final int total=count,peak=max;final String top=emoji;
        new AlertDialog.Builder(a).setTitle("Мой месяц").setMessage(summary+"\n\nСамый активный чат: "+chat+"\nТолько при открытом приложении. Название чата не передаётся.")
            .setPositiveButton("Поделиться",(d,i)->shareCard(YiliLab.month(),total,top,hours,peak))
            .setNeutralButton("Очистить",(d,i)->new AlertDialog.Builder(a).setMessage("Удалить всю статистику этого аккаунта?").setPositiveButton("Удалить",(dd,ii)->{
                SharedPreferences.Editor ed=YiliLab.prefs().edit();for(String k:YiliLab.prefs().getAll().keySet())if(k.startsWith(owner))ed.remove(k);ed.apply();
            }).setNegativeButton("Отмена",null).show()).setNegativeButton("Назад",null).show();
    }
}
