package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

public class ClusterButtonTelematicRequest extends AbstractCommand {

    private ClusterButtonTelematicRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mCenterClusterButtonInfo != null && builder.mLeftArrowClusterButtonInfo != null
                && builder.mRightArrowClusterButtonInfo != null) {
            super.data = fillClusterButtonRequest(builder.mCenterClusterButtonInfo,
                    builder.mLeftArrowClusterButtonInfo, builder.mRightArrowClusterButtonInfo);
        }
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private Byte mCenterClusterButtonInfo = null;
        private Byte mLeftArrowClusterButtonInfo = null;
        private Byte mRightArrowClusterButtonInfo = null;

        /**
         * Default constructor
         */
        private Builder() {
            this.mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            this.mSubCmd = VCpuCommands.SUBCMD_CMD_TELEMATICS_CLUSTER_BUTTON;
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
         * @param info mInfo code constance.
         * @return Class instance.
         */
        public Builder setCenterClusterButtonInfo(byte info) {
            this.mCenterClusterButtonInfo = info;
            return this;
        }

        /**
         * @brief Method to set the mInfo code.
         * @param info mInfo code constance.
         * @return Class instance.
         */
        public Builder setLeftArrowClusterButtonInfo(byte info) {
            this.mLeftArrowClusterButtonInfo = info;
            return this;
        }

        /**
         * @brief Method to set the mInfo code.
         * @param info mInfo code constance.
         * @return Class instance.
         */
        public Builder setRightArrowClusterButtonInfo(byte info) {
            this.mRightArrowClusterButtonInfo = info;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClusterButtonTelematicRequest build() {
            return new ClusterButtonTelematicRequest(this);
        }
    }

    /**
     * @brief Method to fill the data.
     * @param centerButtonInfoCode : Info code of center button data.
     * @param leftArrowInfoCode : Info code of left arrow button data.
     * @param rightArrowInfoCode : Info code of right arrow button data
     * @return byte[] : byte array
     */
    private byte[] fillClusterButtonRequest(Byte centerButtonInfoCode,
                                            Byte leftArrowInfoCode, Byte rightArrowInfoCode) {
        entryLog();
        byte[] dataArray = new byte[IpcServiceManagerConstants.CLUSTER_BUTTON_REQUEST_SIZE];
        dataArray[IpcServiceManagerConstants.LINE_NUMBER_ZERO] = centerButtonInfoCode;
        dataArray[IpcServiceManagerConstants.LINE_NUMBER_ONE] = leftArrowInfoCode;
        dataArray[IpcServiceManagerConstants.LINE_NUMBER_TWO] = rightArrowInfoCode;
        exitLog();
        return dataArray;
    }
}
