/*
 * @file      ServiceManagerWatcher.java
 * @brief     Siriusxm service manager watcher is used to listen for service manager update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.util.Log;
import android.util.SparseBooleanArray;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.ServiceManagerState;
import com.siriusxm.emma.generated.ServiceState;

/**
 * @brief Siriusxm service manager watcher is used to listen for service manager update.
 */
public class ServiceManagerWatcher {

    /**
     * Constant field for keeping the user data service id.
     */
    public static final int USER_DATA_SERVICE_ID = 1;

    /**
     * Constant field for keeping the audio player service id.
     */
    public static final int AUDIO_SERVICE_ID = 2;

    /**
     * Constant field for keeping the sports service id.
     */
    public static final int SPORTS_SERVICE_ID = 3;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the the boolean array which save ready state.
     */
    private SparseBooleanArray mBooleanArrayReady;

    /**
     * Member variable for keeping the listener object.
     */
    private ServiceEventListener mListener;

    /**
     * @brief This is parameterized constructor for the class.
     * @param serviceEventListener : Interface for state callbacks.
     */
    public ServiceManagerWatcher(ServiceEventListener serviceEventListener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mListener = serviceEventListener;
        mBooleanArrayReady = new SparseBooleanArray();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for every state change.
     * @param serviceId : Emma ServiceId object.
     * @param state     : String states.
     */
    public void onServiceStateUpdate(int serviceId, ServiceState state) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_WATCHER_SERVICE_UPDATED,
                serviceId);
        updateState(serviceId, state);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to update the array saving the state.
     * @param serviceId : Integer service id.
     * @param state     : String state.
     */
    private void updateState(int serviceId, ServiceState state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ServiceState received" + state.toString());
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_WATCHER_UPDATE_STATE, serviceId);
        if (ServiceState.READY_SAT.toString().equalsIgnoreCase(state.toString())) {
            mBooleanArrayReady.put(serviceId, true);
            stateReady();
        } else {
            mBooleanArrayReady.put(serviceId, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to check the watching services is ready or not.
     */
    private void stateReady() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_WATCHER_STATE_READY, "stateReady");
        if (mBooleanArrayReady.get(USER_DATA_SERVICE_ID, false)
                && mBooleanArrayReady.get(AUDIO_SERVICE_ID, false)
                && mBooleanArrayReady.get(SPORTS_SERVICE_ID, false)) {
            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENER_STATE,
                    "called READY_SAT EXECUTE_NEXT");
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
            onListenersReady();
            SiriusxmServiceManager.getInstance().startTuneTimer();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when service manager state changes.
     * @param svcMgrState : Emma object represents service manager state.
     */
    public void onServiceManagerStateUpdate(ServiceManagerState svcMgrState) {
        TraceLog.entryLog();
        if (ServiceManagerState.STOPPED.toString().equals(svcMgrState.toString())) {
            onServiceManagerStopped();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will invoked listener object to let the clients know ready state.
     */
    private void onListenersReady() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_WATCHER_LISTENER_READY);
        if (mListener != null) {
            mListener.onListenersReady();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify service manager is in stopped state.
     */
    private void onServiceManagerStopped() {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onListenersStopped();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to reset the service state.
     */
    public void resetServiceState() {
        if (mBooleanArrayReady != null) {
            mBooleanArrayReady.put(USER_DATA_SERVICE_ID, false);
            mBooleanArrayReady.put(AUDIO_SERVICE_ID, false);
            mBooleanArrayReady.put(SPORTS_SERVICE_ID, false);
        }
    }

    /**
     * @brief This is the interface used to notify the listeners ready and stopped states.
     */
    public interface ServiceEventListener {

        /**
         * @brief This method will invoked listener object to let the clients know ready state.
         */
        void onListenersReady();

        /**
         * @brief This method will invoked listener object to let the clients know stopped state.
         */
        void onListenersStopped();
    }
}
