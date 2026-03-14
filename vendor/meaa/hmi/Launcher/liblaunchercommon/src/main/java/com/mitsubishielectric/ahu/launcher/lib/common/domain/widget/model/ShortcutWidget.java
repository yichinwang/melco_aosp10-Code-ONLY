/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class ShortcutWidget extends AppWidget {
    private List<Shortcut> mShortcuts;

    ShortcutWidget(String id, int widgetIndex, WidgetSize widgetSize) {
        super(id, widgetIndex, widgetSize, DefinedWidgetType.SHORTCUTS.toString());
        mShortcuts = new ArrayList<>();
    }

    public List<Shortcut> getShortcuts() {
        return mShortcuts;
    }

    public void setShortcuts(List<Shortcut> shortcuts) {
        mShortcuts = shortcuts;
    }
}
