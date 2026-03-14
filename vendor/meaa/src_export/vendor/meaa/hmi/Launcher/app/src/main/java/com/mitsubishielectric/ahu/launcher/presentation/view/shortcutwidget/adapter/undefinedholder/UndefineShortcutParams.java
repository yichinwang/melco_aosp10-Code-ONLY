/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.undefinedholder;

import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base.BaseShortcutParams;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class UndefineShortcutParams extends BaseShortcutParams {
    private final boolean mIsCarInMotion;

    public UndefineShortcutParams(boolean isCarInMotion) {
        mIsCarInMotion = isCarInMotion;
    }

    public boolean isCarInMotion() {
        return mIsCarInMotion;
    }
}