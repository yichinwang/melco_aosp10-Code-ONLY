/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.NonNull;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Map;

abstract class AppManagerSaver {

    private final String mFileName;
    private final Context mContext;

    protected AppManagerSaver(@NonNull Context context, @NonNull String fileName) {
        mContext = context;
        mFileName = fileName;
    }

    /**
     * The function provides interface to saving String value into file
     * @param key A key associated with the value.
     * @param value A value to be saved.
     */
    protected void saveString(@NonNull String key, @NonNull String value) {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit().putString(key, value).apply();
    }

    /**
     * The function provides interface to loading String value from file
     * @param key A key associated with the value.
     * @param defaultValue Value to return if the given key does not exist.
     * @return Previously saved value or defaultValue.
     */
    protected String getString(@NonNull String key, String defaultValue) {
        return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).getString(key, defaultValue);
    }

    /**
     * The function provides interface to saving long value into file
     * @param key A key associated with the value.
     * @param value A value to be saved.
     */
    protected void saveLong(@NonNull String key, long value) {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit().putLong(key, value).apply();
    }

    /**
     * The function provides interface to loading long value from file
     * @param key A key associated with the value.
     * @param defaultValue Value to return if the given key does not exist.
     */
    protected long getLong(@NonNull String key, long defaultValue) {
       return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).getLong(key, defaultValue);
    }

    /**
     * The function provides interface to loading int value from file.
     * @param key A key associated with the value.
     * @param defaultValue Value to return if the given key does not exist.
     * @return Previously saved value or defaultValue.
     */
    protected int getInt(@NonNull String key, int defaultValue) {
        return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).getInt(key, defaultValue);
    }

    /**
     * The function provides interface to saving int value into file.
     * @param key A key associated with the value.
     * @param value A value to be saved.
     */
    protected void saveInt(@NonNull String key, int value) {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit().putInt(key, value).apply();
    }

    /**
     * The function provides interface to saving several float values into file.
     * The lengths of the arguments should be the same and not equal to zero.
     * Otherwise, nothing will be saved.
     * @param keys An array of keys associated with values.
     * @param values An array of values to save.
     */
    protected void saveFloatData(@NonNull String[] keys, @NonNull float[] values) {
        if ((keys.length != 0) && (keys.length == values.length)) {
            Editor editor = mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit();
            for (int i = 0; i < keys.length; ++i) {
                editor.putFloat(keys[i], values[i]);
            }
            editor.apply();
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMSVR_SAVE_FLOAT_DATA_INVALID_INPUT,
                    keys.length, values.length);
        }
    }

    /**
     * The function provides interface for saving single float value into file.
     * @param key A key associated with the value.
     * @param value A value to be saved.
     */
    protected void saveFloat(@NonNull String key, float value) {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit().putFloat(key, value).apply();
    }

    /**
     * The function provides an interface for getting a float value.
     * @param key A key associated with the value.
     * @param defaultValue Value to return if the given key does not exist.
     * @return Previously saved value or defaultValue.
     */
    protected float getFloat(@NonNull String key, float defaultValue) {
        return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).getFloat(key, defaultValue);
    }

    /**
     * Provides an interface for saving single boolean value into a file.
     * @param key A key associated with the value.
     * @param value A value to be saved.
     */
    protected void saveBoolean(@NonNull String key, boolean value) {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE)
                .edit().putBoolean(key, value).apply();
    }

    /**
     * Provides an interface for getting a boolean value.
     * @param key A key associated with the value.
     * @param defaultValue A value to return if the key is not found.
     * @return Previously saved value or defaultValue.
     */
    protected boolean getBoolean(@NonNull String key, boolean defaultValue) {
        return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).getBoolean(key, defaultValue);
    }

    /**
     * The function provides interface to saving several int values into file.
     * The lengths of the arguments should be the same and not equal to zero.
     * Otherwise, nothing will be saved.
     * @param keys An array of keys associated with values.
     * @param values An array of values to save.
     */
    protected void saveIntData(@NonNull String[] keys, @NonNull int[] values) {
        if ((keys.length != 0) && (keys.length == values.length)) {
            Editor editor = mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit();
            for (int i = 0; i < keys.length; ++i) {
                editor.putInt(keys[i], values[i]);
            }
            editor.apply();
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMSVR_SAVE_INT_DATA_INVALID_INPUT,
                    keys.length, values.length);
        }
    }

    /**
     * The function provides interface to remove value from the file.
     * @param key The name of the preference to remove.
     */
    protected void removeValue(@NonNull String key) {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit().remove(key).apply();
    }

    /**
     * The function checks whether the preferences contains a specific entry.
     * @param key The name of the preference to check.
     * @return Returns true if the key exists in the preferences, false otherwise.
     */
    protected boolean contains(@NonNull String key) {
        return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).contains(key);
    }

    /**
     * Retrieve all values from the preferences.
     * @return All values in form of a Map.
     */
    protected Map<String, ?> getAll() {
        return mContext.getSharedPreferences(mFileName, MODE_PRIVATE).getAll();
    }

    /**
     * Remove all values from the preferences.
     */
    protected void clear() {
        mContext.getSharedPreferences(mFileName, MODE_PRIVATE).edit().clear().apply();
    }
}
