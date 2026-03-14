/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.lastpage;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Volodymyr Maifet volodymyr.maifet@globallogic.com>
 */
public class LastPageHelper {
    private static final String TAG = LastPageHelper.class.getSimpleName();
    private static final String LAST_PAGE_PREFERENCES = "last_page";
    private static final String LAST_PAGE_INDEX_KEY = "last_page_index";
    private final SharedPreferences mSharedPreferences;
    public static final int NO_INDEX = -1;
    private int mCurrentPageIndex = NO_INDEX;

    public LastPageHelper(Context context) {
        mSharedPreferences = context.getSharedPreferences(LAST_PAGE_PREFERENCES, Context.MODE_PRIVATE);
    }

    public void setCurrentPageIndex(int pageIndex) {
        mCurrentPageIndex = pageIndex;
    }

    public int getLastPageIndex() {
        if (mCurrentPageIndex != NO_INDEX) {
            return mCurrentPageIndex;
        } else {
            return mSharedPreferences.getInt(LAST_PAGE_INDEX_KEY, NO_INDEX);
        }
    }

    @SuppressLint("ApplySharedPref")
    public void saveLastPageIndex() {
        GLog.d(TAG, "saveLastPageIndex(): " + mCurrentPageIndex);
        mSharedPreferences.edit().putInt(LAST_PAGE_INDEX_KEY, mCurrentPageIndex).commit();
    }

    public void clearLastPageIndex() {
        GLog.d(TAG, "clearLastPageIndex()");
        mSharedPreferences.edit().clear().apply();
    }
}
