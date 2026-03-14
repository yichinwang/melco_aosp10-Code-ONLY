/**
 * @file      TelematicMessageRequest.java
 * @brief     This is class for the request data for the IPC queue manager
 *            for telematic request data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to provide the Cherokee Telematic request details.
 */
public class CherokeeTelematicRequest extends AbstractCommand {

    /**
     * @brief Default constructor.
     * @param builder Current builder instance.
     */
    private CherokeeTelematicRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;

        if (builder.mInfo != null) {
            super.data = super.fillInfoCode(builder.mInfo);
        } else {
            super.data = fillData(new TelematicMessageReqDataForCherokee(
                    builder.mFirstMessage, builder.mSecondMessage, builder.mThirdMessage,
                    builder.mFourthMessage));
        }
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private Byte mInfo = null;
        private String mFirstMessage = null;
        private String mSecondMessage = null;
        private String mThirdMessage = null;
        private String mFourthMessage = null;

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
        static Builder newInstance() {
            return new Builder();
        }

        /**
         * @brief Method to set the mInfo code.
         * @param subCommand sub command constant..
         * @return Class instance.
         */
        public Builder setSubCommand(int subCommand) {
            this.mSubCmd = subCommand;
            return this;
        }

        /**
         * @brief Method to set the mInfo code.
         * @param info mInfo code constance.
         * @return Class instance.
         */
        public Builder setInfoCode(byte info) {
            this.mInfo = info;
            return this;
        }

        /**
         * @brief Method to set the First message.
         * @param mFirstMessage Message data.
         * @return Class instance.
         */
        public Builder setFirstMessage(String mFirstMessage) {
            this.mFirstMessage = mFirstMessage;
            return this;
        }

        /**
         * @brief Method to set the Second message.
         * @param mSecondMessage Message data.
         * @return Class instance.
         */
        public Builder setSecondMessage(String mSecondMessage) {
            this.mSecondMessage = mSecondMessage;
            return this;
        }

        /**
         * @brief Method to set the Third message.
         * @param mThirdMessage Message data.
         * @return Class instance.
         */
        public Builder setThirdMessage(String mThirdMessage) {
            this.mThirdMessage = mThirdMessage;
            return this;
        }

        /**
         * @brief Method to set the Fourth message.
         * @param mFourthMessage Message data.
         * @return Class instance.
         */
        public Builder setFourthMessage(String mFourthMessage) {
            this.mFourthMessage = mFourthMessage;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public CherokeeTelematicRequest build() {
            return new CherokeeTelematicRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param infoMessageReqDataForCherokee : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(TelematicMessageReqDataForCherokee
                                               infoMessageReqDataForCherokee) {
        entryLog();
        int dataArraySize = infoMessageReqDataForCherokee.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.TOTAL_LINE_CODE_INDEX] =
                (byte) IpcServiceManagerConstants.TOTAL_LINE_NUMBER;

        byte[] telimaticData = infoMessageReqDataForCherokee.getCharInfoList();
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
