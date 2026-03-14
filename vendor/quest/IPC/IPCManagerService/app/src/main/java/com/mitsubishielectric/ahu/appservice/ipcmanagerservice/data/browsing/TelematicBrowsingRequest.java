/**
 * @file      TelematicBrowsingRequest.java
 * @brief     This class is for storing the TelematicBrowsingRequest Info Message message data.
 *            for telematic request data for phone browsing.
 * @see RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicMessageRequest;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to provide the Phone browsing data string details.
 */
public class TelematicBrowsingRequest extends TelematicMessageRequest {

    /**
     * @brief Default constructor.
     * @param builder Current builder instance.
     */
    private TelematicBrowsingRequest(Builder builder) {
        super.cmd = builder.mCmd;
        super.subCmd = builder.mSubCmd;
        if (builder.mInfo != null) {
            if (builder.mCallList != null) {
                super.data = fillData(new BrowsingInfoMessageReqData(builder.mManager,
                        builder.mInfo, builder.mCallList));
            } else {
                super.data = super.fillInfoCode(builder.mInfo);
            }
        }
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        private int mCmd;
        private int mSubCmd;
        private Byte mInfo = null;
        private BrowsingInfoReqDataManager mManager;
        private List<CallListItem> mCallList = null;

        /**
         * Default constructor
         */
        private Builder(BrowsingInfoReqDataManager manager) {
            this.mManager = manager;
            this.mCmd = VCpuCommands.CMD_TELEMATICS_MESSAGE;
            this.mSubCmd = VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_REQ;
        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static Builder newInstance(BrowsingInfoReqDataManager manager) {
            return new Builder(manager);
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
         * @param callList Message data.
         * @return Class instance.
         */
        public Builder setMessageList(List<CallListItem> callList) {
            this.mCallList = new ArrayList<>(callList);
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public TelematicMessageRequest build() {
            return new TelematicBrowsingRequest(this);
        }
    }


    /**
     * @brief Method to fill the data.
     * @param browserReqData : Phone Browser request data.
     * @return byte[]:byte array.
     */
    private byte[] fillData(BrowsingInfoMessageReqData browserReqData) {
        entryLog();

        mFrameCount = browserReqData.getFrameCount();

        int dataArraySize = browserReqData.getCharInfoListSize()
                + IpcServiceManagerConstants.PRE_INFO_COUNT;

        byte[] dataArray = new byte[dataArraySize];
        dataArray[IpcServiceManagerConstants.INFO_CODE_INDEX] = browserReqData.getInfoCode();
        dataArray[IpcServiceManagerConstants.FRAME_NUMBER_INDEX] =
                browserReqData.getTotalFrameNumber();

        byte[] telimaticData = browserReqData.getCharInfoList();
        if (telimaticData != null) {
            int dataIndex = IpcServiceManagerConstants.PRE_INFO_COUNT;
            for (Byte item: telimaticData) {
                dataArray[dataIndex] = item;
                dataIndex++;
            }
        }



        exitLog();
        return dataArray;
    }

}
