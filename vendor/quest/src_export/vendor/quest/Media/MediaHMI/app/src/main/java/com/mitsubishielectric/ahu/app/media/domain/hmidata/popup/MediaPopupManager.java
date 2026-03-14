/**
 * @file        MediaPopupManager.java
 * @brief       Media Popup manager is common interface for all media popup display tasks
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal.S
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.TAG;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.UNKNOWN_METADATA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.MediaMenuBarSupportManager;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Media Popup manager is common interface for all media popup display tasks
 */
public class MediaPopupManager {

    /**
     * Constant for popup receipt number
     */
    public static final String EXTRA_POPUP_ID_KEY = "EXTRA_POPUP_ID_KEY";

    /**
     * Constant for source popup source type key
     */
    public static final String EXTRA_SRC_TYPE_KEY = "EXTRA_SRC_TYPE_KEY";

    /**
     * Constant for volume maximum value
     */
    public static final int VOLUME_MAX = 38;

    /**
     * Constant for volume popup priority
     */
    public static final int VOLUME_POPUP_PRIORITY = 3;

    /**
     * Constant for popup request code
     */
    public static final int REQUEST_CODE = 1;

    /**
     * Constant for popup request code
     */
    public static final int INFO_POPUP_EPF_X = 146;

    /**
     * Constant for popup request code
     */
    public static final int INFO_POPUP_EPF_Y = 154;

    /**
     * Constant for popup request code
     */
    public static final int INFO_POPUP_TPO_Y = 238;

    /**
     * Constant for source popup position x 8.4
     */
    private static final int POSITION_X_EPF = 0;

    /**
     * Constant for source popup position y 8.4
     */
    private static final int POSITION_Y_EPF = 562;

    /**
     * Constant for source popup position x 10.1
     */
    private static final int POSITION_X_TPO = 0;

    /**
     * Constant for source popup position y 10.1
     */
    private static final int POSITION_Y_TPO = 880;

    /**
     * Member variable for keeping the instance of MediaAudioManager
     */
    private static MediaPopupManager sInstance;

    /**
     * Variable for keeping pop up manager instance
     */
    private PopupManager mPopupManager;

    /**
     * String to store the application context
     */
    private Context mContext;

    /**
     * Array list to store drawable image.
     */
    private ArrayList<Integer> mImageDrawableArray = null;

    /**
     * Array list to store source name.
     */
    private ArrayList<Integer> mSourceNameArray = null;

    /**
     * Hash map variable to store popup id and callback listener objects
     * Key : Popup id
     * Value : Receipt number
     */
    private HashMap<Integer, Integer> mPopupIdReceiptNoMap = new HashMap<>();

    /**
     * Hash map variable to store popup id and callback listener objects
     * Key : Receipt number
     * Value : Popup data
     */
    private HashMap<Integer, MediaPopupData> mPopupCallbackList = new HashMap<>();

    /**
     * Member variable to keep the broadcast receiver class object
     */
    private MediaPopupBroadcastReceiver mMediaPopupBroadcastReceiver;

    /**
     * Member variable to store source List
     */
    private int[] mSourceTypeList;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     *@brief Variable to store popup service binder runnable.
     */
    private final Runnable mCheckPopupServiceBinderAction = () -> {
        IBinder popupServiceBinder = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
        setPopupServiceBinder(popupServiceBinder, mContext);
    };

    /**
     * @brief   Implementation for PopupServiceEventListener1
     *          PopupServiceEventListener1 listens for external popup notification
     */
    private ExtPopupNotificationListener mPopupServiceEventListener =
            new ExtPopupNotificationListener() {

        /**
         * @brief Method to get popup list view
         * @param position : position
         * @param receiptNumber : receipt number
         * @param resourceId : resource Id
         * @return PopupListItemViewInfo : popup list view info
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(
                int position, int receiptNumber, int resourceId) {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief Method to notify seekbar progress change
         * @param progress : progress
         * @param receiptNumber : receipt number
         * @param resourceId : receipt id
         */
        @Override
        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify display state change.
         * @param displayStatus : display status
         * @param extInfo : exit info
         * @param receiptNumber : receipt number
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "displayStatus : " + displayStatus);
            TraceLog.log(Log.INFO, TAG, "extInfo : " + extInfo);
            TraceLog.log(Log.INFO, TAG, "onStateChanged receiptNumber : " + receiptNumber);
            int popupId = getPopupId(receiptNumber);
            TraceLog.log(Log.INFO, TAG, "popupId : " + popupId);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_POPUP_DTLS,
                    new Integer[]{displayStatus, extInfo, receiptNumber, popupId});
            if (popupId == INVALID_VALUE) {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_POPUP_NOT_FOUND);
            } else {
                if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                    if (extInfo == PopupConstants.DISPOSE_EXPIRED) {
                        MediaPopupData mediaPopupData = mPopupCallbackList.get(receiptNumber);
                        if (mediaPopupData != null) {
                            try {
                                if (popupId == mediaPopupData.mMediaPopupInfo.getPopupId()) {
                                    mediaPopupData.mMediaPopupCallback.onPopupTimeout(popupId);
                                }
                            } catch (IllegalArgumentException e) {
                                TraceLog.exceptionLog("onStateChanged : ", e);
                                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_POPUP_DATA_EXCEPTN,
                                        e.getMessage());
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MediaPopupManager onStateChanged mediaPopupData");
                        }
                    }
                    unregisterPopup(receiptNumber);
                    if (popupId == MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP) {
                        MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_UP);
                    }
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Default constructor
     */
    private MediaPopupManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPopupBroadcastReceiver = new MediaPopupBroadcastReceiver();
        mHandler = new Handler();
        registerReceiver();
    }

    /**
     * @brief Method to get static instance of MediaPopupManager.
     * @return MediaConfigManager : Instance of MediaPopupManager.
     */
    public static synchronized MediaPopupManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaPopupManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media popup Manager
     */
    public void init(Context context) {
        TraceLog.entryLog();
        VolumePopupManager.getInstance().init(context);
        mContext = context;
        mPopupManager = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show two button popup
     * @param mediaPopupInfo : media popup info
     * @param mediaPopupCallback : media popup callback
     */
    public void showTwoButtonPopup(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupCallback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showTwoButtonPopup mediaPopupInfo : " + mediaPopupInfo
                + "showTwoButtonPopup mediaPopupCallback : " + mediaPopupCallback);
        if (mediaPopupInfo != null && mediaPopupCallback != null
                && mPopupServiceEventListener != null && mPopupManager != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_TWO_BTN_POPUP_INFO, mediaPopupInfo.getPopupId());
            RemoteViews views = new RemoteViews(
                    mContext.getPackageName(), R.layout.two_button_popup);
            String[] buttonText = mediaPopupInfo.getButtonText();
            views.setTextViewText(R.id.text_view_message1, mediaPopupInfo.getPopupTitle());
            views.setTextViewText(R.id.text_view_message2, mediaPopupInfo.getPopupMessage());
            views.setTextViewText(R.id.button_one, buttonText[0]);
            views.setTextViewText(R.id.button_two, buttonText[1]);
            views.setInt(R.id.driver_line, "setBackgroundResource", MediaConstants.CONST_ZERO);
            int popupPriority = mediaPopupInfo.getPriority();
            if (popupPriority == DEFAULT_INT_VALUE_ZERO) {
                popupPriority = MediaConstants.MediaPriority.CATEGORY_3;
            }

            //Setting Close button event
            final Intent onClickCloseBtn = mPopupManager.createIntent();
            onClickCloseBtn.setClass(mContext, MediaPopupBroadcastReceiver.class);
            onClickCloseBtn.setAction(MediaConstants.MediaPopupAction.BUTTON_CLOSE);
            onClickCloseBtn.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
            final PendingIntent onClickPendingCloseBtn = PendingIntent.getBroadcast(mContext,
                    REQUEST_CODE, onClickCloseBtn, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingCloseBtn);

            //Setting button1 event
            final Intent onClickButton2 = mPopupManager.createIntent();
            onClickButton2.setClass(mContext, MediaPopupBroadcastReceiver.class);
            onClickButton2.setAction(MediaConstants.MediaPopupAction.BUTTON2_CLICK);
            onClickButton2.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
            final PendingIntent onClickPendingButton2 = PendingIntent.getBroadcast(mContext,
                    REQUEST_CODE, onClickButton2, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_two, onClickPendingButton2);

            //Setting button2 event
            final Intent onClickButton1 = mPopupManager.createIntent();
            onClickButton1.setClass(mContext, MediaPopupBroadcastReceiver.class);
            onClickButton1.setAction(MediaConstants.MediaPopupAction.BUTTON1_CLICK);
            onClickButton1.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
            final PendingIntent onClickPendingButton1 = PendingIntent.getBroadcast(mContext,
                    REQUEST_CODE, onClickButton1, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingButton1);

            int[] buttonIds = {R.id.image_view_icon_close, R.id.button_two, R.id.button_one};

            if (isPopupVisible(mediaPopupInfo.getPopupId())) {
                int receiptNumber = getPopupReceiptNumber(mediaPopupInfo.getPopupId());
                if (receiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
                    ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                    updateInfo.setOperationEnabled(true)
                            .setRestartTimer()
                            .setOperationEnabledParts(buttonIds);
                    try {
                        boolean result = mPopupManager.update(receiptNumber, updateInfo);
                        TraceLog.log(Log.INFO, TAG, "showTwoButtonPopup Popup updated... result : "
                                + result);
                    } catch (IllegalArgumentException | RemoteException e) {
                        TraceLog.exceptionLog("showTwoButtonPopup update: ", e);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_TWO_BTN_POPUP_INFO,
                                e.getMessage());
                    }
                }
            } else {
                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popupPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(mediaPopupInfo.getTimeout())
                        .setContent(views)
                        .setUserOperation(true)
                        .setOperationEnabled(true)
                        .setCanceledOnTouchOutside(true)
                        .setOperationEnabledParts(buttonIds);
                try {
                    List<Intent> intentList = new ArrayList<>();
                    intentList.add(onClickCloseBtn);
                    intentList.add(onClickButton1);
                    intentList.add(onClickButton2);
                    int receiptNumber = mPopupManager.show(reqInfo, mPopupServiceEventListener);
                    TraceLog.log(Log.INFO, TAG, "showTwoButtonPopup Popup shown...");
                    boolean value = mPopupManager.registerIntent(intentList, receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "showTwoButtonPopup before registering value... " + value
                            + " receiptNo " + receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "showTwoButtonPopup receiptNumber : " + receiptNumber);
                    registerPopup(receiptNumber, mediaPopupInfo, mediaPopupCallback);
                } catch (IllegalArgumentException | RemoteException e) {
                    TraceLog.exceptionLog("showTwoButtonPopup show: ", e);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_TWO_BUTTON_REG_EXCEPTN,
                            e.getMessage());
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_TWO_BUTTON_INVALD_INPUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show one button popup
     * @param mediaPopupInfo : media popup info
     * @param mediaPopupCallback : media popup callback
     */
    public void showOneButtonPopup(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupCallback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showOneButtonPopup mediaPopupInfo : "
                + mediaPopupInfo + "showOneButtonPopup mediaPopupCallback : " + mediaPopupCallback);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_POPUP_INFO, mediaPopupInfo.getPopupId());
        if (mediaPopupInfo != null && mediaPopupCallback != null
                && mPopupServiceEventListener != null && mPopupManager != null) {
            RemoteViews views;
            String[] buttonText = mediaPopupInfo.getButtonText();
            if ((mediaPopupInfo.getPopupId() == MediaConstants.MediaPopupId.A2DP_CONNECTION_ERROR)
                    || (mediaPopupInfo.getPopupId() == MediaConstants.MediaPopupId.DRIVER_DISTRACTION)
                    || (mediaPopupInfo.getPopupId() == MediaConstants.MediaPopupId.BROWSE_LOADING)
                    || (mediaPopupInfo.getPopupId() == MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE)) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
                views.setTextViewText(R.id.text_view_title, mediaPopupInfo.getPopupTitle());
                views.setTextViewText(R.id.text_view_message, mediaPopupInfo.getPopupMessage());
                views.setTextViewText(R.id.button_one, buttonText[0]);
                if ((MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext))
                        && ((mediaPopupInfo.getPopupTitle() == null) || mediaPopupInfo.getPopupTitle().isEmpty())) {
                    views.setInt(R.id.driver_line, "setBackgroundResource", MediaConstants.CONST_ZERO);
                }
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_2);
                views.setTextViewText(R.id.text_view_one, mediaPopupInfo.getPopupTitle());
                views.setTextViewText(R.id.text_view_two, mediaPopupInfo.getPopupMessage());
                views.setTextViewText(R.id.button_one, buttonText[0]);
                views.setViewVisibility(R.id.image_view_icon, View.GONE);
            }

            int popupPriority = mediaPopupInfo.getPriority();
            if (popupPriority == DEFAULT_INT_VALUE_ZERO) {
                popupPriority = MediaConstants.MediaPriority.CATEGORY_3;
            }

            //Setting Close button event
            final Intent onClickCloseBtn = mPopupManager.createIntent();
            if (mediaPopupInfo.getCloseableStatus()
                    == MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE) {
                views.setViewVisibility(R.id.image_view_icon_close, View.GONE);
            } else {
                onClickCloseBtn.setClass(mContext, MediaPopupBroadcastReceiver.class);
                onClickCloseBtn.setAction(MediaConstants.MediaPopupAction.BUTTON_CLOSE);
                onClickCloseBtn.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
                final PendingIntent onClickPendingCloseBtn = PendingIntent.getBroadcast(mContext,
                        REQUEST_CODE, onClickCloseBtn, PendingIntent.FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingCloseBtn);
            }
            //Setting button1 event
            final Intent onClickButton1 = mPopupManager.createIntent();
            onClickButton1.setClass(mContext, MediaPopupBroadcastReceiver.class);
            onClickButton1.setAction(MediaConstants.MediaPopupAction.BUTTON1_CLICK);
            onClickButton1.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
            final PendingIntent onClickPendingButton1 = PendingIntent.getBroadcast(mContext,
                    REQUEST_CODE, onClickButton1, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingButton1);

            int[] buttonIds = {R.id.image_view_icon_close, R.id.button_one};

            if (isPopupVisible(mediaPopupInfo.getPopupId())) {
                int receiptNumber = getPopupReceiptNumber(mediaPopupInfo.getPopupId());
                if (receiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
                    ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                    updateInfo.setOperationEnabled(true)
                            .setRestartTimer()
                            .setOperationEnabledParts(buttonIds);
                    try {
                        boolean result = mPopupManager.update(receiptNumber, updateInfo);
                        TraceLog.log(Log.INFO, TAG, "showOneButtonPopup Popup updated... result : "
                                + result);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_RESULT, result);
                    } catch (IllegalArgumentException | RemoteException e) {
                        TraceLog.exceptionLog("showOneButtonPopup update: ", e);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_UPDATE_EXCEPTN,
                                e.getMessage());
                    }
                }
            } else {
                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popupPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(mediaPopupInfo.getTimeout())
                        .setContent(views)
                        .setUserOperation(true)
                        .setOperationEnabled(true)
                        .setCanceledOnTouchOutside(true)
                        .setOperationEnabledParts(buttonIds);
                if (mediaPopupInfo.getPopupId() != MediaConstants.MediaPopupId.A2DP_CONNECTION_ERROR
                        && mediaPopupInfo.getPopupId() != MediaConstants.MediaPopupId.BROWSE_LOADING
                        && mediaPopupInfo.getPopupId() != MediaConstants.MediaPopupId.DRIVER_DISTRACTION
                        && mediaPopupInfo.getPopupId() != MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE) {
                    Point point = setPopupPosition(0, 0);
                    reqInfo.setDisplayPosition(point, true);
                }
                try {
                    TraceLog.log(Log.INFO, TAG, "register POPUP ID :" + mediaPopupInfo.getPopupId());
                    int receiptNumber = mPopupManager.show(reqInfo, mPopupServiceEventListener);
                    List<Intent> intentList = new ArrayList<>();
                    intentList.add(onClickCloseBtn);
                    intentList.add(onClickButton1);
                    boolean value = mPopupManager.registerIntent(intentList, receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "showOneButtonPopup before registering value... " + value
                            + "showOneButtonPopup receiptNo " + receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "showOneButtonPopup Popup shown...");
                    TraceLog.log(Log.INFO, TAG, "showOneButtonPopup receiptNumber : " + receiptNumber);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_RECEIPT_NUM, receiptNumber);
                    registerPopup(receiptNumber, mediaPopupInfo, mediaPopupCallback);
                } catch (IllegalArgumentException | RemoteException e) {
                    TraceLog.exceptionLog("showOneButtonPopup show: ", e);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_REG_EXCEPTN, e.getMessage());
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_INVALD_INPUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show buttonless popup
     * @param mediaPopupInfo : media popup info
     * @param mediaPopupCallback : media popup callback
     */
    public void showButtonlessPopup(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupCallback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showButtonlessPopup mediaPopupInfo : "
                + mediaPopupInfo + "showButtonlessPopup mediaPopupCallback : " + mediaPopupCallback);
        if (mediaPopupInfo != null && mediaPopupCallback != null
                && mPopupServiceEventListener != null && mPopupManager != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_POPUP_INFO, mediaPopupInfo.getPopupId());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_SOURCE_POPUP_INFO, mediaPopupInfo.getPopupId());
            RemoteViews views = new RemoteViews(
                    mContext.getPackageName(), R.layout.banner_type_1);
            views.setTextViewText(R.id.text_view_one, mediaPopupInfo.getPopupTitle());
            views.setTextViewText(R.id.text_view_two, mediaPopupInfo.getPopupMessage());
            views.setImageViewResource(R.id.image_view_icon,  mContext.getResources().getIdentifier(
                        MediaConstants.ReadingPopup.IC_POPUP_NOTIFICATION_USB,
                        MediaConstants.RESOURCE_TYPE_DRAWABLE, MediaConstants.PACKAGE_NAME));
            int popupPriority = mediaPopupInfo.getPriority();
            if (popupPriority == DEFAULT_INT_VALUE_ZERO) {
                popupPriority = MediaConstants.MediaPriority.CATEGORY_3;
            }

            if (isPopupVisible(mediaPopupInfo.getPopupId())) {
                int receiptNumber = getPopupReceiptNumber(mediaPopupInfo.getPopupId());
                if (receiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
                    ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                    updateInfo.setRestartTimer()
                            .setOperationEnabled(true);
                    try {
                        boolean result = mPopupManager.update(receiptNumber, updateInfo);
                        TraceLog.log(Log.INFO, TAG, "showButtonlessPopup Popup updated... result : "
                                + result);
                    } catch (IllegalArgumentException | RemoteException e) {
                        TraceLog.exceptionLog("showButtonlessPopup update: ", e);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_UPDATE_EXCEPTN,
                                e.getMessage());
                    }
                }
            } else {

                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popupPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(mediaPopupInfo.getTimeout())
                        .setContent(views)
                        .setUserOperation(true);
                Point point = setPopupPosition(0, 0);
                reqInfo.setDisplayPosition(point, true);
                final Intent onClickIntent1 = mPopupManager.createIntent();
                if (mediaPopupInfo.getCloseableStatus()
                        == MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE) {
                    views.setViewVisibility(R.id.image_view_icon_close, View.GONE);
                } else {
                    onClickIntent1.setClass(mContext, MediaPopupBroadcastReceiver.class);
                    onClickIntent1.setAction(MediaConstants.MediaPopupAction.BUTTON_CLOSE);
                    onClickIntent1.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
                    final PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
                            REQUEST_CODE, onClickIntent1, PendingIntent.FLAG_UPDATE_CURRENT);
                    int[] buttonIds = {R.id.image_view_icon_close};
                    views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent1);
                    reqInfo.setOperationEnabledParts(buttonIds);
                }
                reqInfo.setOperationEnabled(true);
                try {
                    int receiptNumber = mPopupManager.show(reqInfo, mPopupServiceEventListener);
                    TraceLog.log(Log.INFO, TAG, "showButtonlessPopup Popup shown...");
                    List<Intent> intentList = new ArrayList<>();
                    intentList.add(onClickIntent1);
                    boolean value = mPopupManager.registerIntent(intentList, receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "showButtonlessPopup before registering value... " + value
                            + "showButtonlessPopup receiptNo " + receiptNumber);
                    registerPopup(receiptNumber, mediaPopupInfo, mediaPopupCallback);
                } catch (IllegalArgumentException | RemoteException e) {
                    TraceLog.exceptionLog("showButtonlessPopup show: ", e);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_REG_EXCEPTN,
                            e.getMessage());
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_INVALD_INPUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show source popup
     * @param mediaPopupInfo : media popup info
     * @param mediaPopupCallback : media popup callback
     */
    public void showSourcePopup(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupCallback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showSourcePopup mediaPopupInfo : "
                + mediaPopupInfo + "showSourcePopup mediaPopupCallback : " + mediaPopupCallback);
        if (mediaPopupInfo != null && mediaPopupInfo.getRecentList() != null
                && mediaPopupInfo.getRecentList().length > MediaConstants.CONST_ZERO
                && mediaPopupCallback != null
                && mPopupServiceEventListener != null && mPopupManager != null) {

            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout.fragment_source_popup);
            views.setViewVisibility(R.id.source_popup_linear_layout_one, View.GONE);
            views.setViewVisibility(R.id.source_popup_linear_layout_two, View.GONE);
            views.setViewVisibility(R.id.source_popup_linear_layout_three, View.GONE);
            views.setViewVisibility(R.id.source_popup_linear_layout_four, View.GONE);
            views.setViewVisibility(R.id.source_popup_linear_layout_five, View.GONE);
            if (MediaUtils.isTenPointOneL(mContext)) {
                views.setViewVisibility(R.id.source_popup_linear_layout_six, View.GONE);
            }

            mSourceTypeList = mediaPopupInfo.getRecentList();

            int[] linearLayoutIdArray = new int[] {
                R.id.source_popup_linear_layout_one,
                R.id.source_popup_linear_layout_two,
                R.id.source_popup_linear_layout_three,
                R.id.source_popup_linear_layout_four,
                R.id.source_popup_linear_layout_five,
                R.id.source_popup_linear_layout_six,
            };

            int[] sourceImageViewIdArray = new int[] {
                R.id.source_popup_iv_one,
                R.id.source_popup_iv_two,
                R.id.source_popup_iv_three,
                R.id.source_popup_iv_four,
                R.id.source_popup_iv_five,
                R.id.source_popup_iv_six,
            };

            int[] sourceTextViewIdArray = new int[]{
                R.id.source_popup_tv_one,
                R.id.source_popup_tv_two,
                R.id.source_popup_tv_three,
                R.id.source_popup_tv_four,
                R.id.source_popup_tv_five,
                R.id.source_popup_tv_six,
            };

            String[] buttonActionArray = new String[] {
                MediaConstants.MediaPopupAction.SOURCE_BUTTON1_CLICK,
                MediaConstants.MediaPopupAction.SOURCE_BUTTON2_CLICK,
                MediaConstants.MediaPopupAction.SOURCE_BUTTON3_CLICK,
                MediaConstants.MediaPopupAction.SOURCE_BUTTON4_CLICK,
                MediaConstants.MediaPopupAction.SOURCE_BUTTON5_CLICK,
                MediaConstants.MediaPopupAction.SOURCE_BUTTON6_CLICK,
            };

            views.setFloat(R.id.linear_parent, "setWeightSum", (float) mSourceTypeList.length);
            int popupPriority = mediaPopupInfo.getPriority();
            if (popupPriority == DEFAULT_INT_VALUE_ZERO) {
                popupPriority = MediaConstants.MediaPriority.CATEGORY_3;
            }

            //Setting button event
            ArrayList<Intent> clickIntentList = new ArrayList<>();
            int[] buttonIds = new int[mSourceTypeList.length];
            for (int sourceIndex = MediaConstants.INDEX_ZERO; sourceIndex < mSourceTypeList.length;
                 sourceIndex++) {
                Intent onClickButton = mPopupManager.createIntent();
                onClickButton.setClass(mContext, MediaPopupBroadcastReceiver.class);
                onClickButton.setAction(buttonActionArray[sourceIndex]);
                onClickButton.putExtra(EXTRA_POPUP_ID_KEY, mediaPopupInfo.getPopupId());
                onClickButton.putExtra(EXTRA_SRC_TYPE_KEY, mSourceTypeList[sourceIndex]);
                PendingIntent onClickPendingButton = PendingIntent.getBroadcast(mContext,
                        REQUEST_CODE, onClickButton, PendingIntent.FLAG_UPDATE_CURRENT);

                views.setViewVisibility(linearLayoutIdArray[sourceIndex], View.VISIBLE);
                views.setOnClickPendingIntent(linearLayoutIdArray[sourceIndex], onClickPendingButton);
                views.setImageViewResource(sourceImageViewIdArray[sourceIndex],
                        getSourceIcon(mSourceTypeList[sourceIndex]));
                views.setTextViewText(sourceTextViewIdArray[sourceIndex],
                        getSourceName(mSourceTypeList[sourceIndex]));

                int connectionStatus = ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .getConnectionStatusData(mSourceTypeList[sourceIndex]);
                int deviceType = ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .getConnectedDeviceType(mSourceTypeList[sourceIndex]);
                int projectionType = ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .getProjectionType(mSourceTypeList[sourceIndex]);
                boolean isAlexaLinked = ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .isAlexaLinked();

                if (mSourceTypeList[sourceIndex] == Constants.SourceType.USB1
                        || mSourceTypeList[sourceIndex] == Constants.SourceType.USB2
                        || mSourceTypeList[sourceIndex] == Constants.SourceType.AUX
                        || mSourceTypeList[sourceIndex] == Constants.SourceType.ALEXA) {

                    if (isWiredProjectionDeviceConnected(projectionType, deviceType, connectionStatus)
                            && mSourceTypeList[sourceIndex] != Constants.SourceType.AUX
                            && mSourceTypeList[sourceIndex] != Constants.SourceType.ALEXA) {
                        views.setTextColor(sourceTextViewIdArray[sourceIndex], MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_secondary_popup_bt_fg_text_color_1));
                    } else if (mSourceTypeList[sourceIndex] == Constants.SourceType.ALEXA) {
                        if (!isAlexaLinked) {
                            views.setTextColor(sourceTextViewIdArray[sourceIndex], MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R
                                            .color.color_secondary_popup_bt_fg_text_color_2));
                        } else {
                            views.setTextColor(sourceTextViewIdArray[sourceIndex], MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_secondary_popup_bt_fg_text_color_1));
                        }
                    } else if (connectionStatus != Constants.ConnectionStatus.CONNECTED) {
                        views.setTextColor(sourceTextViewIdArray[sourceIndex], MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_secondary_popup_bt_fg_text_color_2));
                    } else {
                        views.setTextColor(sourceTextViewIdArray[sourceIndex], MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_secondary_popup_bt_fg_text_color_1));
                    }
                }
                clickIntentList.add(onClickButton);
                buttonIds[sourceIndex] = linearLayoutIdArray[sourceIndex];
            }

            if (isPopupVisible(mediaPopupInfo.getPopupId())) {
                int receiptNumber = getPopupReceiptNumber(mediaPopupInfo.getPopupId());
                if (receiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
                    ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                    updateInfo.setOperationEnabled(true)
                            .setRestartTimer()
                            .setOperationEnabledParts(buttonIds);
                    try {
                        boolean result = mPopupManager.update(receiptNumber, updateInfo);
                        TraceLog.log(Log.INFO, TAG, "showSourcePopup Popup updated... result : "
                                + result);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_RESULT, result);
                    } catch (IllegalArgumentException | RemoteException e) {
                        TraceLog.exceptionLog("showSourcePopup update: ", e);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_UPDATE_EXCEPTN,
                                e.getMessage());
                    }
                }
            } else {
                Point point = null;
                if (MediaUtils.isEightPointFour(mContext)) {
                    point = setPopupPosition(POSITION_X_EPF, POSITION_Y_EPF);
                } else {
                    point = setPopupPosition(POSITION_X_TPO, POSITION_Y_TPO);
                }

                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popupPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(mediaPopupInfo.getTimeout())
                        .setContent(views)
                        .setUserOperation(true)
                        .setOperationEnabled(true)
                        .setCanceledOnTouchOutside(false)
                        .setOperationEnabledParts(buttonIds)
                        .setDisplayPosition(point, true);

                //CACAQ-9832 : Show caret icon down when source popup is available.
                MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_DOWN);

                try {
                    int receiptNumber = mPopupManager.show(reqInfo, mPopupServiceEventListener);
                    boolean value = mPopupManager.registerIntent(clickIntentList, receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "clickIntentList... " + clickIntentList.toString());
                    TraceLog.log(Log.INFO, TAG, "showSourcePopup before registering value... " + value
                            + "showSourcePopup receiptNo " + receiptNumber);
                    TraceLog.log(Log.INFO, TAG, "showSourcePopup Popup shown...");
                    TraceLog.log(Log.INFO, TAG, "showSourcePopup receiptNumber : " + receiptNumber);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_RECEIPT_NUM, receiptNumber);
                    registerPopup(receiptNumber, mediaPopupInfo, mediaPopupCallback);
                } catch (IllegalArgumentException | RemoteException e) {
                    TraceLog.exceptionLog("showSourcePopup show: ", e);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_REG_EXCEPTN, e.getMessage());
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_TWO_BUTTON_INVALD_INPUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method get drawable for source popup.
     * @param sourceType : source type
     */
    private int getSourceIcon(int sourceType) {
        TraceLog.entryLog();
        String sourceIcon = "";
        int sourceResId = MediaConstants.CONST_ZERO;
        int connectionStatus = ServiceInterfaceManager.getInstance().getMediaHmiData()
                .getConnectionStatusData(sourceType);
        boolean isAlexaLinked = ServiceInterfaceManager.getInstance().getMediaHmiData()
                .isAlexaLinked();
        int deviceType = ServiceInterfaceManager.getInstance().getMediaHmiData()
                .getConnectedDeviceType(sourceType);
        int projectionType
                = ServiceInterfaceManager.getInstance().getMediaHmiData().getProjectionType(sourceType);
        if (sourceType == Constants.SourceType.RADIO_AM) {
            sourceIcon = MediaConstants.SourcePopup.IC_RADIO_AM_64;
        } else if (sourceType == Constants.SourceType.RADIO_FM) {
            sourceIcon = MediaConstants.SourcePopup.IC_RADIO_FM_64;
        } else if (sourceType == Constants.SourceType.USB1) {
            if (deviceType == Constants.DeviceType.IPOD) {
                sourceIcon = MediaConstants.SourcePopup.IC_IPOD_1_64;
            } else if (isWiredProjectionDeviceConnected(projectionType, deviceType, connectionStatus)) {
                sourceIcon = MediaConstants.SourcePopup.IC_USB_1_DISABLED_64;
            } else {
                if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                    sourceIcon = MediaConstants.SourcePopup.IC_USB_1_64;
                } else {
                    sourceIcon = MediaConstants.SourcePopup.IC_USB_1_DISABLED_64;
                }
            }
        } else if (sourceType == Constants.SourceType.USB2) {
            if (deviceType == Constants.DeviceType.IPOD) {
                sourceIcon = MediaConstants.SourcePopup.IC_IPOD_2_64;
            } else if (isWiredProjectionDeviceConnected(projectionType, deviceType, connectionStatus)) {
                sourceIcon = MediaConstants.SourcePopup.IC_USB_2_DISABLED_64;
            } else {
                if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                    sourceIcon = MediaConstants.SourcePopup.IC_USB_2_64;
                } else {
                    sourceIcon = MediaConstants.SourcePopup.IC_USB_2_DISABLED_64;
                }
            }
        } else if (sourceType == Constants.SourceType.AUX) {
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                sourceIcon = MediaConstants.SourcePopup.IC_AUXILIARY_64;
            } else {
                sourceIcon = MediaConstants.SourcePopup.IC_AUXILIARY_DISABLED_64;
            }
        } else if (sourceType == Constants.SourceType.BTA) {
            sourceIcon = getBtSourceIcon();
        } else if (sourceType == Constants.SourceType.DAB) {
            sourceIcon = MediaConstants.SourcePopup.IC_RADIO_DAB_64;
        } else if (sourceType == Constants.SourceType.SIRIUS_XM) {
            sourceIcon = MediaConstants.SourcePopup.IC_SIRIUS_XM_64;
        } else if (sourceType == Constants.SourceType.AA_PROJECTION) {
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                sourceIcon = MediaConstants.SourcePopup.IC_ANDROID_AUTO_CONN_64;
            } else {
                sourceIcon = MediaConstants.SourcePopup.IC_ANDROID_AUTO_DISABLED_64;
            }
        } else if (sourceType == Constants.SourceType.CP_PROJECTION) {
            sourceIcon = MediaConstants.SourcePopup.IC_CARPLAY_ICON_64;
        } else if (sourceType == Constants.SourceType.CL_PROJECTION) {
            sourceIcon = MediaConstants.SourcePopup.IC_CARLIFE_64;
        } else if (sourceType == Constants.SourceType.ALEXA) {
            if (isAlexaLinked) {
                sourceIcon = MediaConstants.SourcePopup.IC_ALEXA_ENABLED_64;
            } else {
                sourceIcon = MediaConstants.SourcePopup.IC_ALEXA_DISABLED_64;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getSourceTypeDrawableId Source type is not valid");
        }
        if (!sourceIcon.isEmpty()) {
            sourceResId = mContext.getResources().getIdentifier(sourceIcon,
                    MediaConstants.RESOURCE_TYPE_DRAWABLE, MediaConstants.PACKAGE_NAME);
        }
        TraceLog.exitLog();
        return sourceResId;
    }

    /**
     * @brief  This method get BT source icon.
     * @return string  : source BT icon.
     */
    private String getBtSourceIcon() {
        String sourceIcon = "";
        MediaHmiData hmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        if (hmiData != null) {
            int emergencyCallStatus = hmiData.getEmergencyCallStatus();
            if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                sourceIcon = MediaConstants.SourcePopup.IC_BLUETOOTH_DISABLED_64;
            } else {
                sourceIcon = MediaConstants.SourcePopup.IC_BLUETOOTH_64;
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_GET_BT_SOURCE_ICON_ECALL_STATUS,
                    emergencyCallStatus);
            TraceLog.log(Log.INFO, TAG, "getBtSourceIcon emergencyCallStatus" + emergencyCallStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "getBtSourceIcon hmi data is null");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_GET_BT_SOURCE_ICON_HMIDATA_NULL);
        }
        return sourceIcon;
    }

    /**
     * @brief Method to check that projection device is connected or not
     * @param projectionType : projection type
     * @param deviceType : device type
     * @param connectionStatus : connection status
     * @return boolean : true/false
     */
    private boolean isWiredProjectionDeviceConnected(int projectionType, int deviceType, int connectionStatus) {
        TraceLog.entryLog();
        boolean isConnected = false;
        if (projectionType != Constants.ProjectionType.NONE
                && (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_AA)
                && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            isConnected = true;
        }
        TraceLog.exitLog();
        return isConnected;
    }

    /**
     * @brief  This method get drawable for source popup.
     * @param sourceType : source type
     */
    private String getSourceName(int sourceType) {
        TraceLog.entryLog();
        String sourceName = null;
        if (sourceType == Constants.SourceType.RADIO_AM) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_src_am);
        } else if (sourceType == Constants.SourceType.RADIO_FM) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_src_fm);
        } else if (sourceType == Constants.SourceType.USB1) {
            int deviceType = ServiceInterfaceManager.getInstance().getMediaHmiData()
                    .getConnectedDeviceType(sourceType);
            if (MediaUtils.getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                if (deviceType == Constants.DeviceType.IPOD) {
                    sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_ipod_textview_metadata_source_name);
                } else {
                    sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_usb_textview_metadata_source_name);
                }
            } else {
                if (deviceType == Constants.DeviceType.IPOD) {
                    sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_one);
                } else {
                    sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_usb_textview_metadata_source_name_one);
                }
            }
        } else if (sourceType == Constants.SourceType.USB2) {
            int deviceType = ServiceInterfaceManager.getInstance().getMediaHmiData()
                    .getConnectedDeviceType(sourceType);
            if (deviceType == Constants.DeviceType.IPOD) {
                sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_two);
            } else {
                sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_usb_textview_metadata_source_name_two);
            }
        } else if (sourceType == Constants.SourceType.AUX) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_aux_textview_src);
        } else if (sourceType == Constants.SourceType.BTA) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_bt_textview_metadata_source_name);
        } else if (sourceType == Constants.SourceType.DAB) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_dab_textview_src);
        } else if (sourceType == Constants.SourceType.SIRIUS_XM) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_sxm_textview_src);
        } else if (sourceType == Constants.SourceType.AA_PROJECTION) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_projection_button_androidauto);
        } else if (sourceType == Constants.SourceType.CP_PROJECTION) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_projection_button_carplay);
        } else if (sourceType == Constants.SourceType.CL_PROJECTION) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_projection_button_carlife);
        } else if (sourceType == Constants.SourceType.ALEXA) {
            sourceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.app_drawer_content_alexa_short_name);
        } else {
            TraceLog.log(Log.INFO, TAG, "Source type is not valid");
        }
        TraceLog.exitLog();
        return sourceName;
    }

    /**
     * @brief method to display popup
     * @param mediaPopupInfo : media popup info
     * @param mediaPopupListener : media popup listener
     */
    public void showPopup(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupListener) {
        TraceLog.entryLog();
        if (mediaPopupInfo != null && mediaPopupListener != null) {
            int popupType = mediaPopupInfo.getPopupType();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_POPUP_TYPE, popupType);
            TraceLog.log(Log.INFO, TAG, "MediaPopupManager showPopup : " + popupType);
            if (popupType == MediaConstants.MediaPopupType.BUTTONLESS) {
                showButtonlessPopup(mediaPopupInfo, mediaPopupListener);
            } else if (popupType == MediaConstants.MediaPopupType.ONE_BUTTON) {
                showOneButtonPopup(mediaPopupInfo, mediaPopupListener);
            } else if (popupType == MediaConstants.MediaPopupType.TWO_BUTTON) {
                showTwoButtonPopup(mediaPopupInfo, mediaPopupListener);
            } else if (popupType == MediaConstants.MediaPopupType.SOURCE_POPUP) {
                showSourcePopup(mediaPopupInfo, mediaPopupListener);
            } else if (popupType == MediaConstants.MediaPopupType.INFO_POPUP) {
                showMediaInfo(mediaPopupInfo, mediaPopupListener);
            } else if (popupType == MediaConstants.MediaPopupType.BUTTON_LESS_WITH_IMG_POPUP) {
                showInfoWithImageWithoutButton(mediaPopupInfo, mediaPopupListener);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_TYPE_NOT_FOUND);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_INVALD_INPUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to hide popup
     * @param popupId : popup Id
     */
    public void hidePopup(int popupId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "hidePopup: " + popupId);
        if (mPopupIdReceiptNoMap.containsKey(popupId)) {
            int receiptNo = mPopupIdReceiptNoMap.get(popupId);
            try {
                mPopupManager.cancel(receiptNo, true);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("hidePopup : ", e);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_HIDE_EXCEPTN,  e.getMessage());
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_HIDE_INVALID_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to hide broadcast event
     * @param intent : intent
     */
    public void handleBroadcastEvent(Intent intent) {
        TraceLog.entryLog();
        if (mPopupManager != null) {
            String action = intent.getAction();
            TraceLog.log(Log.INFO, TAG, "action :" + action);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_ACTION, action);
            if (action != null) {
                int buttonId = INVALID_VALUE;
                switch (action) {
                    case MediaConstants.MediaPopupAction.BUTTON_CLOSE:
                        buttonId = MediaConstants.MediaPopupButtonId.BUTTON_CLOSE;
                        break;
                    case MediaConstants.MediaPopupAction.BUTTON_CLICK:
                        TraceLog.log(Log.INFO, TAG, "single button clicked");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN);
                        buttonId = MediaConstants.MediaPopupButtonId.SINGLE_BUTTON;
                        break;
                    case MediaConstants.MediaPopupAction.BUTTON1_CLICK:
                        TraceLog.log(Log.INFO, TAG, "button1 clicked");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN1);
                        buttonId = MediaConstants.MediaPopupButtonId.BUTTON1;
                        break;
                    case MediaConstants.MediaPopupAction.BUTTON2_CLICK:
                        TraceLog.log(Log.INFO, TAG, "button2 clicked");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN2);
                        buttonId = MediaConstants.MediaPopupButtonId.BUTTON2;
                        break;
                    case MediaConstants.MediaPopupAction.SOURCE_BUTTON1_CLICK:
                        TraceLog.log(Log.INFO, TAG, "source button 1 clicked");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON1);
                        buttonId = MediaConstants.MediaPopupButtonId.SOURCE_BUTTON;
                        break;
                    case MediaConstants.MediaPopupAction.SOURCE_BUTTON2_CLICK:
                        TraceLog.log(Log.INFO, TAG, "source button 2 clicked");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON2);
                        buttonId = MediaConstants.MediaPopupButtonId.SOURCE_BUTTON;
                        break;
                    case MediaConstants.MediaPopupAction.SOURCE_BUTTON3_CLICK:
                        TraceLog.log(Log.INFO, TAG, "source button 3 clicked");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON3);
                        buttonId = MediaConstants.MediaPopupButtonId.SOURCE_BUTTON;
                        break;
                    case MediaConstants.MediaPopupAction.SOURCE_BUTTON4_CLICK:
                        TraceLog.log(Log.INFO, TAG, "source button 4 clicked");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON4);
                        buttonId = MediaConstants.MediaPopupButtonId.SOURCE_BUTTON;
                        break;
                    case MediaConstants.MediaPopupAction.SOURCE_BUTTON5_CLICK:
                        TraceLog.log(Log.INFO, TAG, "source button 5 clicked");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON5);
                        buttonId = MediaConstants.MediaPopupButtonId.SOURCE_BUTTON;
                        break;
                    case MediaConstants.MediaPopupAction.SOURCE_BUTTON6_CLICK:
                        TraceLog.log(Log.INFO, TAG, "source button 6 clicked");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON6);
                        buttonId = MediaConstants.MediaPopupButtonId.SOURCE_BUTTON;
                        break;
                    default:
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_DEFAULT);
                        break;
                }
                if (INVALID_VALUE != buttonId) {
                    int popupId = intent.getIntExtra(EXTRA_POPUP_ID_KEY, INVALID_VALUE);
                    TraceLog.log(Log.INFO, TAG, "popupId :" + popupId);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_POPUP_ID_INVALD, popupId);
                    if (INVALID_VALUE != popupId) {
                        Integer receiptNumber = mPopupIdReceiptNoMap.get(popupId);
                        if (receiptNumber != null) {
                            MediaPopupData mediaPopupData = mPopupCallbackList.get(receiptNumber);
                            if (mediaPopupData != null) {
                                if (buttonId == MediaConstants.MediaPopupButtonId.SOURCE_BUTTON) {
                                    int sourceType = intent.getIntExtra(EXTRA_SRC_TYPE_KEY,
                                            Constants.SourceType.NONE);
                                    mediaPopupData.mMediaPopupCallback.onSourcePopupButtonSelected(
                                            popupId, buttonId, sourceType);
                                } else {
                                    mediaPopupData.mMediaPopupCallback.onButtonSelected(
                                            popupId, buttonId);
                                }
                            }
                        }
                    }
                }
                TraceLog.exitLog();
            }
        }
    }

    /**
     * @brief  This method set popup position
     * @return Point : point
     */
    private Point setPopupPosition(int x, int y) {
        Point point = new Point();
        point.x = x;
        point.y = y;
        return point;
    }

    /**
     * @brief  This get popup Id
     * @param receiptNo : receipt number
     * @return int : popup Id
     */
    private int getPopupId(int receiptNo) {
        int popupId = INVALID_VALUE;
        TraceLog.log(Log.INFO, TAG, "receiptNon..." + receiptNo);
        for (Map.Entry<Integer, Integer> entry : mPopupIdReceiptNoMap.entrySet()) {
            if (entry.getValue().equals(receiptNo)) {
                popupId = entry.getKey();
            }
        }
        return popupId;
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(MediaConstants.MediaPopupAction.BUTTON_CLOSE);
        intentFilter.addAction(MediaConstants.MediaPopupAction.BUTTON_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.BUTTON1_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.BUTTON2_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.SOURCE_BUTTON1_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.SOURCE_BUTTON2_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.SOURCE_BUTTON3_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.SOURCE_BUTTON4_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.SOURCE_BUTTON5_CLICK);
        intentFilter.addAction(MediaConstants.MediaPopupAction.SOURCE_BUTTON6_CLICK);
        if (mContext != null) {
            mContext.registerReceiver(mMediaPopupBroadcastReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register popups.
     * @param popupId : popup id
     * @param receiptNumber : receipt number
     */
    private void registerPopup(int popupId, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "registerPopup... popupId " + popupId
                + "registerPopup receiptNo " + receiptNumber);
        synchronized (this) {
            mPopupIdReceiptNoMap.put(popupId, receiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register popups.
     * @param receiptNumber : receipt number
     */
    private void registerPopup(int receiptNumber, MediaPopupInfo mediaPopupInfo,
                               IMediaPopupCallback mediaPopupCallback) {
        synchronized (this) {
            TraceLog.log(Log.INFO, TAG, "registerPopup receiptNumber : " + receiptNumber);
            TraceLog.log(Log.INFO, TAG, "registerPopup mediaPopupInfo : " + mediaPopupInfo);
            TraceLog.log(Log.INFO, TAG, "registerPopup mediaPopupCallback : " + mediaPopupCallback);
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_REG_POPUP_RECEIPT_NO, receiptNumber);
            if (mediaPopupInfo != null && mediaPopupCallback != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_REG_POPUP_DTLS_POPUP_INFO,
                        mediaPopupInfo.getPopupId());
            }
            if (receiptNumber != INVALID_VALUE && mediaPopupInfo != null && mediaPopupCallback != null) {
                mPopupIdReceiptNoMap.put(mediaPopupInfo.getPopupId(), receiptNumber);
                MediaPopupData popupData = new MediaPopupData();
                popupData.mMediaPopupInfo = mediaPopupInfo;
                popupData.mMediaPopupCallback = mediaPopupCallback;
                mPopupCallbackList.put(receiptNumber, popupData);
                TraceLog.log(Log.INFO, TAG, "registerPopup success");
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_REG_POPUP_INVALD_INPUT);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to unregister popups.
     * @param receiptNumber : receipt number
     */
    private void unregisterPopup(int receiptNumber) {
        TraceLog.entryLog();
        synchronized (this) {
            int popupId = getPopupId(receiptNumber);
            TraceLog.log(Log.INFO, TAG, "popupId : " + popupId);
            TraceLog.log(Log.INFO, TAG, "unregisterPopup receiptNumber : " + receiptNumber);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_UNREG_POPUP_DTLS,
                    new Integer[]{popupId, receiptNumber});
            if (popupId != INVALID_VALUE) {
                try {
                    mPopupManager.cancel(receiptNumber, true);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("hidePopup : ", e);
                }
                TraceLog.log(Log.INFO, TAG, "Unregistered successfully..");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_UNREG_POPUP_SUCCESS);
                mPopupIdReceiptNoMap.remove(popupId);
                if (mPopupCallbackList.containsKey(receiptNumber)) {
                    mPopupCallbackList.remove(receiptNumber);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_UNREG_POPUP_FAIL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used check popup already visible or not
     * @param popupId : popup id
     */
    public boolean isPopupVisible(int popupId) {
        TraceLog.entryLog();
        boolean isVisible = mPopupIdReceiptNoMap.containsKey(popupId);
        TraceLog.log(Log.INFO, TAG, "isVisible : " + isVisible);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_POPUP_VISIBLE_CHECK, isVisible);
        TraceLog.exitLog();
        return isVisible;
    }

    /**
     * @brief Method to show buttonless info popup
     * @param mediaPopupInfo media popup info
     * @param mediaPopupCallback media popup callback
     */
    public void showMediaInfo(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupCallback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showMediaInfo mediaPopupInfo : "
                + mediaPopupInfo + "showMediaInfo mediaPopupCallback : " + mediaPopupCallback);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_POPUP_INFO, mediaPopupInfo.getPopupId());
        if (mediaPopupInfo != null && mediaPopupCallback != null
                && mPopupServiceEventListener != null && mPopupManager != null) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup_media_info);
            final MediaMetaData mediaMetaData = mediaPopupInfo.getMediaMetaData();
            views.setTextViewText(R.id.tv_artist_label_expanded, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_artist_expanded));
            views.setTextViewText(R.id.tv_title_label_expanded, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_title_expanded));
            views.setTextViewText(R.id.tv_album_label_expanded, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_album_expanded));
            views.setTextViewText(R.id.tv_composer_label_expanded, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_composer_expanded));
            views.setTextViewText(R.id.tv_genre_label_expanded, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_genre_expanded));
            views.setTextViewText(R.id.tv_year_label_expanded, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_year_expanded));

            Bundle bundle = new Bundle();
            if (mediaMetaData != null) {
                final String unknownMetadata = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_unknown_metadata);

                String artist = updateMetadataString(mediaMetaData.getArtist(), unknownMetadata);
                String title = updateMetadataString(mediaMetaData.getAlbumSongName(), unknownMetadata);
                String albumName = updateMetadataString(mediaMetaData.getAlbumName(), unknownMetadata);
                String composer = updateMetadataString(mediaMetaData.getComposer(), unknownMetadata);
                String genre = updateMetadataString(mediaMetaData.getGenre(), unknownMetadata);
                String year = updateMetadataString(mediaMetaData.getYear(), unknownMetadata);

                views.setTextViewText(R.id.tv_artist_name_expanded, artist);
                views.setTextViewText(R.id.tv_title_expanded, title);
                views.setTextViewText(R.id.tv_album_name_expanded, albumName);
                views.setTextViewText(R.id.tv_composer_name_expanded, composer);
                views.setTextViewText(R.id.tv_genre_expanded, genre);
                views.setTextViewText(R.id.tv_year_expanded, year);

                bundle.putString(String.valueOf(R.id.tv_artist_name_expanded), artist);
                bundle.putString(String.valueOf(R.id.tv_title_expanded), title);
                bundle.putString(String.valueOf(R.id.tv_album_name_expanded), albumName);
                bundle.putString(String.valueOf(R.id.tv_composer_name_expanded), composer);
                bundle.putString(String.valueOf(R.id.tv_genre_expanded), genre);
                bundle.putString(String.valueOf(R.id.tv_year_expanded), year);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_INFO_POPUP_METADATA, "[artist]: " + artist
                        + " [title]: " + title + " [album]: " + albumName + " [composer]: " + composer
                        + " [genre]: " + genre + " [year]: " + year);
            } else {
                views.setTextViewText(R.id.tv_artist_name_expanded, MediaConstants.EMPTY_STRING);
                views.setTextViewText(R.id.tv_title_expanded, MediaConstants.EMPTY_STRING);
                views.setTextViewText(R.id.tv_album_name_expanded, MediaConstants.EMPTY_STRING);
                views.setTextViewText(R.id.tv_composer_name_expanded, MediaConstants.EMPTY_STRING);
                views.setTextViewText(R.id.tv_genre_expanded, MediaConstants.EMPTY_STRING);
                views.setTextViewText(R.id.tv_year_expanded, MediaConstants.EMPTY_STRING);

                bundle.putString(String.valueOf(R.id.tv_artist_name_expanded), MediaConstants.EMPTY_STRING);
                bundle.putString(String.valueOf(R.id.tv_title_expanded), MediaConstants.EMPTY_STRING);
                bundle.putString(String.valueOf(R.id.tv_album_name_expanded), MediaConstants.EMPTY_STRING);
                bundle.putString(String.valueOf(R.id.tv_composer_name_expanded), MediaConstants.EMPTY_STRING);
                bundle.putString(String.valueOf(R.id.tv_genre_expanded), MediaConstants.EMPTY_STRING);
                bundle.putString(String.valueOf(R.id.tv_year_expanded), MediaConstants.EMPTY_STRING);

                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Media_popup_mgr_metadata_null");
            }

            if (mediaPopupInfo.getDeviceType() == Constants.DeviceType.PROJECTION_WIRED_CL
                    || mediaPopupInfo.getDeviceType() == Constants.DeviceType.PROJECTION_WIRED_AA) {

                views.setViewVisibility(R.id.tv_composer_label_expanded, View.GONE);
                views.setViewVisibility(R.id.tv_genre_label_expanded, View.GONE);
                views.setViewVisibility(R.id.tv_year_label_expanded, View.GONE);
                views.setViewVisibility(R.id.tv_composer_name_expanded, View.GONE);
                views.setViewVisibility(R.id.tv_genre_expanded, View.GONE);
                views.setViewVisibility(R.id.tv_year_expanded, View.GONE);
            }
            if (mediaPopupInfo.getDeviceType() == Constants.DeviceType.IPOD
                    || mediaPopupInfo.getDeviceType() == Constants.DeviceType.PROJECTION_WIRED_CP
                    || mediaPopupInfo.getDeviceType() == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
                views.setViewVisibility(R.id.tv_year_label_expanded, View.GONE);
                views.setViewVisibility(R.id.tv_year_expanded, View.GONE);
            }
            int popupPriority = mediaPopupInfo.getPriority();
            if (popupPriority == DEFAULT_INT_VALUE_ZERO) {
                popupPriority = MediaConstants.MediaPriority.CATEGORY_3;
            }

            if (isPopupVisible(mediaPopupInfo.getPopupId())) {
                int receiptNumber = getPopupReceiptNumber(mediaPopupInfo.getPopupId());
                if (receiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
                    ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                    updateInfo.setOperationEnabled(true);
                    updateInfo.setRestartTimer();
                    updateInfo.setDisplayStrings(bundle);
                    try {
                        boolean result = mPopupManager.update(receiptNumber, updateInfo);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_INFO_POPUP_RESULT,
                                result);
                    } catch (IllegalArgumentException | RemoteException e) {
                        TraceLog.exceptionLog("showSourcePopup update: ", e);
                    }
                    TraceLog.log(Log.INFO, TAG, "MediaPopupManager Info Popup update...!!!");
                }
            } else {
                mediaPopupCallback.isVisiblePopup(true);
                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popupPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(mediaPopupInfo.getTimeout())
                        .setContent(views)
                        .setCanceledOnTouchOutside(false)
                        .setUserOperation(true);
                Point point;
                if (MediaUtils.isEightPointFour(mContext)) {
                    point = setPopupPosition(INFO_POPUP_EPF_X, INFO_POPUP_EPF_Y);
                } else {
                    point = setPopupPosition(
                            mContext.getResources().getInteger(R.integer.info_popup_tpo_x), INFO_POPUP_TPO_Y);
                    reqInfo.setDisplayPosition(point, true);
                }
                reqInfo.setDisplayPosition(point, true);
                reqInfo.setOperationEnabled(true);
                try {
                    int receiptNumber = mPopupManager.show(reqInfo, mPopupServiceEventListener);
                    TraceLog.log(Log.INFO, TAG, "showMediaInfo Popup shown...");
                    registerPopup(receiptNumber, mediaPopupInfo, mediaPopupCallback);
                } catch (IllegalArgumentException | RemoteException e) {
                    TraceLog.exceptionLog("showMediaInfo: ", e);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_REG_EXCEPTN,
                            e.getMessage());
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_INVALD_INPUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Info popup with Image and without Button.
     * @param mediaPopupInfo media popup info
     * @param mediaPopupCallback media popup callback
     */
    public void showInfoWithImageWithoutButton(MediaPopupInfo mediaPopupInfo, IMediaPopupCallback mediaPopupCallback) {
        TraceLog.entryLog();
        if (mediaPopupInfo != null && mediaPopupCallback != null
                && mPopupServiceEventListener != null && mPopupManager != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_WITH_IMG_POPUP_INFO,
                    mediaPopupInfo.getPopupId());
            TraceLog.log(Log.INFO, TAG, "showInfoWithImageWithoutButton : " + mediaPopupInfo.getPopupId());
            RemoteViews views = new RemoteViews(MediaConstants.MEDIA_PACKAGE_NAME,
                    R.layout.popup_with_image_without_button);
            views.setTextViewText(R.id.text_view_title, mediaPopupInfo.getPopupTitle());
            views.setTextViewText(R.id.text_view_message, mediaPopupInfo.getPopupMessage());
            int imageResId;
            if (mediaPopupInfo.getPopupId() == MediaConstants.MediaPopupId.KEY_SENSE_VOL_LIMIT) {
                imageResId = mContext.getResources().getIdentifier(MediaConstants.KeySensePopup.IC_SPEAKER_64,
                        MediaConstants.RESOURCE_TYPE_DRAWABLE, MediaConstants.PACKAGE_NAME);
            } else {
                imageResId = mContext.getResources()
                        .getIdentifier(MediaConstants.KeySensePopup.IC_MEDIA_SPEAKER_80,
                                MediaConstants.RESOURCE_TYPE_DRAWABLE, MediaConstants.PACKAGE_NAME);
            }
            views.setImageViewResource(R.id.image_view_picture, imageResId);
            int popupPriority = mediaPopupInfo.getPriority();
            if (popupPriority == DEFAULT_INT_VALUE_ZERO) {
                popupPriority = MediaConstants.MediaPriority.CATEGORY_3;
            }

            if (isPopupVisible(mediaPopupInfo.getPopupId())) {
                TraceLog.log(Log.INFO, TAG, "MediaPopupManager ImageWithoutButton Popup no change...!!!");
                if (mediaPopupInfo.getPopupId() == MediaConstants.MediaPopupId.KEY_SENSE_VOL_LIMIT) {
                    int receiptNumber = getPopupReceiptNumber(mediaPopupInfo.getPopupId());
                    if (receiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
                        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                        updateInfo.setRestartTimer()
                                .setOperationEnabled(true);
                        try {
                            boolean result = mPopupManager.update(receiptNumber, updateInfo);
                            TraceLog.log(Log.INFO, TAG,
                                    "showButtonlessPopup Popup updated... result : " + result);
                        } catch (IllegalArgumentException | RemoteException e) {
                            TraceLog.exceptionLog("showButtonlessPopup update: ", e);
                            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_UPDATE_EXCEPTN,
                                    e.getMessage());
                        }
                    }
                }
            } else {
                mediaPopupCallback.isVisiblePopup(true);
                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popupPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(mediaPopupInfo.getTimeout())
                        .setContent(views)
                        .setCanceledOnTouchOutside(false)
                        .setUserOperation(false);

                Point point = setPopupPosition(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
                reqInfo.setDisplayPosition(point, false);

                reqInfo.setOperationEnabled(true);
                try {
                    int receiptNumber = mPopupManager.show(reqInfo, mPopupServiceEventListener);
                    TraceLog.log(Log.INFO, TAG, "ImageWithoutButton Popup shown... receiptNo: " + receiptNumber);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_WITH_IMG_POPUP_INFO,
                            receiptNumber);
                    registerPopup(receiptNumber, mediaPopupInfo, mediaPopupCallback);
                } catch (IllegalArgumentException | RemoteException e) {
                    TraceLog.exceptionLog("showMediaInfo: ", e);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_WITH_IMG_POPUP_INFO_REG_EXCEPTN,
                            e.getMessage());
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set popup service binder
     * @param binder : binder object
     */
    public void setPopupServiceBinder(IBinder binder, Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (binder == null) {
            TraceLog.log(Log.INFO, TAG, "CHECK PopupService binder is null");
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_IS_NULL);
            mHandler.postDelayed(mCheckPopupServiceBinderAction,
                    MediaConstants.EXTENDED_SERVICE_BINDER_HANDLER_DELAY);
        } else {
            mHandler.removeCallbacks(mCheckPopupServiceBinderAction);
            TraceLog.log(Log.INFO, TAG, "CHECK PopupService binder is not null");
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_SET_BINDER);
            PopupManager.setBinder(binder);
            init(context);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update metadata details.
     * @param metadata : metadata.
     * @param unknownMetadata : unknown metadata
     * @return : string value of metadata.
     */
    private String updateMetadataString(String metadata, String unknownMetadata) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(metadata) && !TextUtils.equals(UNKNOWN_METADATA, metadata)) {
            metadata = MediaUtils.unicodeWrap(metadata);
        } else {
            metadata = unknownMetadata;
        }
        TraceLog.exitLog();
        return metadata;
    }

    /**
     * @brief Method to get Popup Receipt Number.
     * @param popupId : key popup id.
     * @return : int value of ReceiptNumber from map.
     */
    private int getPopupReceiptNumber(int popupId) {
        TraceLog.entryLog();
        int receiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;
        Integer receipt = mPopupIdReceiptNoMap.get(popupId);
        if (receipt != null) {
            receiptNumber = receipt;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_POPUP_MGR_GET_POPUP_REC_NUM,
                "PopupId:" + popupId + "receipt:" + receipt + "Number:" + receiptNumber);
        TraceLog.exitLog();
        return receiptNumber;

    }
}