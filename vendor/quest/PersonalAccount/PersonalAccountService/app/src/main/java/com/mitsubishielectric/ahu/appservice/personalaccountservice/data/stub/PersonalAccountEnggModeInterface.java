
/**
 * @file        PersonalAccountEnggModeInterface.java
 * @brief       This class is used to engineering handle interface events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class is used to handle interface events.
 */
public class PersonalAccountEnggModeInterface extends IPersonalAccountEnggModeInterface.Stub {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance = PersonalAccountManager
            .getAccountManagerInstance();

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);


    @Override
    public String restoreAccountDataFromEngineeringMode(String value) {
        String status;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_ENGG_MODE_INTERFACE_RESTORE_ACC_DATA_FROM_ENGG_MODE_VALUE, value);
        if (value != null && !value.equalsIgnoreCase(PersonalAccountServiceConstants
                .EMPTY_STRING)) {
            status = mPersonalAccountManagerInstance.restoreAccountDataValues(value);
        } else {
            status = PersonalAccountServiceConstants.RESTORE_ACCOUNT_DATA_NULL;
        }
        return status;
    }

    @Override
    public String restoreSettingsDataFromEngineeringMode(String value) {
        String status;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_ENGG_MODE_INTERFACE_RESTORE_SETTNGS_DATA_FROM_ENGG_MODE_VALUE, value);
        if (value != null && !value.equalsIgnoreCase(PersonalAccountServiceConstants
                .EMPTY_STRING)) {
            status = mPersonalAccountManagerInstance.restoreSettingsDataValues(value);
        } else {
            status = PersonalAccountServiceConstants.RESTORE_SETTINGS_DATA_NULL;
        }
        return status;
    }

}


