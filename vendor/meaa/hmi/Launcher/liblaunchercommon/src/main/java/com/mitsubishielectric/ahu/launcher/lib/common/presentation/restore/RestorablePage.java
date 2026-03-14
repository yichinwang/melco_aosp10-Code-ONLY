/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class RestorablePage {
    private final int mIndex;
    private final Page mPage;
    private final List<RestorableItem> mRestorableWidgets;
    private final List<RestorableItem> mRestorableShortcuts;
    private final List<Shortcut> mAndroidShortcuts;

    public RestorablePage(int index, Page page,
                          List<RestorableItem> restorableWidgets,
                          List<RestorableItem> restorableShortcuts,
                          List<Shortcut> androidShortcuts) {
        mIndex = index;
        mPage = page;
        mRestorableWidgets = restorableWidgets;
        mRestorableShortcuts = restorableShortcuts;
        mAndroidShortcuts = androidShortcuts;
    }

    public int getIndex() {
        return mIndex;
    }

    public Page getPage() {
        return mPage;
    }

    public List<RestorableItem> getRestorableShortcuts() {
        return mRestorableShortcuts;
    }

    public List<RestorableItem> getRestorableWidgets() {
        return mRestorableWidgets;
    }

    public List<Shortcut> getAndroidShortcuts() {
        return mAndroidShortcuts;
    }
}
