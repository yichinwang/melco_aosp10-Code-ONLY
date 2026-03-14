/**
 * @file        AntiTheftManualRequest.java
 * @brief       This class used to send the manual request for AntiTheft
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used to send the manual request for AntiTheft.
 */
public class AntiTheftManualRequest extends AbstractCommand {

    /**
     * Instance of ManualCmdMap
     */
    ManualCmdMap mManualCmdMap = new ManualCmdMap();

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected AntiTheftManualRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Constructor for AntiTheftManualRequest.
     */
    public AntiTheftManualRequest(int [] inputData, int result) {
        entryLog();

        super.setCmd(AntiTheftCpuCommands.CMD_ANTI);
        super.setSubCmd(AntiTheftCpuCommands.SUBCMD_MANUALCODE_NOTIFICATION);
        super.setData(fillData(inputData, result));

        exitLog();
    }

    /**
     * @brief Method to fill the data in input byte array format
     * @param inputData : array of integer
     * @param resultId : Id of result
     * @return Byte[] : converted byte data
     */
    public byte[] fillData(int [] inputData, int resultId) {
        entryLog();
        byte [] data;
        if (inputData != null) {
            data = new byte[5];

            if (resultId == AntiTheftConstants.ResultId.MANUAL_CODE_INPUT_ID) {
                data[0] = AntiTheftConstants.Result.MANUAL_CODE_INPUT;
            } else if (resultId == AntiTheftConstants.ResultId.OK_ID) {
                data[0] = AntiTheftConstants.Result.OK;
            } else {
                TraceLog.log("noData");
            }

            for (int i = 0; i < inputData.length; i++) {
                data[i + 1] = mManualCmdMap.getMannualByte(inputData[i]);
            }
        } else {
            data = new byte[1];

            if (resultId == AntiTheftConstants.ResultId.MANUAL_CODE_INPUT_ID) {
                data[0] = AntiTheftConstants.Result.MANUAL_CODE_INPUT;
            } else if (resultId == AntiTheftConstants.ResultId.OK_ID) {
                data[0] = AntiTheftConstants.Result.OK;
            } else {
                TraceLog.log("noData");
            }
        }
        exitLog();
        return data;

    }

}
