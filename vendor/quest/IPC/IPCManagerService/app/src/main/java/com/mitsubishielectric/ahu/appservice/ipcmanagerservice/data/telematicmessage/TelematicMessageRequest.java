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

import java.util.Arrays;

/**
 * @brief Class to provide the method body to the for the message request.
 * */
public class TelematicMessageRequest extends AbstractCommand {

    /**
     * @brief Default constructor of the class.
     */
    protected TelematicMessageRequest() {

    }

    /**
     * @brief Default constructor of the class.
     * @param builder Current builder object.
     */
    private TelematicMessageRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mInfo != null) {
            if (super.isEmptyData(builder.mFirstMessage)
                    && super.isEmptyData(builder.mSecondMessage) && super.isEmptyData(builder.mThirdMessage)) {
                super.data = super.fillInfoCode(builder.mInfo);
            } else {
                super.data = fillData(new TelematicInfoMessageReqData(builder.mInfo,
                        builder.mFirstMessage, builder.mSecondMessage,
                        builder.mThirdMessage, builder.mIsMediumDisplay));
            }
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
        private boolean mIsMediumDisplay;

        /**
         * Default constructor
         */
        private Builder() {
            mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            mSubCmd = VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_REQ;

        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        static Builder newInstance() {
            return new Builder();
        }

        /**
         * @brief Method to set the command.
         * @param cmd Command value.
         * @return Class instance.
         */
        public Builder setCmd(int cmd) {
            this.mCmd = cmd;
            return this;
        }

        /**
         * @brief Method to set the current sub command.
         * @param subCmd sub command.
         * @return Class instance.
         */
        public Builder setSubCmd(int subCmd) {
            this.mSubCmd = subCmd;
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
        public Builder setmFirstMessage(String mFirstMessage) {
            this.mFirstMessage = mFirstMessage;
            return this;
        }

        /**
         * @brief Method to set the Second message.
         * @param mSecondMessage Message data.
         * @return Class instance.
         */
        public Builder setmSecondMessage(String mSecondMessage) {
            this.mSecondMessage = mSecondMessage;
            return this;
        }

        /**
         * @brief Method to set the Third message.
         * @param mThirdMessage Message data.
         * @return Class instance.
         */
        public Builder setmThirdMessage(String mThirdMessage) {
            this.mThirdMessage = mThirdMessage;
            return this;
        }

        /**
         * @brief Method to set the display type.
         * @param isMediumDisplay Type of display.
         * @return Class instance.
         */
        public Builder setDisplayType(boolean isMediumDisplay) {
            this.mIsMediumDisplay = isMediumDisplay;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public TelematicMessageRequest build() {
            return new TelematicMessageRequest(this);
        }
    }


    /**
     * @brief Method to fill the data.
     * @param infoMessageReqData : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(TelematicInfoMessageReqData infoMessageReqData) {
        entryLog();

        mFrameCount = infoMessageReqData.getFrameCount();

        int dataArraySize = infoMessageReqData.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT;

        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.INFO_CODE_INDEX] = infoMessageReqData.getInfoCode();
        dataArray[IpcServiceManagerConstants.FRAME_NUMBER_INDEX] =
                infoMessageReqData.getTotalFrameNumber();

        byte[] telimaticData = infoMessageReqData.getCharInfoList();
        if (telimaticData != null) {
            int dataIndex = IpcServiceManagerConstants.PRE_INFO_COUNT;
            for (Byte item: telimaticData) {
                dataArray[dataIndex] = item;
                dataIndex++;
            }
        }

        String msg = Arrays.toString(dataArray);

        exitLog();
        return dataArray;
    }
}
