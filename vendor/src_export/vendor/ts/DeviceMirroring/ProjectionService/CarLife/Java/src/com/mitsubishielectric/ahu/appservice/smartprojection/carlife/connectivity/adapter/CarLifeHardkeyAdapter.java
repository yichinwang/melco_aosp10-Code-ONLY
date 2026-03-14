///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeHardkeyAdapter.java
/// @brief   CarLife hardkey adapter.
/// @details CarLife hardkey adapter.
/// @version 1.0
/// @author  yinyn
/// @date    2019-02-19
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-02-19                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import android.media.AudioManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ConnectivityManager;

/**
 * hardkey manager adapter.
 */
public class CarLifeHardkeyAdapter {

    private static final String TAG = "CarLifeHardkeyAdapter";
    private static CarLifeHardkeyAdapter mInstance;
    private static HardKeyManager mHardKeyManager;

    /**
     * get CarLifeHardkeyAdapter instance.
     */
    public static CarLifeHardkeyAdapter getInstance() {
        if (mInstance == null) {
            mInstance = new CarLifeHardkeyAdapter();
        }
        return mInstance;
    }

    /**
     * init.
     * @param hardKeyManager hardKeyManager handler
     */
    public void init(HardKeyManager hardKeyManager) {
        LogUtil.info(TAG, "init hardKeyManager:" + hardKeyManager);
        mHardKeyManager = hardKeyManager;
        registerHardKeyListener();
    }

    public void unInit() {
        LogUtil.info(TAG, "unInit");
        unregisterHardKeyListener();
    }

    private CarLifeHardkeyAdapter() {

    }

    private final HardKeyManager.HardKeyListener mHardKeyListener =
        new HardKeyManager.HardKeyListener() {
        @Override
        public void onHardKeyEvent(int key, int value, int priority) {
            LogUtil.info(TAG, "onHardKeyEvent key: " + key
                         + " value: " + value
                         + " priority: " + priority);
            handleHardKey(key, value, priority);
        }
    };

    /**
    * register HardKey Listener.
    */
    private void registerHardKeyListener() {
        LogUtil.info(TAG, "registerHardKeyListener is invoke~");
        mHardKeyManager.registerHardKeyListener(mHardKeyListener);

    }

    /**
     * unregister HardKey Listener.
     */
    private void unregisterHardKeyListener() {
        LogUtil.info(TAG, "unregisterHardKeyListener is invoke~");
        if (mHardKeyManager == null) {
            LogUtil.info(TAG, "mHardKeyManager is null return");
            return;
        }
        mHardKeyManager.unregisterHardKeyListener(mHardKeyListener);
    }

    private void handleHardKey(int key, int value, int priority) {
        ConnectivityManager.getInstance().hardkeyHandler(key,value,priority);
    }

}
