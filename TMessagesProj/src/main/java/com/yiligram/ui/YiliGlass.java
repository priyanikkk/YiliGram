package com.yiligram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.LiteMode;
import org.telegram.ui.ActionBar.Theme;

/** Shared tint and edge treatments for YiliGram's glass surfaces. */
public final class YiliGlass {
    private YiliGlass() {
    }

    public static boolean hasRefraction() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && LiteMode.isEnabled(LiteMode.FLAG_CHAT_BLUR)
                && LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS);
    }

    public static float controlOpacity(boolean dark) {
        return hasRefraction() ? (dark ? 0.76f : 0.71f) : (dark ? 0.91f : 0.88f);
    }

    public static int selectionTint(Theme.ResourcesProvider resourcesProvider) {
        final int accent = Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider);
        final boolean dark = resourcesProvider == null ? Theme.isCurrentThemeDark() : resourcesProvider.isDark();
        return Theme.multAlpha(accent, dark ? 0.24f : 0.16f);
    }

    /** A shaded surface for controls without a live backdrop to sample. */
    public static GradientDrawable shadedSurface(int base, int accent, int radiusDp, boolean dark) {
        final int highlight = ColorUtils.blendARGB(base, Color.WHITE, dark ? 0.18f : 0.62f);
        final int tint = ColorUtils.blendARGB(base, accent, dark ? 0.22f : 0.24f);
        final GradientDrawable surface = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[] { highlight, base, tint });
        surface.setCornerRadius(dp(radiusDp));
        surface.setStroke(dp(1), ColorUtils.setAlphaComponent(Color.WHITE, dark ? 64 : 180));
        return surface;
    }
}
