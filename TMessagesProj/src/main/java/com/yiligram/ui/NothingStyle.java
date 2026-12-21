package com.yiligram.ui;

import android.graphics.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeColors;

/** A display-only overlay. Never write these colors to a theme or its accent. */
public final class NothingStyle {
    public static volatile boolean xperia, oled = true, material, enabled, allDots, motion = true;

    public static boolean active() { return enabled || material || xperia || Aero.on; }
    public static int radius() {
        return Aero.on ? 14 : material ? 20 : xperia ? 7 : org.telegram.messenger.SharedConfig.bubbleRadius;
    }

    public static void refresh(android.app.Activity activity) {
        Theme.refreshThemeColors(true,true);
        if (!full() && dots!=null) {
            // Some shared paints are allocated once, even when all fragments are rebuilt.
            for (java.lang.reflect.Field f:Theme.class.getFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                Class<?> type=f.getType();
                if (!Paint.class.isAssignableFrom(type) && !Paint[].class.isAssignableFrom(type)) continue;
                try {
                    Object obj=f.get(null);
                    if (obj instanceof Paint p) reset(p);
                    else if (obj instanceof Paint[] group) for(Paint p:group) reset(p);
                } catch (IllegalAccessException ignored) {}
            }
            if (activity!=null) restore(activity.getWindow().getDecorView());
        }
    }

    private static void reset(Paint p) {
        if (p!=null && p.getTypeface()==dots) p.setTypeface(AndroidUtilities.regular());
    }

    private static void restore(android.view.View view) {
        if(view instanceof android.widget.TextView label && label.getTypeface()==dots)
            label.setTypeface(AndroidUtilities.regular());
        else if(view instanceof android.view.ViewGroup group)
            for(int i=0;i<group.getChildCount();i++)restore(group.getChildAt(i));
    }

    public static boolean full() { return enabled && allDots; }

    // Include plain Android labels created outside Telegram's shared font helpers.
    // Leave custom glyph fonts, password transformations and rich text editors alone.
    public static void styleLabels(android.view.View view) {
        if (view == null) return;
        if (!full()) {
            if (!enabled && dots!=null) restore(view);
            return;
        }
        if (view instanceof android.widget.TextView label) {
            if (label instanceof android.widget.EditText) return;
            Typeface face = label.getTypeface();
            if (face == null || face == Typeface.DEFAULT || face == Typeface.DEFAULT_BOLD) {
                label.setTypeface(heading());
            }
        } else if (view instanceof android.view.ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) styleLabels(group.getChildAt(i));
        }
    }

    public static boolean animate() {
        return enabled && motion && (android.os.Build.VERSION.SDK_INT < 26
                || android.animation.ValueAnimator.areAnimatorsEnabled())
                && org.telegram.messenger.LiteMode.isEnabled(org.telegram.messenger.LiteMode.FLAG_CHAT_BACKGROUND);
    }
    private static Typeface dots;
    private static Paint pattern;
    private static int tileSize, tileColor;
    private static final Paint rail = new Paint(Paint.ANTI_ALIAS_FLAG);

    public static Typeface heading() {
        if (Aero.on) return Aero.bold;
        if (xperia) return XperiaFlow.title;
        if (!enabled) return AndroidUtilities.bold();
        if (dots == null) dots = Typeface.createFromAsset(ApplicationLoader.applicationContext.getAssets(), "fonts/yili_dots.ttf");
        return dots;
    }

    private static final byte KEEP=0, GRAY=1, BASE=2, CARD=3, INK=4, MUTED=5, RED=6, BUTTON=7, WHITE=8, OUT=9, CLEAR=10;
    private static byte role(String k) {
        if (k == null || k.startsWith("avatar_") || k.startsWith("key_avatar") || k.startsWith("chat_wallpaper")
                || k.contains("GradientAnimated") || k.contains("Emoji") || k.contains("Premium")
                || k.contains("Red") || k.contains("Green") || k.contains("Error") || k.contains("Warning")) return KEEP;
        switch (k) {
            case "windowBackgroundGray": case "windowBackgroundGray2": return BASE;
            case "windowBackgroundWhite": case "dialogBackground": case "actionBarDefault":
            case "actionBarDefaultSubmenuBackground": case "chat_inBubble": case "chat_messagePanelBackground":
            case "chat_emojiPanelBackground": case "chat_topPanelBackground": return CARD;
            case "chat_outBubble": return OUT;
            case "chat_outBubbleGradientAnimated": case "chat_outBubbleGradient1": case "chat_outBubbleGradient2": case "chat_outBubbleGradient3": return CLEAR;
            case "windowBackgroundWhiteBlackText": case "actionBarDefaultIcon": case "actionBarDefaultTitle":
            case "actionBarDefaultSearch": case "dialogTextBlack": case "chat_messageTextIn":
            case "chat_messageTextOut": case "chats_name": case "chat_messagePanelText":
            case "actionBarDefaultSubmenuItem": case "telegram_color_text": return INK;
            case "actionBarDefaultSubtitle": case "actionBarDefaultSearchPlaceholder": case "chats_date":
            case "chats_message": case "chat_messagePanelHint": case "chat_messagePanelIcons":
            case "chat_inTimeText": case "chat_outTimeText": return MUTED;
            case "chats_actionIcon": case "chats_unreadCounterText": case "featuredStickers_buttonText":
            case "featuredStickers_addButtonText": case "checkboxCheck": case "windowBackgroundWhiteBlueButtonText": return WHITE;
            case "chats_unreadCounter": case "chats_actionBackground": case "chats_actionPressedBackground":
            case "switchTrackChecked": case "featuredStickers_addButton": case "featuredStickers_addButtonPressed":
            case "checkbox": case "progressCircle": case "windowBackgroundWhiteBlueButton": return BUTTON;
            case "dialogButton": case "dialogTextLink": case "chat_messagePanelSend": case "chat_messagePanelCursor":
            case "chat_outSentCheck": case "chat_outSentCheckRead": case "chats_sentCheck": case "chats_sentReadCheck":
            case "chats_actionMessage": case "chats_nameMessage": case "chats_tabUnreadActiveBackground": return RED;
        }
        if (k.startsWith("windowBackgroundWhiteBlueText") || k.startsWith("dialogTextBlue") ||
                k.startsWith("chat_messageLink") || k.endsWith("LinkText") || k.equals("windowBackgroundWhiteBlueHeader")) return RED;
        if (k.startsWith("chat_") || k.startsWith("chats_") || k.startsWith("window") ||
                k.startsWith("dialog") || k.startsWith("actionBar") || k.startsWith("profile_") ||
                k.startsWith("player_") || k.startsWith("switch") || k.startsWith("list") ||
                k.startsWith("radio") || k.startsWith("featuredStickers") || k.startsWith("stickers_") ||
                k.startsWith("files_") || k.startsWith("contextProgress") || k.startsWith("sharedMedia") ||
                k.startsWith("bottom") || k.startsWith("groupcreate") || k.startsWith("gray") ||
                k.startsWith("key_") || k.startsWith("navigation")) return GRAY;
        return KEEP;
    }
    private static final class Palette {
        static final byte[] roles = new byte[Theme.colorsCount];
        static {
            for (int i=0; i<roles.length; i++) roles[i] = role(ThemeColors.getStringName(i));
        }
    }

    private static int tone(boolean night, int darkId, int lightId, int dark, int light) {
        if (android.os.Build.VERSION.SDK_INT >= 31)
            return android.content.res.Resources.getSystem().getColor(night ? darkId : lightId, null);
        return night ? dark : light;
    }

    public static int color(int key, int original) {
        if (active()) {
            if (key == Theme.key_chat_outBubbleSelected || key == Theme.key_chat_inBubbleSelected) {
                int normal = baseColor(key == Theme.key_chat_outBubbleSelected ? Theme.key_chat_outBubble : Theme.key_chat_inBubble, original);
                return androidx.core.graphics.ColorUtils.blendARGB(normal, Theme.isCurrentThemeDark()?Color.WHITE:Color.BLACK,.09f);
            }
            if (key == Theme.key_chat_messageTextIn || key == Theme.key_chat_messageTextOut)
                return Aero.on ? 0xff082940 : Theme.isCurrentThemeDark()?0xfffafafa:0xff101116;
        }
        return baseColor(key,original);
    }

    private static int baseColor(int key, int original) {
        if (!active() || key < 0 || key >= Palette.roles.length) return original;
        byte type = Palette.roles[key];
        if (Aero.on) {
            if (key == Theme.key_actionBarDefault) return 0xff0875a1;
            if (key == Theme.key_actionBarDefaultTitle || key == Theme.key_actionBarDefaultIcon ||
                key == Theme.key_actionBarDefaultSearch || key == Theme.key_actionBarDefaultSubtitle ||
                key == Theme.key_actionBarDefaultSearchPlaceholder) return Color.WHITE;
            switch(type) {
                case BASE: return 0xffa7ddf1;
                case CARD: return 0xfff1fbff;
                case INK: return 0xff082940;
                case MUTED: return 0xff31536b;
                case OUT: return 0xffcff791;
                case BUTTON: return 0xff0075a7;
                case RED: return 0xff005c94;
                case WHITE: return Color.WHITE;
                case CLEAR: return 0;
                default:
                    int light = Theme.getDefaultColor(key);
                    return light == 0xffff0000 ? original : light;
            }
        }
        if (xperia) {
            boolean night = Theme.isCurrentThemeDark();
            if (key == Theme.key_actionBarDefault) return night ? 0xff102f50 : 0xff145ba1;
            if (key == Theme.key_actionBarDefaultTitle || key == Theme.key_actionBarDefaultIcon ||
                key == Theme.key_actionBarDefaultSearch) return Color.WHITE;
            if (key == Theme.key_actionBarDefaultSubtitle || key == Theme.key_actionBarDefaultSearchPlaceholder)
                return 0xffd5efff;
            switch (type) {
                case BASE: return night ? 0xff091724 : 0xffe8eef3;
                case CARD: return night ? 0xff172c3c : Color.WHITE;
                case OUT: return night ? 0xff124b55 : 0xffccf2ed;
                case INK: return night ? 0xfff0f8ff : 0xff132b40;
                case MUTED: return night ? 0xffbdd3de : 0xff49606e;
                case BUTTON: return 0xff00796e;
                case RED: return night ? 0xff77e8df : 0xff005a95;
                case WHITE: return Color.WHITE;
                case CLEAR: return 0;
                default: return original;
            }
        }
        if (material && !enabled) {
            boolean night = Theme.isCurrentThemeDark();
            switch (type) {
                case BASE: return tone(night, android.R.color.system_neutral1_900, android.R.color.system_neutral1_50, 0xff141218, 0xfff7f2fa);
                case CARD: return tone(night, android.R.color.system_neutral2_800, android.R.color.system_neutral1_10, 0xff29252e, 0xfffffbfe);
                case INK: return tone(night, android.R.color.system_neutral1_50, android.R.color.system_neutral1_900, 0xffe6e1e5, 0xff1d1b20);
                case OUT: return tone(night, android.R.color.system_accent1_800, android.R.color.system_accent1_100, 0xff4f378b, 0xffeaddff);
                case MUTED: return tone(night, android.R.color.system_neutral2_200, android.R.color.system_neutral2_700, 0xffcac4d0, 0xff49454f);
                case RED: return tone(night, android.R.color.system_accent1_100, android.R.color.system_accent1_800, 0xffeaddff, 0xff4f378b);
                case BUTTON: return tone(night, android.R.color.system_accent1_200, android.R.color.system_accent1_600, 0xffd0bcff, 0xff6750a4);
                case WHITE: return night ? 0xff15111b : Color.WHITE;
                case CLEAR: return 0;
                default: return original;
            }
        }
        if (type == KEEP) return original;
        if (type == GRAY) {
            int g = (54 * Color.red(original) + 183 * Color.green(original) + 19 * Color.blue(original)) >> 8;
            return (original & 0xff000000) | g * 0x010101;
        }
        boolean dark = Theme.isCurrentThemeDark();
        switch (type) {
            case BASE: return dark ? (oled ? Color.BLACK : 0xff080808) : 0xffececea;
            case CARD: return dark ? (oled ? 0xff121212 : 0xff1b1b1b) : 0xfffafaf8;
            case INK: return dark ? 0xfff6f6f3 : 0xff131313;
            case MUTED: return dark ? 0xffbcbcb9 : 0xff555552;
            case OUT: return dark ? 0xff383838 : 0xffdededc;
            case RED: return dark ? 0xffff7169 : 0xffb51a14;
            case BUTTON: return 0xffcf231c;
            case WHITE: return Color.WHITE;
            case CLEAR: return 0;
            default: return original;
        }
    }

    public static void wallpaper(Canvas canvas, int width, int height) {
        if (Aero.on) { Aero.wallpaper(canvas,width,height); return; }
        boolean dark = Theme.isCurrentThemeDark();
        if (width <= 0 || height <= 0) return;
        if (xperia) {
            XperiaFlow.draw(canvas, width, height, dark);
            return;
        }
        int step = Math.max(1, AndroidUtilities.dp(16));
        int color = dark ? (oled ? 0xff242424 : 0xff363636) : 0xffc7c7c4;
        if (pattern == null || step != tileSize || color != tileColor) {
            tileSize = step;
            tileColor = color;
            Bitmap tile = Bitmap.createBitmap(step, step, Bitmap.Config.ARGB_8888);
            pattern = new Paint(Paint.ANTI_ALIAS_FLAG);
            pattern.setColor(color);
            new Canvas(tile).drawCircle(step/2f, step/2f, step/16f, pattern);
            pattern.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        }
        canvas.drawColor(dark ? (oled ? Color.BLACK : 0xff090909) : 0xffefefec);
        canvas.drawRect(0,0,width,height,pattern);
    }

    public static void drawRail(android.view.View view, Canvas c, int width, int bottom, long since) {
        long dt = android.os.SystemClock.uptimeMillis() - since;
        boolean active = dt >= 0 && dt < 1600 && animate() && view.isShown();
        float step = Math.max(1, AndroidUtilities.dp(6));
        float wave = active ? (width/2f + step*8) * (dt/1600f) : -step*10;
        int base = Theme.isCurrentThemeDark() ? 0x66ffffff : 0x55000000;
        float center = width*.5f;
        for (int i=0; i*step < center-step; i++) {
            if (i%10 == 9) continue;
            float distance = i*step;
            float power = Math.max(0, 1-Math.abs(wave-distance)/(step*5));
            float r = step*(.16f+.09f*power);
            float top = bottom-step*(.65f+.85f*power);
            rail.setColor(i<2 ? 0xffec3025 : power>0 ? Color.argb(95+(int)(160*power),235,45,36) : base);
            for (int side=i==0?1:-1;side<=1;side+=2) {
                float x=center+side*distance;
                c.drawRoundRect(x-r,top-r,x+r,bottom-step*.65f+r,r,r,rail);
            }
        }
        if (active) view.postInvalidateOnAnimation();
    }
}
