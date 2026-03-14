/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

/**
 * Provides an API for storing key-value like data
 * in the nonvolatile way.
 * Uses {@link android.content.SharedPreferences} for operating with
 * the disk storage.
 *
 * Usage exapmle:
 *
 * class Extender extends AppManagerSaverDelayed {
 *     public Extender(Context context) {
 *         super(context, "Data");
 *     }
 *     ...
 *     public void apply() {
 *         ...
 *         super.apply();
 *         ...
 *     }
 * }
 * ...
 * Extender saver = new Extender(context);
 * saver.saveString("answer", "42");
 * saver.apply();
 * ...
 */
abstract class AppManagerSaverDelayed {

    private SharedPreferences mPrefs;

    private SharedPreferences.Editor mEditor;

    /**
     * Creates an object initialized with {@link android.content.SharedPreferences}
     * based on the given context and filename.
     *
     * @param context An application context.
     * @param fileName A name of the file to hold values.
     */
    protected AppManagerSaverDelayed(Context context, String fileName) {
        mPrefs = context.getSharedPreferences(fileName,
                Context.MODE_PRIVATE);
        mEditor = mPrefs.edit();
    }

    /**
     * Set the String value in the internal storage.
     * To be written into the file once {@link #apply()} is called.
     *
     * @param key The name of the set value.
     * @param value The value to set.
     */
    protected void saveString(String key, String value) {
        mEditor.putString(key, value);
    }

    /**
     * Get the String value from the storage.
     *
     * @param key The name of the requested value.
     * @param defaultValue A value to return if there is no such key in the storage.
     * @return The value associated with the given key
     * or defaultValue if there is no such key.
     */
    protected String getString(String key, String defaultValue) {
        return mPrefs.getString(key, defaultValue);
    }

    /**
     * Set the long value in the internal storage.
     * To be written into the file once {@link #apply()} is called.
     *
     * @param key The name of the set value.
     * @param value The value to set.
     */
    protected void saveLong(String key, long value) {
        mEditor.putLong(key, value);
    }

    /**
     * Get the long value from the storage.
     *
     * @param key The name of the requested value.
     * @param defaultValue A value to return if there is no such key in the storage.
     * @return The value associated with the given key
     * or defaultValue if there is no such key.
     */
    protected long getLong(String key, long defaultValue) {
        return mPrefs.getLong(key, defaultValue);
    }

    /**
     * Get the int value from the storage.
     *
     * @param key The name of the requested value.
     * @param defaultValue A value to return if there is no such key in the storage.
     * @return The value associated with the given key
     * or defaultValue if there is no such key.
     */
    protected int getInt(String key, int defaultValue) {
        return mPrefs.getInt(key, defaultValue);
    }

    /**
     * Set the int value in the internal storage.
     * To be written into the file once {@link #apply()} is called.
     *
     * @param key The name of the set value.
     * @param value The value to set.
     */
    protected void saveInt(String key, int value) {
        mEditor.putInt(key, value);
    }

    /**
     * Set the float value in the internal storage.
     * To be written into the file once {@link #apply()} is called.
     *
     * @param key The name of the set value.
     * @param value The value to set.
     */
    protected void saveFloat(String key, float value) {
        mEditor.putFloat(key, value);
    }

    /**
     * Get the float value from the storage.
     *
     * @param key The name of the requested value.
     * @param defaultValue A value to return if there is no such key in the storage.
     * @return The value associated with the given key
     * or defaultValue if there is no such key.
     */
    protected float getFloat(String key, float defaultValue) {
        return mPrefs.getFloat(key, defaultValue);
    }

    /**
     * Set the array of float values in the internal storage.
     * To be written into the file once {@link #apply()} is called.
     *
     * Lengths of both arrays must be equal.
     *
     * @param keys The array of names for the set values.
     * @param valuee The array of values to set.
     */
    protected void saveFloatData(String[] keys, float[] values) {
        if (keys.length == values.length) {
            for(int i = 0; i< keys.length; i++) {
                mEditor.putFloat(keys[i], values[i]);
            }
        }
    }

    /**
     * Set the array of int values in the internal storage.
     * To be written into the file once {@link #apply()} is called.
     *
     * Lengths of both arrays must be equal.
     *
     * @param keys The array of names for the set values.
     * @param valuee The array of values to set.
     */
    protected void saveIntData(String[] keys, int[] values) {
        if (keys.length == values.length) {
            for(int i = 0; i< keys.length; i++) {
                mEditor.putInt(keys[i], values[i]);
            }
        }
    }

    /**
     * Mark the given key as one to be removed once {@link #apply()} is called.
     *
     * All removals are done first,
     * regardless of whether you called remove before or after save_ methods.
     *
     * @param key The key to remove.
     */
    protected void removeValue(String key) {
        mEditor.remove(key);
    }

    /**
     * Check whether the given key exists in the internal storage.
     *
     * @param key The name of the preference to check
     * @return Returns true if the given key exists in the internal storage,
     * otherwise false.
     */
    protected boolean contains(String key) {
        return mPrefs.contains(key);
    }

    /**
     * Get all values with associated keys from the internal storage.
     *
     * Do not modify the map returned by this method, or alter any of its contents.
     * The consistency of the internal is not guaranteed if you do.
     *
     * @return A map containing a list of
     * pairs key/value representing the stored values.
     */
    protected Map<String, ?> getAll() {
        return mPrefs.getAll();
    }

    /**
     * Mark all keys to be removed from the storage once {@link #apply()} is called.
     */
    protected void clear() {
        mEditor.clear();
    }

    /**
     * Apply all changes done in the internal storage
     * and asynchronous write them to the file.
     */
    protected void apply() {
        mEditor.apply();
    }

}
