/**
 * @file        BtServiceCallBack.java
 * @brief       This class is a stub implementation for
 *              {@link com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceCallBacks}.
 *              bind AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceCallBacks;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is a stub implementation for
 *        {@link com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceCallBacks} bind AIDL.
 */
public class BtServiceCallBack extends IBtServiceCallBacks.Stub {

    /**
     * Member variable for holding instance of BtServiceManager.
     */
    private final BtServiceManager mBtServiceManager = BtServiceManager.getBtServiceManager();

    /**
     * @brief  API to get sync connection object.
     * @return IBtServiceInterface: Provides an AIDL interface which can be used to execute a
     *         task in service.
     */
    @Override
    public IBtServiceInterface getSyncConnection() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new BtServiceInterface();
    }

    /**
     * @brief Register sync connection
     * @param btServiceListener : IBtServiceListener
     */
    @Override
    public void registerAsyncConnection(IBtServiceListener btServiceListener) {
        TraceLog.entryLog();
        mBtServiceManager.registerAsyncConnection(btServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Un register async connection
     * @param btServiceListener : IBtServiceListener
     */
    @Override
    public void unRegisterAsyncConnection(IBtServiceListener btServiceListener) {
        TraceLog.entryLog();
        mBtServiceManager.unRegisterAsyncConnection(btServiceListener);
        TraceLog.exitLog();
    }
}
