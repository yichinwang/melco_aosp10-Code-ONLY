/*
 * COPYRIGHT (c) 2022. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.utils;

import android.icu.text.SimpleDateFormat;

import java.util.Date;
import java.util.Locale;

public class Utils {

    public static String getTimeStamp() {
        return getCurrentDate() + " " + getCurrentTime();
    }

    private static String getCurrentDate() {
        return new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
    }

    private static String getCurrentTime() {
        return new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
    }
}

