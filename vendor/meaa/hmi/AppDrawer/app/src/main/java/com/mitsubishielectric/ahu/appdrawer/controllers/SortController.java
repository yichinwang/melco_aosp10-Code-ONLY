/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.controllers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appdrawer.utils.BackgroundHandler;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Predicate;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_URI;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_A_TO_Z;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_TYPE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public class SortController {
    private static final String TAG = SortController.class.getSimpleName();
    private Context mContext;
    private String mSortType;

    SortController(Context context) {
        GLog.w(TAG, "SortController()");
        mContext = context;
        refreshSortType();
    }

    Comparator<R1LApplication> sortAlphabetically() {
        Locale locale;
        try {
            locale =  mContext.getResources().getConfiguration().getLocales().get(0);
        } catch (Exception e) {
            locale = Locale.getDefault();
        }
        GLog.d(TAG, "sortAlphabetically(): locale = " + locale.toString());
        Collator collator = Collator.getInstance(locale);
        if (mSortType.equals(SORT_A_TO_Z)) {
            return (o1, o2) -> {
                if (o1 == null || o1.getLabel() == null) {
                    return -1;
                } else if (o2 == null || o2.getLabel() == null) {
                    return 1;
                } else {
                    return collator.compare(o1.getLabel(), o2.getLabel());
                }
            };
        } else {
            return (o1, o2) -> {
                if (o1 == null || o1.getLabel() == null) {
                    return 1;
                } else if (o2 == null || o2.getLabel() == null) {
                    return -1;
                } else {
                    return collator.compare(o2.getLabel(), o1.getLabel());
                }
            };
        }
    }

    void saveSortState() {
        BackgroundHandler.getInstance().post(() -> {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COLUMN_DATA_KEY, SORT_TYPE);
            contentValues.put(COLUMN_DATA_VALUE, mSortType);
            int saveOperationStatus = mContext.getContentResolver().update(
                    APP_DRAWER_URI, contentValues, null, null);
            GLog.d(TAG, "Save sort status: " + saveOperationStatus);
        });
    }

    String getSortTypePA(@Nullable String value) {
        GLog.d(TAG, "getSortTypePA:  value = " + value);
        return value == null ? SORT_A_TO_Z : value;
    }

    final void refreshSortType() {
        mSortType = getSortTypePA(getSortValueFromPA(new String[]{SORT_TYPE}));
    }

    Predicate<R1LApplication> getFilterByLabel(String s) {
        return application -> application.getLabel().toLowerCase(Locale.getDefault()).contains(s.toLowerCase(Locale.getDefault()));
    }

    String getSortType() {
        return mSortType;
    }

    void setSortType(String sortType) {
        mSortType = sortType;
    }

    @Nullable
    String getSortValueFromPA(String[] args) {
        try (Cursor cursor = mContext.getContentResolver().query(
                APP_DRAWER_URI, null, null, args, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(cursor.getColumnIndex(COLUMN_DATA_VALUE));
            }
        } catch (Exception e) {
            GLog.w(TAG, "getSortType: Data has not been found");
        }
        return null;
    }

    public void clear() {
        mContext = null;
        mSortType = null;
    }
}
