/**
 * @file      RadioA4SettingRequest.java
 * @brief     This class is the structure for Radio A4 status setting request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Swarna E M
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class represents the Getting request for Radio A4 setting status.
 */
public class RadioA4SettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public RadioA4SettingRequest(RadioA4Request radioA4Request) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_RADIO_A4_SETTING_REQ);
        super.setData(fillData(radioA4Request));
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public RadioA4SettingRequest(int settingId, int settingValue, RadioA4Request radioA4Request) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_RADIO_A4_SETTING_REQ);
        super.setData(fillData(settingId, settingValue, radioA4Request));
        exitLog();
    }

    /**
     * @brief Default constructor
     */
    public RadioA4SettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_RADIO_A4_SETTING_REQ);
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @return byte[] : byte array
     */
    private byte[] fillData(RadioA4Request radioA4Request) {
        entryLog();
        byte[] radioA4SettingData = new byte[]{
                radioA4Request.getClearTrlrTpmSettings(),
                radioA4Request.getNumOfTrlAxles(),
                radioA4Request.getNumOfTrlTires(),
                radioA4Request.getProgramSingleTpm(),
                radioA4Request.getStfaFtAlertPress(),
                radioA4Request.getStfaRrAlertPress(),
                radioA4Request.getSelectedTpmTrlrNum(),
                radioA4Request.getStartTpmProgramming(),
                radioA4Request.getStopTpmProgramming(),
                radioA4Request.getTrlTpmSetPressBsm(),
                radioA4Request.getTrlTpmSetPressLsm(),
        };
        exitLog();
        return radioA4SettingData;
    }

    /**
     * @brief Method to fill the data.
     * @param settingId :    setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     */
    private byte[] fillData(int settingId, int settingValue, RadioA4Request radioA4Request) {

        entryLog();
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS:
                radioA4Request.setClearTrlrTpmSettings((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES:
                radioA4Request.setNumOfTrlAxles((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES:
                radioA4Request.setNumOfTrlTires((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM:
                radioA4Request.setProgramSingleTpm((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
                radioA4Request.setSelectedTpmTrlrNum((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING:
                radioA4Request.setStartTpmProgramming((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.STOP_TPM_PROGRAMMING:
                radioA4Request.setStopTpmProgramming((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS:
                radioA4Request.setTrlTpmSetPressBsm((byte) (settingValue >> 8));
                radioA4Request.setTrlTpmSetPressLsm((byte) (settingValue & 0xff));
                break;

            default:
                break;
        }

        byte[] vehicleSettingData = new byte[]{
                radioA4Request.getClearTrlrTpmSettings(),
                radioA4Request.getNumOfTrlAxles(),
                radioA4Request.getNumOfTrlTires(),
                radioA4Request.getProgramSingleTpm(),
                radioA4Request.getStfaFtAlertPress(),
                radioA4Request.getStfaRrAlertPress(),
                radioA4Request.getSelectedTpmTrlrNum(),
                radioA4Request.getStartTpmProgramming(),
                radioA4Request.getStopTpmProgramming(),
                radioA4Request.getTrlTpmSetPressBsm(),
                radioA4Request.getTrlTpmSetPressLsm(),
        };
        exitLog();

        return vehicleSettingData;
    }
}