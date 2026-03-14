/**
 * @file       PhoneMessageRequest.java
 * @brief      PhoneMessageRequest provide the request class for the phone details to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to prepare the class reference for the Phone details request.
 */
public class PhoneMessageRequest extends AbstractCommand {

    /**
     * @brief Default constructor of the class.
     * @param builder Current builder object.
     */
    private PhoneMessageRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mIsDataSet) {
            super.data = fillData(builder);
        }

    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private boolean mIsDataSet;
        private int mBatteryLevel;
        private int mConnectedPhoneId;
        private int mIsFavorite;
        private int mNetworkId;
        private int mPowerSignal;

        /**
         * Default constructor
         */
        private Builder() {
            mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            mSubCmd = VCpuCommands.SUBCMD_CMD_PHONE_DETAILS_MESSAGE_REQUEST;

        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static Builder newInstance() {
            return new Builder();
        }

        /**
         * @brief Method to set the command.
         * @param cmd Command value.
         * @return Class instance.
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
         * @brief Method to set the info code.
         * @param level info code constance.
         * @return Class instance.
         */
        public Builder setBatteryLevel(int level) {
            this.mBatteryLevel = level;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the First message.
         * @param phnoId Message data.
         * @return Class instance.
         */
        public Builder setConnectedPhoneId(int phnoId) {
            this.mConnectedPhoneId = phnoId;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the Second message.
         * @param isFavorite Message data.
         * @return Class instance.
         */
        public Builder setIsFavorite(int isFavorite) {
            this.mIsFavorite = isFavorite;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the Third message.
         * @param networkId Message data.
         * @return Class instance.
         */
        public Builder setNetworkId(int networkId) {
            this.mNetworkId = networkId;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to set the display type.
         * @param powerSignal Type of display.
         * @return Class instance.
         */
        public Builder setPowerSignal(int powerSignal) {
            this.mPowerSignal = powerSignal;
            this.mIsDataSet = true;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public PhoneMessageRequest build() {
            return new PhoneMessageRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param builder : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(Builder builder) {
        byte[] data = new byte[]{(byte) builder.mBatteryLevel, (byte) builder.mConnectedPhoneId,
            (byte) builder.mIsFavorite, (byte) builder.mNetworkId, (byte) builder.mPowerSignal};

        return data;
    }

}
