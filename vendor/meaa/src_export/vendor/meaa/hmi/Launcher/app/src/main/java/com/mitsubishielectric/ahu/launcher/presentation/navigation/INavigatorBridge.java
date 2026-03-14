/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.navigation;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.WidgetShortcutsFragment;

/**
 * Created by sergii.muzychuk@globallogic.com on 07.12.21.
 */
public interface INavigatorBridge {

    void showManageShortcuts(FragmentManager fragmentManager, Bundle bundle,
                             WidgetShortcutsFragment.OnManageShortcutsCloseListener listener);


    void onClose(CommonDialogFragment commonDialogFragment);

    void showDdcPopup(Context context);

    void showChooseShortcut(FragmentManager supportFragmentManager, boolean isInEditMode, WidgetSize widgetSize, String widgetId, int shortcutPosition);

    /**
     * Attempt to show "Choose new page layout" screen.
     * If success - returns true
     * If failure - returns false
     *
     * @param fragmentManager
     * @return true - if successfully showed; false - if can not show
     */
    boolean showChooseNewPageLayout(FragmentManager fragmentManager);

    void showReorderPages(FragmentManager fragmentManager);

    void showDeletePage(FragmentManager fragmentManager);

    boolean isManageShortcutsPageShown();

    void setLaunchShortcutActivity(boolean isLaunchShortcutActivity);

    boolean isLaunchShortcutsActivity();

    void onManagePageClosed();

    void closeAllDialogs();

}
