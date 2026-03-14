/**
 * @file      BrowsingInfoReqDataManager.java
 * @brief     BrowsingInfoReqDataManager class to provide the common required byte code id details.
 * @see com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief : Class to manage the phone browsing data implementation.
 */
public class BrowsingInfoReqDataManager extends RequestManager {

    /**
     * Instance integer constant.
     */
    static final int NEW_FRAME_REQUIRED =  1003;

    /**
     * Instance integer constant.
     */
    static final int DATA_PROCESSING_FINISHED =  1004;

    /**
     * Instance of BrowsingInfoReqDataManager initialization.
     */
    private static final BrowsingInfoReqDataManager BROWSING_INFO_REQ_DATA_MANAGER
            = new BrowsingInfoReqDataManager();

    /**
     * Instance for item index.
     */
    int mIndexPosition;

    /**
     * Instance of Message process status.
     */
    int mProcessStatus;

    /**
     * Instance of Data split Array list initialization.
     */
    private ArrayList<AbstractCommand> mReqDataArrayList;

    /**
     * Instance to check data part is empty or not.
     */
    private boolean mIsDataPartNull;

    /**
     * @brief Default Constructor.
     */
    private BrowsingInfoReqDataManager() {
        mReqDataArrayList = new ArrayList<>();
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    @Override
    public void vehicleConfigServiceBinderReceived() {
        /**
         * Method from super class.
         * Implementation is not required for this class.
         */
    }

    /**
     * @breif : GetInstance method to get the instance.
     * @return class instance.
     */
    public static BrowsingInfoReqDataManager getInstance() {
        return BROWSING_INFO_REQ_DATA_MANAGER;
    }

    /**
     * @Brief Method to reformat the input to phone browsing details.
     * @param message message data to be formatted.
     * @return Required TelematicInfoMessageRequest data.
     */
    public AbstractCommand preparePhoneBrowsingData(IpcRequestData message) {
        AbstractCommand request;

        BrowsingTelematicInfoMessage mBrowsInfoMessage
                = (BrowsingTelematicInfoMessage) message;

        Byte actualInfo = getActualInfoCode(mBrowsInfoMessage.getInfoCode(),
                mBrowsInfoMessage.getRequestType());

        if (actualInfo == null) {
            request = null;
        } else {
            processMessageData(actualInfo, mBrowsInfoMessage.getCallList());
            request = getDataList();
        }
        return request;
    }

    /**
     * @brief : Method to process data list and info code.
     * @param infoCode contains the info code.
     * @param callListItems contains the method list.
     */
    void processMessageData(byte infoCode, List<CallListItem> callListItems) {
        resetToDefault();
        if (callListItems != null && !callListItems.isEmpty()) {
            prepareMessageList(infoCode, callListItems);
        } else {
            prepareNullMessage(infoCode);
        }
    }

    /**
     * @brief Method to process the null request data part.
     * @param infoCode info code for the command.
     */
    private void prepareNullMessage(byte infoCode) {
        mIsDataPartNull = true;
        AbstractCommand cmd = TelematicRequestProvider.Builder
                .getBrowsingBuilder(this)
                .setInfoCode(infoCode)
                .build();
        mReqDataArrayList.add(cmd);
    }

    /**
     * @brief Method to Parse the required message list with info code.
     * @param infoCode info code for this command.
     * @param callListItems data items of this request.
     */
    private void prepareMessageList(byte infoCode, List<CallListItem> callListItems) {
        mIsDataPartNull = false;
        do {
            if (mIndexPosition > 0) {
                callListItems = callListItems.subList(mIndexPosition, callListItems.size());
            }

            AbstractCommand cmd = TelematicRequestProvider.Builder
                    .getBrowsingBuilder(this)
                    .setInfoCode(infoCode)
                    .setMessageList(callListItems)
                    .build();
            mReqDataArrayList.add(cmd);

        } while (mProcessStatus != DATA_PROCESSING_FINISHED);

        mLogUtility.info(IpcServiceManagerConstants.IPC_BROWS_MESSAGE_PROCESS_FINISHED);
    }

    /**
     * @brief Method to get the next message part.
     * @return Next message part after processing the first part.
     */
    public AbstractCommand getNextDataPart() {
        return getDataList();
    }

    /**
     * @breif Method to get the next data from the parsed data list.
     * @return Return next data part.
     */
    private AbstractCommand getDataList() {
        AbstractCommand data;
        if (hasMore()) {
            if (mIsDataPartNull) {
                data = mReqDataArrayList.remove(0);
            } else {
                data = getDataFromList();
            }
        } else {
            /*
             * Resetting it to null because null data part message has only one message part.*/
            resetToDefault();
            data = null;
        }
        return data;
    }

    /**
     * @breif Method to get the next message from the data message.
     * @return Next message data part.
     */
    private AbstractCommand getDataFromList() {
        AbstractCommand data = mReqDataArrayList.remove(0);
        return data;
    }

    /**
     * @breif Method to check nay more message part is pending.
     * @return Is pending or not in boolean form.
     */
    private boolean hasMore() {
        return !mReqDataArrayList.isEmpty();
    }

    /**
     * @breif Method to reset all process related to Phone Browsing service.
     */
    private void resetToDefault() {
        mReqDataArrayList.clear();
        mProcessStatus = -1;
        mIndexPosition = -1;
        mIsDataPartNull = false;
    }

}
