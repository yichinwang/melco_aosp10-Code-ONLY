/**
 * @file       RequestQueueManager.java
 * @brief     IPC request queue manager to manage the request in queue First in First out fashion.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Class to manage the request object in queue manage first in and first-out mechanism.
 */
public class RequestQueueManager {

    private static RequestQueueManager sRequestQueueManager;

    /**
     * Ipc Request queue list.
     */
    private List<IpcRequestData> mRequestQueue = new ArrayList<>();

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructors.
     */
    private RequestQueueManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to provide the Singleton instance of the Request manager interface object
     */
    public static RequestQueueManager getInstance() {
        synchronized (RequestQueueManager.class) {
            if (sRequestQueueManager == null) {
                sRequestQueueManager = new RequestQueueManager();
            }
        }
        return sRequestQueueManager;
    }

    /**
     * @brief Method to enqueue request object.
     * @param requestData Message to be queue.
     */
    public synchronized void enqueueRequest(IpcRequestData requestData) {
        boolean isAdded = false;
        MessageProcessor messageProcessor = Util.getInstance().getMessageProcessorInstance();

        boolean workingStatusPhoneCherokee = IpcCpuComServiceListener.getInstance()
                .getWorkingStatusOfPhoneForCherokee();
        boolean workingStatus = messageProcessor.getWorkingStatus();

        if (requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE
                && workingStatusPhoneCherokee) {
            isAdded = mRequestQueue.add(requestData);
        } else if (requestData.getRequestType() != IpcServiceManagerConstants.MessageDataType
                .TELEMATIC_PHONE_FOR_CHEROKEE && workingStatus) {
            if (Util.getInstance().isPnetArcVehicle()
                    && requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2
                    && !messageProcessor.isPhonePopupEnabled()) {
                if (isCallEndedData(requestData)) {
                    removeAllPhoneData();
                } else {
                    removeSameDataTypeFromQueue(requestData.getRequestType());
                    mRequestQueue.add(requestData);
                }

            } else {
                isAdded = mRequestQueue.add(requestData);
            }
        } else {
            removeSameDataTypeFromQueue(requestData.getRequestType());
            mRequestQueue.add(requestData);
            mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCESSOR_ENQUEUE_REQ_ADDED_MSG_TO_QUEUE_ONLY);
        }

        mLogUtility.debug(IpcServiceManagerConstants.NEW_DATA_ADDED_IN_REQUEST_QUEUE, isAdded);

        boolean processingStatus = messageProcessor.getProcessingStatus();
        boolean timerStatus = messageProcessor.getTimerStatusForWlOrMx();

        if (isAdded && !processingStatus) {

            messageProcessor.initiateMessageSending(requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                    || requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE
                    || requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.NAVIGATION);

        } else if (isAdded && timerStatus) {

            messageProcessor.startResendingQuedMessage(requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                    || requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE
                    || requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.NAVIGATION);

        } else if (requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                || requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE
                || requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.NAVIGATION) {

            messageProcessor.initiateMessageSending(true);

        } else {
            mLogUtility.debug(IpcServiceManagerConstants.DATA_NOT_START_PROCESS_IN_REQUEST_QUEUE);
        }
        String allStatus = " working_status_phoneCherokee: " + workingStatusPhoneCherokee
                + " working_status_common: " + workingStatus + " processing_time: " + processingStatus
                + " timer_status: " + timerStatus;
        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCESSOR_ENQUEUE_REQ_ALL_STATUS,
                allStatus);

    }

    /**
     * @brief Method to remove request object of same data type.
     * @param requestType Request type of data.
     */
    private synchronized void removeSameDataTypeFromQueue(int requestType) {
        List<IpcRequestData> temp = new ArrayList<>();
        IpcRequestData requestData;
        for (int i = 0; i < mRequestQueue.size(); i++) {
            requestData = getRequestData(i);
            if ((requestData != null) && (requestData.getRequestType() != requestType)) {
                temp.add(requestData);
            }
        }
        mRequestQueue.clear();
        mRequestQueue = new ArrayList<>(temp);

    }

    /**
     * @brief Method to clear the request queue.
     */
    public void clearTheQueue() {
        mRequestQueue.clear();
        mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_MANAGER_CLEAR_REQUEST_QUEUE_DONE);
    }

    /**
     * @brief Method to get the element from given position.
     * @param position Position for the message to be get from the queue list.
     * @return IpcRequestData of that given position.
     */
    public IpcRequestData getRequestData(int position) {
        IpcRequestData tempIpcRequestData;
        if (position < mRequestQueue.size() && position >= 0) {
            try {
                tempIpcRequestData = mRequestQueue.get(position);
            } catch (IndexOutOfBoundsException e) {
                tempIpcRequestData = null;
            }
        } else {
            tempIpcRequestData = null;
        }
        return tempIpcRequestData;
    }

    /**
     * @brief Method to remove the Zeroth position element from the Queue.
     * @return Removed object.
     */
    public IpcRequestData dequeueRequest() {
        IpcRequestData tempIpcRequestData = null;

        if (mRequestQueue.isEmpty()) {
            tempIpcRequestData = null;
        } else {
            if (mRequestQueue.size() > 0) {
                try {
                    tempIpcRequestData = mRequestQueue.remove(0);
                    mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_MESSAGE_DATA);
                } catch (NullPointerException nullPointerException) {
                    tempIpcRequestData = null;
                } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    tempIpcRequestData = null;
                }
            }
        }

        return tempIpcRequestData;
    }

    /**
     * @brief Method to remove the latest audio element from the Queue.
     * @return Removed object.
     */
    public IpcRequestData dequeueLatestAudioRequest() {
        IpcRequestData tempIpcRequestData = null;

        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_EMPTY_MESSAGE_DATA);
        } else {
            IpcRequestData requestDataNew = getRequestData(0);
            if (requestDataNew != null && requestDataNew.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_CURR_TIME_META_DATA) {
                tempIpcRequestData = mRequestQueue.remove(0);
                mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_MESSAGE_DATA);
            } else {
                while (!mRequestQueue.isEmpty()) {
                    if (mRequestQueue.size() > 0) {
                        IpcRequestData requestData = getRequestData(0);
                        if (requestData != null && (requestData.getRequestType()
                                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                                || Objects.requireNonNull(requestData).getRequestType()
                                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA)) {
                            try {
                                if (mRequestQueue.size() > 0) {
                                    tempIpcRequestData = mRequestQueue.remove(0);
                                    mLogUtility.debug(IpcServiceManagerConstants
                                            .REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_MESSAGE_DATA);
                                }
                            } catch (NullPointerException nullPointerException) {
                                tempIpcRequestData = null;
                            } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                                tempIpcRequestData = null;
                            }
                        } else {
                            break;
                        }
                    }
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type dequeue: "
                    + tempIpcRequestData.getRequestType());
        }
        return tempIpcRequestData;
    }

    /**
     * @brief Method to check queue is empty or not.
     * @return Weather queue is empty or not.
     */
    public boolean checkRequestExist() {
        mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                "Queue Size : " + mRequestQueue.size());
        return !mRequestQueue.isEmpty();
    }

    /**
     * @brief Method to get the latest audio element from the Queue.
     * @return Removed object.
     */
    public IpcRequestData dequeueLatestPhoneRequestForMx() {
        IpcRequestData tempIpcRequestData = null;
        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants
                    .REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_INFO_MX_EMPTY_MESSAGE_DATA);
        } else {
            while (!mRequestQueue.isEmpty()) {
                if (mRequestQueue.size() > 0) {
                    IpcRequestData requestData = getRequestData(0);
                    if (requestData != null && requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX) {
                        try {
                            if (mRequestQueue.size() > 0) {
                                tempIpcRequestData = mRequestQueue.remove(0);
                                mLogUtility.debug(
                                        IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MX_MESSAGE_DATA);
                            }
                        } catch (NullPointerException nullPointerException) {
                            tempIpcRequestData = null;
                        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                            tempIpcRequestData = null;
                        }
                    } else {
                        break;
                    }
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type dequeue: "
                    + tempIpcRequestData.getRequestType());
        }
        return tempIpcRequestData;
    }

    /**
     * @brief Method to remove the latest phone element from the Queue.
     * @return Removed object.
     */
    public IpcRequestData dequeueLatestPhoneRequest() {
        IpcRequestData tempIpcRequestData = null;
        IpcRequestData requestData = getRequestData(0);
        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_EMPTY_MESSAGE_DATA);
        } else if ((requestData != null) && requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE) {
            while (!mRequestQueue.isEmpty()) {
                if (mRequestQueue.size() > 0) {
                    requestData = getRequestData(0);
                    if ((requestData != null) && (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE)) {
                        try {
                            if (mRequestQueue.size() > 0) {
                                tempIpcRequestData = mRequestQueue.remove(0);
                                mLogUtility.debug(
                                        IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MESSAGE_DATA);
                            }
                        } catch (NullPointerException nullPointerException) {
                            tempIpcRequestData = null;
                        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                            tempIpcRequestData = null;
                        }
                    } else {
                        break;
                    }
                }
            }
        } else if ((requestData != null) && requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2) {
            while (!mRequestQueue.isEmpty()) {
                if (mRequestQueue.size() > 0) {
                    requestData = getRequestData(0);
                    if ((requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2)) {
                        try {
                            if (mRequestQueue.size() > 0) {
                                tempIpcRequestData = mRequestQueue.remove(0);
                                mLogUtility.debug(
                                        IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MESSAGE_DATA);
                            }
                        } catch (NullPointerException nullPointerException) {
                            tempIpcRequestData = null;
                        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                            tempIpcRequestData = null;
                        }
                    } else {
                        break;
                    }
                }
            }
        } else {
            while (!mRequestQueue.isEmpty()) {
                if (mRequestQueue.size() > 0) {
                    requestData = getRequestData(0);
                    if ((requestData != null) && (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS)) {
                        try {
                            if (mRequestQueue.size() > 0) {
                                tempIpcRequestData = mRequestQueue.remove(0);
                                mLogUtility.debug(
                                        IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MESSAGE_DATA);
                            }
                        } catch (NullPointerException nullPointerException) {
                            tempIpcRequestData = null;
                        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                            tempIpcRequestData = null;
                        }
                    } else {
                        break;
                    }

                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type dequeue: "
                    + tempIpcRequestData.getRequestType());
        }
        return tempIpcRequestData;
    }

    /**
     * @return Removed object.
     * @brief Method to remove the latest navigation element from the Queue.
     */
    public IpcRequestData dequeueLatestNavigationRequest() {
        IpcRequestData tempIpcRequestData = null;

        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_EMPTY_MESSAGE_DATA);
        } else {
            while (!mRequestQueue.isEmpty()) {
                if (mRequestQueue.size() > 0) {
                    IpcRequestData requestData = getRequestData(0);
                    if ((requestData != null) && ((requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.NAVIGATION)
                            || (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN))) {
                        try {
                            if (mRequestQueue.size() > 0) {
                                tempIpcRequestData = mRequestQueue.remove(0);
                                mLogUtility.debug(IpcServiceManagerConstants
                                        .REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_MESSAGE_DATA);
                            }
                        } catch (NullPointerException nullPointerException) {
                            tempIpcRequestData = null;
                        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                            tempIpcRequestData = null;
                        }
                    } else {
                        break;
                    }
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type dequeue: "
                    + tempIpcRequestData.getRequestType());
        }
        return tempIpcRequestData;
    }

    /**
     * @return Removed object.
     * @brief Method to remove the latest laneguidance element from the Queue.
     */
    public IpcRequestData dequeueLatestLaneGuidance() {
        IpcRequestData tempIpcRequestData = null;

        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_EMPTY_MESSAGE_DATA);
        } else {
            while (!mRequestQueue.isEmpty()) {
                if (mRequestQueue.size() > 0) {
                    IpcRequestData requestData = getRequestData(0);
                    if (requestData != null && (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE)) {
                        try {
                            if (mRequestQueue.size() > 0) {
                                tempIpcRequestData = mRequestQueue.remove(0);
                                mLogUtility.debug(IpcServiceManagerConstants
                                        .REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_MESSAGE_DATA);
                            }
                        } catch (NullPointerException nullPointerException) {
                            tempIpcRequestData = null;
                        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                            tempIpcRequestData = null;
                        }
                    } else {
                        break;
                    }
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type dequeue: "
                    + tempIpcRequestData);
        }
        return tempIpcRequestData;
    }

    /**
     * @brief : Method to rearrange phone request to first
     */
    public void rearrangeRequestQueueForPhoneCAll() {
        IpcRequestData tempIpcRequestData = null;
        int startIndex = 0;
        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_EMPTY_MESSAGE_DATA);
        } else {
            IpcRequestData requestData = getRequestData(0);
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                    "rearrange Queue Size : " + mRequestQueue.size());
            if (requestData != null
                    && (requestData.getRequestType() != IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_FOR_MX || requestData
                    .getRequestType() != IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE || requestData
                    .getRequestType() != IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_TYPE2)) {

                mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                        "rearrange entered loop ");

                for (int i = 0; i < mRequestQueue.size(); i++) {
                    requestData = getRequestData(i);
                    if (requestData != null && ((requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX)
                            || (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE)
                            || (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2))) {
                        tempIpcRequestData = mRequestQueue.remove(i);
                        mRequestQueue.add(startIndex, tempIpcRequestData);
                        startIndex++;
                    }
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                    "Type RearrangeQueue: " + tempIpcRequestData);
        }
    }

    /**
     * @brief : Method to check if navigation request is available
     * @return boolean value
     */
    public boolean isNavItemAvailable() {
        IpcRequestData tempIpcRequestData = null;
        int startIndex = 0;
        boolean isNavAvailable = false;
        if (mRequestQueue.isEmpty()) {
            isNavAvailable = false;
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "rearrangeNavQueIten ques is empty " + mRequestQueue.size());
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_EMPTY_MESSAGE_DATA);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                    "rearrange Queue Size : " + mRequestQueue.size());
            IpcRequestData requestData = getRequestData(0);
            if (requestData != null && (requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.NAVIGATION
                    && requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                    && requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE)) {
                mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                        "rearrange entered loop ");

                for (int i = 0; i < mRequestQueue.size(); i++) {
                    requestData = getRequestData(i);
                    if ((requestData != null) && ((requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.NAVIGATION)
                            || (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN)
                            || (requestData.getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE))) {
                        isNavAvailable = true;
                        tempIpcRequestData = mRequestQueue.remove(i);
                        mRequestQueue.add(startIndex, tempIpcRequestData);
                        startIndex++;
                    }
                }
            } else {
                isNavAvailable = true;
            }
            if (tempIpcRequestData != null) {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                        "Type RearrangeQueue: " + tempIpcRequestData);
            }
        }
        return isNavAvailable;
    }

    /**
     * @brief Method to remove the latest non audio element from the Queue.
     * @return Removed object.
     */
    public IpcRequestData dequeNonPriorityRequestFromQueue() {
        IpcRequestData tempIpcRequestData = null;

        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_EMPTY_MESSAGE_DATA);
        } else  {
            List<IpcRequestData> temp = new ArrayList<>();
            int requesType = IpcServiceManagerConstants.INVALID_INT_VALUE;
            for (int i = 0; i < mRequestQueue.size(); i++) {
                IpcRequestData requestData = getRequestData(i);
                if ((isNonAudio(requestData.getRequestType())
                        || isAudioWithClearCode(requestData))
                        && isNonTbt(requestData.getRequestType())) {
                    if (requesType == IpcServiceManagerConstants.INVALID_INT_VALUE) {
                        requesType = requestData.getRequestType();
                        tempIpcRequestData = requestData;
                    } else if (requesType == requestData.getRequestType()) {
                        tempIpcRequestData = requestData;
                    } else {
                        temp.add(getRequestData(i));
                    }
                } else {
                    temp.add(getRequestData(i));
                }
            }
            mRequestQueue.clear();
            mRequestQueue = new ArrayList<>(temp);
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                    "Type dequeueNonPriority: " + tempIpcRequestData);
        }
        return tempIpcRequestData;
    }

    /**
     * @brief Method to check if non priority data is avaialable in queue.
     * @return boolean value.
     */
    public boolean isNonPriorityReqAvailableInQueue() {
        boolean isAvailable = false;
        if (mRequestQueue.isEmpty()) {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "isNonPriorityReqAvailableInQueue() ques is empty " + mRequestQueue.size());
        } else  {

            for (int i = 0; i < mRequestQueue.size(); i++) {
                try {
                    IpcRequestData requestData = getRequestData(i);
                    if (requestData != null && (isNonAudio(requestData.getRequestType())
                            || isAudioWithClearCode(requestData))
                            && isNonTbt(requestData.getRequestType())) {
                        mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type check: "
                                + mRequestQueue.get(i).getRequestType());
                        isAvailable = true;
                        break;
                    }
                } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "IndexOutOfBoundsException");
                }
            }
        }
        return isAvailable;
    }

    /**
     * @brief Method to check if audio data having clear audio.
     * @return boolean value.
     */
    private boolean isAudioWithClearCode(IpcRequestData requestData) {
        boolean isAvailable = false;
        if (requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO) {
            TelematicInfoMessage telematicInfoMessage = (TelematicInfoMessage) requestData;
            if (telematicInfoMessage.getInfoCode() == IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO) {
                isAvailable = true;
            }
        }
        return isAvailable;
    }

    /**
     * @brief Method to check if audio type data.
     * @return boolean value.
     */
    private boolean isNonAudio(int requestType) {
        return requestType != IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                && requestType != IpcServiceManagerConstants.MessageDataType
                .TELEMATIC_META_DATA
                && requestType != IpcServiceManagerConstants.MessageDataType
                .TELEMATIC_CURR_TIME_META_DATA
                && requestType != IpcServiceManagerConstants.MessageDataType
                .TELEMATIC_TRAFFIC_ANNOUNCEMENT_META_DATA;
    }

    /**
     * @brief Method to check if tbt type data.
     * @return boolean value.
     */
    private boolean isNonTbt(int requestType) {
        return requestType != IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                && requestType != IpcServiceManagerConstants.MessageDataType
                .TELEMATIC_LANE_GUIDANCE;
    }

    /**
     * @brief Method to get if next request type is audio.
     * @return status.
     */
    public boolean isNextReqAvailableAudioOnly() {
        boolean isNextReqTypeAudio = false;
        IpcRequestData tempIpcRequestData = getRequestData(0);
        if ((tempIpcRequestData != null) && (tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                || tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA)) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type isNextAudio: "
                    + tempIpcRequestData.getRequestType());
            isNextReqTypeAudio = true;
        }
        return isNextReqTypeAudio;
    }


    /**
     * @brief Method to check phone data available in Queue .
     * @return status.
     */
    public synchronized boolean checkPhoneDataPresInQueue() {
        boolean retValue = false;
        for (int i = 0; i < mRequestQueue.size(); i++) {
            if ((getRequestData(i) != null) && (getRequestData(i).getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2)) {
                retValue = true;
            }
        }
        mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                "PhoneDataPresent: " + retValue);
        return retValue;
    }

    /**
     * @brief Method to check phone data available in Queue .
     */
    public synchronized void removeAllPhoneData() {
        for (int i = 0; i < mRequestQueue.size(); i++) {
            if ((getRequestData(i) != null) && (getRequestData(i).getRequestType()
                            == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2)) {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "RemovePhoneData: "
                        + getRequestData(i).getRequestType()
                        + "Queuesize : " + mRequestQueue.size());
                mRequestQueue.remove(i);
                i--;
            }
        }
    }

    /**
     * @brief Method to check phone data ended or not
     * @return Phone data ended details.
     */
    public boolean isCallEndedData(IpcRequestData tempIpcRequestData) {
        boolean hasCallEnded = false;
        PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage
                = (PhoneInfoMessageForCherokeeAndMx) tempIpcRequestData;
        if ((mPhoneInfoMessage.getPhoneData2() == null
                && mPhoneInfoMessage.getPhoneData3() == null
                && mPhoneInfoMessage.getPhoneData1().getInfoCode()
                == IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT)
                && (mPhoneInfoMessage.getPhoneData1().getTextData() == null)) {
            hasCallEnded = true;
        }
        return hasCallEnded;
    }


    /**
     * @brief Method to check phone popup data available in Queue .
     * @return status.
     */
    public synchronized boolean checkPhonePopupPresInQueue() {
        boolean retValue = false;
        for (int i = 0; i < mRequestQueue.size(); i++) {
            if ((getRequestData(i) != null) && (getRequestData(i).getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_POPUP_SETTING)) {
                retValue = true;
            }
        }
        mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                "PhonePopupPresent: " + retValue);
        return retValue;
    }



    /**
     * @brief : Method to rearrange phone popup request to first
     */
    public void rearrangeRequestQueueForPhonePopup() {
        IpcRequestData tempIpcRequestData = null;
        int startIndex = 0;
        int requestType;
        if (mRequestQueue.isEmpty()) {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_EMPTY_MESSAGE_DATA);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                    "rearrange Queue Size : " + mRequestQueue.size());
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                    "rearrange entered loop ");

            for (int i = 0; i < mRequestQueue.size(); i++) {
                requestType = getRequestData(i).getRequestType();
                try {
                    if (requestType == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_POPUP_SETTING) {
                        tempIpcRequestData = mRequestQueue.remove(i);
                        mRequestQueue.add(startIndex, tempIpcRequestData);
                        startIndex++;
                        break;
                    }
                } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    tempIpcRequestData = null;
                } catch (NullPointerException nullPointerException) {
                    tempIpcRequestData = null;
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                    "Type RearrangeQueue: " + tempIpcRequestData.getRequestType());
        }
    }


    /**
     * @brief : Method to check if there is any audio request available in queue.
     * @return boolean : returns true if audio request is present.
     */
    public boolean checkAudioRequestExist() {
        boolean hasAudio = false;
        for (IpcRequestData i: mRequestQueue) {
            if (i.getRequestType() == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                    || i.getRequestType() == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA) {
                hasAudio = true;
                break;
            }
        }
        mLogUtility.info(IpcServiceManagerConstants.IS_AUDIO_REQUEST_AVAILABLE, hasAudio);
        return hasAudio;
    }

    /**
     * @brief : To rearrange audio requests present in queue to starting position.
     */
    public void rearrangeRequestQueueForAudio() {
        IpcRequestData tempIpcRequestData = null;
        int startIndex = 0;
        int requestType;
        if (mRequestQueue.isEmpty()) {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "rearrangeRequestQueueForAudio queue is empty " + mRequestQueue.size());
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_EMPTY_MESSAGE_DATA);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.REQUEST_QUEUE_SIZE,
                    "rearrange Queue Size : " + mRequestQueue.size());
            for (int i = 0; i < mRequestQueue.size(); i++) {
                requestType = getRequestData(i).getRequestType();
                if (requestType == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                        || requestType == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA) {
                    tempIpcRequestData = mRequestQueue.remove(i);
                    mRequestQueue.add(startIndex, tempIpcRequestData);
                    startIndex++;
                }
            }
        }
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE,
                    "Type RearrangeQueue: " + tempIpcRequestData.getRequestType());
        }

    }
}
