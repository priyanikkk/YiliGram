package com.yiligram.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.*;
import java.util.*;
import org.telegram.messenger.*;
import org.telegram.tgnet.TLRPC;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class Ghost {
    private static SharedPreferences prefs(){return ApplicationLoader.applicationContext.getSharedPreferences("yili_privacy",0);}
    private static String key(int account,int option){return UserConfig.getInstance(account).getClientUserId()+"."+option;}
    private static boolean enabled(int account,int option){return prefs().getBoolean(key(account,option),false);}
    public static boolean unread(int account,long dialog){
        return dialog!=0&&!DialogObject.isEncryptedDialog(dialog)&&enabled(account,0);
    }
    public static boolean typing(int account){return enabled(account,1);}
    private static final class Entry {
        final long dialog;
        final String text;
        Entry(long dialog,String text){this.dialog=dialog;this.text=text;}
    }
    private static final class Log {
        final LinkedHashMap<String,Entry> recent=new LinkedHashMap<>();
        final ArrayDeque<Entry> removed=new ArrayDeque<>();
    }
    private static final Map<Integer,Log> logs=new HashMap<>();
    public static synchronized void clear(int account){logs.remove(account);}
    public static synchronized void received(int account,long dialog,List<MessageObject> list){
        if(list==null||dialog==0||DialogObject.isEncryptedDialog(dialog)||!enabled(account,2))return;
        MessagesController mc=MessagesController.getInstance(account);
        if(mc.isPeerNoForwards(dialog))return;
        Log log=logs.computeIfAbsent(account,k->new Log());
        for(MessageObject obj:list){
            if(obj==null||obj.messageOwner==null)continue;
            TLRPC.Message msg=obj.messageOwner;
            if(msg.id<=0||msg.out||msg.noforwards||msg.ttl_period!=0||msg.ttl!=0||msg.action!=null||
                msg.peer_id==null||obj.isSecret()||obj.isSecretMedia()||msg.message==null||msg.message.isEmpty()||
                msg.media!=null&&!(msg.media instanceof TLRPC.TL_messageMediaEmpty)&&!(msg.media instanceof TLRPC.TL_messageMediaWebPage))continue;
            log.recent.put(msg.peer_id.channel_id+":"+msg.id,new Entry(dialog,msg.message.substring(0,Math.min(4096,msg.message.length()))));
            if(log.recent.size()>500)log.recent.remove(log.recent.keySet().iterator().next());
        }
    }
    public static synchronized void deleted(int account,long channel,List<Integer> ids){
        Log log=logs.get(account);
        if(log==null||ids==null||!enabled(account,2))return;
        for(int id:ids){
            Entry e=log.recent.remove(channel+":"+id);
            if(e!=null){
                log.removed.addFirst(e);
                if(log.removed.size()>100)log.removed.removeLast();
            }
        }
    }
    private static void history(Activity a,int account){
        if(SharedConfig.appLocked||SharedConfig.isWaitingForPasscodeEnter)return;
        List<Entry> items=new ArrayList<>();
        synchronized(Ghost.class){Log l=logs.get(account);if(l!=null)items.addAll(l.removed);}
        MessagesController mc=MessagesController.getInstance(account);
        ArrayList<String> rows=new ArrayList<>();
        for(Entry item:items){
            if(mc.isPeerNoForwards(item.dialog))continue;
            TLRPC.Chat chat=item.dialog<0?mc.getChat(-item.dialog):null;
            TLRPC.User user=item.dialog>0?mc.getUser(item.dialog):null;
            String name=chat!=null?chat.title:user!=null?UserObject.getUserName(user):"Чат";
            rows.add(name+"\n"+item.text);
        }
        AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle("Удалённые сообщения").setPositiveButton("Закрыть",null);
        if(rows.isEmpty())b.setMessage("В этом сеансе удалённых сообщений пока нет.");
        else b.setItems(rows.toArray(new String[0]),null).setNeutralButton("Очистить",(d,i)->clear(account));
        b.show();
    }
    public static void show(Activity a,int account){
        LinearLayout body=new LinearLayout(a);body.setOrientation(1);body.setPadding(dp(20),dp(10),dp(20),dp(16));
        String[] titles={"Не отмечать прочитанным","Скрыть набор текста","Журнал удалённых сообщений"};
        String[] hints={"В обычных чатах. Непрочитанные могут остаться в списке. Другое устройство может отправить отметку.",
            "Также скрывает индикатор записи и отправки файлов. Статус «в сети» не меняется.",
            "В памяти этого сеанса хранятся до 500 новых входящих текстов и до 100 удалённых. Без секретных чатов, защищённых и исчезающих сообщений. Выключение очищает журнал."};
        Button open=new Button(a);open.setText("Открыть журнал");open.setEnabled(enabled(account,2));
        for(int i=0;i<3;i++){
            int index=i;
            Switch toggle=new Switch(a);toggle.setText(titles[i]);toggle.setChecked(enabled(account,i));
            toggle.setMinHeight(dp(52));toggle.setTextSize(16);body.addView(toggle,-1,-2);
            TextView hint=new TextView(a);hint.setText(hints[i]);hint.setTextSize(14);hint.setPadding(0,0,0,dp(9));body.addView(hint);
            toggle.setOnCheckedChangeListener((v,checked)->{
                prefs().edit().putBoolean(key(account,index),checked).apply();
                if(index==2){open.setEnabled(checked);if(!checked)clear(account);}
            });
        }
        open.setOnClickListener(v->history(a,account));body.addView(open);
        ScrollView scroll=new ScrollView(a);scroll.addView(body);
        new AlertDialog.Builder(a).setTitle("Режим призрака").setView(scroll).setPositiveButton("Готово",null).show();
    }
}
