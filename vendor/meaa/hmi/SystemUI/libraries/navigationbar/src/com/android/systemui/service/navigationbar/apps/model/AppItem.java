/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.apps.model;

/**
 * Created by Oleksandr Strelchuk on 09.11.16.
 */

import androidx.annotation.IntDef;

import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * interface for any entity added to BaseAppsAdapter
 */
public interface AppItem {
    void setState(int state);
    @AppState int getState();

    @CaretState
    int getCaretState();
    void setCaretState(@CaretState int caretState);

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({NORMAL, ACTIVE, INACTIVE, DRAGGED, INTENTION})
    @interface  AppState{}

    int NORMAL = 100;
    int ACTIVE = 101;
    int INACTIVE = 102;
    int DRAGGED = 103;
    int INTENTION = 104;


    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MenuBarSupport.CARET_NONE, MenuBarSupport.CARET_UP, MenuBarSupport.CARET_DOWN})
    @interface  CaretState{}
}
