package com.yiligram.ui;

import org.telegram.ui.ActionBar.Theme;
import android.content.SharedPreferences;
import android.widget.*;
import java.util.*;
import org.telegram.messenger.*;
import org.telegram.tgnet.TLRPC;
import static org.telegram.messenger.AndroidUtilities.dp;

public final class Ghost {
    private static SharedPreferences prefs(){return ApplicationLoader.applicationContext.getSharedPreferences("yili_privacy",0);}
    private static String key(int account,int option){return UserConfig.getInstance(account).getClientUserId()+"."+option;}
    public static boolean enabled(int account,int option){return prefs().getBoolean(key(account,option),false);}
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
    public static void set(int account,int option,boolean value){
        prefs().edit().putBoolean(key(account,option),value).apply();
        if(option==2&&!value)clear(account);
        if(option==3)MessagesController.getInstance(account).refreshGhostPresence();
    }
    public static synchronized ArrayList<String> rows(int account,long dialog){
        ArrayList<String> lines=new ArrayList<>();
        Log log=logs.get(account);
        if(log==null||!enabled(account,2)||MessagesController.getInstance(account).isPeerNoForwards(dialog))return lines;
        for(Entry item:log.removed)if(item.dialog==dialog)lines.add(item.text);
        return lines;
    }
    public static final class DeletedCell extends FrameLayout {
        final TextView label;
        public DeletedCell(android.content.Context c){
            super(c);
            setPadding(dp(12),dp(5),dp(12),dp(5));
            label=new TextView(c);
            label.setPadding(dp(14),dp(10),dp(14),dp(10));
            label.setTextSize(15);
            label.setLineSpacing(dp(2),1);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            addView(label,-1,-2);
        }
        public void bind(ArrayList<String> messages){
            label.setTextColor(Theme.getColor(Theme.key_chat_messageTextIn));
            label.setBackground(Theme.createRoundRectDrawable(dp(15),Theme.getColor(Theme.key_chat_inBubble)));
            label.setMaxLines(4);
            String title=LocaleController.getString(R.string.YiliRemoved);
            String summary=title+"  ·  "+messages.size()+"   ▾";
            String preview=summary+"\n"+(messages.isEmpty()?"":messages.get(0));
            label.setText(preview);
            label.setOnClickListener(v->{
                if(label.getMaxLines()==4){
                    label.setMaxLines(Integer.MAX_VALUE);
                    label.setText(title+"   ▴\n"+android.text.TextUtils.join("\n\n",messages));
                }else{label.setMaxLines(4);label.setText(preview);}
            });
        }
    }
}
