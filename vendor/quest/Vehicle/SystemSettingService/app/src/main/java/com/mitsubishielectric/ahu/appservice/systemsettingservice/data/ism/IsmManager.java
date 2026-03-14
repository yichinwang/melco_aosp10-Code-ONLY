/**
 * @file       IsmManager.java
 * @brief      IsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief IsmManager provides all functionality related to InfotainmentStateManager.
 */
public class IsmManager implements IIsmManager {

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
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member to hold the listeners of IIsmBinderReceiver.
     */
    private ArrayList<IIsmBinderReceiver> mIsmBinderListener = new ArrayList<>();

    /**
     * Member to hold the status of Abnormal DisplayTemp Popup.
     */
    private boolean mAbnormalDisplayTempPopupStatus;

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            notifyIsmBinderReceived();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mInfotainmentStateManagerService = null;
            if (mContext != null) {
                bindService(mContext);
            }
        }
    };

    /**
     * @brief Default Constructure.
     */
    private IsmManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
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
     * @brief Method to set application context.
     * @param context : instance of Context
     */
    @Override
    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * @brief Method of bind Ism Service.
     * @param context : instance of Context.
     */
    @Override
    public void bindService(Context context) {
        entryLog();
        mContext = context;
        Intent intentInfoService = new Intent(VsmServiceInterfaceConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(VsmServiceInterfaceConstants.ISM_PACKAGE_NAME,
                VsmServiceInterfaceConstants.ISM_SERVICE_NAME);
        if (mContext.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_BINDER_SUCCESSFUL);
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_BINDER_UNSUCCESSFUL);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe System State Listener.
     * @param systemStateListener : instance of ISystemStateListener.
     */
    @Override
    public void subscribeSystemState(ISystemStateListener systemStateListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeSystemState(systemStateListener);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_SYSTEM_STATE_SUBSCRIBE);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_SUBSCRIBE_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe System State Listener.
     * @param systemStateListener : instance of ISystemStateListener.
     */
    @Override
    public void unSubscribeSystemState(ISystemStateListener systemStateListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeSystemState(systemStateListener);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_SYSTEM_STATE_UNSUBSCRIBE);

            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_SYSTEM_STATE_UNUNSUBSCRIBE_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    @Override
    public void subscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeAvailability(availabilityChangeListener);
                mLoggerInstance.info(SystemSettingServiceLogId.SCREEN_OFF_SUBSCRIBE);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SCREEN_OFF_SUBSCRIBE);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    @Override
    public void unSubscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeAvailability(availabilityChangeListener);
                mLoggerInstance.info(SystemSettingServiceLogId.SCREEN_OFF_UNSUBSCRIBE);

            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_SCREENOFF_UNUNSUBSCRIBE_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe Full HMI status change.
     * @param fullHmiDisplayStatusListener : instance of IFullHmiDisplayStatusListener.
     */
    @Override
    public void subscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener fullHmiDisplayStatusListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeFullHmiDisplayStatus(fullHmiDisplayStatusListener);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_FULL_DISPLAY_HMI_STATUS_SUBSCRIBED);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_FULL_DISPLAY_HMI_STATUS_SUBSCRIBE_ERROR);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe Full HMI status change.
     * @param fullHmiDisplayStatusListener : instance of IFullHmiDisplayStatusListener.
     */
    @Override
    public void unSubscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener fullHmiDisplayStatusListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeFullHmiDisplayStatus(fullHmiDisplayStatusListener);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_FULL_DISPLAY_HMI_STATUS_UNSUBSCRIBED);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_UNSUBSCRIBE_HMI_DISPLAY_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe Full HMI status change.
     * @return boolean : true if state is FullHMIDisplay else false
     */
    @Override
    public boolean getFullHmiDisplayStatus() {
        entryLog();
        boolean fullHmiDisplayStatus = false;
        try {
            if (mInfotainmentStateManagerService != null) {
                fullHmiDisplayStatus = mInfotainmentStateManagerService.getFullHmiDisplayStatus();
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_FULL_DISPLAY_HMI_STATUS, fullHmiDisplayStatus);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_FULL_HMI_DISPLAY_EXCEPTION);
        }
        exitLog();
        return fullHmiDisplayStatus;
    }

    /**
     * @brief Method to get current system State.
     * @return systemState : Current System state
     */
    @Override
    public ESystemState getSystemState() {
        entryLog();
        ESystemState systemState = ESystemState.UNKNOWN;
        try {
            if (mInfotainmentStateManagerService != null
                    && mInfotainmentStateManagerService.getSystemState() != null) {
                systemState = mInfotainmentStateManagerService.getSystemState();
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_SYSTEM_STATE, systemState.name());
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_SYSTEM_STATE_NULL);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_SYSTEM_STATE_EXCEPTION);
        }
        exitLog();
        return systemState;
    }

    /**
     * @brief Method to update Geolocation popup status change.
     * @param popupStatus : Geolocation popup visibility change status
     */
    @Override
    public void geolocationPopupStatusChanged(EGeolocationPopupStatus popupStatus) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.geolocationPopupStatusChanged(popupStatus);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_GEOLOCATION_POPUP_STATUS_CHANGED,
                        popupStatus.toString());
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_GEOLOCATION_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method to notify all listeners that the IsmManager binder is set.
     */
    @Override
    public void notifyIsmBinderReceived() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.ISM_BINDER_LISTENER_SIZE, mIsmBinderListener.size());
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "ISM listener size"
                + mIsmBinderListener.size());

        for (int index = 0; index < mIsmBinderListener.size(); index++) {
            mIsmBinderListener.get(index).onIsmBinderReceived();
        }
        exitLog();
    }

    /**
     * @brief This interface is used to notify listeners that IsmManager Binder is received.
     * @param ismBinderReceiver : Instance of IIsmBinderReceiver.
     */
    @Override
    public void registerIsmBinderListener(IIsmBinderReceiver ismBinderReceiver) {
        entryLog();
        mIsmBinderListener.add(ismBinderReceiver);
        exitLog();
    }

    /**
     * @brief Method to subscribe Abnormal DisplayTemp Popup status change.
     * @param abnormalDisplayTempPopupStatusListener : instance of IAbnormalDisplayTempPopupStatusListener.
     */
    @Override
    public void subscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener abnormalDisplayTempPopupStatusListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeAbnormalDisplayTempPopupStatus(
                        abnormalDisplayTempPopupStatusListener);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_STATUS_SUBSCRIBED);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_STATUS_SUBSCRIBE_ERROR);
        }
        exitLog();
    }


    /**
     * @brief Method to unsubscribe Abnormal DisplayTemp Popup status change.
     * @param abnormalDisplayTempPopupStatusListener : instance of IAbnormalDisplayTempPopupStatusListener.
     */
    @Override
    public void unsubscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener abnormalDisplayTempPopupStatusListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeAbnormalDisplayTempPopupStatus(
                        abnormalDisplayTempPopupStatusListener);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_STATUS_UNSUBSCRIBED);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_STATUS_UNSUBSCRIBE_ERROR);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe Radio Off Delay Value status change.
     * @param radioOffDelayListener : instance of IRadioOffDelayListener.
     */
    @Override
    public void subscribeRadioOffDelay(IRadioOffDelayListener radioOffDelayListener) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeRadioOffDelay(
                        radioOffDelayListener);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_RADIO_OFF_DELAY_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method to get Abnormal DisplayTemp Popup status change.
     * @return boolean : status of AbnormalDisplayTemp
     */
    @Override
    public EDisplayTempPopupStatus getAbnormalDisplayTempPopupStatus() {
        entryLog();

        EDisplayTempPopupStatus eDisplayTempPopupStatus = null;
        try {
            if (mInfotainmentStateManagerService != null) {
                eDisplayTempPopupStatus = mInfotainmentStateManagerService.getAbnormalDisplayTempPopupStatus();
                if (eDisplayTempPopupStatus != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_GET_STATUS,
                            eDisplayTempPopupStatus.name());
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_GET_STATUS_NULL,
                            "Display Temp position" + eDisplayTempPopupStatus);
                }
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_DISPLAY_TEMP_EXCEPTION);
        }
        exitLog();

        return eDisplayTempPopupStatus;
    }

    /**
     * @brief This method is used to get Radio Off Delay status.
     * @return int : Radio Off Delay status.
     */
    @Override
    public int getRadioOffDelay() {
        entryLog();
        int radioOffDelay = 0;
        try {
            radioOffDelay = mInfotainmentStateManagerService.getRadioOffDelay();
        } catch (RemoteException e) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_RADIO_OFF_DELAY_EXCEPTION);
        }
        exitLog();
        return radioOffDelay;
    }

    /**
     * @brief This interface is used to set the radio off delay.
     * @param switchOffTime :Radio off delay in Seconds
     */
    @Override
    public void setswitchOffTimeoutSettingValueChanged(int switchOffTime) {
        entryLog();
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.switchOffTimeoutSettingValueChanged(switchOffTime);
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_SWITCH_OFF_TIME_SETTING_VALUE, switchOffTime);
            }
        } catch (RemoteException e) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ISM_SWITCH_OFF_TIME_EXCEPTION);
        }
        exitLog();
    }
}
