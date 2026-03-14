/**
 * @file       DealerModeRequest.java
 * @brief      DealerModeRequest class is the CpuCommand implementation of Dealer Mode request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.dealermode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.CpuCommandConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief DealerModeRequest class is the CpuCommand implementation of Dealer Mode request.
 */
public class DealerModeRequest extends AbstractCommand {

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected DealerModeRequest(Parcel in) {
        super(in);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Parameterized constructor
     * @param dealerModeReqId : DealerMode Request Id
     */
    public DealerModeRequest(int dealerModeReqId) {
        entryLog();
        super.setCmd(CpuCommandConstants.CMD_DEALER_MODE);
        super.setSubCmd(CpuCommandConstants.SUBCMD_DEALER_MODE_REQ);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        setByte(dealerModeReqId);
        exitLog();
    }

    /**
     * @brief This method sets byte for the command based on request
     * @param dealerModeReqId : Constant of DealerModeReqId
     */
    private void setByte(int dealerModeReqId) {
        byte[] data;
        entryLog();
        switch (dealerModeReqId) {
            case DealerModeServiceConstants.DealerModeReqId.HW_PART_NUMBER_REQ:
                data = new byte[]{DealerModeServiceConstants.DealerMode.HW_PART_NUMBER_BYTE_1,
                    DealerModeServiceConstants.DealerMode.HW_PART_NUMBER_BYTE_2, };
                break;

            case DealerModeServiceConstants.DealerModeReqId.SERIAL_NUMBER_REQ:
                data = new byte[]{DealerModeServiceConstants.DealerMode.SERIAL_NUMBER_BYTE_1,
                    DealerModeServiceConstants.DealerMode.SERIAL_NUMBER_BYTE_2, };
                break;

            case DealerModeServiceConstants.DealerModeReqId.EQ_VERSION_REQ:
                data = new byte[]{DealerModeServiceConstants.DealerMode.EQ_VERSION_BYTE_1,
                    DealerModeServiceConstants.DealerMode.EQ_VERSION_BYTE_2, };
                break;

            case DealerModeServiceConstants.DealerModeReqId.DOWNLOAD_EQ_SETTINGS:
                data = new byte[]{DealerModeServiceConstants.DealerMode
                        .DOWNLOAD_EQ_SETTINGS_BYTE_1, DealerModeServiceConstants.DealerMode
                        .DOWNLOAD_EQ_SETTINGS_BYTE_2, DealerModeServiceConstants.DealerMode
                        .DOWNLOAD_EQ_SETTINGS_BYTE_3, };
                break;

            case DealerModeServiceConstants.DealerModeReqId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA:
                data = new byte[]{DealerModeServiceConstants.DealerMode
                        .DOWNLOAD_EQ_SETTINGS_BYTE_1, DealerModeServiceConstants.DealerMode
                        .DOWNLOAD_EQ_SETTINGS_BYTE_2, DealerModeServiceConstants.DealerMode
                        .DOWNLOAD_EQ_SETTINGS_NEXT_DATA, };
                break;
            default:
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_SET_BYTE, dealerModeReqId);
                data = null;
                break;
        }
        super.setData(data);
        exitLog();
    }


    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
