/**
 * @file       DealerModeResponseStructure.java
 * @brief      DealerModeResponseStructure class is the structure of Dealer Mode response.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief DealerModeResponseStructure class is the structure of Dealer Mode response.
 */
public class DealerModeResponseStructure {

    /**
     * Member variable to hold the value of HW Part Number
     */
    private String mHwPartNumber = DealerModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Serial Number
     */
    private String mSerialNumber = DealerModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of EQ version
     */
    private String mEqVersion = DealerModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Default Constructor
     */
    public DealerModeResponseStructure() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get Data
     * @return String : Kind value
     */
    public String getData(int kind) {
        entryLog();
        String value = "";
        switch (kind) {
            case DealerModeServiceInterfaceConstants.DealerModeKindId.HW_PART_NUMBER:
                value = getHwPartNumber();
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.SERIAL_NUMBER:
                value = getSerialNumber();
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_VERSION:
                value = getEqVersion();
                break;
            default:
                mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_RES_STR_GET_DATA, kind);
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set Hw Part Number
     * @return String : Hw Part Number
     */
    public String getHwPartNumber() {
        entryLog();
        exitLog();
        return mHwPartNumber;
    }

    /**
     * @brief Method to get Serial Number
     * @return String : Serial Number
     */
    public String getSerialNumber() {
        entryLog();
        exitLog();
        return mSerialNumber;
    }


    /**
     * @brief Method to set EQ Version
     * @return String : EQ Version
     */
    public String getEqVersion() {
        entryLog();
        exitLog();
        return mEqVersion;
    }

    /**
     * @brief Method to set HwPartNumber.
     * @param hwPartNumber : Hw Part Number
     */
    public void setHwPartNumber(String hwPartNumber) {
        entryLog();
        this.mHwPartNumber = hwPartNumber;
        exitLog();
    }

    /**
     * @brief Method to set Serial number.
     * @param serialNumber : Serial number.
     */
    public void setSerialNumber(String serialNumber) {
        entryLog();
        this.mSerialNumber = serialNumber;
        exitLog();
    }

    /**
     * @brief Method to set EQ version.
     * @param mEqVersion : EQ version.
     */

    public void setEqVersion(String mEqVersion) {
        entryLog();
        this.mEqVersion = mEqVersion;
        exitLog();
    }
}
