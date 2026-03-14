/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutUpdateHandler;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_URI;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutsSource {
    private static final String TAG = ShortcutsSource.class.getSimpleName();
    private static final String SHORTCUTS_DATA_KEY = "com.mitsubishielectric.ahu.appdrawer.shortcuts_data";

    private Context mContext;

    private ShortcutsSource() {
    }

    public static ShortcutsSource getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        mContext = context;
    }

    void saveShortcuts(String shortcuts) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, SHORTCUTS_DATA_KEY);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, shortcuts);
        if (!ShortcutUpdateHandler.getInstance().isPAReady()) {
            GLog.d(TAG, "Save operation skipped. App is stopped or PA is not ready");
            return;
        }
        int saveOperationStatus = mContext.getContentResolver().update(APP_DRAWER_URI, contentValues, null,
                null);
        GLog.d(TAG, "Save operation status:" + saveOperationStatus);
    }

    String loadShortcuts() {
        String result = null;
        try (Cursor cursor = mContext.getContentResolver().query(APP_DRAWER_URI, null,
                null, new String[]{SHORTCUTS_DATA_KEY}, null)) {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex
                            (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                }
            }
        }
        return result;
    }


    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutsSource sInstance = new ShortcutsSource();
    }
}
