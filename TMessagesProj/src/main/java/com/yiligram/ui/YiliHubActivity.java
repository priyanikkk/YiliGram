package com.yiligram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

public class YiliHubActivity extends UniversalFragment {
    @Override public View createView(android.content.Context context) {
        View content = super.createView(context);
        listView.adapter.setApplyBackground(false);
        listView.setSections(dp(12), dp(20), false);
        listView.setSectionsDrawBackground(true);
        return content;
    }

    private View sectionTitle(int label) {
        TextView title = new TextView(getContext());
        title.setText(getString(label));
        title.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlueText));
        title.setTextSize(14);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setPaddingRelative(dp(12), dp(14), dp(12), dp(10));
        return title;
    }

    @Override protected CharSequence getTitle() {
        return getString(R.string.YiliSettings);
    }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(0, dp(12), 0, dp(20));
        ImageView mark = new ImageView(getContext());
        mark.setImageResource(R.mipmap.ic_launcher);
        header.addView(mark, dp(72), dp(72));
        TextView version = new TextView(getContext());
        version.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        version.setGravity(Gravity.CENTER);
        version.setTextSize(19);
        version.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        version.setPadding(0, dp(12), 0, 0);
        version.setText("YiliGram");
        header.addView(version);
        TextView build = new TextView(getContext());
        build.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteGrayText));
        build.setGravity(Gravity.CENTER);
        build.setTextSize(15);
        build.setPadding(0, dp(4), 0, 0);
        build.setText(YiliWhatsNew.NOTES_VERSION);
        header.addView(build);
        items.add(UItem.asCustomShadow(header));
        items.add(UItem.asCustomShadow(sectionTitle(R.string.YiliCategories)));
        items.add(UItem.asButton(1, R.drawable.msg_palette, getString(R.string.YiliAppearance)));
        items.add(UItem.asButton(2, R.drawable.msg_customize, getString(R.string.YiliFeatures)));
        items.add(UItem.asButton(3, R.drawable.msg_bots, getString(R.string.YiliPlugins)));
        items.add(UItem.asButton(4, R.drawable.msg_notifications, getString(R.string.YiliPush)));
        items.add(UItem.asButton(5, R.drawable.yili_code, getString(R.string.YiliTemplates)));
        items.add(UItem.asShadow(null));
        items.add(UItem.asCustomShadow(sectionTitle(R.string.YiliUpdatesHeader)));
        items.add(UItem.asButton(8, R.drawable.msg_retry, getString(R.string.YiliUpdateCheck)));
        items.add(UItem.asButton(6, R.drawable.msg_info, getString(R.string.YiliWhatsNew)));
        items.add(UItem.asButton(7, R.drawable.msg_channel, "GitHub", "priyanikkk/YiliGram"));
        items.add(UItem.asShadow(null));
    }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case 1: presentFragment(new YiliAppearanceActivity()); break;
            case 2: presentFragment(new YiliFeaturesActivity()); break;
            case 3: presentFragment(new PluginsActivity()); break;
            case 4: presentFragment(new PushSettingsActivity()); break;
            case 5: presentFragment(new YiliTemplatesActivity()); break;
            case 6: if (getParentActivity() != null) YiliWhatsNew.show(getParentActivity()); break;
            case 8: YiliAppearanceActivity.checkForUpdates(this); break;
            case 7: Browser.openUrl(getContext(), "https://github.com/priyanikkk/YiliGram"); break;
        }
    }

    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
