///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ProjectionProperties.java
/// @brief   ProjectionProperties.
/// @details ProjectionProperties
/// @version 1.0
/// @author  xinying
/// @date    2020-10-19
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2020-10-19                  xinying               Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common;

import android.os.SystemProperties;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

public class ProjectionProperties {
    private static final String TAG = ProjectionProperties.class.getSimpleName();

    /**
     * ProjectionProperties singleton object.
     */
    private static ProjectionProperties mInstance = null;

    // use staic lock to keep unique.
    private static ReentrantLock sLock = new ReentrantLock();

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @return ProjectionProperties
     */
    public static synchronized ProjectionProperties getInstance() {
        if (mInstance == null) {
            mInstance = new ProjectionProperties();
        }
        return mInstance;
    }

    /**
     * Set the value for the given key.
     */
    public void set(String key, String val) {
        sLock.lock();
        try {
            LogUtil.debug(TAG, "ProjectionProperties set key: " + key + " val: " + val);
            SystemProperties.set(key, val);
        } finally {
            sLock.unlock();
        }
    }

    /**
     * Get the value for the given key.
     * @return an empty string if the key isn't found
     */
    public String get(String key) {
        sLock.lock();
        String val = null;
        try {
            val = SystemProperties.get(key);
            // LogUtil.debug(TAG, "ProjectionProperties get key: " + key + " val: " + val);
        } finally {
            sLock.unlock();
        }
        return val;
    }

    /**
     * Get the value for the given key.
     * @return if the key isn't found, return def if it isn't null, or an empty string otherwise
     */
    public String get(String key, String def) {
        sLock.lock();
        String val = null;
        try {
            val = SystemProperties.get(key, def);
            // LogUtil.debug(TAG, "ProjectionProperties get key: " + key + " def: " + def + " val: " + val);
        } finally {
            sLock.unlock();
        }
        return val;
    }

    /**
     * Get the value for the given key, and return as an integer.
     * @param key the key to lookup
     * @param def a default value to return
     * @return the key parsed as an integer, or def if the key isn't found or
     *         cannot be parsed
     */
    public int getInt(String key, int def) {
        sLock.lock();
        int val = 0;
        try {
            val = SystemProperties.getInt(key, def);
            // LogUtil.debug(TAG, "ProjectionProperties getInt key: " + key + " def: " + def + " val: " + val);
        } finally {
            sLock.unlock();
        }
        return val;
    }

    /**
     * Get the value for the given key, and return as a long.
     * @param key the key to lookup
     * @param def a default value to return
     * @return the key parsed as a long, or def if the key isn't found or
     *         cannot be parsed
     */
    public long getLong(String key, long def) {
        sLock.lock();
        long val = 0;
        try {
            val = SystemProperties.getLong(key, def);
            // LogUtil.debug(TAG, "ProjectionProperties getLong key: " + key + " def: " + def + " val: " + val);
        } finally {
            sLock.unlock();
        }
        return val;
    }

    /**
     * Get the value for the given key, returned as a boolean.
     * Values 'n', 'no', '0', 'false' or 'off' are considered false.
     * Values 'y', 'yes', '1', 'true' or 'on' are considered true.
     * (case sensitive).
     * If the key does not exist, or has any other value, then the default
     * result is returned.
     * @param key the key to lookup
     * @param def a default value to return
     * @return the key parsed as a boolean, or def if the key isn't found or is
     *         not able to be parsed as a boolean.
     */
    public boolean getBoolean(String key, boolean def) {
        sLock.lock();
        boolean val = false;
        try {
            val = SystemProperties.getBoolean(key, def);
            // LogUtil.debug(TAG, "ProjectionProperties getBoolean key: " + key + " def: " + def + " val: " + val);
        } finally {
            sLock.unlock();
        }
        return val;
    }
}
