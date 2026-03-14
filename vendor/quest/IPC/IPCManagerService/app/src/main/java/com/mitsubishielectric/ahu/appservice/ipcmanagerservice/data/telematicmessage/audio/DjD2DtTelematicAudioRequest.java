/**
 * @file      DjD2DtTelematicAudioRequest.java
 * @brief     This is class for the request data for the IPC queue manager
 *            for telematic request data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to provide the Audio Telematic request details.
 */
public class DjD2DtTelematicAudioRequest extends AbstractCommand {

    /**
     * @brief Default constructor.
     * @param builder Current builder instance.
     */
    private DjD2DtTelematicAudioRequest(DjD2DtTelematicAudioRequest.Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        super.data = fillData(new DjD2DtTelematicRequestData(
                builder.mFirstMessage, builder.mSecondMessage, builder.mThirdMessage,
                builder.mFourthMessage));
    }


    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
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
        public static DjD2DtTelematicAudioRequest.Builder newInstance() {
            return new DjD2DtTelematicAudioRequest.Builder();
        }

        /**
         * @brief Method to set the First message.
         * @param mFirstMessage Message data.
         * @return Class instance.
         */
        public DjD2DtTelematicAudioRequest.Builder setFirstMessage(String mFirstMessage) {
            this.mFirstMessage = mFirstMessage;
            return this;
        }

        /**
         * @brief Method to set the Second message.
         * @param mSecondMessage Message data.
         * @return Class instance.
         */
        public DjD2DtTelematicAudioRequest.Builder setSecondMessage(String mSecondMessage) {
            this.mSecondMessage = mSecondMessage;
            return this;
        }

        /**
         * @brief Method to set the Third message.
         * @param mThirdMessage Message data.
         * @return Class instance.
         */
        public DjD2DtTelematicAudioRequest.Builder setThirdMessage(String mThirdMessage) {
            this.mThirdMessage = mThirdMessage;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public DjD2DtTelematicAudioRequest build() {
            return new DjD2DtTelematicAudioRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param data : TelematicInfoMessage request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(DjD2DtTelematicRequestData data) {
        entryLog();
        int dataArraySize = data.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.TOTAL_LINE_CODE_INDEX] =
                (byte) IpcServiceManagerConstants.TOTAL_LINE_NUMBER_FOR_MX;

        byte[] telimaticData = data.getCharInfoList();
        if (telimaticData != null) {
            int dataIndex = IpcServiceManagerConstants.PRE_INFO_COUNT_FOR_CHEROKEE;
            for (Byte item : telimaticData) {
                dataArray[dataIndex] = item;
                dataIndex++;
            }
        }

        exitLog();
        return dataArray;
    }
}
