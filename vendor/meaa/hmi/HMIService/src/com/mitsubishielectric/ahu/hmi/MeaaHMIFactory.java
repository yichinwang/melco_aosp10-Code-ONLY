/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Class factory to provide customizable MeaaHMI components.
 */
public class MeaaHMIFactory {
    private static final String TAG = "MeaaHMIFactory";

    static MeaaHMIFactory mFactory;

    public static MeaaHMIFactory getInstance() {
        return mFactory;
    }

    public static void createFromConfig(Context context) {
        final String clsName = context.getString(R.string.config_MeaaHMIFactoryComponent);
        if (clsName == null || clsName.length() == 0) {
            throw new RuntimeException("No MeaaHMIFactory component configured");
        }

        try {
            Class<?> cls = null;
            cls = context.getClassLoader().loadClass(clsName);
            mFactory = (MeaaHMIFactory) cls.newInstance();
        } catch (Throwable t) {
            GLog.w(TAG, "Error creating MeaaHMIFactory component: " + clsName, t);
            throw new RuntimeException(t);
        }
    }

    public MeaaHMIFactory() {}

    public <T> T createInstance(Class<T> classType) {
        return null;
    }
}
