/**
 * @file      DjD2DtTelematicInfoCodeRequest.java
 * @brief     This is class for the request data for the IPC queue manager
 *            for telematic request data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to provide the Audio infocode request details.
 */
public class DjD2DtTelematicInfoCodeRequest extends AbstractCommand {
    /**
     * @brief Default constructor.
     * @param builder Current builder instance.
     */
    private DjD2DtTelematicInfoCodeRequest(DjD2DtTelematicInfoCodeRequest.Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        super.data = fillData(builder.mPhonePopupSetting, builder.mAudioModeHighPri, builder.mAudioMode);
    }


    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private Byte mPhonePopupSetting = null;
        private Byte mAudioModeHighPri = null;
        private Byte mAudioMode = null;

        /**
         * Default constructor
         */
        private Builder() {
            this.mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            this.mSubCmd = VCpuCommands.SUBCMD_CMD_TELEMATICS_PHONE_POPUP_SETTING;
        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static DjD2DtTelematicInfoCodeRequest.Builder newInstance() {
            return new DjD2DtTelematicInfoCodeRequest.Builder();
        }


        /**
         * @brief Method to set the First message.
         * @param phonePopupSetting Phone Popup setting active or not.
         * @return Class instance.
         */
        public DjD2DtTelematicInfoCodeRequest.Builder setPhonePopupSetting(Byte phonePopupSetting) {
            this.mPhonePopupSetting = phonePopupSetting;
            return this;
        }

        /**
         * @brief Method to set the Second message.
         * @param audioModeHighPri High priority Audio info code.
         * @return Class instance.
         */
        public DjD2DtTelematicInfoCodeRequest.Builder setAudioModeHighPriority(Byte audioModeHighPri) {
            this.mAudioModeHighPri = audioModeHighPri;
            return this;
        }

        /**
         * @brief Method to set the Third message.
         * @param audioMode Non High priority audio info code.
         * @return Class instance.
         */
        public DjD2DtTelematicInfoCodeRequest.Builder setAudioMode(Byte audioMode) {
            this.mAudioMode = audioMode;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public DjD2DtTelematicInfoCodeRequest build() {
            return new DjD2DtTelematicInfoCodeRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param phonePopupSetting : Phone Popup setting active or not.
     * @param audioModeHighPri : High Priority audio mode info code.
     * @param audioMode : Non High Priority audio mode info code.
     * @return byte[]: byte array
     */
    private byte[] fillData(byte phonePopupSetting, byte audioModeHighPri, byte audioMode) {
        entryLog();
        byte[] dataArray = new byte[] {phonePopupSetting, audioModeHighPri, audioMode};
        exitLog();
        return dataArray;
    }
}
