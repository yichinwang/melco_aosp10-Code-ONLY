/**
 * @file        NotificationCenterManager.java
 * @brief       This class handles the Notification management
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.app.phone.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDataStatusObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDndStatusObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


/**
 * @brief Class for managing Notification .
 */
public class NotificationCenterManager implements INotificationCenterManager, IDndStatusObserver,
        IDeviceDataStatusObserver, IRootUpdater {

    /**
     * NotificationManager object to show and handle notifications
     */
    private static INotificationCenterManager sNotificationCenterManager = null;

    /**
     * Represents the Notification manager constants.
     */
    private static final String CONST_CHANNEL_NAME_MISSED_CALLS = "Missed Calls";
    private static final String CONST_CHANNEL_DESCRIPTION = "Channel Description";
    private static final String CONST_MISSED_CALL = "missed_call_channel";

    /**
     * NotificationManager object to show and handle notifications
     */
    private NotificationManager mNotificationManager;

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * ID for default notification channel
     */
    private String mNotificationChannelId;

    /**
     *  Variable to store Notifications.
     */
    private CopyOnWriteArrayList<Notifications> mNotificationsArrayList = new CopyOnWriteArrayList<>();

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel = null;

    /**
     * variable to keep global dnd status.
     */
    private boolean mGlobalDndStatus = false;

    /**
     * variable to keep system missed call notification variable.
     */
    private Boolean mSystemMissedCallNotification = null;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface = null;

    /**
     * list to keep the device id of devices on the dnd mode.
     */
    private List<String> mDeviceListOnDndMode = new ArrayList<>();


    /**
     * list to keep the count of missed call when dnd is on.
     */
    private HashMap<String, Integer> mMissedCallCountOnDndMode = new HashMap<>();

    /**
     * @brief Constructor of NotificationCenterManager.
     * @param context : instance of Context
     */
    private NotificationCenterManager(Context context) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mNotificationChannelId = CONST_MISSED_CALL;
        mContext = context;
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        createNotificationChannel(CONST_CHANNEL_NAME_MISSED_CALLS, CONST_CHANNEL_DESCRIPTION, mContext);
        registerObserver();
        if (mContext instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_NCM_VALID_CONTEXT);
            ((BaseActivity) mContext).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_NCM_INVALID_CONTEXT);
        }
    }

    /**
     * @brief Method used to register observer.
     */
    private void registerObserver() {
        TraceLog.entryLog();
        if (mPhoneCallbackManagerModel != null) {
            mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                    this);
            mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS,
                    this);
            mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_MISSED_CALL_MESSAGE_STATUS,
                    this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of NotificationCenterManager.
     * @param context : context
     * @return NotificationCenterManager : Instance of NotificationCenterManager.
     */
    public static synchronized INotificationCenterManager getInstance(Context context) {
        TraceLog.entryLog();
        if (context != null && sNotificationCenterManager == null) {
            sNotificationCenterManager = new NotificationCenterManager(context);
        }
        TraceLog.exitLog();
        return sNotificationCenterManager;
    }

    /**
     * @brief Method to cancel an existing notification
     * @param notificationId : Unique notification id
     * @param deviceId : represents the device id.
     */
    @Override
    public void cancelNotification(int notificationId, String deviceId) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFICATION_CANCEL_NOTIFICATION_DEVICE_ID, deviceId);
        if (mNotificationManager != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NOTIFICATION ID - "
                    + notificationId);
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFICATION_CANCEL_ID, notificationId);
            removeDeviceFromNotificationList(deviceId);
        } else {
            mLoggerInstance.info(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGER_CANCEL_NOTIFICATION_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to process Notification intent.
     * @param intent : Intent through receiver
     * @param context : Represents the context.
     */
    @Override
    public void processNotificationIntent(Intent intent, Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (intent != null) {
            Bundle bundle = intent.getBundleExtra(PhoneConstants.CONST_MISSED_CALL_NOTIFICATION_EXTRA);
            if (bundle != null) {
                String deviceId = bundle.getString(PhoneConstants.MissedCallNotification.KEY_DEVICE_ID);
                String displayName = bundle.getString(PhoneConstants.MissedCallNotification.KEY_DISPLAY_NAME);
                if (deviceId != null && displayName != null) {
                    notifyMissedCallNotification(deviceId, displayName, mContext);
                    checkMissedCallOnDndMode(deviceId);
                } else {
                    mLoggerInstance.warn(PhoneHmiLogIds
                            .NOTIFI_CENTRE_MANAGER_PROCESS_NOTIFICATION_INTENT_DISPLAY_NAME_NULL);
                }
            } else {
                mLoggerInstance.warn(PhoneHmiLogIds
                        .NOTIFI_CENTRE_MANAGER_PROCESS_NOTIFICATION_INTENT_BUNDLE_IS_NULL);
            }
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds
                    .NOTIFI_CENTRE_MANAGER_PROCESS_NOTIFICATION_INTENT_INTENT_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether missed call is received on dnd mode.
     * @param deviceId : represents the device id.
     */
    private void checkMissedCallOnDndMode(String deviceId) {
        if (deviceId != null) {
            mLoggerInstance.info(PhoneHmiLogIds
                    .NOTIFI_CENTRE_MANAGER_CHECK_MISSED_CALL_ON_DND_MODE_DEVICE_ID, deviceId);
            if (mGlobalDndStatus || mDeviceListOnDndMode.contains(deviceId)) {
                int count = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ONE;
                if (mMissedCallCountOnDndMode.containsKey(deviceId)) {
                    count = mMissedCallCountOnDndMode.get(deviceId);
                    ++count;
                    mMissedCallCountOnDndMode.put(deviceId, count);
                } else {
                    mMissedCallCountOnDndMode.put(deviceId, count);
                }
                notifyMissedCallCounterChanged(count, deviceId);
            } else {
                //do nothing.
            }
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds
                    .NOTIFI_CENTRE_MANAGER_CHECK_MISSED_CALL_ON_DND_MODE_DEVICE_ID_IS_NULL);
        }
    }

    /**
     * @brief Method to notify missed call count on dnd mode.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    private void notifyMissedCallCounterChanged(int count, String deviceId) {
        if (mPhoneCallbackManagerModel != null) {
            mLoggerInstance.info(PhoneHmiLogIds
                    .PHONE_HMI_NOTIFY_MANGR_NOTIFY_MISSED_COUNT_CHANGED, count);
            mLoggerInstance.info(PhoneHmiLogIds
                    .PHONE_HMI_NOTIFY_MANGR_NOTIFY_MISSED_CALL_ON_DND_DEVICE_ID, deviceId);
            mPhoneCallbackManagerModel.notifyMissedCallCounterChanged(count, deviceId);
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds
                    .NOTIFI_CENTRE_MANAGER_NOTIFY_MISSED_CALL_COUNTER_CHANGED_CALLBACK_MODEL_NULL);
        }
    }

    /**
     * @brief Method to remove notifications in corresponding device id.
     * @param deviceId : represents the device id.
     */
    private void removeDeviceFromNotificationList(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null && !deviceId.isEmpty() && mNotificationsArrayList != null
                && !mNotificationsArrayList.isEmpty()) {
            for (Notifications notifications : mNotificationsArrayList) {
                if (notifications != null && notifications.getDeviceId() != null) {
                    if (notifications.getDeviceId().equals(deviceId)) {
                        if (mNotificationManager != null) {
                            int notificationId = notifications.getNotificationId();
                            TraceLog.log(PhoneHmiConstants.TAG, "missCallCancelNotification "
                                    + notificationId);
                            mLoggerInstance.info(PhoneHmiLogIds
                                    .PHONE_HMI_NOTIFICATION_MANAGER_CANCEL_MISSED_NOTIFN_DEVICE_ID, deviceId);
                            mLoggerInstance.info(PhoneHmiLogIds.CANCEL_MISSED_CALL_NOTIFICATION_ID,
                                    notificationId);
                            mNotificationManager.cancel(notificationId);
                        }
                        mNotificationsArrayList.remove(notifications);
                    }
                } else {
                    mLoggerInstance.warn(PhoneHmiLogIds
                            .NOTIFI_CENTRE_MANAGER_REMOVE_DEVICE_FROM_NOTIFICATION_LIST_GET_DEVICE_ID_IS_NULL);
                }
            }
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds
                    .NOTIFI_CENTRE_MANAGER_REMOVE_DEVICE_FROM_NOTIFICATION_LIST_DEVICE_ID_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get missed call count for a given device id.
     * @param deviceId : represents the  device id.
     * @return : returns missed call count.
     */
    @Override
    public int getMissedCallCount(String deviceId) {
        int missedCallCount = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO;
        if (mDeviceListOnDndMode.contains(deviceId)
                && mMissedCallCountOnDndMode.containsKey(deviceId)) {
            missedCallCount = mMissedCallCountOnDndMode.get(deviceId);
        }
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFY_MANGR_GET_MISSED_CALL_ON_MODE, missedCallCount);
        return missedCallCount;
    }

    /**
     * @brief Create notification channel for API 26+
     * @param channelName : Notification channel name
     * @param context : Represent context
     * @param channelDescription : Notification channel description
     */
    private void createNotificationChannel(String channelName, String channelDescription, Context context) {
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFY_MANGR_CREATE_NOTIFICATION_CHANNEL_ENTRY);
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (context != null) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(mNotificationChannelId, channelName, importance);
            channel.setDescription(channelDescription);
            channel.setShowBadge(true);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            mNotificationManager = context.getSystemService(NotificationManager.class);
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(channel);
            }
        } else {
            TraceLog.log(PhoneHmiConstants.TAG, "mContext is null");
            mLoggerInstance.warn(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGER_CREATE_NOTIFICATION_CHANNEL_MCONTEXT_IS_NULL);
        }
    }

    /**
     * @brief Method to show a basic default notification
     * @param icon : Notification icon
     * @param title : Notification title to be shown
     * @param subTitle : Notification subtitle
     * @param pendingIntent : Action to be performed on Notification click
     * @param context : Represents context
     */
    private void showNotification(int icon, int notificationId,
                                  String title, String subTitle, PendingIntent pendingIntent, Context context) {

        TraceLog.entryLog();
        if (title != null) {
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIF_CENTER_MANAGER_SHOW_NOTIF_TITLE,
                    title,
                    "NotificationCenterManager showNotification title : " + title);
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGER_SHOW_NOTIFICATION_TITLE_IS_NULL);
        }


        if (pendingIntent != null) {
            /*Create a notification builder with given data.
            Removed FLAG_AUTO_CANCEL from notification builder based on the confirmation by
            SystemHMI in CACDF-150597*/
            NotificationCompat.Builder builder = new
                    NotificationCompat.Builder(context, mNotificationChannelId)
                    .setSmallIcon(icon)
                    .setContentTitle(title)
                    .setContentText(subTitle)
                    .setDeleteIntent(createOnDismissedIntent(context, notificationId))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setVisibility(NotificationCompat.VISIBILITY_PRIVATE);
            builder.setContentIntent(pendingIntent);
            mNotificationManager.notify(notificationId,
                    builder.build());
        } else {
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIF_CENTER_MANAGER_PENDING_INTENT_NULL,
                    "pendingIntent null");
        }
        TraceLog.log(PhoneHmiConstants.TAG, "notifying notification id - "
                + notificationId);

        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIF_CENTER_MANAGER_SHOW_NOTIF_NOTIF_ID,
                notificationId,
                "NotificationCenterManager showNotification notifying notification id : "
                        + notificationId);

    }

    /**
     * @brief Method to invoke missed call notification
     * @param deviceId : represents the device id in which missed call is triggered.
     * @param displayName : represents phone number from  which miss call is triggered.
     * @param context : Represents context
     */
    private void notifyMissedCallNotification(String deviceId,
                                              String displayName, Context context) {
        TraceLog.entryLog();
        TraceLog.log(PhoneHmiConstants.TAG, "missCall - callerNumber"
                + displayName);
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFICATION_FROM_NUMBER, displayName);
        int notificationId = PhoneHmiConstants.CONST_MISSED_CALLS_NOTIFICATION_ID;
        int missedCallsCount = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO;
        //fix for CACDF-32263 : missed call notification is shown only if system settings is
        // enabled.
        if (deviceId != null && mNotificationsArrayList != null
                && getSystemMissedCallNotification()) {
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFICATION_FROM_NUMBER_DEVICE_ID, deviceId);
            //Check whether a notification added in the notification list with this device id.
            boolean isDeviceAdded = false;
            for (Notifications notifications : mNotificationsArrayList) {
                String notificationDeviceId = notifications.getDeviceId();
                if (notificationDeviceId != null && notificationDeviceId.equals(deviceId)) {
                    notificationId = notifications.getNotificationId();
                    missedCallsCount = notifications.getMissedCallCount();
                    ++missedCallsCount;
                    notifications.setMissedCallCount(missedCallsCount);
                    isDeviceAdded = true;
                    break;
                }
            }
            if (!isDeviceAdded) {
                Notifications newNotifications = new Notifications();
                notificationId = (int) SystemClock.uptimeMillis();
                newNotifications.setDeviceId(deviceId);
                newNotifications.setMissedCallCount(PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ONE);
                newNotifications.setNotificationId(notificationId);
                newNotifications.setDisplayName(displayName);
                mNotificationsArrayList.add(newNotifications);
            }
            String displayText = getDisplayText(displayName, missedCallsCount, context);
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_MISSED_CALL_NOTIFICATION_DETAILS,
                    "notifi_Id :" + notificationId + " Misd_Count :" + missedCallsCount + " Text :" + displayText);
            displayNotification(notificationId, deviceId, displayText, context);
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds
                    .NOTIFI_CENTRE_MANAGERN_NOTIFY_MISSED_CALL_NOTIFICATION_DEVICE_ID_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get display text in missed call notification
     * @param displayName : represents the display name.
     * @param missedCallsCount : represents the missed call count.
     * @param context : represents the context.
     * @return String : returns the data as string.
     */
    private String getDisplayText(String displayName, int missedCallsCount, Context context) {
        String displayData;
        mLoggerInstance.info(PhoneHmiLogIds
                .NOTIFICATION_CENTRE_MANAGER_GET_DISPLAY_TEXT_DISPLAY_NAME, displayName);
        if (missedCallsCount == PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO) {
            displayData = displayName;
            if (displayData == null || displayData.isEmpty()) {
                displayData = PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.RecentListScreen.PRIVATE_NUMBER);
            }
        } else {
            displayData = String.format(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.NOTIFICATION_CONST_MISSED_CALLS), String.valueOf(missedCallsCount));
        }
        mLoggerInstance.info(PhoneHmiLogIds
                .NOTIFICATION_CENTRE_MANAGER_GET_DISPLAY_TEXT_DISPLAY_DATA, displayData);
        return displayData;
    }

    /**
     * @brief Method to push notification to notification center.
     * @param notificationId : represents the notification id
     * @param deviceId : represents the device id
     * @param displayName : represents the display name.
     * @param context : Represent context
     */
    private void displayNotification(int notificationId, String deviceId, String displayName, Context context) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneHmiLogIds
                        .NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_NOTIFICATION_ID,
                notificationId);
        mLoggerInstance.info(PhoneHmiLogIds
                        .NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_DEVICE_ID,
                deviceId);
        mLoggerInstance.info(PhoneHmiLogIds
                        .NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_DISPLAY_NAME,
                displayName);
        if (mNotificationManager != null) {
            //CACDF-153351 Missed Call Notification icon and contents are not displaying as per zeplin
            int resourceId = context.getResources()
                    .getIdentifier(PhoneDrawableConstants.Call.IC_CALL_MISSED_RED_56, PhoneUtilities.DEFAULT_DRAWABLE,
                            PhoneUtilities.STRING_HMI_COMMON_RESOURCE);
            showNotification(resourceId, notificationId, displayName, PhoneHmiConstants.CONST_NOTIFICATION_SUB_STRING,
                    createPendingIntent(notificationId, deviceId, context), context);
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  : Method to create pending intent for notifying miss call alert
     * @param notificationId : id of the notification
     * @param deviceId : represents the device id.
     * @param context : Represent context
     * @return PendingIntent : instance of PendingIntent will be returned.
     */
    private PendingIntent createPendingIntent(int notificationId, String deviceId, Context context) {
        Intent notificationIntent = context.getPackageManager()
                .getLaunchIntentForPackage(
                        PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        //Fix for CACDF-72515
        int tabPosition;
        //For 8.4/10.1,we have to set recent position specific to it
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
            tabPosition = PhoneHmiConstants.TAB_ID_RECENTS;
        } else {
            tabPosition = PhoneHmiConstants.TAB_ID_RECENTS_EPF;
        }
        if (notificationIntent != null) {
            notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION, tabPosition);
            bundle.putInt(PhoneHmiConstants.BUNDLE_NOTIFICATION_ID, notificationId);
            bundle.putString(PhoneConstants.MissedCallNotification.KEY_DEVICE_ID, deviceId);
            notificationIntent.putExtra(PhoneHmiConstants.CONST_NOTIFICATION_EXTRA, bundle);
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGER_CREATE_PENDING_INTENT_IS_NULL);
        }
        int requestId = (int) System.currentTimeMillis();           //unique request id
        mLoggerInstance.info(PhoneHmiLogIds
                .NOTIFICATION_CENTRE_MANAGER_CREATE_PENDING_INTENT, requestId);
        return PendingIntent.getActivity(context, requestId,
                notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessDeviceManager() {
        //Do nothing
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        String deviceId = deviceData.getDeviceId();
        if (deviceId != null) {
            boolean dndStatus = deviceData.getDndStatus();
            mLoggerInstance.info(PhoneHmiLogIds
                    .NOTIFICATION_CENTRE_MANAGER_ON_DEVICE_DATA_STATUS_CHANGED, deviceId);
            mLoggerInstance.info(PhoneHmiLogIds.NCM_DND_STATUS_CHANGED, dndStatus);
            if (mPhoneCallbackManagerModel != null) {
                if (dndStatus) {
                    if (!mDeviceListOnDndMode.contains(deviceId)) {
                        //notify only once, previous status is false and turned ON
                        mPhoneCallbackManagerModel.notifyDndStatusChanged(true, deviceId);
                        mDeviceListOnDndMode.add(deviceId);
                    }
                } else {
                    if (mDeviceListOnDndMode.contains(deviceId)) {
                        //notify only once, previous status is true and turned OFF
                        mPhoneCallbackManagerModel.notifyDndStatusChanged(false, deviceId);
                        mDeviceListOnDndMode.remove(deviceId);
                        if (mMissedCallCountOnDndMode.containsKey(deviceId)) {
                            mMissedCallCountOnDndMode.remove(deviceId);
                        }
                    }
                }
            }
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGER_ON_DEVICE_STATUS_CHANGED_DEVICE_ID_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // Need to implement
    }

    /**
     * @brief This method is used for handling the supported profile list change event
     *        from service.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        mLoggerInstance.info(PhoneHmiLogIds
                .NOTIFICATION_CENTRE_MANAGER_ON_HFP_CONNECTION_STATUS_CHAGED, hfpStatus);
        mLoggerInstance.info(PhoneHmiLogIds
                .NCM_ON_HFP_CONNECTION_STATUS_CHANGED_DEVICE, deviceId);
        if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
            if (mDeviceListOnDndMode.contains(deviceId)) {
                mDeviceListOnDndMode.remove(deviceId);
                if (mMissedCallCountOnDndMode.containsKey(deviceId)) {
                    mMissedCallCountOnDndMode.remove(deviceId);
                }
            }
            removeDeviceFromNotificationList(deviceId);
        }
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(@NonNull String deviceId, @NonNull int pbapStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus) {
        // Do nothing.

    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : AVRCP status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus) {
        // Do nothing.
    }


    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType) {
        // Do nothing.
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        if (deviceId != null) {
            mLoggerInstance.info(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGERON_DEVICE_DELETION_DEVICE_ID, deviceId);
            if (mDeviceListOnDndMode != null && mDeviceListOnDndMode.contains(deviceId)) {
                mDeviceListOnDndMode.remove(deviceId);
                if (mMissedCallCountOnDndMode != null
                        && mMissedCallCountOnDndMode.containsKey(deviceId)) {
                    mMissedCallCountOnDndMode.remove(deviceId);
                }
            }
            removeDeviceFromNotificationList(deviceId);
        } else {
            mLoggerInstance.warn(PhoneHmiLogIds.NOTIFI_CENTRE_MANAGERON_DEVICE_DELETION_DEVICE_ID_IS_NULL);
        }
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        // Do nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        //Do nothing.
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_NOTICATIONCENTERMANAGER_ONGLOBALDNDSTATUS_CHANGED,
                "onGlobalDndStatusChange status : " + status,
                "onGlobalDndStatusChange status : " + status);
        mGlobalDndStatus = status;
        for (String deviceId : mDeviceListOnDndMode) {
            if (mPhoneCallbackManagerModel != null) {
                mPhoneCallbackManagerModel.notifyDndStatusChanged(status, deviceId);
            }
        }
        if (!status) {
            mMissedCallCountOnDndMode.clear();
            mDeviceListOnDndMode.clear();
        }
    }

    /**
     * @brief This method is used to notify the missed call notification status.
     * @param value : represents the status of missed call notification
     */
    @Override
    public void notifyMissedCallsMessageStatus(boolean value) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NCM notifyMissedCallsMessageStatus" + value);
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFICATION_MANAGER_NOTIFY_MISSED_CALL, value);
        mSystemMissedCallNotification = value;
    }

    /**
     * @brief This method is used to return system missed call settings
     * @return Boolean : returns true, if enabled
     */
    private boolean getSystemMissedCallNotification() {
        TraceLog.entryLog();
        boolean systemMissedCall = false;
        if (mSystemMissedCallNotification == null) {
            // CACDF-63174 : fetch the missed call message value from vehicle settings.
            if (mPhoneServiceInterface != null) {
                mSystemMissedCallNotification = mPhoneServiceInterface
                        .getSystemSettingsValue(PhoneConstants.SystemSettings.NOTIFICATION_MISSED_CALLS_MESSAGE);
                systemMissedCall = mSystemMissedCallNotification;
            } else {
                mLoggerInstance.warn(PhoneHmiLogIds.NCM_GET_MISSED_CALL_PS_NULL);
            }
        } else {
            systemMissedCall = mSystemMissedCallNotification;
        }
        mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NOTIFICATION_MANGER_MISSED_CALL_SETTINGS,
                systemMissedCall);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NCM mSystemMissedCallNotification"
                + systemMissedCall);
        TraceLog.exitLog();
        return systemMissedCall;
    }

    /**
     * @brief Method to handle configuration change
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneHmiLogIds.NCM_ON_ROOT_VIEW_UPDATE_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NCM onRootViewUpdate");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create pending intent for notifying,
     *        when the notification is explicitly dismissed by the user
     * @param notificationId : id of the notification
     * @param context : Represent context
     * @return PendingIntent : instance of PendingIntent will be returned.
     */
    private PendingIntent createOnDismissedIntent(Context context, int notificationId) {
        TraceLog.entryLog();
        Intent intent = new Intent(context, NotificationDismissedReceiver.class);
        intent.putExtra(PhoneHmiConstants.KEY_DELETE_NOTIFICATION_ID, notificationId);
        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(context.getApplicationContext(),
                        notificationId, intent, 0);
        TraceLog.exitLog();
        return pendingIntent;
    }

    /**
     * @brief Method to remove notification item,
     *        with given notification id from list.
     * @param notificationId : represents the  notification id.
     */
    public void deleteNotification(int notificationId) {
        TraceLog.entryLog();
        if (mNotificationsArrayList != null) {
            TraceLog.log(PhoneHmiConstants.TAG, "mNotificationsArrayList size "
                    + mNotificationsArrayList.size());
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NCM_DELETE_NOTIFICATION_NOTIFICATION_ID,
                    "notifi_Id :" + notificationId);
            for (Notifications notifications : mNotificationsArrayList) {
                if (notifications.getNotificationId() == notificationId) {
                    TraceLog.log(PhoneHmiConstants.TAG,
                            "Miscall Delete Notification " + notificationId);
                    mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NCM_DELETE_NOTIFICATION_DELETED_NOTIFICATION,
                            "notifi_Id :" + notificationId);
                    mNotificationsArrayList.remove(notifications);
                }
            }
            TraceLog.log(PhoneHmiConstants.TAG, "mNotificationsArrayList size "
                    + mNotificationsArrayList.size());
        } else {
            mLoggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NCM_DELETE_NOTIFICATION_NOTIFICATION_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for notifying,
     *        when the notification is explicitly dismissed by the user
     */
    public static class NotificationDismissedReceiver extends BroadcastReceiver {
        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            LogUtility loggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
            if (intent.getExtras() != null) {
                int notificationId = intent.getExtras().getInt(PhoneHmiConstants.KEY_DELETE_NOTIFICATION_ID);
                TraceLog.log(PhoneHmiConstants.TAG, "dismissing notification id - "
                        + notificationId);
                loggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NCM_NDR_ON_RECEIVE_NOTIFICATION_ID,
                        "notifi_Id :" + notificationId);
                NotificationCenterManager.getInstance(context).deleteNotification(notificationId);
            } else {
                loggerInstance.info(PhoneHmiLogIds.PHONE_HMI_NCM_NDR_ON_RECEIVE_EXTRAS_NULL);
                TraceLog.log(PhoneHmiConstants.TAG, "NotificationDismissedReceiver intent.getExtras() NULL");
            }
            TraceLog.exitLog();
        }
    }
}
