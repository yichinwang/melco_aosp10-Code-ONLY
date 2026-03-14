/**
 * @file        DeviceMirroringServiceManager.java
 * @brief       This file handle all call related interactions between DMM.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorPhoneStatusListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @brief This file handle all call related interactions between DMM.
 */
public class DeviceMirroringServiceManager {

    /**
     * Instance for the String Tag.
     */
    private static final String TAG = "DeviceMirroring";
    /**
     * String constant for package name of Device Mirror Manager
     */
    private static final String DEVICE_MIRROR_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * String constant holding DeviceMirrorManager package name
     */
    private static final String DEVICE_MIRROR_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_STATUS = "status : ";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DATA_NULL = "mCallData is null";

    /**
     * Variable used to denote DeviceMirrorManager.
     */
    private DeviceMirrorManager mDeviceMirrorManager;

    /**
     * Saves the Context.
     */
    private Context mContext = null;

    /**
     * For PhoneServiceManager callbacks
     */
    private IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * PhoneServiceUtilities instance.
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Instance of CallData
     */
    private CallData mCallData = new CallData();

    /**
     * Variable to store the call duration in milliseconds
     */
    private long mDuration;

    /**
     * Variable to store the mute status.
     */
    private boolean mMuteStatus;

    /**
     * Contains the call status
     */
    private int mCallStatus = PhoneServiceConstants.DmmCallStatus.INVALID_CALL;

    /**
     * Member variable is used to keep the instance of ServiceConnection for DeviceMirrorManager
     */
    private ServiceConnection mDeviceMirrorConnection = new ServiceConnection() {

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *                 now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            DeviceMirrorManager.setBinder(service);
            mDeviceMirrorManager = DeviceMirrorManager.getInstance();
            mDeviceMirrorManager.registerPhoneStatusListener(mDeviceMirrorPhoneStatusListener);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceMirrorManager : onServiceConnected");
            mLogUtility.info(PhoneServiceLogIds.DMSM_ON_SERVICE_CONNECTED);
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            if (mDeviceMirrorManager != null) {
                mDeviceMirrorManager.unregisterPhoneStatusListener(mDeviceMirrorPhoneStatusListener);
            }
            mDeviceMirrorManager = null;
            mLogUtility.info(PhoneServiceLogIds.DMSM_ON_SERVICE_DISCONNECTED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceMirrorManager : onServiceDisconnected");
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Interface used to get the Phone status when the connected for projection.
     */
    private DeviceMirrorPhoneStatusListener mDeviceMirrorPhoneStatusListener = new DeviceMirrorPhoneStatusListener() {

        /**
         * @brief Method used to get the value when the phone status changes.
         * @param status : Status of for the same. PHONE_READY : 18
         *               PHONE_DISCONNECTED : 19 INCOMING_CALL : 20
         *               OUTGOING_CALL : 21 CALL_ACTIVATED : 22
         *               CALL_HELD : 23 CALL_ENDED : 24
         */
        @Override
        public void onPhoneStatusChanged(int status) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "onPhoneStatusChanged status : " + status);
            mLogUtility.info(PhoneServiceLogIds.DMSM_ON_PHONE_STATUS, status);
            mCallStatus = status;
            createCallData(status);
            sendCallBacksToHmi();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to get the phone name.
         * @param name : Name of the phone.
         */
        @Override
        public void onNotifyPhoneName(String name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onNotifyPhoneName name : " + name);
            mLogUtility.info(PhoneServiceLogIds.DMSM_ON_PHONE_NAME, "name : " + name);
            setPhoneName(name);
            sendCallBacksToHmi();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used get the phone number
         * @param num : Number for the phone.
         */
        @Override
        public void onNotifyPhoneNumber(String num) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onNotifyPhoneNumber number : " + num);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.DMSM_ON_PHONE_NUMBER,
                    "number : " + num, Log.INFO);
            setPhoneNumber(num);
            sendCallBacksToHmi();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to get the call time.
         * @param seconds : Duration of the call.
         */
        @Override
        public void onNotifyPhoneCallTime(long seconds) {
            TraceLog.entryLog();
            mDuration = seconds;
            if (mDeviceServiceStatus != null) {
                mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                        .NOTIFY_CALL_DURATION_CP, new Bundle());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to Notify mute status.
         * @param status : Contains the mute status.
         */
        @Override
        public void onNotifyPhoneMuteStatus(int status) {
            TraceLog.entryLog();
            if (status == PhoneServiceConstants.DmmCallMuteStatus.MUTE) {
                mMuteStatus = true;
            } else {
                mMuteStatus = false;
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_STATUS + status);
            mLogUtility.info(PhoneServiceLogIds.DMSM_ON_MUTE_STATUS_CHANGE, LOG_STATUS
                    + status);
            if (mDeviceServiceStatus != null) {
                Bundle bundle = new Bundle();
                bundle.putInt(PhoneServiceConstants.BUNDLE_INT_MICMUTE_STATUS, status);
                mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                        .NOTIFY_MIC_MUTE_STATUS, bundle);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Default constructor of PhoneServiceManager.
     */
    private DeviceMirroringServiceManager() {
        TraceLog.entryLog();
        //Default constructor for DeviceMirroringServiceManager.
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for DeviceMirroringServiceManager
     * @param context : Instance of Context.
     */
    public DeviceMirroringServiceManager(Context context, IDeviceManagerServiceStatus deviceServiceStatus) {
        TraceLog.entryLog();
        mPhoneServiceUtilities = new PhoneServiceUtilities(context);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mDeviceServiceStatus = deviceServiceStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind DMM service.
     * @param context : Instance of Context.
     */
    public void bindDeviceMirroringService(@NonNull Context context) {
        TraceLog.entryLog();
        if (mDeviceMirrorManager == null) {
            Intent intent = new Intent();
            intent.setClassName(DEVICE_MIRROR_PACKAGE_NAME, DEVICE_MIRROR_SERVICE_NAME);
            boolean bindServiceStatus = context.bindService(intent, mDeviceMirrorConnection, Context
                    .BIND_AUTO_CREATE);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "bindServiceStatus = "
                    + bindServiceStatus);
            mLogUtility.info(PhoneServiceLogIds.DMSM_BIND_STATUS, bindServiceStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to accept / reject incoming call.
     * @param status : Accept - 0 / Reject - 1.
     */
    public void setPhoneHookStatus(int status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMSM_SET_PHONE_HOOK_STATUS, status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneHookStatus = " + status);
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.setPhoneHookStatus(status);
        } else {
            mLogUtility.info(PhoneServiceLogIds.DMSM_DEVICE_MIRROR_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "DMSM setPhoneHookStatus mDeviceMirrorManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set hold status for a call.
     * @param status : Hold - 1 / UnHold - 0.
     */
    public void setPhoneHoldStatus(int status, int touchEvent) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMSM_SET_PHONE_HOLD_STATUS, status);
        mLogUtility.info(PhoneServiceLogIds.PSM_UNHOLD_CALL_IS_CARPLAY_DATA_TOUCH,
                touchEvent);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneHoldStatus = " + status);
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.setPhoneCallHoldStatus(status, touchEvent);
        } else {
            mLogUtility.info(PhoneServiceLogIds.DMSM_DEVICE_MIRROR_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "DMSM setPhoneHoldStatus mDeviceMirrorManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set mute status for a call.
     * @param status : Mute - 1 / UnMute - 0.
     */
    public void setPhoneMuteStatus(int status, int event) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMSM_SET_PHONE_MUTE_STATUS, status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneMuteStatus = " + status);
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.setPhoneCallMuteStatus(status, event);
        } else {
            mLogUtility.info(PhoneServiceLogIds.DMSM_DEVICE_MIRROR_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "DMSM setPhoneMuteStatus mDeviceMirrorManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dial to CarPlay device.
     * @param number : Number need to dial.
     */
    public void dial(String number) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMSM_DIAL_TO_CAR_PLAY);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.DMSM_SET_DIAL_TO, number, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "dial to : " + number);
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.dialTo(number);
        } else {
            mLogUtility.info(PhoneServiceLogIds.DMSM_DEVICE_MIRROR_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "DMSM dial mDeviceMirrorManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to end call.
     * @param touchEvent : touch event.
     */
    public void endPhone(int touchEvent) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMSM_END_CALL_TRIGGERED);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "endCall triggered");
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.endPhoneCall(touchEvent);
        } else {
            mLogUtility.info(PhoneServiceLogIds.DMSM_DEVICE_MIRROR_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "endPhone mDeviceMirrorManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send call backs to HMI
     */
    public void notifyCpCall() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMM_NOTIFY_CP_CALL_ENTRY);
        List<CallData> callDataListCp = getCallDataListToNotify();
        if (callDataListCp != null && !callDataListCp.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " DMM sendCallBacksToHmi");
            mLogUtility.info(PhoneServiceLogIds.DMM_SEND_CALL_BACK_TO_HMI);
            sendCallBacksToHmi();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " DMM callDataListCp null");
            mLogUtility.warn(PhoneServiceLogIds.DMM_CALLDATALISTCP_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send call backs to HMI
     */
    public void sendCallBacksToHmi() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneServiceLogIds.DMSM_SEND_CALL_BACK_TO_HMI, mCallStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallStatus : " + mCallStatus);
        if (mCallStatus != PhoneServiceConstants.DmmCallStatus.PHONE_READY
                && mDeviceServiceStatus != null) {
            mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants
                        .NotificationType.NOTIFY_CALL_STATUS_CP, new Bundle());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the list of calls to HMI and store the call list.
     * @return List&lt;CallData&gt;: call list
     */
    public List<CallData> getCallDataListToNotify() {
        TraceLog.entryLog();
        List<CallData> callDataList = getCallListForHmi();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callDataList : " + callDataList);
        mLogUtility.info(PhoneServiceLogIds.DMSM_GET_CALL_LIST_TO_HMI, callDataList.toString());
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Method for getting active call ID
     * @return int CurrentActiveCall Id will be returned
     */
    public int getCurrentActiveCallId() {
        int currentActiveCallId = PhoneServiceConstants.INVALID_CALL_ID;
        if (mCallData != null) {
            currentActiveCallId = mCallData.getCallId();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_DATA_NULL);
            mLogUtility.warn(PhoneServiceLogIds.DMSM_GCACI_CALL_DATA_NULL);
        }
        mLogUtility.info(PhoneServiceLogIds.DMSM_GET_CURRENT_ACTIVE_CALL_ID, currentActiveCallId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "currentActiveCallId : " + currentActiveCallId);
        return currentActiveCallId;
    }

    /**
     * @brief Method getting Call duration
     * @return long : CallDuration will be returned
     */
    public long getCallDuration() {
        return mDuration;
    }

    /**
     * @brief Method getting Call mute status
     * @return boolean : Call mute status will be returned
     */
    public boolean getMuteStatus() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mMuteStatus : " + mMuteStatus);
        mLogUtility.info(PhoneServiceLogIds.DMSM_GET_MUTE_STATUS, "mMuteStatus : "
                + mMuteStatus);
        return mMuteStatus;
    }

    /**
     * @brief Function which returns call list to be displayed in HMI based on status
     * @return List&lt;CallData&gt; : callData list
     */
    private List<CallData> getCallListForHmi() {
        TraceLog.entryLog();
        List<CallData> callList = new ArrayList<>();
        if (mCallStatus != PhoneServiceConstants.DmmCallStatus.PHONE_DISCONNECTED
                && mCallStatus != PhoneServiceConstants.DmmCallStatus.PHONE_READY
                && mCallStatus != PhoneServiceConstants.DmmCallStatus.INVALID_CALL) {
            if (mCallData != null) {
                callList.add(mCallData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_DATA_NULL);
                mLogUtility.warn(PhoneServiceLogIds.DMSM_GCLFH_MCALL_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallStatus : "
                    + mCallStatus);
            mLogUtility.info(PhoneServiceLogIds.DMSM_GET_CALL_LIST_FOR_HMI_CALL_STATUS,
                    mCallStatus);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList : " + callList);
        mLogUtility.info(PhoneServiceLogIds.DMSM_GET_CALL_LIST_FOR_HMI, callList.toString());
        TraceLog.exitLog();
        return callList;
    }

    /**
     * @brief Method used to create or update the callData
     * @param status : Status of for the same. PHONE_READY : 18
     *               PHONE_DISCONNECTED : 19 INCOMING_CALL : 20
     *               OUTGOING_CALL : 21 CALL_ACTIVATED : 22
     *               CALL_HELD : 23 CALL_ENDED : 24
     */
    public void createCallData(int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_STATUS + status);
        mLogUtility.info(PhoneServiceLogIds.DMSM_CREATE_CALL_DATA_FOR_STATUS, status);
        if (status == PhoneServiceConstants.DmmCallStatus.PHONE_READY) {
            mCallData = new CallData();
            mCallData.setCarPlayStatus(true);
            mCallData.setDeviceId("");
            mCallData.setCallName("");
            mCallData.setCallNumber("");
            mCallData.setTelecomCallId("");
            mDuration = PhoneServiceConstants.CALL_DURATION_ZERO;
        } else if (status == PhoneServiceConstants.DmmCallStatus.PHONE_DISCONNECTED) {
            mCallData = new CallData();
            mDuration = PhoneServiceConstants.CALL_DURATION_ZERO;
            mCallData.setDeviceId("");
            mCallData.setCallName("");
            mCallData.setCallNumber("");
            mCallData.setTelecomCallId("");
            mCallData.setCarPlayStatus(true);
            mCallData.setCallId(PhoneServiceConstants.INVALID_CALL_ID);
        } else {
            if (mCallData.getCallId() == PhoneServiceConstants.INVALID_CALL_ID) {
                mCallData.setCallId(generateRandomValue());
                mCallData.setDeviceId("");
                mCallData.setTelecomCallId("");
                mCallData.setCarPlayStatus(true);
            }
            mCallData.setCallStatus(convertCallStatusForHmi(status));
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallData : " + mCallData);
        if (mCallData != null) {
            mLogUtility.info(PhoneServiceLogIds.DMSM_CREATE_CALL_DATA, mCallData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.DMSM_CREATE_CALL_DATA_NAME_AND_NUM,
                    mCallData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                    + mCallData.callDataValues());
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to create or update the callData
     * @param status : Contains the call status of DMM
     * @return int: Return the converted call status
     */
    public int convertCallStatusForHmi(int status) {
        TraceLog.entryLog();
        int convertedStatus = PhoneServiceConstants.DmmCallStatus.INVALID_CALL;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DMM status : " + status);
        mLogUtility.info(PhoneServiceLogIds.DMSM_CONVERT_CALL_STATUS_FOR_HMI_DMM_STATUS, status);
        switch (status) {
            case PhoneServiceConstants.DmmCallStatus.OUTGOING_CALL:
                convertedStatus = CallData.CALL_STATE_DIALING;
                break;

            case PhoneServiceConstants.DmmCallStatus.CALL_ACTIVED:
                convertedStatus = CallData.CALL_STATE_ACTIVE;
                break;

            case PhoneServiceConstants.DmmCallStatus.INCOMING_CALL:
                convertedStatus = CallData.CALL_STATE_INCOMING;
                break;

            case PhoneServiceConstants.DmmCallStatus.CALL_HELD:
                convertedStatus = CallData.CALL_STATE_HOLD;
                break;

            case PhoneServiceConstants.DmmCallStatus.CALL_ENDED:
                convertedStatus = CallData.CALL_STATE_TERMINATED;
                break;
            default:
                break;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DM status : " + convertedStatus);
        mLogUtility.info(PhoneServiceLogIds.DMSM_CONVERT_CALL_STATUS_FOR_HMI_DM_STATUS,
                convertedStatus);
        TraceLog.exitLog();
        return convertedStatus;
    }

    /**
     * @brief Method used to generate random number
     * @return int: Return the random value
     */
    public int generateRandomValue() {
        TraceLog.entryLog();
        int min = PhoneServiceConstants.DMM_CALL_ID_MIN;
        int max = PhoneServiceConstants.DMM_CALL_ID_MAX;

        Random random;
        int value = PhoneServiceConstants.DEFAULT_RANDOM_VALUE;
        try {
            random = SecureRandom.getInstanceStrong();
            if (random != null) {
                value = random.nextInt(max - min + PhoneServiceConstants.DMM_CALL_ID_ADD_VALUE) + min;
            }
        } catch (NoSuchAlgorithmException exception) {
            mLogUtility.error(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_MIRRORING_NO_SUCH_ALGORITHM_EXCEPTION,
                     exception.getMessage());
            throw new IllegalArgumentException(exception);
        }
        return value;
    }

    /**
     * @brief Method used to set the caller name
     * @param name : Contains the caller name.
     */
    public void setPhoneName(String name) {
        TraceLog.entryLog();
        mCallData.setCallName(name);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the caller number
     * @param number : Contains the caller number.
     */
    public void setPhoneNumber(String number) {
        TraceLog.entryLog();
        mCallData.setCallNumber(number);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get cp favorite list
     * @return List&lt;FavoriteContactData &gt : Carplay favorite list
     */
    public List<FavoriteContactData> getCpFavoriteList() {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("DMSM getCpFavoriteList");
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        mLogUtility.info(PhoneServiceLogIds.DSMM_CP_FAVORITE_LIST, "method to get cp favorite list");
        if (mDeviceMirrorManager != null) {
            List<FavoriteListItem> favoriteListItems = mDeviceMirrorManager.getCpFavoriteList();
            if (favoriteListItems != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "favoriteListItems size " + favoriteListItems.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "favoriteListItems " + favoriteListItems.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.DSMM_CP_FAVORITE_LIST,
                        favoriteListItems.toString(), Log.INFO);
                for (FavoriteListItem favoriteItem : favoriteListItems) {
                    if (favoriteItem != null) {
                        FavoriteContactData favoriteContactData = new FavoriteContactData();
                        favoriteContactData.setContactType(favoriteItem.getContactType());
                        favoriteContactData.setContactNumber(favoriteItem.getContactNumber());
                        favoriteContactData.setDisplayName(favoriteItem.getDisplayName());
                        favoriteContactDataList.add(favoriteContactData);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getContactType " + favoriteItem.getContactType());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getContactNumber " + favoriteItem.getContactNumber());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getDisplayName " + favoriteItem.getDisplayName());

                    } else {
                        mLogUtility.warn(PhoneServiceLogIds.DSMM_CP_FAVORITE_LIST_ITEM_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "favoriteListItems null ");
            }

        }
        return favoriteContactDataList;
    }

    /**
     * @brief Method to get cp recent list
     * @return List&lt;RecentData &gt : Carplay recent list
     */
    public List<RecentData> getCpRecentList() {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("DMSM getCpRecentList");
        List<RecentData> recentDataList = new ArrayList<>();
        mLogUtility.info(PhoneServiceLogIds.DSMM_CP_RECENT_LIST, "method to get cp recent list");
        if (mDeviceMirrorManager != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "recentListItems ");
            List<RecentListItem> recentListItems = mDeviceMirrorManager.getCpRecentList();
            if (recentListItems != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "recentListItems size " + recentListItems.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "recentListItems " + recentListItems.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.DSMM_CP_RECENT_LIST,
                        recentListItems.toString(), Log.INFO);
                for (RecentListItem recentListItem : recentListItems) {
                    if (recentListItem != null) {
                        RecentData recentData = new RecentData();
                        recentData.setRecentCallDate(recentListItem.getCallDate());
                        recentData.setRecentContactName(recentListItem.getContactName());
                        recentData.setRecentContactNumber(recentListItem.getContactNumber());
                        recentData.setRecentCallLogCount(String.valueOf(recentListItem.getCallLogCount()));
                        recentData.setRecentCallDateTime(String.valueOf(recentListItem.getCallDateTime()));
                        recentData.setRecentCallType(String.valueOf(recentListItem.getCallType()));
                        recentDataList.add(recentData);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getCallDate " + recentListItem.getCallDate());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getContactName " + recentListItem.getContactName());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getContactNumber " + recentListItem.getContactNumber());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getCallLogCount " + recentListItem.getCallLogCount());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getCallDateTime " + recentListItem.getCallDateTime());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "getCallType " + recentListItem.getCallType());

                    } else {
                        mLogUtility.warn(PhoneServiceLogIds.DSMM_CP_RECENT_LIST_ITEM_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "recentListItems null ");
            }
        }
        return recentDataList;
    }

    /**
     * @brief Method to start cp widget call
     * @param type :0/1 to represent call from favorite/recent
     * @param row : item position
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
        if (mDeviceMirrorManager != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "type " + type + "row " + row);
            mLogUtility.info(PhoneServiceLogIds.DSMM_CP_CALL,
                    "type " + type + "row " + row);
            mDeviceMirrorManager.startCpPhoneCallFromWidget(type, row);
        }
    }

    /**
     * @brief Method used to reset the call details
     */
    public void resetCallDetails() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "resetCallDetails()");
        mLogUtility.info(PhoneServiceLogIds.DMSM_RESET_CALL_DETAILS);
        if (mCallData != null) {
            mDuration = PhoneServiceConstants.CALL_DURATION_ZERO;
            mCallData.setDeviceId("");
            mCallData.setCallName("");
            mCallData.setCallNumber("");
            mCallData.setTelecomCallId("");
            mCallData.setCarPlayStatus(true);
            mCallData.setCallId(PhoneServiceConstants.INVALID_CALL_ID);
            mCallData.setCallStatus(PhoneServiceConstants.INVALID_CALL_ID);
            mCallStatus = PhoneServiceConstants.DmmCallStatus.INVALID_CALL;
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_DATA_NULL);
            mLogUtility.warn(PhoneServiceLogIds.DMSM_RCD_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }
}
