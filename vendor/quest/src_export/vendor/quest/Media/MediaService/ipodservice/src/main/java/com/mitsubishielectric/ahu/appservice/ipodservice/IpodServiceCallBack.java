/**
 * @file        IpodServiceCallBack.java
 * @brief       This class is a stub implementation for
 *              {@link com.mitsubishielectric.ahu.appservice.ipodservice.IpodService}. bind AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is a stub implementation for
 *        {@link IpodService} bind AIDL.
 */
public class IpodServiceCallBack extends IipodServiceCallBacks.Stub {

    /**
     * Member variable for keeping the instance of IpodServiceManager.
     */
    private final IpodServiceManager mIpodServiceManager =
            IpodServiceManager.getIpodServiceManager();

    /**
     * @brief API to get sync connection object.
     * @return IipodServiceInterface : Provides an AIDL interface which can be used to execute a
     *         task in service.
     */
    @Override
    public IipodServiceInterface getSyncConnection() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new IpodServiceInterface();
    }

    /**
     * @brief API to register a async connection.
     * @param ipodServiceListener : AIDL interface through which service communicate with
     *                             Media Service.
     */
    @Override
    public void registerAsyncConnection(IipodServiceListener ipodServiceListener) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodServiceManager.registerAsyncConnection(ipodServiceListener);
    }

    /**
     * @brief API to unregister a async connection.
     * @param ipodServiceListener : AIDL interface through which service communicate with
     *                             Media Service.
     */
    @Override
    public void unRegisterAsyncConnection(IipodServiceListener ipodServiceListener) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodServiceManager.unregisterAsyncConnection(ipodServiceListener);
    }

    /**
     * @brief API to register a async connection.
     * @param projectionServiceListener : AIDL interface through which service communicate with
     *                             Media-projection Service.
     */
    @Override
    public void registerProjectionListener(IipodProjectionServiceListener projectionServiceListener) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodServiceManager.registerProjectionListener(projectionServiceListener);
    }

    /**
     * @brief API to unregister a async connection.
     * @param projectionServiceListener : AIDL interface through which service communicate with
     *                             Media-projection Service.
     */
    @Override
    public void unRegisterProjectionListener(IipodProjectionServiceListener projectionServiceListener) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodServiceManager.unRegisterProjectionListener(projectionServiceListener);
    }
}