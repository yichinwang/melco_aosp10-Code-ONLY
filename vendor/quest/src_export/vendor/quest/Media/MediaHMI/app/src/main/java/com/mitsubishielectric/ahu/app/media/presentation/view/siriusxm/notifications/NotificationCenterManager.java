/**
 * @file        NotificationCenterManager.java
 * @brief       This class handles the Notification management.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @brief Implementation for NotificationCenterManager class.
 *        NotificationCenterManager contains methods to handle Notification center messages.
 */
public class NotificationCenterManager implements INotificationCenterManager {

    /**
     * Represents the Notification manager constant for channel name.
     */
    private static final String CONST_CHANNEL_NAME = "SiriusXM Notification";

    /**
     * Represents the Notification manager constant for channel id.
     */
    private static final String CONST_CHANNEL_ID = "sxm_channel";

    /**
     * Represents the Notification manager count.
     */
    private static final int CONST_NOTIFICATION_COUNT = 100;

    /**
     * Represents the Notification id counter.
     */
    private static final AtomicInteger COUNTER = new AtomicInteger(MediaConstants.CONST_ZERO);

    /**
     * NotificationManager object to show and handle notifications.
     */
    private static INotificationCenterManager sNotificationCenterManager = null;

    /**
     * NotificationManager object to show and handle notifications
     */
    private NotificationManager mNotificationManager;

    /**
     * Broadcast receiver object for handling pending intent broadcast from notification center.
     */
    private NotificationClickReceiver mNotificationClickReceiver;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Context in which notification has to be shown.
     */
    private Context mContext;

    /**
     * @brief Constructor of NotificationCenterManager.
     * @param context : instance of Context
     */
    private NotificationCenterManager(Context context) {
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        createNotificationChannels();
        mNotificationClickReceiver = new NotificationClickReceiver();
        registerReceiver();
    }

    /**
     * @brief This method is used to get the singleton instance of NotificationCenterManager.
     * @return NotificationCenterManager : Instance of NotificationCenterManager.
     */
    public static synchronized INotificationCenterManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sNotificationCenterManager == null) {
            sNotificationCenterManager = new NotificationCenterManager(context);
        }
        TraceLog.exitLog();
        return sNotificationCenterManager;
    }

    /**
     * @brief Method to display notification in notification center.
     * @param userMessageInfo : Object of UserMessageInfo class.
     */
    @Override
    public void displayNotification(UserMessageInfo userMessageInfo) {
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "SXM_NCM : displayNotification called");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER, "SXM_NCM : displayNotification called");
        if (userMessageInfo != null) {
            int notificationId = (COUNTER.incrementAndGet()) * CONST_NOTIFICATION_COUNT;
            Map<String, Integer> notificationList = ServiceInterfaceManager.getInstance()
                    .getSiriusHmiData().getAllNotificationIdList();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER, "SXM_NCM : displayNotification"
                    + userMessageInfo.getGuid());
            if (notificationList != null && notificationList.containsKey(userMessageInfo.getGuid())) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER, "SXM_NCM : displayNotification"
                        + "Notification list contains duplicate Guid");
                List<String> removeList = new ArrayList<>();
                removeList.add(userMessageInfo.getGuid());
                removeNotifications(removeList);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER, "SXM_NCM : displayNotification"
                        + "Notification list not contains duplicate Guid");
            }
            ServiceInterfaceManager.getInstance().getSiriusHmiData()
                    .addNotificationListItem(userMessageInfo.getGuid(), notificationId);

            //For printing full list saved in HmiData
            printAllNotificationList("displayNotification");

            String subText = userMessageInfo.getSubText();
            String displayText = userMessageInfo.getTitleText()
                    + " : " + MediaConstants.EMPTY_SPACE_STRING + userMessageInfo.getBodyText()
                    + (!TextUtils.isEmpty(subText) ? userMessageInfo.getSubText() : MediaConstants.EMPTY_STRING);
            showNotification(hmi.common.resources.R.drawable.ic_sirius_xm_64, notificationId,
                    displayText, SiriusXmConstants.SXM, userMessageInfo);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "SXM_NCM : displayNotification guid: " + userMessageInfo.getGuid()
                            + " notification id: " + notificationId + " displayText: " + displayText);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "displayNotification guid: " + userMessageInfo.getGuid()
                            + " notification id: " + notificationId + " displayText: " + displayText);
        }
    }

    /**
     * @brief Method to add all notifications to center on profile change event.
     * @param userMessageInfoList : List of UserMessageInfo.
     */
    @Override
    public void addAllNotifications(List<UserMessageInfo> userMessageInfoList) {
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "SXM_NCM : addAllNotifications called");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                "addAllNotifications called");
        clearAllNotifications();
        if (userMessageInfoList != null && !userMessageInfoList.isEmpty()) {
            for (UserMessageInfo userMessageInfo : userMessageInfoList) {
                displayNotification(userMessageInfo);
            }
            //For printing full list saved in HmiData
            printAllNotificationList("addAllNotifications");
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "addAllNotifications : userMessageInfoList is null");
        }
    }

    /**
     * @brief Method to remove notifications on expire.
     * @param guidList : List of expired notification guid.
     */
    @Override
    public void removeNotifications(List<String> guidList) {
        if (guidList != null && !guidList.isEmpty()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "removeNotifications guidList not null" + guidList.toString());
            for (String gUid : guidList) {
                int notificationId = ServiceInterfaceManager.getInstance().getSiriusHmiData()
                        .getNotificationId(gUid);
                if (mNotificationManager != null && notificationId != SiriusxmConstants.INVALID_VALUE) {
                    mNotificationManager.cancel(notificationId);
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "SXM_NCM : removeNotifications: guid: " + gUid
                                    + " notificationId:" + notificationId);
                }
                ServiceInterfaceManager.getInstance().getSiriusHmiData().removeNotificationItem(gUid);
            }
        }
        //For printing full list saved in HmiData.
        printAllNotificationList("removeNotifications");
    }

    /**
     * @brief Method used to unregister receiver.
     */
    @Override
    public void unRegisterReceiver() {
        try {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "SXM_NCM : NotificationClickReceiver unRegisterReceiver");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "NotificationClickReceiver unRegisterReceiver");
            if (mContext != null && mNotificationClickReceiver != null) {
                mContext.unregisterReceiver(mNotificationClickReceiver);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                        "SXM_NCM : NotificationClickReceiver unRegisterReceiver object null");
            }
        } catch (IllegalArgumentException e) {
            TraceLog.exceptionLog("IllegalArgumentException: ", e);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "SXM_NCM : NotificationClickReceiver unRegisterReceiver error" + e.getMessage());
        }
    }

    /**
     * @brief Method to create SiriusXM notification channel.
     */
    private void createNotificationChannels() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (mContext != null) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CONST_CHANNEL_ID, CONST_CHANNEL_NAME, importance);
            channel.setDescription(CONST_CHANNEL_NAME);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            mNotificationManager = mContext.getSystemService(NotificationManager.class);
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(channel);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                        "SXM_NCM : createNotificationChannels: NotificationManager is null");
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "createNotificationChannels");
        }
    }

    /**
     * @brief Method to create and show notification in Notification center.
     * @param icon : Notification icon.
     * @param notificationId  : Unique id for notification.
     * @param title : Notification main title.
     * @param subTitle : Notification sub title.
     * @param userMessageInfo : Object of UserMessageInfo class.
     */
    private void showNotification(int icon, int notificationId,
                                  String title, String subTitle, UserMessageInfo userMessageInfo) {
        Bundle bundle = new Bundle();
        bundle.putParcelable(SiriusXmConstants.BUNDLE_NOTIFICATION_DETAILS, userMessageInfo);

        // Pending intent for notification content.
        Intent notificationIntent = new Intent(mContext, NotificationClickReceiver.class);
        notificationIntent.setAction(SiriusXmConstants.ACTION_NOTIFICATION_CLICK);
        notificationIntent.putExtra(SiriusXmConstants.BUNDLE_NOTIFICATION_EXTRA, bundle);
        PendingIntent contentPendingIntent = PendingIntent.getBroadcast(mContext,
                notificationId, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Pending intent for delete notification manually.
        Intent deleteNotificationIntent = new Intent(mContext, NotificationClickReceiver.class);
        deleteNotificationIntent.setAction(SiriusXmConstants.ACTION_NOTIFICATION_DELETE);
        deleteNotificationIntent.putExtra(SiriusXmConstants.BUNDLE_NOTIFICATION_EXTRA, bundle);
        PendingIntent deletePendingIntent = PendingIntent.getBroadcast(mContext,
                notificationId, deleteNotificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(mContext, CONST_CHANNEL_ID)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(subTitle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setChannelId(CONST_CHANNEL_ID)
                .setContentIntent(contentPendingIntent)
                .setDeleteIntent(deletePendingIntent);
        mNotificationManager.notify(notificationId, builder.build());
    }

    /**
     * @brief Method used to clear all notifications in the notification center.
     */
    private void clearAllNotifications() {
        ServiceInterfaceManager.getInstance().getSiriusHmiData().removeAllNotification();
        if (mNotificationManager != null) {
            mNotificationManager.cancelAll();
        }
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "SXM_NCM : NotificationClickReceiver registerReceiver");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                "NotificationClickReceiver registerReceiver");
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SiriusXmConstants.ACTION_NOTIFICATION_CLICK);
        intentFilter.addAction(SiriusXmConstants.ACTION_NOTIFICATION_DELETE);
        if (mContext != null) {
            mContext.registerReceiver(mNotificationClickReceiver, intentFilter);
        }
    }

    /**
     * @brief Method to print all notification id and guid in HmiData.
     * @param isFrom : Name of method which is called.
     */
    private void printAllNotificationList(String isFrom) {
        String notificationCalledFrom = isFrom;
        Map<String, Integer> notificationIdList = ServiceInterfaceManager.getInstance()
                .getSiriusHmiData().getAllNotificationIdList();
        ConcurrentHashMap<String, Integer> notificationIdMap = new ConcurrentHashMap<>(notificationIdList);
        if (notificationIdMap != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    "printAllNotificationList : from: " + notificationCalledFrom + " List size:"
                            + notificationIdMap.size());
            Set<Map.Entry<String, Integer>> notificationEntrySet = notificationIdMap.entrySet();
            for (Map.Entry entry : notificationEntrySet) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "SXM_NCM : notificationId FullList " + notificationCalledFrom + " guid: "
                                + entry.getKey() + " notificationID: " + entry.getValue());
            }
        }
    }

    /**
     * @brief NotificationClickReceiver broadcast receiver used to handle event from notification center.
     */
    public static class NotificationClickReceiver extends BroadcastReceiver {

        /**
         * LogUtility Instance
         */
        private LogUtility mLogUtility;

        /**
         * @brief Method to receive broadcast receiver.
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            String logMessage = "SXM_NCM : NotificationClickReceiver onReceive: ";
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    logMessage + intent.getAction());
            mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                    logMessage + intent.getAction());
            if (intent.getAction() != null) {
                String action = intent.getAction();
                UserMessageInfo userMessageInfo;
                if (SiriusXmConstants.ACTION_NOTIFICATION_CLICK.equals(action)) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            logMessage + "ACTION_NOTIFICATION_CLICK");
                    if (intent.hasExtra(SiriusXmConstants.BUNDLE_NOTIFICATION_EXTRA)) {
                        Bundle bundle = intent.getBundleExtra(SiriusXmConstants.BUNDLE_NOTIFICATION_EXTRA);
                        userMessageInfo = bundle.getParcelable(SiriusXmConstants.BUNDLE_NOTIFICATION_DETAILS);
                        showNotificationPopup(context.getApplicationContext(), userMessageInfo,
                                mLogUtility);
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                logMessage + "ACTION_NOTIFICATION_CLICK no Extras");
                    }
                } else if (SiriusXmConstants.ACTION_NOTIFICATION_DELETE.equals(action)) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            logMessage + "ACTION_NOTIFICATION_DELETE");
                    if (intent.hasExtra(SiriusXmConstants.BUNDLE_NOTIFICATION_EXTRA)) {
                        Bundle bundle = intent.getBundleExtra(SiriusXmConstants.BUNDLE_NOTIFICATION_EXTRA);
                        userMessageInfo = bundle.getParcelable(SiriusXmConstants.BUNDLE_NOTIFICATION_DETAILS);
                        onDeleteNotification(context, userMessageInfo, mLogUtility);
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                logMessage + "ACTION_NOTIFICATION_DELETE no Extras");
                    }
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                            logMessage + "unHandled action");
                }
            }
        }

        /**
         * @brief Method to delete notification from Emma and HmiData.
         * @param context : The Context in which the receiver is running.
         * @param userMessageInfo : Object of UserMessageInfo class.
         * @param logUtility : Object of LogUtility.
         */
        private void onDeleteNotification(Context context, UserMessageInfo userMessageInfo,
                                          LogUtility logUtility) {
            if (userMessageInfo != null) {
                SiriusxmPopupPresenterImpl.getInstance(context)
                        .removeInboxMessage(userMessageInfo.getGuid());
                List<String> removeList = new ArrayList<>();
                removeList.add(userMessageInfo.getGuid());
                NotificationCenterManager.getInstance(context).removeNotifications(removeList);

            } else {


                logUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                        "onDeleteNotification : userMessageInfo is null");
            }
        }

        /**
         * @brief Method to show Notification popup.
         * @param context : The Context in which the receiver is running.
         * @param userMessageInfo : Object of UserMessageInfo class.
         * @param logUtility : Object of LogUtility.
         */
        private void showNotificationPopup(Context context, UserMessageInfo userMessageInfo,
                                           LogUtility logUtility) {
            String logMessage = "SXM_NCM : showNotificationPopup: ";
            if (userMessageInfo != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        logMessage + "UserMessageInfo: " + userMessageInfo.toString());
                logUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER, logMessage
                        + " Title:" + userMessageInfo.getTitleText()
                        + " Body:" + userMessageInfo.getBodyText()
                        + " Sub:" + userMessageInfo.getSubText()
                        + " OutOfApp:" + userMessageInfo.getOutOfAppText()
                        + " QId:" + userMessageInfo.getQueueId()
                );
                ServiceInterfaceManager serviceInterfaceManager = ServiceInterfaceManager.getInstance();
                // Programmatically removing notification from notification center.
                NotificationCenterManager.getInstance(context.getApplicationContext())
                        .removeNotifications(Collections.singletonList(userMessageInfo.getGuid()));

                int appStatus = serviceInterfaceManager
                        .getMediaHmiData().getAppActiveStatus();
                int applicationType = serviceInterfaceManager
                        .getMediaHmiData().getApplicationType();
                TraceLog.log(Log.INFO, MediaConstants.TAG, logMessage + " appStatus: "
                        + appStatus + " applicationType: " + applicationType);
                if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
                    SiriusxmToastNotification siriusxmToastNotification =
                            new SiriusxmToastNotification(context);
                    siriusxmToastNotification.setIsFromNotificationCenter(true);
                    siriusxmToastNotification.showPopup(userMessageInfo);
                }
            } else {

                logUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_CENTER_MANAGER,
                        logMessage + "UserMessageInfo is null");
            }
        }
    }
}
