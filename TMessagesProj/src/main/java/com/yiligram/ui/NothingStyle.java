package com.yiligram.ui;

import android.graphics.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeColors;

/** A display-only overlay. Never write these colors to a theme or its accent. */
public final class NothingStyle {
    public static volatile boolean material, enabled, allDots, motion = true;

    public static boolean full() { return enabled && allDots; }

    // Include plain Android labels created outside Telegram's shared font helpers.
    // Leave custom glyph fonts, password transformations and rich text editors alone.
    public static void styleLabels(android.view.View view) {
        if (view == null || !full()) return;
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
            case "chat_outBubbleGradient1": case "chat_outBubbleGradient2": case "chat_outBubbleGradient3": return CLEAR;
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
        if ((!enabled && !material) || key < 0 || key >= Palette.roles.length) return original;
        byte type = Palette.roles[key];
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
            case BASE: return dark ? 0xff080808 : 0xffececea;
            case CARD: return dark ? 0xff1b1b1b : 0xfffafaf8;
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
        boolean dark = Theme.isCurrentThemeDark();
        int step = AndroidUtilities.dp(16);
        int color = dark ? 0xff363636 : 0xffc7c7c4;
        if (pattern == null || step != tileSize || color != tileColor) {
            tileSize = step;
            tileColor = color;
            Bitmap tile = Bitmap.createBitmap(step, step, Bitmap.Config.ARGB_8888);
            pattern = new Paint(Paint.ANTI_ALIAS_FLAG);
            pattern.setColor(color);
            new Canvas(tile).drawCircle(step/2f, step/2f, step/16f, pattern);
            pattern.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        }
        canvas.drawColor(dark ? 0xff090909 : 0xffefefec);
        canvas.drawRect(0,0,width,height,pattern);
    }

    public static void drawRail(android.view.View view, Canvas c, int width, int bottom, long since) {
        long dt = android.os.SystemClock.uptimeMillis() - since;
        boolean active = dt < 1800 && animate() && view.isShown();
        float wave = active ? (width + 120) * (dt / 1800f) - 60 : -1000;
        float step = AndroidUtilities.dp(7);
        rail.setColor(Theme.isCurrentThemeDark() ? 0x55ffffff : 0x44000000);
        for (float x=step; x<width-step; x+=step) {
            if (x >= width - 5*step) rail.setColor(0xffe5362d);
            float power = Math.max(0, 1 - Math.abs(wave-x)/(step*6));
            int old = rail.getColor();
            if (power > 0) rail.setColor(Color.argb((int)(255 * power),232,46,36));
            c.drawCircle(x,bottom-step/2,step*(.14f+.21f*power),rail);
            rail.setColor(old);
        }
        if (active) view.postInvalidateDelayed(25);
    }
}
