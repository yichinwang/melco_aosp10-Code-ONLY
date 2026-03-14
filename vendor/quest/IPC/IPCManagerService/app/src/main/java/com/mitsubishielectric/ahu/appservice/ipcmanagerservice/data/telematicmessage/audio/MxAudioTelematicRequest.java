package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

import java.util.Arrays;

public class MxAudioTelematicRequest extends AbstractCommand {
    /**
     * @brief Default constructor.
     * @param builder Current builder instance.
     */
    private MxAudioTelematicRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mInfo != null) {
            super.data = super.fillInfoCode(builder.mInfo);
        } else {
            super.data = extractData(new MxAudioTelematicRequestData(builder.mFirstMessage,
                    builder.mSecondMessage, builder.mThirdMessage));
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
        public static Builder newInstance() {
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
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public MxAudioTelematicRequest build() {
            return new MxAudioTelematicRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param data : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] extractData(RequestDataManager data) {
        entryLog();
        entryLog();
        int dataArraySize = data.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.TOTAL_LINE_CODE_INDEX] =
                (byte) IpcServiceManagerConstants.TOTAL_LINE_NUMBER_FOR_MX;

        byte[] telimaticData = data.getCharInfoList();
        if (telimaticData != null) {
            int dataIndex = IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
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
