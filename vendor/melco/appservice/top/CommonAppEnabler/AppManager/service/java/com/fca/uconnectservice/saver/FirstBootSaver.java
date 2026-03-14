/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import android.content.Context;

public final class FirstBootSaver extends AppManagerSaver {

    private final static String FILE_NAME = "firstBoot";
    private static final String ATTRIBUTE_NAME = "FIRST_BOOT";

    public FirstBootSaver(Context context) {
        super(context, FILE_NAME);
    }

    public void saveFirstBoot() {
        saveLong(ATTRIBUTE_NAME, 1);
    }

    public boolean isFirstBoot() {
        return getLong(ATTRIBUTE_NAME, 0) != 1;
    }

    /**
     * Removes all cached data from the persistent storage.
     */
    public void clearData() {
        clear();
    }
}
