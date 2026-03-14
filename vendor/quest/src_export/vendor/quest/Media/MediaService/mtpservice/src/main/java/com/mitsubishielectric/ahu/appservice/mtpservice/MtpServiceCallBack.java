/**
 * @file        MtpServiceCallBack.java
 * @brief       This class is a stub implementation for
 *              {@link com.mitsubishielectric.ahu.appservice.mtpservice.MtpService}. bind AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceCallBacks;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is a stub implementation for
 *        {@link com.mitsubishielectric.ahu.appservice.mtpservice.MtpService} bind AIDL.
 */
public class MtpServiceCallBack extends IMtpServiceCallBacks.Stub {

    /**
     * Member variable for holding instance of MtpServiceManager.
     */
    private final MtpServiceManager mMtpServiceManager = MtpServiceManager.getMtpServiceManager();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief default constructor
     */
    public MtpServiceCallBack() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    @Override
    public IMtpServiceInterface getSyncConnection() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new MtpServiceInterface();
    }

    /**
     * @brief Register sync connection
     * @param mtpServiceListener :ImtpServiceListener
     */
    @Override
    public void registerAsyncConnection(IMtpServiceListener mtpServiceListener)
            throws RemoteException {
        TraceLog.entryLog();

        mMtpServiceManager.registerAsyncConnection(mtpServiceListener);
        TraceLog.log(Log.INFO, TAG, "Mtp MtpServiceCallBack registerAsyncConnection: ");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLBK_REG_ASYNC_CONNECTION);
        TraceLog.exitLog();
    }

    /**
     * @brief Un register async connection
     * @param mtpServiceListener :ImtpServiceListener
     */
    @Override
    public void unRegisterAsyncConnection(IMtpServiceListener mtpServiceListener)
            throws RemoteException {
        TraceLog.entryLog();
        mMtpServiceManager.unRegisterAsyncConnection(mtpServiceListener);
        TraceLog.log(Log.INFO, TAG, "Mtp MtpServiceCallBack unRegisterAsyncConnection: ");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_CLBK_UNREG_ASYNC_CONNECTION);
        TraceLog.exitLog();
    }
}
