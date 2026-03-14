/**
 * @file       EngModeRequest.java
 * @brief      EngModeRequest class is the CpuCommand implementation of Engineering Mode request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.constant.CpuCommandConstants;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants.EngModeReqId;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants.EngineeringMode;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief EngModeRequest class is the CpuCommand implementation of Engineering Mode request.
 */
public class EngModeRequest extends AbstractCommand {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected EngModeRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public EngModeRequest(int engModeReqId) {
        entryLog();
        super.setCmd(CpuCommandConstants.CMD_ENG_MODE);
        super.setSubCmd(CpuCommandConstants.SUBCMD_ENG_MODE_REQ);

        setByte(engModeReqId);
        exitLog();
    }

    /**
     * @brief This method sets byte for the command based on request
     * @param engModeReqId : Constant of EngModeReqId
     */
    private void setByte(int engModeReqId) {
        byte[] data;
        entryLog();
        switch (engModeReqId) {
            case EngModeReqId.HW_PART_NUMBER_REQ:
                data = new byte[] {EngineeringMode.HW_PART_NUMBER_BYTE_1, EngineeringMode.HW_PART_NUMBER_BYTE_2, };
                break;
            case EngModeReqId.SERIAL_NUMBER_REQ:
                data = new byte[] {EngineeringMode.SERIAL_NUMBER_BYTE_1, EngineeringMode.SERIAL_NUMBER_BYTE_2, };
                break;
            case EngModeReqId.HW_PRODUCTION_DATE_REQ:
                data = new byte[] {EngineeringMode.HW_PRODUCTION_DATE_BYTE_1,
                    EngineeringMode.HW_PRODUCTION_DATE_BYTE_2, };
                break;
            case EngModeReqId.HW_RELEASE_NUMBER_REQ:
                data = new byte[] {EngineeringMode.HW_RELEASE_NUMBER_BYTE_1,
                    EngineeringMode.HW_RELEASE_NUMBER_BYTE_2, };
                break;
            case EngModeReqId.ECU_VOLTAGE_BYTE_REQ:
                data = new byte[] {EngineeringMode.ECU_VOLTAGE_BYTE_1, EngineeringMode.ECU_VOLTAGE_BYTE_2,
                    EngModeServiceConstants.EcuVoltageParam.TRANSMISSION_START_REQ, };
                break;
            case EngModeReqId.MIC_STATUS_BYTE_REQ:
                data = new byte[] {EngineeringMode.MIC_STATUS_BYTE_1, EngineeringMode.MIC_STATUS_BYTE_2, };
                break;
            case EngModeReqId.SPEAKER_STATUS_REQ:
                data = new byte[] {EngineeringMode.SPEAKER_STATUS_BYTE_1, EngineeringMode.SPEAKER_STATUS_BYTE_2, };
                break;
            case EngModeReqId.WIFI_CONNECTION_STATUS_REQ:
                data = new byte[] {EngineeringMode.WIFI_CONNECTION_STATUS_BYTE_1,
                    EngineeringMode.WIFI_CONNECTION_STATUS_BYTE_2, };
                break;
            case EngModeReqId.GPS_CONNECTION_STATUS_REQ:
                data = new byte[] {EngineeringMode.GPS_CONNECTION_STATUS_BYTE_1,
                    EngineeringMode.GPS_CONNECTION_STATUS_BYTE_2, };
                break;
            case EngModeReqId.GPS_SIGNAL_STRENGTH_REQ:
                data = new byte[] {EngineeringMode.GPS_SIGNAL_STRENGTH_BYTE_1,
                    EngineeringMode.GPS_SIGNAL_STRENGTH_BYTE_2, };
                break;
            case EngModeReqId.EQ_VERSION_REQ:
                data = new byte[] {EngineeringMode.EQ_VERSION_BYTE_1, EngineeringMode.EQ_VERSION_BYTE_2, };
                break;
            case EngModeReqId.USER_EQ_SETTING_REQ:
                data = new byte[] {EngineeringMode.USER_EQ_SETTING_BYTE_1, EngineeringMode.USER_EQ_SETTING_BYTE_2,
                    EngModeServiceConstants.UserEqSettingParam.INITIAL_REQ, };
                break;
            case EngModeReqId.DTC_INFO_REQ:
                data = new byte[] {EngineeringMode.DTC_INFO_BYTE_1, EngineeringMode.DTC_INFO_BYTE_2,
                    EngModeServiceConstants.DtcInfoParam.INITIAL_REQ, };
                break;
            case EngModeReqId.DTC_INFO_REQ_DATA:
                data = new byte[] {EngineeringMode.DTC_INFO_BYTE_1, EngineeringMode.DTC_INFO_BYTE_2,
                    EngModeServiceConstants.DtcInfoParam.NEXT_DATA_REQ, };
                break;
            case EngModeReqId.HU_RESET_START_REQ:
                data = new byte[] {EngineeringMode.HU_RESET_BYTE_1, EngineeringMode.HU_RESET_BYTE_2, };
                break;
            default:
                String reqId = "Invalid Eng Mode Req Id received" + engModeReqId;
                sLogerInstance.warn(EngModeLogIds.ENG_MODE_ENGMODEREQUEST_SETBYTE_REQ_ID_INVALID,
                        reqId);
                data = null;
                break;
        }
        super.setData(data);
        exitLog();
    }

}
