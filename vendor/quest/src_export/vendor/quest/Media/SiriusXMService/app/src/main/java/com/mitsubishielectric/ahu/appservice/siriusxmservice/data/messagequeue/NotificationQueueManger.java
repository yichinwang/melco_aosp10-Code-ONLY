/*
 * @file      QueueManger.java
 * @brief     This class used to store and manage message object to the queue.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.FORMAT_JPG;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.HOME_LOGO;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.USER_NOTIFICATION_ICON;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.USER_NOTIFICATION_ICON_DIR_PATH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.VISITOR_LOGO;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.IvsmMsg;
import com.siriusxm.emma.generated.NotificationStateType;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.UserNotificationButton;
import com.siriusxm.emma.generated.VectorUserNotificationType;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for NotificationQueueManger class.
 *        This class used to store and manage message object to the queue.
 */
public class NotificationQueueManger {

    /**
     * Member variable for keeping the instance of NotificationQueueManger.
     */
    private static NotificationQueueManger sNotificationQueueManger;

    /**
     * Variable to store key index.
     */
    private static final String INDEX_KEY = "key_index";

    /**
     * Variable to store key type.
     */
    private static final String TYPE_KEY = "key_type";

    /**
     * variable for keeping IVSM queue.
     */
    private Queue<UserNotification> mIvsmQueue;

    /**
     * variable for keeping processing queue.
     */
    private Queue<UserNotification> mProcessingQueue;

    /**
     * variable for keeping current queue processing status.
     */
    private boolean mIsQueueProcessing = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable for keeping get inbox message list.
     */
    private ArrayList<String> mGetInboxMessageList;

    /**
     * Variable to store right.
     */
    private int mRight = 1;

    /**
     * Variable to store left.
     */
    private int mLeft = 2;

    /**
     * Variable to store icon.
     */
    private int mIcon = 3;

    /**
     * @brief Constructor of NotificationQueueManger.
     */
    private NotificationQueueManger() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mIvsmQueue = new Queue<>();
        mProcessingQueue = new Queue<>();
        mGetInboxMessageList = new ArrayList<>();
    }

    /**
     * @brief This method is called to get the NotificationQueueManger instance.
     * @return NotificationQueueManger : Returns the NotificationQueueManger instance.
     */
    public static synchronized NotificationQueueManger getInstance() {
        TraceLog.entryLog();
        if (sNotificationQueueManger == null) {
            synchronized (NotificationQueueManger.class) {
                if (sNotificationQueueManger == null) {
                    sNotificationQueueManger = new NotificationQueueManger();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "NotificationQueueManger instance is not null");
        }
        TraceLog.exitLog();
        return sNotificationQueueManger;
    }

    /**
     * @brief This method is used to add message object to queue.
     * @param message : Message object.
     */
    private void addMessageToQueue(UserNotification message) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "addMessageToQueue");
        if (isIvsmMessage(message)) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IVSM Message arrived" + mIvsmQueue.size());
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "IVSM Message arrived" + mIvsmQueue.size());
            mIvsmQueue.add(message);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SPORTS Message arrived" + mProcessingQueue.size());
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "SPORTS Message arrived" + mProcessingQueue.size());
            QueueItem<UserNotification> queueItem = mProcessingQueue.addAndgetQueueItem(message);
            processMessage(queueItem);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to add and show message object.
     * @param message : Message object.
     */
    public void addAndShowMessage(UserNotification message) {
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "addAndShowMessage");
        TraceLog.entryLog();
        addMessageToQueue(message);
        if (isIvsmMessage(message)) {
            showPendingMessageFromQueue();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to show message from queue.
     */
    public void showPendingMessageFromQueue() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "showPendingMessageFromQueue");
        if (!mIsQueueProcessing) {
            boolean parkingStatus = SiriusxmCommonInfo.getInstance().getParkingStatus();
            int muteStatus = SiriusxmCommonInfo.getInstance().getMuteStatus();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "mute: " + muteStatus
                    + "parked: " + parkingStatus);
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "mute: " + muteStatus);
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "parked: " + parkingStatus);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "checkQueueEmpty"
                    + mIvsmQueue.checkQueueEmpty());
            if (parkingStatus && mIvsmQueue.checkQueueEmpty()
                    && muteStatus == SiriusxmConstants.MuteState.OFF) {
                QueueItem<UserNotification> queueItem = mIvsmQueue.getAndRemoveFirstItem();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ivsm queue item removed"
                        + mIvsmQueue.size());
                processMessage(queueItem);
                mProcessingQueue.set(queueItem);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "processing queue size"
                        + mProcessingQueue.size());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to start process the message object.
     * @param queueItem : Queue item.
     */
    private synchronized void processMessage(QueueItem<UserNotification> queueItem) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "processMessage");
        if (!mIsQueueProcessing) {
            mIsQueueProcessing = true;
            UserMessageInfo userMessageInfo = new UserMessageInfo();
            userMessageInfo.setQueueId(queueItem.getQueueId());
            setMessageInfo(userMessageInfo, queueItem.getQueueValue());
            setMessageIcons(queueItem.getQueueValue(),
                    SiriusxmConstants.INVALID_INDEX,
                    getCallBackForUserMessage(userMessageInfo));
        } else {
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "processMessage " + mProcessingQueue);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the queue item and remove that particular item from queue.
     * @param queueId : Queue id.
     * @return Object : Queue item.
     */
    public Object getItemAndRemove(int queueId) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "getItemAndRemove");
        Object queueItem = null;
        mIsQueueProcessing = false;
        if (mProcessingQueue.checkQueueEmpty()) {
            queueItem = mProcessingQueue.getItemAndRemove(queueId);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "processing queue item removed"
                    + mProcessingQueue.size());
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getItemAndRemove:" + queueItem + " id: " + queueId);
        TraceLog.exitLog();
        return queueItem;
    }

    /**
     * @brief Method used to dismiss already processing messages from EMMA before emma shutdown.
     */
    public void dismissProcessingQueueMessages() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "dismissProcessingQueueMessages");
        boolean status;
        if (mProcessingQueue.checkQueueEmpty()) {
            QueueItem<UserNotification> queueItem = mProcessingQueue.getAndRemoveFirstItem();
            if (queueItem != null) {
                UserNotification message = queueItem.getQueueValue();
                if (message != null) {
                    status = message.updateNotificationState(new NotificationStateType(UserNotification
                            .NotificationState.Dismissed)) == Status.OK;
                    String statusMsg = (status
                            ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "updateNotificationState status" + statusMsg);
                    mLogUtility.info(SiriusServiceLogIds.ALERT_USER_MESSAGE_EVENT_FEEDBACK_STATUS,
                            "dismissProcessingQueueMessages():" + statusMsg);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "UserNotification message object is null");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "queueItem object is null");
            }
        }
        mIvsmQueue.clearQueue();
        mProcessingQueue.clearQueue();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the queue value from queue.
     * @param queueId : Queue id.
     * @return Object : Queue value.
     */
    public UserNotification getQueueValue(int queueId) {
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "getQueueValue:" + queueId);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getQueueValue:" + queueId);
        return (UserNotification) mProcessingQueue.getValue(queueId);
    }

    /**
     * @brief This method is used to extract text information from user notification object.
     * @param userMessageInfo : The user message pojo class.
     * @param message         : The emma library user notification object.
     */
    private void setMessageInfo(UserMessageInfo userMessageInfo, UserNotification message) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "setMessageInfo");
        userMessageInfo.setGuid(message.getGuid());
        userMessageInfo.setBodyText(message.getBodyText());
        userMessageInfo.setTitleText(message.getTitleText());
        userMessageInfo.setSubText(message.getSubText());
        userMessageInfo.setOutOfAppText(message.getOutOfAppText());
        userMessageInfo.setDaysRemaining(message.daysRemaining());
        userMessageInfo.setHoursRemaining(message.hoursRemaining());
        userMessageInfo.setRightImageFallBackText(message.getRightImageFallbackText());
        userMessageInfo.setLeftImageFallBackText(message.getLeftImageFallbackText());
        UserNotificationButton primaryButton = new UserNotificationButton();
        if (message.getPrimaryButton(primaryButton) == Status.OK
                && !primaryButton.isNull()) {
            userMessageInfo.setPrimaryButton(primaryButton.getLabel());
        }
        UserNotificationButton secondaryButton = new UserNotificationButton();
        if (message.getSecondaryButton(secondaryButton) == Status.OK
                && !secondaryButton.isNull()) {
            userMessageInfo.setSecondaryButton(secondaryButton.getLabel());
        }
        UserNotificationButton tertiaryButton = new UserNotificationButton();
        if (message.getTertiaryButton(tertiaryButton) == Status.OK
                && !tertiaryButton.isNull()) {
            userMessageInfo.setTertiaryButton(tertiaryButton.getLabel());
        }
        userMessageInfo.setIsIvsmMessage(isIvsmMessage(message));
        userMessageInfo.setNotificationMessageType(getNotificationMessageType(message));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if notification is Ivsm message or not.
     * @param message : Instance of UserNotification class.
     * @return boolean : Returns true/false.
     */
    public boolean isIvsmMessage(UserNotification message) {
        TraceLog.entryLog();
        boolean isIvsm = false;
        IvsmMsg ivsmMsg = message.getIvsmMessageType().get();
        UserNotification.Display userDisplay = message.getDisplayType().get();
        if (ivsmMsg != IvsmMsg.Unknown && userDisplay == UserNotification.Display.Generic) {
            isIvsm = true;
        }
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "isIvsmMessage" + isIvsm);
        TraceLog.exitLog();
        return isIvsm;
    }

    /**
     * @brief Method to get the type of notification message.
     * @param message : Instance of UserNotification class.
     * @return Int    : Returns message type.
     */
    private int getNotificationMessageType(UserNotification message) {
        TraceLog.entryLog();
        int messageType = SiriusxmConstants.NotificationMessageType.DEFAULT;
        IvsmMsg ivsmMsg = message.getIvsmMessageType().get();
        UserNotification.Display userDisplay = message.getDisplayType().get();
        if (ivsmMsg == IvsmMsg.Unknown && userDisplay == UserNotification.Display.Generic) {
            // The notification is Artist type.
            messageType = SiriusxmConstants.NotificationMessageType.ARTIST;
        } else if (ivsmMsg == IvsmMsg.Unknown && userDisplay == UserNotification.Display.Sports) {
            // The notification is Sports type.
            messageType = SiriusxmConstants.NotificationMessageType.SPORTS;
        } else if (ivsmMsg != IvsmMsg.Unknown && userDisplay == UserNotification.Display.Generic) {
            // The notification is Ivsm message type.
            messageType = SiriusxmConstants.NotificationMessageType.IVSM;
        } else {
            TraceLog.log(Log.INFO, TAG, "Unexpected notification type");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "MessageType:" + messageType);
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "getNotificationMessageType: " + messageType);
        TraceLog.exitLog();
        return messageType;
    }

    /**
     * @brief Method to get the inbox messages.
     * @param service : Instance of IUserDataService.
     * @return VectorUserNotificationType : Returns message type.
     */
    public VectorUserNotificationType getInboxMessages(IUserDataService service) {
        TraceLog.entryLog();
        VectorUserNotificationType vector = new VectorUserNotificationType();
        service.getInboxMsgs(vector).isSuccessful();
        String getInboxMessages = "getInboxMessages";
        long inboxMessageSize = vector.size();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, getInboxMessages + inboxMessageSize);
        for (int i = 0; i < inboxMessageSize; i++) {
            String message = "vector.at(" + i + ").getBodyText()"
                    + vector.at(i).getBodyText() + ", Guid: " + vector.at(i).getGuid()
                    + ", object: " + vector.at(i).toString();
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "getInboxMessages()" + message);
        }
        TraceLog.exitLog();
        return vector;
    }

    /**
     * @brief Method to get inbox message list.
     * @return VectorUserNotificationType : Inbox message list.
     */
    public List<String> getInboxMessageList() {
        return mGetInboxMessageList != null
                ? new ArrayList<>(mGetInboxMessageList) : null;
    }

    /**
     * @brief Method to set inbox message list.
     * @param getInboxMessageList : Inbox message list.
     */
    public void setInboxMessageList(List<String> getInboxMessageList) {
        mGetInboxMessageList = (getInboxMessageList != null ? new ArrayList<>(getInboxMessageList) : null);
    }

    /**
     * @brief Method to notify all inbox messages.
     * @param userDataService : Instance of IUserDataService.
     */
    public void notifyAllInboxMessages(IUserDataService userDataService) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "notifyAllInboxMessages");
        ArrayList<String> inboxMessageList = new ArrayList<>();
        VectorUserNotificationType messages = NotificationQueueManger.getInstance().getInboxMessages(userDataService);
        long size = messages.size();
        mLogUtility.info(SiriusServiceLogIds.NOTIFY_ALL_INBOX_SIZE, (int) size);
        Counter counter = new Counter(size * VALUE_THREE);
        ArrayList<UserMessageInfo> userMessageInfoList = new ArrayList<>();
        if (size != SiriusxmConstants.ZERO_VALUE) {
            AsyncResult<String> callback = getCallBackForUserMessageList(counter, userMessageInfoList);
            for (int i = 0; i < size; i++) {
                UserNotification item = messages.at(i);
                inboxMessageList.add(item.getGuid());
                UserMessageInfo userMessageInfo = new UserMessageInfo();
                setMessageInfo(userMessageInfo, item);
                userMessageInfoList.add(userMessageInfo);
                setMessageIcons(item, i, callback);
            }
        } else {
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications().notifyAllInboxMessages(userMessageInfoList);
        }
        NotificationQueueManger.getInstance().setInboxMessageList(inboxMessageList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get call back for user message list.
     * @param counter : Variable to store counter value.
     * @param list : UserMessageInfo list
     */
    private AsyncResult<String> getCallBackForUserMessageList(Counter counter, List<UserMessageInfo> list) {
        return new AsyncResult<String>() {
            @Override
            public void success(String uriString, Object data) {
                TraceLog.entryLog();
                mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER,
                        "getCallBackForUserMessageList:uriString = [" + uriString + "]");
                Bundle bundle = ((Bundle) data);
                int type = bundle.getInt(TYPE_KEY);
                int index = bundle.getInt(INDEX_KEY);
                setIconForType(uriString, type, list.get(index));
                counter.incrementCount();
                if (counter.isLimitReached()) {
                    SiriusxmServiceManager.getInstance()
                            .getSiriusxmNotifications()
                            .notifyAllInboxMessages(list);
                }
                TraceLog.exitLog();
            }
        };
    }

    /**
     * @brief Method to get call back for user message.
     * @param userMessageInfo : Instance of UserMessageInfo.
     */
    private AsyncResult<String> getCallBackForUserMessage(UserMessageInfo userMessageInfo) {
        return new AsyncResult<String>() {
            @Override
            public void success(String uriString, Object data) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG,
                        "success() called with: uriString = [" + uriString + "], data = [" + data + "]");
                mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER,
                        "getCallBackForUserMessage:uriString = [" + uriString + "]");
                int type = ((Bundle) data).getInt(TYPE_KEY);
                setIconForType(uriString, type, userMessageInfo);
                SiriusxmServiceManager.getInstance()
                        .getSiriusxmNotifications()
                        .notifyUserMessageNotification(userMessageInfo);
                TraceLog.entryLog();
            }
        };
    }

    /**
     * @brief Method to set Icon for type.
     * @param uriString : Variable to store uri string.
     * @param type : Variable to store type.
     * @param userMessageInfo : Instance of UserMessageInfo.
     */
    private void setIconForType(String uriString, int type, UserMessageInfo userMessageInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setIconForType() called with: uriString = [" + uriString + "], "
                + "type = [" + type + "], userMessageInfo = [" + userMessageInfo + "]");
        if (type == mIcon) {
            userMessageInfo.setImageUri(uriString);
        } else if (type == mRight) {
            userMessageInfo.setRightImageUri(uriString);
        } else if (type == mLeft) {
            userMessageInfo.setLeftImageUri(uriString);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Never expected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set message icons.
     * @param message : Instance of UserNotification.
     * @param index : variable to store index.
     * @param logoCallBack : Logo callback.
     */
    private void setMessageIcons(UserNotification message, int index, AsyncResult<String> logoCallBack) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "setMessageIconAndNotify");
        getMessageIcon(message, index, logoCallBack);
        int modeTheme;
        int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
        if (modeValue == SiriusxmConstants.ONE_VALUE) {
            modeTheme = SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_LIGHT;
        } else {
            modeTheme = SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_DARK;
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE, "setMessageIcons theme"
                + modeTheme);
        getMessageLeftIcon(message, index, logoCallBack, modeTheme);
        getMessageRightIcon(message, index, logoCallBack, modeTheme);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get message right icon.
     * @param message : Instance of UserNotification.
     * @param index : variable to store index.
     * @param logoCallBack : Logo callback.
     */
    private void getMessageRightIcon(UserNotification message, int index, AsyncResult<String> logoCallBack, int mode) {
        TraceLog.entryLog();
        ImageSet imageSetRight = new ImageSet();
        Bundle rightBundle = getBundle(mRight, index);
        if (message.getRightImageSet(imageSetRight) == Status.OK) {
            FwImages.getImage(imageSetRight,
                    FwImages.getImageSelector(mode),
                    USER_NOTIFICATION_ICON + VISITOR_LOGO + FORMAT_JPG,
                    USER_NOTIFICATION_ICON_DIR_PATH,
                    rightBundle,
                    logoCallBack);
        } else {
            logoCallBack.success(SiriusxmConstants.INVALID_STRING_VALUE, rightBundle);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get message left icon.
     * @param message : Instance of UserNotification.
     * @param index : variable to store index.
     * @param logoCallBack : Logo callback.
     */
    private void getMessageLeftIcon(UserNotification message, int index, AsyncResult<String> logoCallBack, int mode) {
        TraceLog.entryLog();
        ImageSet imageSetLeft = new ImageSet();
        Bundle leftBundle = getBundle(mLeft, index);
        if (message.getLeftImageSet(imageSetLeft) == Status.OK) {
            FwImages.getImage(imageSetLeft,
                    FwImages.getImageSelector(mode),
                    USER_NOTIFICATION_ICON + HOME_LOGO + FORMAT_JPG,
                    USER_NOTIFICATION_ICON_DIR_PATH,
                    leftBundle,
                    logoCallBack);
        } else {
            logoCallBack.success(SiriusxmConstants.INVALID_STRING_VALUE, leftBundle);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get message icon.
     * @param message : Instance of UserNotification.
     * @param index : variable to store index.
     * @param logoCallBack : Logo callback.
     */
    private void getMessageIcon(UserNotification message, int index, AsyncResult<String> logoCallBack) {
        TraceLog.entryLog();
        ImageSet imageIcon = new ImageSet();
        Bundle iconBundle = getBundle(mIcon, index);
        if (message.getIcon(imageIcon) == Status.OK) {
            FwImages.getImage(imageIcon,
                    FwImages.getImageSelector(SiriusxmConstants.ImageSelector.IVSM_ICON),
                    USER_NOTIFICATION_ICON + FORMAT_JPG,
                    USER_NOTIFICATION_ICON_DIR_PATH,
                    iconBundle,
                    logoCallBack);
        } else {
            logoCallBack.success(SiriusxmConstants.INVALID_STRING_VALUE, iconBundle);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get bundle.
     * @param type : Variable to store type.
     * @param index : Variable to store index.
     * @return Bundle : Icon bundle.
     */
    private Bundle getBundle(int type, int index) {
        Bundle iconBundle = new Bundle();
        iconBundle.putInt(TYPE_KEY, type);
        if (index != SiriusxmConstants.INVALID_INDEX) {
            iconBundle.putInt(INDEX_KEY, index);
        }
        return iconBundle;
    }
}