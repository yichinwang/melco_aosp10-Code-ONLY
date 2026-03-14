/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.variantinfo;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.concurrent.atomic.AtomicReference;

/**
 * This class is API to VarianInfoService in AppManager project
 */
public final class VarianInfoManager {

    private static VarianInfoManager sInstance = new VarianInfoManager();

    private AtomicReference<IVariantInfo> mIVariantInfo = new AtomicReference<>();

    private volatile boolean mIsTbmPresenceCached;

    private volatile int mTbmPresent = AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;

    /**
     * It is a singleton. Use the {@link #getInstance()} method.
     */
    private VarianInfoManager() {

    }

    public static VarianInfoManager getInstance() {
        return sInstance;
    }

    synchronized void setVariantInfo(IVariantInfo variantInfo) {
        mIVariantInfo.set(variantInfo);
    }

    public synchronized int getTBMPresent() {
        int result = AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;

        if (mIsTbmPresenceCached) {
            result = mTbmPresent;
        } else {
            if (mIVariantInfo.get() != null) {
                try {
                    result = mIVariantInfo.get().getTBMPresent();
                    mTbmPresent = result;
                } catch (PropertyNotSupported e) {
                    MLog.w(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_VI_GET_TBM_NOT_SUPPORTED);
                }
                mIsTbmPresenceCached = true;
            } else {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_VI_GET_TBM_VI_NULL);
            }
        }

        return result;
    }

    /**
     * Obtains the value of TBMPresent without caching it.
     * @return TBMPresent value or
     * {@link com.fca.uconnectservice.connections.AppManagerLoader#PROPERTY_NOT_SUPPORTED_VALUE}
     * in case of error.
     */
    synchronized int getTBMPresentAvoidingCache() {
        int result = AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;

        if (mIVariantInfo.get() != null) {
            try {
                result = mIVariantInfo.get().getTBMPresent();
            } catch (PropertyNotSupported e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_VI_GET_TBM_NO_CACHE_NOT_SUPPORTED);
            }
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_VI_GET_TBM_NO_CACHE_VI_NULL);
        }

        return result;
    }

    /**
     * Sets cached value of TBMPresent.
     * Also, sets {@link #mIsTbmPresenceCached} to true.
     * @param value Value to be setted into {@link #mTbmPresent}.
     */
    synchronized void setCachedTBMPresent(int value) {
        mTbmPresent = value;
        mIsTbmPresenceCached = true;
    }

    /**
     * Returns a status indicating whether a connection with VariantInfo is established.
     * @return A connection status.
     */
    synchronized public boolean isConnected() {
        return mTbmPresent != AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;
    }
}
