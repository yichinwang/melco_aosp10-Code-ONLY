/**
 * @file      DjD2DtTelematicPhoneRequest.java
 * @brief     This is class for the request data for the IPC queue manager
 *            for telematic request data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

/**
 * @brief Class to provide the Phone Telematic request details.
 */
public class DjD2DtTelematicPhoneRequest extends AbstractCommand {

    /**
     * @brief Default constructor.
     * @param builder Current builder instance.
     */
    private DjD2DtTelematicPhoneRequest(DjD2DtTelematicPhoneRequest.Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;

        if (builder.mInfo != null) {
            super.data = super.fillInfoCode(builder.mInfo);
        } else {
            super.data = fillData(new DjD2DtTelematicPhoneRequestData(
                    builder.mPhoneData1, builder.mPhoneData2, builder.mPhoneData3));
        }
    }

    /**
     * @brief Builder instance provider.
     */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private Byte mInfo = null;
        private PhoneData mPhoneData1;
        private PhoneData mPhoneData2;
        private PhoneData mPhoneData3;

        /**
         * Default constructor
         */
        private Builder() {
            this.mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            this.mSubCmd = VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_REQ_FOR_CHEROKEE;
        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static DjD2DtTelematicPhoneRequest.Builder newInstance() {
            return new DjD2DtTelematicPhoneRequest.Builder();
        }

        /**
         * @brief Method to set the command.
         * @param cmd Command value.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest.Builder setCmd(int cmd) {
            this.mCmd = cmd;
            return this;
        }

        /**
         * @brief Method to set the current sub command.
         * @param subCmd sub command.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest.Builder setSubCmd(int subCmd) {
            this.mSubCmd = subCmd;
            return this;
        }

        /**
         * @brief Method to set the mInfo code.
         * @param info mInfo code constance.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest.Builder setInfoCode(byte info) {
            this.mInfo = info;
            return this;
        }

        /**
         * @brief Method to set the First message.
         * @param mFirstMessage Message data.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest.Builder setFirstMessage(PhoneData mFirstMessage) {
            this.mPhoneData1 = mFirstMessage;
            return this;
        }

        /**
         * @brief Method to set the Second message.
         * @param mSecondMessage Message data.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest.Builder setSecondMessage(PhoneData mSecondMessage) {
            this.mPhoneData2 = mSecondMessage;
            return this;
        }

        /**
         * @brief Method to set the Third message.
         * @param mThirdMessage Message data.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest.Builder setThirdMessage(PhoneData mThirdMessage) {
            this.mPhoneData3 = mThirdMessage;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public DjD2DtTelematicPhoneRequest build() {
            return new DjD2DtTelematicPhoneRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param data : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(DjD2DtTelematicPhoneRequestData data) {
        entryLog();
        int dataArraySize = data.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.TOTAL_LINE_CODE_INDEX] =
                (byte) data.getTotalLineNumber();

        byte[] telimaticData = data.getCharInfoList();
        if (telimaticData != null) {
            int dataIndex = IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
            for (Byte item: telimaticData) {
                dataArray[dataIndex] = item;
                dataIndex++;
            }
        }

        exitLog();
        return dataArray;
    }
}
