/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts;

import android.annotation.SuppressLint;
import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutDataManager {
    private static final String TAG = ShortcutDataManager.class.getSimpleName();

    private ShortcutsSource mShortcutsSource;
    private ShortcutMapper mShortcutMapper;

    public ShortcutDataManager() {
    }

    public static ShortcutDataManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        mShortcutMapper = ShortcutMapper.getInstance();
        mShortcutsSource = ShortcutsSource.getInstance();
        mShortcutsSource.init(context);
    }

    Map<Integer, String> load() {
        String jsonString = mShortcutsSource.loadShortcuts();
        GLog.d(TAG, "loaded data = " + jsonString);

        if (jsonString == null) {
            return new HashMap<>();
        }

        try {
            return mShortcutMapper.fromJson(jsonString);
        } catch (JSONException e) {
            GLog.w(TAG, "Error while parsing shortcuts data from JSON");
            return new HashMap<>();
        }

    }

    void save(Map<Integer, String> shortcuts) {
        try {
            String jsonString = mShortcutMapper.toJson(shortcuts);
            GLog.d(TAG, "save() " + jsonString);
            mShortcutsSource.saveShortcuts(jsonString);
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing shortcuts to save.");
        }
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutDataManager sInstance = new ShortcutDataManager();
    }
}
