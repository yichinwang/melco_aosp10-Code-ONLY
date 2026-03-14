/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public enum ShortcutType {
    CUSTOM_SHORTCUT(0),
    ANDROID_SHORTCUT(1);

    public final int mType;
    ShortcutType(int type) {
        mType = type;
    }
}