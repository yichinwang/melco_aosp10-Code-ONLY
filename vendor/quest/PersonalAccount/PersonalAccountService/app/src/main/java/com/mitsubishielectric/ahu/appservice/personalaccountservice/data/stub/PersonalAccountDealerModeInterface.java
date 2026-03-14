/**
 * @file        PersonalAccountDealerModeInterface.java
 * @brief       This class is used to handle interface events of DealerMode.
 * @copyright   COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class is used to handle interface events between DealerMode and PA.
 *        importing the other modules data from DealerMode and Exporting otherModules data to DealerMode
 */
public class PersonalAccountDealerModeInterface extends IPersonalAccountDealerModeInterface.Stub {

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);


    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance = PersonalAccountManager
            .getAccountManagerInstance();

    /**
     * @brief Method to import the other Modules data to PA
     * @param value : other modules data
     * @return String : return the status of importing data from Dealer Mode
     */
    @Override
    public String importDataFromDealerMode(String value) {
        String status;
        if (value != null && !value.equalsIgnoreCase(PersonalAccountServiceConstants
                .EMPTY_STRING)) {
            status = mPersonalAccountManagerInstance.processImportedDataFromDealerMode(value);
        } else {
            status = PersonalAccountServiceConstants.RESTORE_SETTINGS_DATA_NULL;
        }
        return status;
    }

    /**
     * @brief Method to get the other Modules data from PA
     * @param value : other modules data
     */
    @Override
    public void fetchOtherModuleDataToDealerModule(String value) {
        String status;
        if (value != null && !value.equalsIgnoreCase(PersonalAccountServiceConstants
                .EMPTY_STRING)) {
            status = mPersonalAccountManagerInstance.exportDataToDealerMode();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DEALER_MODE_INTERFACE_FETCH_OTHR_MODULE_DATA_TO_DEALER_MODE, status);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DEALER_MODE_INTERFACE_FETCH_OTHR_MODULE_DATA_TO_DEALER_MODE, value);
        }
    }
}