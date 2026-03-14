/**
 * @file       IsmManager.java
 * @brief      IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.engmode.ism;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 */
public class IsmManager {

    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static final IsmManager ISM_MANAGER = new IsmManager();

    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mInfotainmentStateManagerService = null;

        }
    };

    /**
     * @brief Default Constructure.
     */
    private IsmManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of IsmManager.
     * @return ISM_MANAGER : Instance of IsmManager.
     */
    public static IsmManager getInstance() {
        entryLog();
        exitLog();
        return ISM_MANAGER;
    }

    /**
     * @brief Method of bind Ism Service.
     * @param context : instance of Context.
     */
    public void bindService(Context context) {
        entryLog();
        mContext = context;
        Intent intentInfoService = new Intent(EngModeServiceConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(EngModeServiceConstants.ISM_PACKAGE_NAME,
                EngModeServiceConstants.ISM_SERVICE_NAME);
        if (mContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(EngModeLogIds.ISM_BINDER_SUCCESSFUL);

        } else {
            mLoggerInstance.info(EngModeLogIds.ISM_BINDER_UNSUCCESSFUL);

        }
        exitLog();
    }

    /**
     * @brief Method to Unbind Ism Service .
     * @param context : Context type.
     */
    public void unBindService(Context context) {
        TraceLog.entryLog();
        mInfotainmentStateManagerService = null;
        context.unbindService(mIsmConnection);
        mLoggerInstance.info(EngModeLogIds.ISM_SERVICE_UN_BINDER_SUCCESSFUL);
        TraceLog.exitLog();

    }


    /**
     * @brief Method to subscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    public void subscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeAvailability(availabilityChangeListener);
                mLoggerInstance.info(EngModeLogIds.SCREEN_OFF_SUBSCRIBE);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(EngModeLogIds.SCREEN_OFF_SUBSCRIBE_ERROR, exception.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    public void unSubscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeAvailability(availabilityChangeListener);
                mLoggerInstance.info(EngModeLogIds.SCREEN_OFF_UNSUBSCRIBE);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(EngModeLogIds.SCREEN_OFF_UN_SUBSCRIBE_ERROR, exception.getMessage());
            TraceLog.exceptionLog("unSubscribeScreenOff() Exception occurred",
                    exception);
        }
        exitLog();
    }
}
