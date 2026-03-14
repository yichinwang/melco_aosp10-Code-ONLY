/**
 * @file        PersonalAccountPowerManager.java
 * @brief       PersonalAccountPowerManager interacts with VehiclePowerServiceManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountPowerManager interacts with VehiclePowerServiceManager
 */
public class PersonalAccountPowerManager {

    /**
     * Member variable to hold the static instance of PersonalAccountPowerManager.
     */
    private static PersonalAccountPowerManager sInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor
     */
    private PersonalAccountPowerManager() {
        // Default constructor
    }

    /**
     * @brief Method to get static instance of PersonalAccountPowerManager.
     * @return PersonalAccountPowerManager : Instance of PersonalAccountPowerManager.
     */
    public static synchronized PersonalAccountPowerManager getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountPowerManager();
        }
        return sInstance;
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_POWER_MANAGER_ENTRY);
        try {
            VehiclePowerServiceManager vehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
            vehiclePowerServiceManager.startComplete(PersonalAccountServiceConstants.CLASS_NAME);
        } catch (RemoteException remoteException) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_POWER_MANAGER_REMOTE_EXCEPTION);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_POWER_MANAGER_EXIT);
    }
}
