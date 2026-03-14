package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;


public class MxPhoneTelematicRequest extends AbstractCommand {
    /**
     * @brief Default constructor of the class.
     * @param builder Current builder object.
     */
    private MxPhoneTelematicRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mIsDataSet) {
            super.data = fillData(new MxPhoneTelematicRequestData(
                    builder.mPhoneData1, builder.mPhoneData2, builder.mPhoneData3));
        }

    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private boolean mIsDataSet;
        private PhoneData mPhoneData1;
        private PhoneData mPhoneData2;
        private PhoneData mPhoneData3;

        /**
         * Default constructor
         */
        private Builder() {
            mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            mSubCmd = VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_REQ_FOR_CHEROKEE;

        }

        /**
         * @return Class instance.
         * @brief Method to provide the default instance.
         */
        public static MxPhoneTelematicRequest.Builder newInstance() {
            return new MxPhoneTelematicRequest.Builder();
        }

        /**
         * @param cmd Command value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public MxPhoneTelematicRequest.Builder setCmd(int cmd) {
            this.mCmd = cmd;
            this.mIsDataSet = false;
            return this;
        }

        /**
         * @brief Method to set the current sub command.
         * @param subCmd sub command.
         * @return Class instance.
         */
        public MxPhoneTelematicRequest.Builder setSubCmd(int subCmd) {
            this.mSubCmd = subCmd;
            this.mIsDataSet = false;
            return this;
        }

        /**
         * @brief Method to set the first message.
         * @param phoneData1 Message data.
         * @return Class instance.
         */
        public MxPhoneTelematicRequest.Builder setPhoneData1(PhoneData phoneData1) {
            this.mPhoneData1 = phoneData1;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the second message.
         * @param phoneData2 Message data.
         * @return Class instance.
         */
        public MxPhoneTelematicRequest.Builder setPhoneData2(PhoneData phoneData2) {
            this.mPhoneData2 = phoneData2;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the third message.
         * @param phoneData3 Message data.
         * @return Class instance.
         */
        public MxPhoneTelematicRequest.Builder setPhoneData3(PhoneData phoneData3) {
            this.mPhoneData3 = phoneData3;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public MxPhoneTelematicRequest build() {
            return new MxPhoneTelematicRequest(this);
        }
    }


    /**
     * @brief Method to fill the data.
     * @param mxPhoneTelematicRequestData : Phone info request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(MxPhoneTelematicRequestData mxPhoneTelematicRequestData) {
        entryLog();
        int dataArraySize = mxPhoneTelematicRequestData.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.TOTAL_LINE_CODE_INDEX] =
                (byte) mxPhoneTelematicRequestData.getTotalLineNumber();

        byte[] telimaticData = mxPhoneTelematicRequestData.getCharInfoList();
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
