/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import android.content.Context;

public final class RtnSaver extends AppManagerSaver {

    private final static String FILE_NAME = "lastRtn";
    private final static String ATTRIBUTE_NAME = "timeRtn";

    public RtnSaver(Context context) {
        super(context, FILE_NAME);
    }

    public void saveRtnTime(long value) {
        saveLong(ATTRIBUTE_NAME, value);
    }

    public long loadRtnTime() {
        return getLong(ATTRIBUTE_NAME, 0);
    }

}
