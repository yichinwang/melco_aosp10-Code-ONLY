/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Logdog class lib package of the Log Functions.
 * Log data generation class for fixed/variable size cyclic log.
 */
public class LogdogCyclicData {
    /**
     * Log ID.
     */
    private int mLogId;

    /**
     * Tag string for log.
     */
    private static final String TAG = "[LogdogClassLib]";

    /**
     * Key string for JSON array log data.
     */
    private static final String JSON_ARRAY_KEY_STRING = "logdata";

    /**
     * Key string for JSON data "size".
     */
    private static final String JSON_DATA_KEY_SIZE = "size";

    /**
     * Key string for JSON data "isFloat".
     */
    private static final String JSON_DATA_KEY_ISFLOAT = "isfloat";

    /**
     * Key string for JSON data "content".
     */
    private static final String JSON_DATA_KEY_CONTENT = "content";

    /**
     * Holding data for log output in JSONObject form.
     * mLogArray is put internally.
     */
    private JSONObject mLogData = null;

    /**
     * Holding data for log output in JSONArray form.
     */
    private JSONArray mLogArray = null;

    /**
     * Debug flag.
     * For use only in the development phase.
     */
    private static final boolean DEBUG = false;

    /**
     * Constructor.
     *
     * @param id [in] log ID
     */
    public LogdogCyclicData(int id) {
        mLogId = id;
        mLogArray = new JSONArray();
    }

    /**
     * Getter of log ID.
     *
     * @return log ID
     */
    public int getLogId() {
        return mLogId;
    }

    /**
     * Creates a numeric (int) type log data.
     *
     * @param content [in] log data of int type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(int content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 4);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(int).", e);
            }
        }

        return this;
    }

    /**
     * Creates a numeric (short) type log data.
     * 
     * @param content [in] log data of short type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(short content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 2);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(short).", e);
            }
        }

        return this;
    }

    /**
     * Creates a numeric (byte) type log data.
     * 
     * @param content [in] log data of byte type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(byte content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 1);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(byte).", e);
            }
        }

        return this;
    }

    /**
     * Creates a String type log data.
     * 
     * @param size [in] string length of the log data
     * @param content [in] log data of String type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(int size, String content) {
        if (content == null) {
            return this;
        }

        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, size);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(String).", e);
            }
        }

        return this;
    }

    /**
     * Creates a boolean type log data.
     * 
     * @param content [in] log data of boolean type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(boolean content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 1);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(boolean).", e);
            }
        }

        return this;
    }

    /**
     * Creates a real number (float) type log data.
     * 
     * @param content [in] log data of float type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(float content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 4);
            json.put(JSON_DATA_KEY_ISFLOAT, true);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(float).", e);
            }
        }

        return this;
    }

    /**
     * Creates a real number (double) type log data.
     * 
     * @param content [in] log data of double type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(double content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 8);
            json.put(JSON_DATA_KEY_ISFLOAT, true);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(double).", e);
            }

        }

        return this;
    }

    /**
     * Creates a real number (long) type log data.
     *
     * @param content [in] log data of double type
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData put(long content) {
        JSONObject json = new JSONObject();
        try {
            json.put(JSON_DATA_KEY_SIZE, 8);
            json.put(JSON_DATA_KEY_CONTENT, content);
            mLogArray.put(json);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at put(long).", e);
            }

        }

        return this;
    }

    /**
     * Generates log data in JSON format.
     * 
     * @return Always returns the self-instance.
     */
    public LogdogCyclicData make() {
        mLogData = new JSONObject();
        try {
            mLogData.put(JSON_ARRAY_KEY_STRING, mLogArray);
        } catch (JSONException e) {
            if (DEBUG) {
                Log.e(TAG, "Error at make().", e);
            }
        }

        return this;
    }

    /**
     * Tranforms log data as JSONObject to string.
     *
     * @return transformed string
     */
    public String toString() {
        String str = null;
        if (mLogData != null) {
            str = mLogData.toString();
        }
        return str;
    }
}
