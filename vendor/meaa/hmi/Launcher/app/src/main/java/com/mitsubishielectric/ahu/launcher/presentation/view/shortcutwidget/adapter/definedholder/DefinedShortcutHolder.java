/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.definedholder;

import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base.BaseShortcutHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class DefinedShortcutHolder extends BaseShortcutHolder<DefinedShortcutParams> {
    private final ShortcutCommon mShortcutCommon;

    public DefinedShortcutHolder(View itemView, WidgetSize widgetSize,
                                 ShortcutCommon shortcutCommon) {
        super(itemView, widgetSize);
        mShortcutCommon = shortcutCommon;
    }

    @Override
    public void bind(DefinedShortcutParams params) {
        mShortcutCommon.selectShortcutView(params.getShortcut(), (ViewGroup) itemView, false);
    }
}
