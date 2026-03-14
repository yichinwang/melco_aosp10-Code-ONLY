/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    PhoneNotificationController.java
/// @brief    Phone notification controller.
/// @details  Phone notification controller. Used to show and hide Phone notification.
/// @version 1.0
/// @author  xufusheng
/// @date    2018-11-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-11-12            xufusheng         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import java.util.function.BiConsumer;
import java.text.SimpleDateFormat;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClientCall;
import android.os.SystemClock;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Looper;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.app.PendingIntent;
import android.telephony.PhoneNumberUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionPhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;

import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_PHONE_STATE_UPDATE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MEDIA_NOTIFICATION_UPDATE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_PHONE_NOTIFICATION_UPDATE;

/**
 * The controller of Phone Notification for Android Auto or CarPlay.
 */
public class PhoneNotificationController extends AbsNotificationController {

    private static final String TAG = "PhoneNotificationController";

    public static final String ACTION_NOTICATION_ONCLICK_PHONE
            = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTICATION_ONCLICK_PHONE";

    public static final Intent INTENT_NOTICATION_ONCLICK_PHONE
            = new Intent(ACTION_NOTICATION_ONCLICK_PHONE);

    /**
     * Intent action for call active status in widget.
     */
    public static final String INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE
            = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTIFICATION_DISPLAY_PHONE";

    /**
     * Intent bundle key for call active status in widget.
     */
    public static final String INTENT_BUNDLE_KEY_WIDGET_CALL_ACTIVE = "show_phone_notification";

    /**
     * boolean call Active.
     */
    protected boolean mCallActive = true;

    private static final String CALL_TIME = "smartprojection_call_time";

    /**
     * Phone incall Notification update time.
     */
    private static final int INCALL_TIME_UPDATE_DELAY = 1000;

    private static final int MILLISECOND_IN_SECOND = 1000;

    private static final int PHONE_PRIORITY = 1000;

    /**
     * milliseconds in one hour.
     */
    private static final long MILLISECOND_IN_HOUR = 3600000L;

    /**
     * milliseconds in 5 minutes: 5 * 60 * 1000.
     */
    private static final long MILLISECOND_IN_5_MINS = 300000L;

    private Handler mHandler;

    private String mAddress;

    private BluetoothConst.BtPhoneStatus mStatus;

    /**
     * boolean init Failed.
     */
    private boolean initFailed;

    /**
     * Index of ImageView Id in Parameters.
     */
    public static final int INDEX_IMAGEVIEW_ID = 0;

    /**
     * Index of aap ImageView Resource in Parameters.
     */
    public static final int AAP_INDEX_IMAGEVIEW_RES = 1;

    /**
     * Index of cp ImageView Resource in Parameters.
     */
    public static final int CP_INDEX_IMAGEVIEW_RES = 2;

    /**
     * Index of TextView Id in Parameters.
     */
    public static final int INDEX_TEXTVIEW_ID = 3;

    /**
     * Index of Layout Id in Parameters.
     */
    public static final int INDEX_LAYOUT_ID = 4;

    /**
     * Index of phone call message.
     */
    public static final int INDEX_PHONE_INCALL_MESSAGE = 5;

    /**
     * Index of TextViewTime Id in Parameters.
     */
    public static final int INDEX_TEXTVIEW_TIME_ID = 6;

    /**
     * Index length.
     */
    public static final int INDEX_LENGTH = 7;

    /**
     * Context object.
     */
    private Context mContext;

    /**
     * RemoteViews RemoteViews.
     */
    private RemoteViews mRemoteViews;

    /**
     * NotificationManager object.
     */
    private NotificationManager mNotificationManager;

    /**
     * PendingIntent object.
     */
    private PendingIntent mPendingIntent;

    /**
     * The construct method.
     */
    private PhoneNotificationController() {
    }

    /**
     * Image View Resource ID.
     */
    private int mImageViewResId;

    /**
     * Image View Resource.
     */
    private int mImageViewRes;

    /**
     * Text View Resource ID.
     */
    private int mTextViewResId;

    /**
     * Text View Time Resource ID.
     */
    private int mTextViewTimeId;

    /**
     * int mLayout Onclick.
     */
    private int mLayoutIdOnclick;

    /**
     * int aa mLayout.
     */
    private int mAaLayoutId;

    /**
     * int cp mLayout.
     */
    private int mCpLayoutId;

    /**
     * boolean Phone Incall.
     */
    private boolean mPhoneInCall;

    /**
     * boolean AA Incall.
     */
    private boolean mAaInCall;

    /**
     * boolean InCall Start Time.
     */
    private long mInCallStartTime;

    /**
     * boolean Last Projection PhoneStatus.
     */
    private ProjectionPhoneStatus mLastPhoneStatus;

    private long mLastCreateTime = 0;

    /**
     * callStatus.
     */
    private String mCallStatus;

    /**
     * Is it a multi-party call, true yes.
     */
    private boolean mIsInMultiCall;

    /**
     * Save phone number status(ACTIVE or ON_HOLD).
     */
    private HashMap<String, Integer> mCallStateHashMap = new HashMap<>();

    /**
     * Have you received a callback from your mobile phone.
     */
    private boolean mIsPhoneStatusCallback;

    /**
     * Has the Bluetooth broadcast callback been received.
     */
    private boolean mIsBluetoothCallback;

    private List<ProjectionPhoneStatus> mProjectionPhoneStatus = new ArrayList<>();

    /**
     * Save outgoing call status.
     */
    private HashMap<String, Integer> mCallOutgoingHashMap = new HashMap<>();

    /**
     * After the AA wired connection is successful, the time difference between the AA wired
     * connection and the Bluetooth connection.
     */
    private long mOffset;

    /**
     * whether the Bluetooth is connected,
     * For wired AA connections that have been on a call before.
     */
    private boolean mIsBluetoothConnected;

    /**
     * Connection mode, whether it is a wired connection.
     */
    private boolean mIsWireLinkType;

    /**
     * Whether Offset needs to be processed is only required when
     * calling before wired AA connection.
     * And AA connection is connected first, HFP is connected later.
     */
    private boolean mIsNeedHandleOffset;

    /**
     * Is it a conference call, true yes.
     */
    private boolean mIsInConferenced;

    /**
     * The method of return PhoneNotificationController object.
     *
     * @return The PhoneNotificationController object.
     */
    public static PhoneNotificationController getInstance() {
        return PhoneNotificationControllerInner.sPhoneNotificationController;
    }

    /**
     * The static class .
     */
    private static class PhoneNotificationControllerInner {
        public static PhoneNotificationController sPhoneNotificationController
                = new PhoneNotificationController();
    }

    /**
     * The method of init.
     */
    public void init(Context context, Handler handler, NotificationManager notificationManager) {
        LogUtil.info(TAG, "PhoneNotificationController init");
        mContext = context;
        mHandler = handler;
        mNotificationManager = notificationManager;
        mAaLayoutId = mNotificationManager.getLayoutByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_AA);
        mCpLayoutId = mNotificationManager.getLayoutByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_CP);
        List<Integer> parameters = mNotificationManager.getParametersByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_PHONE);
        if (null == parameters || -1 == mAaLayoutId || -1 == mCpLayoutId
                || parameters.size() != INDEX_LENGTH) {
            LogUtil.info(TAG, "PhoneNotificationController init failed");
            initFailed = true;
            return;
        }
        mImageViewResId = parameters.get(INDEX_IMAGEVIEW_ID);

        mTextViewResId = parameters.get(INDEX_TEXTVIEW_ID);
        mTextViewTimeId = parameters.get(INDEX_TEXTVIEW_TIME_ID);
        mLayoutIdOnclick = parameters.get(INDEX_LAYOUT_ID);
        INTENT_NOTICATION_ONCLICK_PHONE.addFlags(Intent.FLAG_RECEIVER_INCLUDE_BACKGROUND);
        mPendingIntent = PendingIntent.getBroadcast(context, 0,
                INTENT_NOTICATION_ONCLICK_PHONE, PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /**
     * The method of update Manufacturer Info.
     */
    @Override
    protected void updateManufacturerInfo(int state) {
        List<Integer> parameters = mNotificationManager.getParametersByType(NotificationManager
            .NotificationType.NOTIFICATION_TYPE_PHONE);
        if (null == parameters || -1 == mAaLayoutId || -1 == mCpLayoutId
                || parameters.size() != INDEX_LENGTH) {
            LogUtil.info(TAG, "PhoneNotificationController init failed");
            initFailed = true;
            return;
        }
        synchronized (mLock) {
            mConnectionState = state;
            if (STATUS_CONNECTION_AAP == mConnectionState) {
                mImageViewRes = parameters.get(AAP_INDEX_IMAGEVIEW_RES);
            } else if (STATUS_CONNECTION_CP == mConnectionState) {
                mImageViewRes = parameters.get(CP_INDEX_IMAGEVIEW_RES);
            } else {
                mLastPhoneStatus = null;
                mImageViewRes = 0;
                mAaInCall = false;
                mPhoneInCall = false;
                mScreenFocused = false;
                LogUtil.info(TAG, "updateInCallNotificationLocked start");
                updateNotificationLocked();
                LogUtil.info(TAG,"updateInCallNotificationLocked end");
            }
        }
    }

    /**
     * The method of update Notification.
     */
    @Override
    protected void updateNotificationLocked() {
        if (mHandler != null) {
            mHandler.sendEmptyMessage(MSG_PHONE_NOTIFICATION_UPDATE);
        }

    }

    /**
     * The method of update Phone InCall Duration.
     *
     * @param startTime startTime
     *
     */
    public String updatePhoneInCallDuration(long startTime) {
        long currentTime = SystemClock.elapsedRealtime();
        long durationTime = currentTime - startTime;
        SimpleDateFormat simpleDateFormat;
        if (MILLISECOND_IN_HOUR > durationTime) {
            simpleDateFormat = new SimpleDateFormat("mm:ss");
        } else {
            simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
        }
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
        return simpleDateFormat.format(durationTime);
    }

    /**
     * The method of update phone Status.
     */
    public void updatePhoneStatus(String address, BluetoothConst.BtPhoneStatus status) {
        synchronized (mLock) {
            if (STATUS_CONNECTION_CP != mConnectionState) {
                if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE && !mPhoneInCall
                        && null != address && address.equals(mAddress)
                        && mAaInCall) {
                    updatePhoneStatusLocked(true, 0);
                }
            }
            mAddress = address;
            mStatus = status;
        }
    }

    /**
     * The method of update phone Status.
     */
    public void updatePairingRequest(String phoneAddress) {
        LogUtil.info(TAG, "ignore updatePairingRequest!");
        synchronized (mLock) {
            if (null != phoneAddress && phoneAddress.equals(mAddress)
                    && mStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE
                    && !mPhoneInCall && mAaInCall) {
                // Ignore pair request
                // updatePhoneStatusLocked(true);
            }
            mAddress = phoneAddress;
        }
    }

    /**
     * The method of update phone Status, Broadcast via Bluetooth.
     * 
     * @param inCall true answering the call
     * @param state phone state
     * @param callerNumber caller number
     * @param isMultiParty is conference call
     */
    public void updateAaInCall(boolean inCall, int state, String callerNumber,
        boolean isMultiParty) {
        synchronized (mLock) {
            if (STATUS_CONNECTION_AAP == mConnectionState) {
                if (mIsWireLinkType && mIsNeedHandleOffset) {
                    // There is a time difference between the wired AA connection and the Bluetooth
                    // connection. If you are already on a call before the wired AA connection,
                    // you need to deal with the time difference.
                    mIsNeedHandleOffset = false;
                    LogUtil.info(TAG, "updateAaInCall, start mOffset = " + mOffset);
                    mOffset = SystemClock.elapsedRealtime() - mOffset;
                    LogUtil.info(TAG, "updateAaInCall, end mOffset = " + mOffset);
                }
                if (isMultiParty) {
                    mIsInConferenced = true;
                    mIsInMultiCall = false;
                }
                String number = formatCallerNumber(callerNumber);
                if (BluetoothHeadsetClientCall.CALL_STATE_TERMINATED == state) {
                    // Hang up the call. If the current mCallStateHashMap is empty,
                    // the call has all ended.
                    if (mAaInCall && isContainNumberKey(mCallStateHashMap, number)) {
                        mCallStateHashMap.remove(number);
                        mCallOutgoingHashMap.clear();
                        // Prevent all phone IDLE status notifications from being received when
                        // switching conference calls.
                        if (mCallStateHashMap.isEmpty() && (!mIsInConferenced
                            || (isMultiParty && mInCallStartTime == 0))) {
                            LogUtil.info(TAG, "updateAaInCall, Hang up all active call!");
                            resetInfoAfterCallEnds();
                        } else if (mCallStateHashMap.size() == 1) {
                            mIsInMultiCall = false;
                        }
                    }
                } else if (state == BluetoothHeadsetClientCall.CALL_STATE_ALERTING) {
                    // Save outgoing call status.
                    mCallOutgoingHashMap.put(number, state);
                } else if (inCall && !mPhoneInCall && !mAaInCall) {
                    LogUtil.info(TAG, "updateAaInCall, the first call is ACTIVE!");
                    mIsBluetoothCallback = true;
                    if (!mIsInMultiCall) {
                        mCallOutgoingHashMap.clear();
                    }
                    // Connect the call and save the call status.
                    mCallStateHashMap.put(number, state);
                    updatePhoneStatusLocked(true, number);
                    mAaInCall = true;
                }
                if (!isMultiParty && !mIsInConferenced && !mIsInMultiCall
                        && !mCallStateHashMap.isEmpty()
                            && !isContainNumberKey(mCallStateHashMap, number)) {
                    // Scenario: Bluetooth connected, AA not connected.
                    mIsInMultiCall = true;
                }
                if (mIsInMultiCall) {
                    // Save outgoing call status for multi call.
                    if (state == BluetoothHeadsetClientCall.CALL_STATE_ALERTING) {
                        mIsBluetoothCallback = true;
                        mCallOutgoingHashMap.put(number, state);
                    } else if ((isContainNumberKey(mCallStateHashMap, number)
                        && getPhoneStateFromMap(number) != state)) {
                        LogUtil.info(TAG, "updateAaInCall, in MultiCall state change to " + state);
                        // Save switch calls status.
                        mCallStateHashMap.put(number, state);
                    } else if (!isContainNumberKey(mCallStateHashMap, number)
                            && (BluetoothHeadsetClientCall.CALL_STATE_ACTIVE == state
                            || BluetoothHeadsetClientCall.CALL_STATE_HELD == state)) {
                        // Connect the second call.
                        mIsBluetoothCallback = true;
                        mCallStateHashMap.put(number, state);
                        mCallOutgoingHashMap.clear();
                        updateCallTimeAndCallStatus();
                        LogUtil.info(TAG, "updateAaInCall, the second call is ACTIVE!");
                    }
                } else if (isMultiParty && (number != null && !number.isEmpty())
                    && !isContainNumberKey(mCallStateHashMap, number)
                    && BluetoothHeadsetClientCall.CALL_STATE_TERMINATED != state) {
                    mCallStateHashMap.put(number, state);
                }
            } else if (STATUS_CONNECTION_NO_DEVICE == mConnectionState) {
                if (0 == mInCallStartTime && inCall) {
                    mInCallStartTime = SystemClock.elapsedRealtime();
                } else if (!inCall) {
                    mInCallStartTime = 0;
                }
            }
        }
    }

    /**
     * The method of update phone Status.
     *
     * @param phoneStatusList ProjectionPhoneStatus List
     *
     */
    public void updatePhoneStatus(ArrayList<ProjectionPhoneStatus> phoneStatusList) {
        if (null == phoneStatusList) {
            LogUtil.info(TAG, "updatePhoneStatus phoneStatusList is empty or null");
            return;
        }
        boolean inCall = false;
        boolean update = true;
        long duration = 0;
        synchronized (mLock) {
            if (phoneStatusList.size() != 0) {
                ProjectionPhoneStatus lastPhoneStatus = phoneStatusList.get(
                        phoneStatusList.size() - 1);
                mProjectionPhoneStatus.clear();
                mProjectionPhoneStatus.addAll(phoneStatusList);
                if (mIsWireLinkType && !mIsBluetoothConnected) {
                    mOffset = SystemClock.elapsedRealtime();
                }
                LogUtil.info(TAG, "updatePhoneStatus, mIsWireLinkType = " + mIsWireLinkType
                    + ", BluetoothConnect = " + mIsBluetoothConnected + ", mOffset = " + mOffset);
                if (phoneStatusList.size() > 1 && STATUS_CONNECTION_AAP == mConnectionState) {
                    // Traverse the call list to determine if it is currently a conference call.
                    for (ProjectionPhoneStatus phoneStatus : phoneStatusList) {
                        if (PHONE_CONFERENCED == phoneStatus.getPhoneState()) {
                            LogUtil.info(TAG, "updatePhoneStatus, is Conference Call!");
                            mIsInConferenced = true;
                            mIsInMultiCall = false;
                            break;
                        }
                    }
                    if (mIsInConferenced) {
                        // In conference call mode, obtain phone information.
                        String callerNumber = "";
                        for (ProjectionPhoneStatus phoneStatus : phoneStatusList) {
                            callerNumber = formatCallerNumber(phoneStatus.getCallerNumber());
                            if (callerNumber != null && !callerNumber.isEmpty()) {
                                mCallStateHashMap.put(callerNumber,
                                    BluetoothHeadsetClientCall.CALL_STATE_ACTIVE);
                                LogUtil.info(TAG, "updatePhoneStatus, in conference call, "
                                    + "add callerNumber to hashmap!");
                            }
                            if (PHONE_IN_CALL == phoneStatus.getPhoneState()) {
                                lastPhoneStatus = phoneStatus;
                                mCallStatus = getActiveCallInformation(lastPhoneStatus);
                                mInCallStartTime = SystemClock.elapsedRealtime()
                                    - lastPhoneStatus.getCallerDurationSeconds()
                                                * MILLISECOND_IN_SECOND;
                                LogUtil.info(TAG, "updatePhoneStatus, in conference call!"
                                    + updatePhoneInCallDuration(mInCallStartTime));
                            }
                        }
                    } else {
                        mIsInMultiCall = true;
                        // There are multiple calls in the current call list.
                        if (mCallStateHashMap.size() > 1) {
                            for (ProjectionPhoneStatus phoneStatus : phoneStatusList) {
                                // Switch calls to obtain phone information currently in progress.
                                if (PHONE_IN_CALL == phoneStatus.getPhoneState()) {
                                    lastPhoneStatus = phoneStatus;
                                    mCallStatus = getActiveCallInformation(lastPhoneStatus);
                                    mInCallStartTime = SystemClock.elapsedRealtime()
                                        - lastPhoneStatus.getCallerDurationSeconds()
                                            * MILLISECOND_IN_SECOND;
                                    LogUtil.info(TAG, "updatePhoneStatus, Switch call! = "
                                        + updatePhoneInCallDuration(mInCallStartTime));
                                    break;
                                }
                            }
                        } else {
                            mIsPhoneStatusCallback = true;
                            updateCallTimeAndCallStatus();
                        }
                    }
                } else if (STATUS_CONNECTION_AAP == mConnectionState) {
                    mIsInMultiCall = false;
                    mIsInConferenced = false;
                    // Switch from multiple calls or conference calls to a single call.
                    if (!mCallStateHashMap.isEmpty()) {
                        LogUtil.info(TAG, "updatePhoneStatus, change to single call!"
                            + ", DurationSeconds = " + lastPhoneStatus.getCallerDurationSeconds());
                        mInCallStartTime = SystemClock.elapsedRealtime()
                            - lastPhoneStatus.getCallerDurationSeconds()
                                * MILLISECOND_IN_SECOND;
                    }
                }
                LogUtil.info(TAG, "updatePhoneStatus, get phone duration in "
                        + "call! mIsInConferenced = " + mIsInConferenced + ", mIsInMultiCall = "
                        + mIsInMultiCall + ", mInCallStartTime = "
                        + updatePhoneInCallDuration(mInCallStartTime)
                        + ", mCallStateHashMap = " + mCallStateHashMap.size());
                if (mLastPhoneStatus != null
                        && mLastPhoneStatus.hashCode() == lastPhoneStatus.hashCode()) {
                    if (STATUS_CONNECTION_AAP == mConnectionState) {
                        update = false;
                    } else {
                        inCall = false;
                    }
                } else if (PHONE_IN_CALL == lastPhoneStatus.getPhoneState()) {
                    if (STATUS_CONNECTION_CP == mConnectionState) {
                        mCallStatus = getActiveCallInformation();
                        inCall = true;
                        duration = (long) lastPhoneStatus
                                .getCallerDurationSeconds() * MILLISECOND_IN_SECOND;
                    } else if (STATUS_CONNECTION_AAP == mConnectionState) {
                        update = false;
                        if (!mIsInMultiCall && !mIsInConferenced) {
                            mCallStatus = getActiveCallInformation(lastPhoneStatus);
                        }
                        LogUtil.info(TAG, "updatePhoneStatus mCallStatus.");
                    }
                } else if (PHONE_ON_HOLD == lastPhoneStatus.getPhoneState()) {
                    inCall = true;
                    if (STATUS_CONNECTION_AAP == mConnectionState) {
                        if (!mIsInMultiCall && !mIsInConferenced) {
                            mCallStatus = getActiveCallInformation(lastPhoneStatus);
                        }
                        LogUtil.info(TAG, "updatePhoneStatus on Hold!");
                        update = false;
                    }
                } else if (PHONE_INACTIVE == lastPhoneStatus.getPhoneState()) {
                    LogUtil.info(TAG, "updatePhoneStatus PHONE_INACTIVE!");
                    if (STATUS_CONNECTION_AAP == mConnectionState) {
                        update = false;
                    } else {
                        inCall = false;
                    }
                } else {
                    // Don't update phone status during AAP when phone state has other value
                    update = false;
                }
                mLastPhoneStatus = lastPhoneStatus;
            } else {
                if (STATUS_CONNECTION_AAP == mConnectionState) {
                    LogUtil.info(TAG, "updatePhoneStatus do not update for AA!");
                    update = false;
                    resetInfoAfterCallEnds();
                }
            }
            if (update) {
                updatePhoneStatusLocked(inCall, duration);
            }
        }
    }

    private void updateCallTimeAndCallStatus() {
        LogUtil.info(TAG, "updateCallTimeAndCallStatus mIsBluetoothCallback = "
            + mIsBluetoothCallback + ", mIsPhoneStatusCallback = " + mIsPhoneStatusCallback);
        // Used to mark both updatePhoneStatus and updateAaInCall receiving notifications.
        if (mIsBluetoothCallback && mIsPhoneStatusCallback) {
            String callerNumber = "";
            boolean isMultiOutgoing = false;
            if (mProjectionPhoneStatus.isEmpty()) {
                LogUtil.info(TAG, "updateCallTimeAndCallStatus mProjectionPhoneStatus is Empty!");
                return;
            }
            // Traverse the call list to determine if the current call is a outgoing call.
            for (ProjectionPhoneStatus phoneStatus : mProjectionPhoneStatus) {
                callerNumber = formatCallerNumber(phoneStatus.getCallerNumber());
                if (mProjectionPhoneStatus.size() > 1
                        && isContainNumberKey(mCallOutgoingHashMap, callerNumber)) {
                    isMultiOutgoing = true;
                    break;
                }
            }
            LogUtil.info(TAG, 
                    "updateCallTimeAndCallStatus isMultiOutgoing = " + isMultiOutgoing);
            for (ProjectionPhoneStatus phoneStatus : mProjectionPhoneStatus) {
                callerNumber = formatCallerNumber(phoneStatus.getCallerNumber());
                // If the current call is outgoing, retrieve the phone information that is not in
                // mCallOutgoingHashMap;
                if ((isMultiOutgoing && !isContainNumberKey(mCallOutgoingHashMap, callerNumber))
                    || ((mProjectionPhoneStatus.size() > 1
                        && (isContainNumberKey(mCallStateHashMap, callerNumber)
                            && BluetoothHeadsetClientCall.CALL_STATE_ACTIVE 
                                == getPhoneStateFromMap(callerNumber))))) {
                    LogUtil.info(TAG, "updateCallTimeAndCallStatus, is outgoing call!");
                    mLastPhoneStatus = phoneStatus;
                    mInCallStartTime = SystemClock.elapsedRealtime()
                        - mLastPhoneStatus.getCallerDurationSeconds() * MILLISECOND_IN_SECOND
                        - (mIsBluetoothConnected && mIsWireLinkType ? mOffset : 0);
                    mCallStatus = getActiveCallInformation(mLastPhoneStatus);
                    LogUtil.info(TAG, "updateCallTimeAndCallStatus, mInCallStartTime = "
                            + updatePhoneInCallDuration(mInCallStartTime));
                    LogUtil.info(TAG, "updateCallTimeAndCallStatus, mOffset = " + mOffset);
                    mOffset = 0;
                }
            }
            mIsBluetoothCallback = false;
            mIsPhoneStatusCallback = false;
        }
    }

    /**
     * Extract the numbers in the phone number to prevent the presence of
     * special characters; use it as a key to save the phone number.
     *
     * @param callerNumber caller number
     * @return callerNumber
     */
    private String formatCallerNumber(String callerNumber) {
        return (callerNumber != null
                && !callerNumber.isEmpty()) ? PhoneNumberUtils.normalizeNumber(callerNumber) : "";
    }

    /**
     * Determine whether the map contains a phone number. Since the length of the phone number
     * returned by onPhoneStatus is inconsistent with that of Bluetooth broadcast,
     * hashmap.containsKey cannot be used directly.
     *
     * @param hashMap hashMap
     * @param callerNumber caller number
     * @return true contain
     */
    private boolean isContainNumberKey(HashMap<String, Integer> hashMap, String callerNumber) {
        final boolean[] isContainKey = new boolean[1];
        if (hashMap != null && !hashMap.isEmpty() && callerNumber != null
            && !callerNumber.isEmpty()) {
            hashMap.forEach(new BiConsumer<String, Integer>() {
                @Override
                public void accept(String key, Integer value) {
                    if (PhoneNumberUtils.compare(callerNumber, key)) {
                        isContainKey[0] = true;
                    }
                }
            });
        }
        LogUtil.info(TAG, "isContainNumberKey, isContainKey[0] = " + isContainKey[0]
            + ", hashMap = " + (hashMap != null ? hashMap.size() : 0));
        return isContainKey[0];
    }

    /**
     * Get the value of the corresponding phone number in the map. Since the length of the phone
     * number returned by onPhoneStatus is inconsistent with that of the Bluetooth broadcast,
     * hashmap.get cannot be used directly.
     *
     * @param callerNumber callerNumber
     * @return caller state
     */
    private int getPhoneStateFromMap(String callerNumber) {
        final int[] state = { -1 };
        if (!mCallStateHashMap.isEmpty()) {
            mCallStateHashMap.forEach(new BiConsumer<String, Integer>() {
                @Override
                public void accept(String key, Integer value) {
                    if (PhoneNumberUtils.compare(callerNumber, key)) {
                        state[0] = mCallStateHashMap.get(key);
                    }
                }
            });
        }
        LogUtil.info(TAG, "getPhoneStateFromMap, state[0] = " + state[0]);
        return state[0];
    }

    private void resetInfoAfterCallEnds() {
        LogUtil.info(TAG, "resetInfoAfterCallEnds!");
        mAaInCall = false;
        mIsInMultiCall = false;
        mIsInConferenced = false;
        mPhoneInCall = false;
        mCallStateHashMap.clear();
        mInCallStartTime = 0;
        mLastPhoneStatus = null;
        mProjectionPhoneStatus.clear();
        mCallOutgoingHashMap.clear();
        mIsBluetoothCallback = false;
        mIsPhoneStatusCallback = false;
        mOffset = 0;
    }

    /**
     * The method of update Phone Status Locked.
     */
    protected void updatePhoneStatusLocked(boolean inCall, long duration) {
        if (mPhoneInCall != inCall && mHandler != null) {
            mPhoneInCall = inCall;
            mInCallStartTime = mPhoneInCall ? (SystemClock.elapsedRealtime() - duration) : 0;
            LogUtil.info(TAG,"phone Status changed, inCall: "
                    + mPhoneInCall + ", duration: " + duration);
            mHandler.removeMessages(MSG_PHONE_STATE_UPDATE);
            mHandler.sendEmptyMessage(MSG_PHONE_STATE_UPDATE);
            Message msg = mHandler.obtainMessage(MEDIA_NOTIFICATION_UPDATE,
                    inCall ? PHONE_IN_CALL : -1, 0);
            mHandler.sendMessage(msg);
        }
    }

    /**
     * The method of update Phone Status Locked.
     */
    protected void updatePhoneStatusLocked(boolean inCall, String callerNumber) {
        if (mPhoneInCall != inCall && mHandler != null) {
            mPhoneInCall = inCall;
            if (0 == mInCallStartTime && inCall && !mIsInConferenced) {
                if (mProjectionPhoneStatus.size() > 1) {
                    String number = "";
                    for (ProjectionPhoneStatus phoneStatus : mProjectionPhoneStatus) {
                        number = formatCallerNumber(phoneStatus.getCallerNumber());
                        if (number != null && !number.isEmpty() && number.equals(callerNumber)) {
                            mLastPhoneStatus = phoneStatus;
                        }
                    }
                }
                int callDuration
                    = (mLastPhoneStatus != null ? mLastPhoneStatus.getCallerDurationSeconds() : 0);
                mCallStatus = getActiveCallInformation(mLastPhoneStatus);
                mInCallStartTime = SystemClock.elapsedRealtime()
                    - callDuration * MILLISECOND_IN_SECOND
                    - (mIsBluetoothConnected && mIsWireLinkType ? mOffset : 0);
                LogUtil.info(TAG, "updatePhoneStatusLocked, mOffset = " + mOffset
                    + ", CallerDurationSeconds = " + updatePhoneInCallDuration(mInCallStartTime));
            }
            LogUtil.info(TAG,"phone Status changed, inCall: " + mPhoneInCall);
            mHandler.removeMessages(MSG_PHONE_STATE_UPDATE);
            mHandler.sendEmptyMessage(MSG_PHONE_STATE_UPDATE);
            Message msg = mHandler.obtainMessage(MEDIA_NOTIFICATION_UPDATE,
                    inCall ? PHONE_IN_CALL : -1, 0);
            mHandler.sendMessage(msg);
        }
    }

    /**
     * The method of Call Active Status Locked.
     * Is it currently in the Launcher (Home) interface.
     *
     * @param callActive true in the launcher
     */
    public void updateCallActiveState(boolean callActive) {
        synchronized (mLock) {
            if (mCallActive != callActive) {
                mCallActive = callActive;
                LogUtil.info(TAG, "Call Active changed, callActive: " + mCallActive);
                updateNotificationLocked();
                LogUtil.info(TAG, "update Call Active end");
            }
        }
    }

    /**
     * The method of handle Message.
     *
     * @param msg Message
     *
     */
    public void handleMessage(Message msg) {
        synchronized (mLock) {
            switch (msg.what) {
                case MSG_PHONE_STATE_UPDATE:
                    updateNotificationLocked();
                    if (mPhoneInCall && mHandler != null) {
                        mHandler.sendEmptyMessageDelayed(MSG_PHONE_STATE_UPDATE,
                                INCALL_TIME_UPDATE_DELAY);
                    }
                    break;
                case MSG_PHONE_NOTIFICATION_UPDATE:
                    if (initFailed) {
                        LogUtil.info(TAG, "Can not update Notification due to init failed");
                        return;
                    }
                    if (mPhoneInCall && !mScreenFocused && mCallActive && !mDisconnect) {

                        if (0 == mImageViewRes) {
                            LogUtil.info(TAG, "Can not show Phone Notification");
                            if (null != mRemoteViews) {
                                mNotificationManager.removeStatusBarInfoView(mRemoteViews);
                            }
                        } else {
                            if (null == mRemoteViews || isNeedRebuildRemoteViews()) {
                                if (STATUS_CONNECTION_CP == mConnectionState) {
                                    mRemoteViews = new RemoteViews(
                                        mContext.getPackageName(), mCpLayoutId);
                                } else if (STATUS_CONNECTION_AAP == mConnectionState) {
                                    mRemoteViews = new RemoteViews(
                                        mContext.getPackageName(), mAaLayoutId);
                                }
                                mLastCreateTime = SystemClock.elapsedRealtime();
                            }
                            if (null != mRemoteViews) {
                                mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick, mPendingIntent);
                                mRemoteViews.setImageViewResource(mImageViewResId, mImageViewRes);
                                String durationTime = updatePhoneInCallDuration(mInCallStartTime);
                                List<Integer> parameters = mNotificationManager.getParametersByType(
                                    NotificationManager.NotificationType.NOTIFICATION_TYPE_PHONE);
                                mRemoteViews.setTextViewText(mTextViewResId, mCallStatus);
                                mRemoteViews.setTextViewText(mTextViewTimeId, durationTime);
                            }
                            mNotificationManager.addStatusBarInfoView(mRemoteViews, PHONE_PRIORITY);
                            mNotificationShowing = true;
                        }

                    } else if (mNotificationShowing) {
                        LogUtil.info(TAG, "handleMessage, removeStatusBarInfoView");
                        mNotificationManager.removeStatusBarInfoView(mRemoteViews);
                        mNotificationShowing = false;
                        mRemoteViews = null;
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Recreate RemoteViews every 5 mins for CACDF-93366.
     * The remote view size is increasing when mRemoteViews.setxxx is called, so we need recreate RM every 5 minutes.
     * If return true, you need recreate remoteviews.
     */
    private boolean isNeedRebuildRemoteViews() {
        long curTime = SystemClock.elapsedRealtime();
        boolean ret = false;
        if (MILLISECOND_IN_5_MINS < (curTime - mLastCreateTime)) {
            if (null != mRemoteViews) {
                mNotificationManager.removeStatusBarInfoView(mRemoteViews);
                LogUtil.info(TAG, "isNeedRebuildRemoteViews need get Rebuild Remote View");
            }
            ret = true;
        }
        return ret;
    }

    /**
     * Provide the same level of metadata as your native interface for CACAQ-15522.
     * @param projectionPhoneStatus : the phone status projection.
     * @return phoneContactName : if have name return name, else return number.
     */
    private String getActiveCallInformation(ProjectionPhoneStatus projectionPhoneStatus) {

        String phoneContactName = "";
        if (projectionPhoneStatus != null) {
            LogUtil.info(TAG, "updatePhoneStatus md phone state: "
                + projectionPhoneStatus.getPhoneState());
            String callerId = projectionPhoneStatus.getCallerId();
            String callerNumber = projectionPhoneStatus.getCallerNumber();
            if (callerId != null && !callerId.isEmpty()) {
                phoneContactName = callerId;
            } else if (callerNumber != null && !callerNumber.isEmpty()) {
                phoneContactName = callerNumber;
            } else {
                LogUtil.error(TAG, "callerId and callerNumber are both null");
            }
        }
        return phoneContactName;
    }

    /**
     * as the above method, this method is for CP.
     * @return phoneContactName
     */
    private String getActiveCallInformation() {
        String phoneContactName = "";
        String iphoneName = VehicleDataProvider.getInstance(mContext).getIphoneName();
        LogUtil.info(TAG, "iphoneName: " + iphoneName);
        if (iphoneName != null) {
            phoneContactName = iphoneName;
        } else {
            LogUtil.error(TAG, "iphone is no number or name");
        }
        return phoneContactName;
    }

    /**
     * Update Bluetooth connection status.
     *
     * @param isConnected true Bluetooth is connected
     */
    public void updateBluetoothConnectState(boolean isConnected) {
        if (isConnected) {
            LogUtil.info(TAG, "updateBluetoothConnectState, connect wire link!");
            mIsBluetoothConnected = true;
            if (mIsWireLinkType && mLastPhoneStatus != null) {
                mIsNeedHandleOffset = true;
            }
        } else {
            LogUtil.info(TAG, "updateBluetoothConnectState, disconnect wire link!");
            mIsBluetoothConnected = false;
        }
    }

    /**
     * Set connection method.
     *
     * @param isWireLinkType true wired connection
     */
    public void setLinkType(boolean isWireLinkType) {
        mIsWireLinkType = isWireLinkType;
    }
}
