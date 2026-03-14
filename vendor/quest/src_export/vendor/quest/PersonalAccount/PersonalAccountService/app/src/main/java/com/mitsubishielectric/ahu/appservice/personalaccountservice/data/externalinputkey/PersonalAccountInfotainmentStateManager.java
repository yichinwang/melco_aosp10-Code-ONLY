/**
 * @file        PersonalAccountInfotainmentStateManager.java
 * @brief       Manager class for InfotainmentStateManager service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This will manage communication with InfotainmentStateManager service.
 */
public class PersonalAccountInfotainmentStateManager {

    /**
     * Member variable for keeping the instance of PersonalAccountInfotainmentStateManager.
     */
    private static PersonalAccountInfotainmentStateManager sPersonalAccountInfotainmentStateManager;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IPersonalAccountInfotainmentStateManagerListener.
     */
    private IPersonalAccountInfotainmentStateManagerListener mPersonalAccountInfotainmentStateManagerListener;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Variable to store instance of mIsStateWindowChangeListener
     */
    private ISystemUiWindowsListener mIsStateWindowChangeListener;

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the infotainment service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_ONSERVICE_CNCTD_INFO_SRVS_CNCTD);
            if (mInfotainmentStateManagerService != null) {
                mPersonalAccountInfotainmentStateManagerListener.onConnected();
            } else {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_SERVICE_CNNCTD_NULL);
            }
        }

        /**
         * @brief This method is called when the infotainment service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_SERVICE_INFO_SRVS_DISCNNCTD);
            if (mInfotainmentStateManagerService != null) {
                if (mAvailabilityChangeListener != null) {
                    try {
                        mInfotainmentStateManagerService.unsubscribeAvailability(mAvailabilityChangeListener);
                        unsubscribeSystemUiWindowsListener(mIsStateWindowChangeListener);
                    } catch (RemoteException e) {
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_INFO_STATE_MNGR_SERVICE_DISCNNCTD_REMOTE_EXCEPTION);
                    }
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_INFO_STATE_MNGR_SERVICE_DISCNNCTD_REMOTE_CHNG_LISTNER_NULL);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_SERVICE_DISCNNCTD_NULL);
            }
        }
    };

    /**
     * @brief This method is called for getting the PersonalAccountInfotainmentStateManager instance.
     * @return PersonalAccountInfotainmentStateManager : return the PersonalAccountInfotainmentStateManager instance.
     */
    public static synchronized PersonalAccountInfotainmentStateManager getInstance() {
        if (sPersonalAccountInfotainmentStateManager == null) {
            synchronized (PersonalAccountInfotainmentStateManager.class) {
                if (sPersonalAccountInfotainmentStateManager == null) {
                    sPersonalAccountInfotainmentStateManager = new PersonalAccountInfotainmentStateManager();
                }
            }
        } else {
            TraceLog.log(Log.WARN, PersonalAccountServiceConstants.TAG,
                    "PersonalAccountInfotainmentStateManager instance is not null");
        }
        return sPersonalAccountInfotainmentStateManager;
    }

    /**
     * @brief Method to initialise PersonalAccountInfotainmentStateManager class.
     * @param context : Context of service.
     * @param listener : Instance of IPersonalAccountInfotainmentStateManagerListener.
     */
    public void init(Context context, IPersonalAccountInfotainmentStateManagerListener listener) {
        mPersonalAccountInfotainmentStateManagerListener = listener;
        Intent intentInfoService = new Intent(PersonalAccountServiceConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(PersonalAccountServiceConstants.ISM_PACKAGE_NAME,
                PersonalAccountServiceConstants.ISM_SERVICE_NAME);
        if (context != null) {
            if (context.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_INIT_BINDING_SUCCESS);
            } else {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_INIT_BINDING_FAILED);
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_INIT_CONTEXT_INSTANCE_NULL);
        }
    }

    /**
     * @brief Method to subscribe IAvailabilityChangeListener
     * @param availabilityChangeListener : Instance of IAvailabilityChangeListener.
     */
    public void subscribeAvailability(IAvailabilityChangeListener availabilityChangeListener) {
        if (availabilityChangeListener != null) {
            mAvailabilityChangeListener = availabilityChangeListener;
            try {
                mInfotainmentStateManagerService.subscribeAvailability(mAvailabilityChangeListener);
            } catch (RemoteException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_INFO_STATE_MNGR_SUBS_AVAILABILITY_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_SUBS_AVAILABILITY_CHNG_LISTNER_NULL);
        }
    }

    /**
     * @brief Method to subscribe state changes
     * @param isStateChangeListener : Instance of ISStateChangeListener
     */
    public void subscribeStateChange(ISStateChangeListener isStateChangeListener) {
        if (isStateChangeListener != null) {
            try {
                mInfotainmentStateManagerService.subscribeSMState(isStateChangeListener);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_INFO_STATE_MNGR_SUBS_STATE_CHNG_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_SUBS_STATE_CHNG_LISTNER_NULL);
        }
    }


    /**
     * @brief Method to subscribe window changes
     * @param iSystemUiWindowsListener : Instance of iSystemUiWindowsListener
     */
    public void subscribeSystemUiWindowChange(ISystemUiWindowsListener iSystemUiWindowsListener) {
        if (iSystemUiWindowsListener != null) {
            mIsStateWindowChangeListener = iSystemUiWindowsListener;
            try {
                mInfotainmentStateManagerService.subscribeSystemUiWindowsManager(mIsStateWindowChangeListener);
            } catch (RemoteException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_INFO_SYSTEM_WINDOW_REMOTE_EXCEPTION, e.toString());
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_INFO_STATE_MNGR_SUBS_STATE_CHNG_LISTNER_NULL);
        }
    }

    private void unsubscribeSystemUiWindowsListener(ISystemUiWindowsListener iSystemUiWindowsListener) {
        if (mInfotainmentStateManagerService != null && iSystemUiWindowsListener != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSystemUiWindowsManager(iSystemUiWindowsListener);
            } catch (RemoteException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_INFO_SYSTEM_WINDOW_UNSUBSCRIBE_REMOTE_EXCEPTION, e.toString());
            }
            mInfotainmentStateManagerService = null;
        }
    }



    /**
     * @brief Interface for PersonalAccountInfotainmentStateManager callback methods.
     */
    public interface IPersonalAccountInfotainmentStateManagerListener {

        /**
         * @brief Service connected callback.
         */
        void onConnected();
    }
}
