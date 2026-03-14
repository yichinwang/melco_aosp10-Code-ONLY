/**
 * @file       MetaDataTelematicRequest.java
 * @brief      MetaDataTelematicRequest provide the request class for the
 *             meta data details to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to prepare the class reference for the Meta data request.
 */
public class MetaDataTelematicRequest extends AbstractCommand {

    /**
     * @brief Default constructor of the class.
     * @param builder Current builder object.
     */
    private MetaDataTelematicRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        super.data = fillData(builder);
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private int mCurrentTimeMin;
        private int mCurrentTimeSec;
        private int mDls;
        private int mPresetNumber;
        private int mPreset;
        private int mProgressBarPerc;
        private int mPty;
        private int mRadioText;
        private int mTotalDurMin;
        private int mTotalDurSec;
        private int mTrafficAnnouncement;

        /**
         * Default constructor
         */
        private Builder() {
            mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            mSubCmd = VCpuCommands.SUBCMD_CMD_META_DATA_INFO_NOTIFICATION;

        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static Builder newInstance() {
            return new Builder();
        }

        /**
         * @brief Method to set the current time in minute.
         * @param currentTimeMin : Current time in minute.
         * @return Class instance.
         */
        public Builder setCurrentTimeMin(int currentTimeMin) {
            this.mCurrentTimeMin = currentTimeMin;
            return this;
        }

        /**
         * @brief Method to set the current time in second.
         * @param currentTimeSec : Current time in second.
         * @return Class instance.
         */
        public Builder setCurrentTimeSec(int currentTimeSec) {
            this.mCurrentTimeSec = currentTimeSec;
            return this;
        }

        /**
         * @brief Method to set the DLS.
         * @param dls : DLS value.
         * @return Class instance.
         */
        public Builder setDls(int dls) {
            this.mDls = dls;
            return this;
        }

        /**
         * @brief Method to set the Preset Number.
         * @param presetNumber : Preset Number.
         * @return Class instance.
         */
        public Builder setPresetNumber(int presetNumber) {
            this.mPresetNumber = presetNumber;
            return this;
        }

        /**
         * @brief Method to set the Preset.
         * @param preset : Preset.
         * @return Class instance.
         */
        public Builder setPreset(int preset) {
            this.mPreset = preset;
            return this;
        }

        /**
         * @brief Method to set the Progress Bar Percentage.
         * @param progressBarPerc : Progress Bar Percentage.
         * @return Class instance.
         */
        public Builder setProgressBarPerc(int progressBarPerc) {
            this.mProgressBarPerc = progressBarPerc;
            return this;
        }

        /**
         * @brief Method to set the pty.
         * @param pty : Pty.
         * @return Class instance.
         */
        public Builder setPty(int pty) {
            this.mPty = pty;
            return this;
        }

        /**
         * @brief Method to set the radioText.
         * @param radioText : Radio Text.
         * @return Class instance.
         */
        public Builder setRadioText(int radioText) {
            this.mRadioText = radioText;
            return this;
        }

        /**
         * @brief Method to set total duration in minute.
         * @param totalDurMin : Total Dur Min.
         * @return Class instance.
         */
        public Builder setTotalDurMin(int totalDurMin) {
            this.mTotalDurMin = totalDurMin;
            return this;
        }

        /**
         * @brief Method to set total duration in sec.
         * @param totalDurSec : Total Dur sec.
         * @return Class instance.
         */
        public Builder setTotalDurSec(int totalDurSec) {
            this.mTotalDurSec = totalDurSec;
            return this;
        }

        /**
         * @brief Method to set traffic Announcement.
         * @param trafficAnnouncement : TrafficAnnouncement.
         * @return Class instance.
         */
        public Builder setTrafficAnnouncement(int trafficAnnouncement) {
            this.mTrafficAnnouncement = trafficAnnouncement;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public MetaDataTelematicRequest build() {
            return new MetaDataTelematicRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param builder : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(Builder builder) {
        byte[] data = new byte[]{(byte) builder.mCurrentTimeMin, (byte) builder.mCurrentTimeSec,
            (byte) builder.mDls, (byte) builder.mPresetNumber, (byte) builder.mPreset,
            (byte) builder.mProgressBarPerc, (byte) builder.mPty, (byte) builder.mRadioText,
            (byte) builder.mTotalDurMin, (byte) builder.mTotalDurSec, (byte) builder.mTrafficAnnouncement};
        return data;
    }
}
