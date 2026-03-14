/**
 * @file    PersonalAccountSettingsManager.java
 * @brief   This class helps to clear personal data & restore default settings on reset.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author  Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class helps to clear personal data & restore default settings on reset.
 */
public class PersonalAccountSettingsManager implements IPersonalAccountSettingsManager {

    /**
     * Member variable to hold the static instance of PersonalAccountSettingsManager.
     */
    private static final PersonalAccountSettingsManager PERSONAL_ACCOUNT_SETTINGS_MANAGER = new
            PersonalAccountSettingsManager();

    /**
     * Member variable to hold instance of IPersonalAccountVehicleInterface
     */
    private IPersonalAccountVehicleInterface mIPersonalAccountVehicleInterface;

    /**
     * Member variable to store instance of PersonalAccountManager.
     */
    private PersonalAccountManager mPersonalAccountManager = PersonalAccountManager.getInstance();

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    /**
     * @return PersonalAccountSettingsManager : Instance of PersonalAccountSettingsManager.
     * @brief Method to get static instance of PersonalAccountSettingsManager.
     */
    public static PersonalAccountSettingsManager getInstance() {
        entryLog();
        exitLog();
        return PERSONAL_ACCOUNT_SETTINGS_MANAGER;
    }

    /**
     * @param requestType : integer type
     * @brief Method to clear PersonalAccount Data.
     */
    @Override
    public void clearPersonalAccountData(int requestType) {
        entryLog();
        try {
            if (mPersonalAccountManager.getIPersonalAccountListenerService() != null) {
                mIPersonalAccountVehicleInterface = mPersonalAccountManager.getIPersonalAccountListenerService()
                        .registerVehicleInterface();
                mIPersonalAccountVehicleInterface.clearPersonalAccountData(requestType);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA_NULL);
            }

        } catch (RemoteException exception) {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA_EXCEPTION,
                    exception.getMessage());

        }
        exitLog();
    }

    /**
     * @brief Method to restore Default Settings.
     */
    @Override
    public void restoreToDefaultSettings() {
        entryLog();
        try {
            if (mPersonalAccountManager.getIPersonalAccountListenerService() != null) {
                mIPersonalAccountVehicleInterface = mPersonalAccountManager.getIPersonalAccountListenerService()
                        .registerVehicleInterface();
                mIPersonalAccountVehicleInterface.restoreSettingsToDefault();
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESTORE_DEFAULT_NULL);

            }

        } catch (RemoteException exception) {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESTORE_DEFAULT_EXCEPTION,
                    exception.getMessage());

        }
        exitLog();
    }
}