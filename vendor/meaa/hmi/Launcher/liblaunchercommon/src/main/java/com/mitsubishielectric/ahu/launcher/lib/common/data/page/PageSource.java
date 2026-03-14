/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.page;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class PageSource {
    private static final String TAG = PageSource.class.getSimpleName();

    private static final String KEY_LAUNCHER_PAGES = "launcher_pages";
    private static final Uri LAUNCHER_PA_URI = Uri.parse("content://" +
            PersonalAccountListenerConstants.PA_PROVIDER_NAME + "/" +
            PersonalAccountListenerConstants.PATH_LAUNCHER);

    private final Context mContext;

    public PageSource(Context context) {
        mContext = context.getApplicationContext();
    }

    public void savePages(String pages) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_LAUNCHER_PAGES);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, pages);
        int saveOperationStatus = mContext.getContentResolver().update(
                LAUNCHER_PA_URI, contentValues, null, null);
        GLog.d(TAG, "Save operation status:" + saveOperationStatus);
    }

    public String loadPages() {
        String userSettings = null;

        try (Cursor cursor = mContext.getContentResolver().query(LAUNCHER_PA_URI, null,
                null, new String[]{KEY_LAUNCHER_PAGES}, null)) {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    userSettings = cursor.getString(cursor.getColumnIndex
                            (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                    GLog.d(TAG, "Loaded data: " + userSettings);
                }
            }
        }
        return userSettings;
    }
}
