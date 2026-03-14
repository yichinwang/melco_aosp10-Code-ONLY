/**
 * @file      SportsServiceListener.java
 * @brief     This is the stub class for callbacks from Siriusxm Framework UserDataService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceManagerWatcher;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;

/**
 * @brief Callbacks from Siriusxm Framework SportsService.
 */
public class SportsServiceListener extends IServiceListener {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for keeping the service listener pointer.
     */
    private IServiceListenerWeakPtr mWeakPtr;

    /**
     * @brief This is the parameterized constructor for SportsServiceListener.
     * @param serviceManager :To keep the instance of ServiceManager.
     */
    public SportsServiceListener(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method notified when on service state update is happened.
     * @param state :The state of the service.
     */
    @Override
    public void onServiceStateUpdate(ServiceState state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ServiceState" + state.toString());
        mLogUtility.info(SiriusServiceLogIds.SPORTS_SERVICE_LISTENER, state.toString());
        SiriusxmExtendedServiceManager.getInstance()
                .onServiceStateUpdate(ServiceManagerWatcher.SPORTS_SERVICE_ID, state);
        TraceLog.entryLog();
    }

    /**
     * @brief This method triggered for service events from emma for sports service.
     * @param event : To keep the instance of ServiceEvent.
     */
    @Override
    public void onUpdate(ServiceEvent event) {
        TraceLog.entryLog();
        if (event != null) {
            String eventName = event.getName();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "event name: " + eventName);
            mLogUtility.info(SiriusServiceLogIds.SPORTS_SERVICE_LISTENER_ON_UPDATE, event.getName());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method registering SportsService listener.
     */
    public void registerListener() {
        ISportsService sportsService = ServiceUtil.getSportsService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!sportsService.addServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in registerListener";
        } else {
            message = "Successful registerListener";
        }
        mLogUtility.warn(SiriusServiceLogIds.SPORTS_SERVICE_LISTENER_REGISTER_LISTENER, message);
    }

    /**
     * @brief This method removes SportsService listener.
     */
    public void removeListener() {
        ISportsService sportsService = ServiceUtil.getSportsService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!sportsService.removeServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in removeListener";
        } else {
            message = "Successful removeListener";
        }
        mLogUtility.warn(SiriusServiceLogIds.SPORTS_SERVICE_LISTENER_REMOVE_LISTENER, message);
    }
}