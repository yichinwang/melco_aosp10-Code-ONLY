/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import android.graphics.drawable.StateListDrawable;
import android.widget.ImageView;

import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;


/**
 * Created by Andrii Tunkin (andrii.tunkin@globallogic.com)
 */
public class ShortcutAppearanceBinder {

    public void setShortcutIcon(Context context, ImageView shortcutIcon, StatusBarShortcut shortcutItem) {
        setShortcutIcon(context, shortcutIcon, shortcutItem, false, false);
    }

    public void setShortcutIcon(Context context, ImageView shortcutIcon, StatusBarShortcut shortcutItem,
                                boolean focused, boolean selected) {
        Drawable shortcutDrawable = (shortcutItem.getIcon() == null ? null : shortcutItem.getIcon().loadDrawable(context));

        if (shortcutDrawable == null) {
            return;
        }
        boolean enabled = shouldSimulateEnabledAppearance(shortcutItem);
        Drawable localDrawable = shortcutDrawable;

        if(enabled && focused) {
            localDrawable = Utils.getPressedDrawable(shortcutDrawable);
        }
        if(enabled && selected) {
            localDrawable = Utils.getSelectedDrawable(shortcutDrawable);
        }

        shortcutIcon.setImageDrawable(localDrawable);
        shortcutIcon.setEnabled(enabled);
    }

    public void setFavoriteShortcutIcon(Context context, ImageView shortcutIcon, StatusBarShortcut shortcutItem) {
        Drawable shortcutDrawable = shortcutItem.getFavoriteIcon() == null ?
                null : shortcutItem.getFavoriteIcon().loadDrawable(context);

        if (shortcutDrawable == null) {
            return;
        }
        shortcutIcon.setImageDrawable(shortcutDrawable);
        shortcutIcon.setEnabled(shouldSimulateEnabledAppearance(shortcutItem));
    }

    public static Drawable getBackground(Context context, StatusBarShortcut shortcut,
                                         boolean focused, boolean selected) {
        int backgroundResId;
        if (!shouldSimulateEnabledAppearance(shortcut)) {
            backgroundResId = hmi.common.resources.R.drawable.status_bar_app_shortcut_bg_disabled;
        } else if (focused) {
            backgroundResId = hmi.common.resources.R.drawable.status_bar_app_shortcut_bg_focused;
        } else if (selected) {
            backgroundResId = hmi.common.resources.R.drawable.status_bar_app_shortcut_bg_selected;
        } else {
            backgroundResId = hmi.common.resources.R.drawable.status_bar_app_shortcut_bg;
        }
        return context.getResources().getDrawable(backgroundResId, context.getTheme());
    }

    public static int getLabelColor(Context context, StatusBarShortcut shortcut, boolean focused,
                                    boolean selected) {

        int labelTextColorResId;
        if (!shouldSimulateEnabledAppearance(shortcut)) {
            labelTextColorResId = hmi.common.resources.R.color.color_status_bar_app_shortcut_disabled_fg_text_color_1;
        } else if (focused) {
            labelTextColorResId = hmi.common.resources.R.color.color_status_bar_app_shortcut_pressed_fg_text_color_1;
        } else if (selected) {
            labelTextColorResId = hmi.common.resources.R.color.color_status_bar_app_shortcut_selected_fg_text_color_1;
        } else {
            labelTextColorResId = hmi.common.resources.R.color.color_status_bar_app_shortcut_fg_text_color_1;
        }
        return context.getResources().getColor(labelTextColorResId, context.getTheme());
    }

    public static boolean shouldSimulateEnabledAppearance(StatusBarShortcut shortcut) {
        return shortcut.isEnabled() && !shortcut.isDisabledByAppManager();
    }

}
