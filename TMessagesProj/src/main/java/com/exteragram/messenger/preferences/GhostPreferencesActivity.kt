package com.exteragram.messenger.preferences

import android.view.View
import com.yiligram.ui.Ghost
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class GhostPreferencesActivity : BasePreferencesActivity() {
    private enum class Row { READ, TYPE, DELETED, OFFLINE, CLEAR }
    override fun getTitle() = getString(R.string.YiliGhost)
    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        fun toggle(row: Row, name: Int, info: Int) {
            items.add(uCheck(row, getString(name), Ghost.enabled(currentAccount,row.ordinal),
                subtext = getString(info), searchable = false))
        }
        toggle(Row.OFFLINE, R.string.YiliOffline, R.string.YiliOfflineInfo)
        toggle(Row.READ, R.string.YiliRead, R.string.YiliReadInfo)
        toggle(Row.TYPE, R.string.YiliTyping, R.string.YiliTypingInfo)
        items.add(UItem.asShadow())
        toggle(Row.DELETED, R.string.YiliRemoved, R.string.YiliRemovedInfo)
        if (Ghost.enabled(currentAccount,2)) items.add(uButton(Row.CLEAR,getString(R.string.YiliClear),R.drawable.msg_delete))
        items.add(UItem.asShadow())
    }
    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val row=Row.entries.getOrNull(item.id-1) ?: return
        if(row==Row.CLEAR) {
            org.telegram.ui.ActionBar.AlertDialog.Builder(view.context)
                .setMessage(getString(R.string.YiliClearConfirm))
                .setNegativeButton(getString(R.string.Cancel),null)
                .setPositiveButton(getString(R.string.OK)){_,_->Ghost.clear(currentAccount)}.show()
        } else toggleBooleanSettingAndRefresh(item){Ghost.set(currentAccount,row.ordinal,it)}
    }
}
