/**
 * @file      SiriusxmService.java
 * @brief     Siriusxm Service Base class, Media HMI bind to this class for communicating with
 *            the SiriusXM Wrapper.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice;

import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.receiver.FwRebootBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub.SiriusxmServiceInterface;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FeatureSetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of Base class for SiriusXM service.
 *        Media HMI binds to this class and communicating using AIDL interface.
 *        This class bind to the SiriusXM Tuner for communicating with the Tuner in the framework.
 */
public class SiriusxmService extends Service {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Flag to check service already bounded/started or not Instance.
     */
    private boolean mAlreadyBind = false;

    /**
     * Member variable for keeping the instance of Feature set Manager.
     */
    private FeatureSetManager mFeatureSetManager = FeatureSetManager.getInstance();

    /**
     * Instance of FwRebootBroadcastReceiver
     */
    private FwRebootBroadcastReceiver mReceiver;

    /**
     * @brief This is the default constructor for SiriusxmService.
     */
    public SiriusxmService() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method is called by the system when the service is first created.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_SERVICE_ON_CREATE);
        //Register intent to listen broadcast of framework service reboot and esm reboot
        IntentFilter intent = new IntentFilter();
        intent.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        intent.addAction(Const.ESM_REBOOT_ACTION_INTENT);
        mReceiver = new FwRebootBroadcastReceiver();
        registerReceiver(mReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called when service starts.
     * @param  intent  : Intent passed to startService.
     * @param  flags   : Additional data about this start request.
     * @param  startId : A unique integer representing this specific request to start.
     * @return int     : The return value indicates what semantics the system should use for
     *                   the service's current started state. It may be one of the constants
     *                   associated with the START_CONTINUATION_MASK bits.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_SERVICE_ON_START_COMMAND, flags);
        if (!mAlreadyBind) {
            mAlreadyBind = mFeatureSetManager.bindFeatureSetService(getApplicationContext(), intent);
        }
        // Return value set as START_STICKY for restarting the Service if it gets terminated.
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief  This method is called when the Media HMI bind with the siriusxm service.
     * @param  intent   : intent passed while calling bind service.
     * @return return the binder object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_SERVICE_ON_BIND, intent.toString());
        if (!mAlreadyBind) {
            mAlreadyBind = mFeatureSetManager.bindFeatureSetService(getApplicationContext(), intent);
        }
        TraceLog.exitLog();
        return new SiriusxmServiceInterface();
    }

    /**
     * @brief This method is called by the system when the service is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_SERVICE_ON_DESTROY, "onDestroy");
        unregisterReceiver(mReceiver);
        TraceLog.exitLog();
    }

    /**
     * @brief This is used to listen language changes.
     * @param newConfig : New system configuration.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onConfigurationChanged");
        mLogUtility.info(SiriusServiceLogIds.EMMA_LANGUAGE_UPDATE, "onConfigurationChanged");
        SiriusxmServiceManager.getInstance().onConfigurationUpdated(newConfig);
        TraceLog.exitLog();
    }
}