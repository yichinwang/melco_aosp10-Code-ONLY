/**
 * @file       PhoneInfoRequestForCherokee.java
 * @brief      PhoneInfoRequestForCherokee provide the request class for the phone details
 *             to the IPCMangerService for vehicle line G.Cherokee
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

/**
 * @brief Class to prepare the class reference for the Phone info request for vehicle line G.Cherokee.
 */
public class PhoneInfoRequestForCherokee extends AbstractCommand {
    /**
     * @brief Default constructor of the class.
     * @param builder Current builder object.
     */
    private PhoneInfoRequestForCherokee(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mIsDataSet) {
            super.data = fillData(new PhoneInfoReqDataForCherokee(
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
        public static Builder newInstance() {
            return new PhoneInfoRequestForCherokee.Builder();
        }

        /**
         * @param cmd Command value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setCmd(int cmd) {
            this.mCmd = cmd;
            this.mIsDataSet = false;
            return this;
        }

        /**
         * @brief Method to set the current sub command.
         * @param subCmd sub command.
         * @return Class instance.
         */
        public Builder setSubCmd(int subCmd) {
            this.mSubCmd = subCmd;
            this.mIsDataSet = false;
            return this;
        }

        /**
         * @brief Method to set the first message.
         * @param phoneData1 Message data.
         * @return Class instance.
         */
        public Builder setPhoneData1(PhoneData phoneData1) {
            this.mPhoneData1 = phoneData1;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the second message.
         * @param phoneData2 Message data.
         * @return Class instance.
         */
        public Builder setPhoneData2(PhoneData phoneData2) {
            this.mPhoneData2 = phoneData2;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the third message.
         * @param phoneData3 Message data.
         * @return Class instance.
         */
        public Builder setPhoneData3(PhoneData phoneData3) {
            this.mPhoneData3 = phoneData3;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public PhoneInfoRequestForCherokee build() {
            return new PhoneInfoRequestForCherokee(this);
        }
    }


    /**
     * @brief Method to fill the data.
     * @param phoneInfoReqDataForCherokee : Phone info request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(PhoneInfoReqDataForCherokee phoneInfoReqDataForCherokee) {
        entryLog();
        int dataArraySize = phoneInfoReqDataForCherokee.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.TOTAL_LINE_CODE_INDEX] =
                (byte) phoneInfoReqDataForCherokee.getTotalLineNumber();

        byte[] telimaticData = phoneInfoReqDataForCherokee.getCharInfoList();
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
