/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.WidgetShortcutsFragment;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 19.08.19.
 */
public final class MeaaFragmentUtils {

    public static boolean isMeaaFragment(Context context, String canonicalName) {
        //do not contain our package or WidgetShortcutsFragment
        return !canonicalName.contains(context.getPackageName()) ||
                canonicalName.equals(WidgetShortcutsFragment.class.getCanonicalName());
    }
}
