/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import androidx.annotation.StringDef;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public final class Constants {
    //match xml values with java values, see config.xml
    public static final String DISPLAY_TYPE_UNDEFINED = "UNDEFINED";
    public static final String DISPLAY_TYPE_7_INCH = "7";
    public static final String DISPLAY_TYPE_8_4_INCH = "8.4";
    public static final String DISPLAY_TYPE_10_25_INCH = "10.25";
    public static final String DISPLAY_TYPE_10_1_INCH_PORT = "10.1port";
    public static final String DISPLAY_TYPE_10_1_INCH_LAND = "10.1land";
    public static final int NAVBAR_POSITION_UNKNOWN = RecyclerView.NO_POSITION;

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({DISPLAY_TYPE_UNDEFINED, DISPLAY_TYPE_7_INCH, DISPLAY_TYPE_8_4_INCH,
            DISPLAY_TYPE_10_25_INCH, DISPLAY_TYPE_10_1_INCH_PORT, DISPLAY_TYPE_10_1_INCH_LAND})
    public @interface DisplayType {
    }

    private Constants() {
    }

    public enum PopupType {
        ECALL_ERROR_POPUP,
        PRIVACY_POPUP
    }
}