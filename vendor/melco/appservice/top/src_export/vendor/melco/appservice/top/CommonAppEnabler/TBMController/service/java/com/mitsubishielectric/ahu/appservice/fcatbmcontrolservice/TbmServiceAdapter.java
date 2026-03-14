/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISubscriptionChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IWiFiStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IDeviceListChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISignalStatusChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;

import com.fca.uconnect.managers.ITBMController;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Created by Andriy Khulap on 12-JUL-2019
 *
 * Helper (manager) class to access to TBM Service
 */
public final class TbmServiceAdapter {
    private ITbmService mService;
    private final RemoteCallbackList<ICallStateChangeCallback> mCallStateChangeCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<ISubscriptionChangeCallback> mSubscriptionChangeCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IWiFiStateChangeCallback> mWiFiStateChangeCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IDeviceListChangeCallback> mIDeviceListChangeCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<ISignalStatusChangeCallback> mSignalStatusChangeCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IErrorCallBack> mErrorCallBackList = new RemoteCallbackList<>();

    private final Object mNotificationBroadcastingMonitor = new Object();

    private boolean mCallStateChangeCallbackRegistered = false;
    private boolean mSubscriptionChangeCallbackRegistered = false;
    private boolean mWiFiStateChangeCallbackRegistered = false;
    private boolean mDeviceListChangeCallbackRegistered = false;
    private boolean mSignalStatusChangeCallbackRegistered = false;
    private boolean mErrorCallBackRegistered = false;

    private static Map<Integer, ECallType> callTypeMap;
    private static Map<Integer, ECallStatus> callStatusMap;
    static {
        callTypeMap = new HashMap();
        callTypeMap.put(ITBMController.TYPE_CALL_NoCall, ECallType.TYPE_CALL_NO_CALL);
        callTypeMap.put(ITBMController.TYPE_CALL_ASSIST, ECallType.TYPE_CALL_ASSIST);
        callTypeMap.put(ITBMController.TYPE_CALL_Concierge, ECallType.TYPE_CALL_CONCIERGE);
        callTypeMap.put(ITBMController.TYPE_CALL_ECall, ECallType.TYPE_CALL_ECALL);
        callTypeMap.put(ITBMController.TYPE_CALL_Callback, ECallType.TYPE_CALL_CALLBACK);
        callTypeMap.put(ITBMController.TYPE_CALL_ACNCall, ECallType.TYPE_CALL_ACNCALL);
        callTypeMap.put(ITBMController.TYPE_CALL_ASSIST_1, ECallType.TYPE_CALL_ASSIST_1);
        callTypeMap.put(ITBMController.TYPE_CALL_ASSIST_2, ECallType.TYPE_CALL_ASSIST_2);
        callTypeMap.put(ITBMController.TYPE_CALL_ASSIST_3, ECallType.TYPE_CALL_ASSIST_3);
        callTypeMap.put(ITBMController.TYPE_CALL_ASSIST_4, ECallType.TYPE_CALL_ASSIST_4);
        callTypeMap.put(ITBMController.TYPE_CALL_SNA, ECallType.TYPE_CALL_SNA);
        callTypeMap.put(ITBMController.TYPE_CALL_IVA, ECallType.TYPE_CALL_IVA);

        callStatusMap = new HashMap();
        callStatusMap.put(ITBMController.STATE_CALL_NOT_AVAILABLE, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        callStatusMap.put(ITBMController.STATE_CALL_IDLE, ECallStatus.STATE_CALL_IDLE);
        callStatusMap.put(ITBMController.STATE_CALL_DIALING, ECallStatus.STATE_CALL_DIALING);
        callStatusMap.put(ITBMController.STATE_CALL_ATTEMPT_FAIL, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        callStatusMap.put(ITBMController.STATE_CALL_CALL_ESTABLISHED, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        callStatusMap.put(ITBMController.STATE_CALL_FAIL, ECallStatus.STATE_CALL_CALL_FAIL);
        callStatusMap.put(ITBMController.STATE_CALL_ENDED, ECallStatus.STATE_CALL_CALL_ENDED);
        callStatusMap.put(ITBMController.STATE_CALL_CALLBACK_WAIT, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        callStatusMap.put(ITBMController.STATE_CALL_INCOMING_CALL, ECallStatus.STATE_CALL_INCOMING_CALL);
        callStatusMap.put(ITBMController.STATE_CALL_LOADING, ECallStatus.STATE_CALL_LOADING);
        callStatusMap.put(ITBMController.STATE_CALL_MENU, ECallStatus.STATE_CALL_MENU);
        callStatusMap.put(ITBMController.STATE_CALL_AUTO_BCALL_LOADING, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
        callStatusMap.put(ITBMController.STATE_CALL_CALL_UPGRADE, ECallStatus.STATE_CALL_CALL_UPGRADE);
        callStatusMap.put(ITBMController.STATE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
    }
    private Set<Map.Entry<Integer, ECallType>> callTypeSet = callTypeMap.entrySet();
    private Set<Map.Entry<Integer, ECallStatus>> callStatusSet = callStatusMap.entrySet();

    private int mCachedCallType = ITBMController.TYPE_CALL_NoCall;
    private int mCachedCallStatus = ITBMController.STATE_CALL_NOT_AVAILABLE;
    private boolean mCachedCallProvisioningStatus;
    private String mCachedWiFiSSID = "";
    private String mCachedWiFiPassword = "";
    private int mCachedWiFiSts = ITBMController.WIFI_STS_SNA;
    private String[] mCachedDeviceList = new String[0];
    private int mCachedLTEStatus = ITBMController.STATE_LTE_UNKNOWN;
    private int mCachedSigStat = ITBMController.SIGNAL_STRENGTH_LEVEL_SNA;
    private int mCachedBubFailSts = 0;
    private boolean mCachedGpsFailSts;
    private boolean mCachedEcallFailSts;
    private boolean mCachedWifiFailSts;
    private boolean mCachedSystemFailSts;

    private IFcaCallStateChange mCallStateChangeCallback = new IFcaCallStateChange.Stub() {

        /**
        * Sends callback notifications to all the subscriptors
        *
        * @param callType call type
        * @param status call status
        *
        */
        public void onCallStateChanged(ECallType callType, ECallStatus status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_CALL_STATE_CHANGED);

                mCachedCallType = ITBMController.TYPE_CALL_NoCall;
                mCachedCallStatus = ITBMController.STATE_CALL_NOT_AVAILABLE;

                for (Map.Entry<Integer, ECallType> pair : callTypeSet) {
                    if (pair.getValue() == callType) {
                        mCachedCallType = pair.getKey();
                        break;
                    }
                }

                for (Map.Entry<Integer, ECallStatus> pair : callStatusSet) {
                    if (pair.getValue() == status) {
                        mCachedCallStatus = pair.getKey();
                        break;
                    }
                }

                int i = mCallStateChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mCallStateChangeCallbackList.getBroadcastItem(i).
                                onCallStateChanged(mCachedCallType, mCachedCallStatus, 0);
                    } catch (RemoteException e) {
                    }
                }
                mCallStateChangeCallbackList.finishBroadcast();
            }
        }
    };

    private IFcaSubscriptionChange mSubscriptionChangeCallback = new IFcaSubscriptionChange.Stub() {

        /**
        * Sends callback notifications to all the subscriptors
        *
        * @param status subscription change status
        *
        */
        public void onCallProvisioningChanged(boolean status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_CALL_PROVISIONING_CHANGED);

                mCachedCallProvisioningStatus = status;

                int i = mSubscriptionChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mSubscriptionChangeCallbackList.getBroadcastItem(i).onCallProvisioningChanged(status);
                    } catch (RemoteException e) {
                    }
                }
                mSubscriptionChangeCallbackList.finishBroadcast();
            }
        }
    };

    private IFcaWiFiStateChange mWiFiStateChangeCallback = new IFcaWiFiStateChange.Stub() {

        public void onWiFiSSIDChanged(String ssid) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_WIFI_SSID_CHANGED);

                mCachedWiFiSSID = ssid;

                int i = mWiFiStateChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mWiFiStateChangeCallbackList.getBroadcastItem(i).onWiFiSSIDChanged(ssid);
                    } catch (RemoteException e) {
                    }
                }
                mWiFiStateChangeCallbackList.finishBroadcast();
            }
        }

        public void onWiFiPasswordChanged(String password){
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_WIFI_PASSWORD_CHANGED);

                mCachedWiFiPassword = password;

                int i = mWiFiStateChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mWiFiStateChangeCallbackList.getBroadcastItem(i).onWiFiPasswordChanged(password);
                    } catch (RemoteException e) {
                    }
                }
                mWiFiStateChangeCallbackList.finishBroadcast();
            }
        }

        public void onWiFiStsChanged(EWifiStatus status) {
          if(status == null) {
              return;
          }
          synchronized(mNotificationBroadcastingMonitor) {
              MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                    FcaTbmControlServiceLog.LOG_ID_TBM_ON_WIFI_STS_CHANGED);

              switch (status)
              {
                case WIFI_STS_OFF:
                  mCachedWiFiSts = ITBMController.WIFI_STS_OFF;
                  break;
                case WIFI_STS_ON:
                  mCachedWiFiSts = ITBMController.WIFI_STS_ON;
                  break;
                default:
                  mCachedWiFiSts = ITBMController.WIFI_STS_SNA;
                  break;
              }
              int i = mWiFiStateChangeCallbackList.beginBroadcast();
              while (i > 0) {
                  i--;
                  try {
                      mWiFiStateChangeCallbackList.getBroadcastItem(i).
                            onWiFiStsChanged(mCachedWiFiSts);
                  } catch (RemoteException e) {
                  }
              }
              mWiFiStateChangeCallbackList.finishBroadcast();
          }
      }
    };

    private IFcaDeviceListChange mDeviceListChangeCallback = new IFcaDeviceListChange.Stub() {

        public void onDeviceListChanged(String[] deviceList) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_DEVICE_LIST_CHANGED);

                mCachedDeviceList = deviceList;

                int i = mIDeviceListChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mIDeviceListChangeCallbackList.getBroadcastItem(i).onDeviceListChanged(deviceList);
                    } catch (RemoteException e) {
                    }
                }
                mIDeviceListChangeCallbackList.finishBroadcast();
            }
        }
    };

    private IFcaSignalStatusChange mSignalStatusChangeCallback = new IFcaSignalStatusChange.Stub() {

        public void onLTEStatusChanged(ELTEStatus status){
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_LTE_STATUS_CHANGED);

                mCachedLTEStatus = ELTEStatusToInt(status);

                int i = mSignalStatusChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mSignalStatusChangeCallbackList.getBroadcastItem(i).
                                onLTEStsChanged(mCachedLTEStatus);
                    } catch (RemoteException e) {
                    }
                }
                mSignalStatusChangeCallbackList.finishBroadcast();
            }
        }

        public void onSigStatChanged(ESignalStrength status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_SIGSTAT_CHANGED);

                mCachedSigStat = ESignalStrengthToInt(status);

                int i = mSignalStatusChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mSignalStatusChangeCallbackList.getBroadcastItem(i).
                                onSigStatChanged(mCachedSigStat);
                    } catch (RemoteException e) {
                    }
                }
                mSignalStatusChangeCallbackList.finishBroadcast();
            }
        }
    };

    private com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack mErrorCallback =
      new com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack.Stub() {
        /**
         * Sends callback notification of Backup Battery status change to all the subscriptors
         * @param status - EBUBFailStatus
         */
        public void onBubFailStsChanged(EBUBFailStatus status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_BUB_FAIL_STS_CHANGED);

                mCachedBubFailSts = BubFailStsToInt(status);

                int i = mErrorCallBackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mErrorCallBackList.getBroadcastItem(i).
                                onBUBFailStsChanged(mCachedBubFailSts);
                    } catch (RemoteException e) {
                    }
                }
                mErrorCallBackList.finishBroadcast();
            }
        }
        /**
         * Sends callback notification of GPS status change to all the subscriptors
         * @param status - EFailStatus
         */
        public void onGpsFailStsChanged(EFailStatus status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_GPS_FAIL_STS_CHANGED);

                mCachedGpsFailSts = status == EFailStatus.FAIL_STATUS_PRESENT;

                int i = mErrorCallBackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mErrorCallBackList.getBroadcastItem(i).
                                onGPSFailStsChanged(mCachedGpsFailSts);
                    } catch (RemoteException e) {
                    }
                }
                mErrorCallBackList.finishBroadcast();
            }
        }
        /**
         * Sends callback notification of SOS status change to all the subscriptors
         * @param status - EFailStatus
         */
        public void onEcallFailStsChanged(EFailStatus status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_ECALL_FAIL_STS_CHANGED);

                mCachedEcallFailSts = status == EFailStatus.FAIL_STATUS_PRESENT;

                int i = mErrorCallBackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mErrorCallBackList.getBroadcastItem(i).
                                onEcallFailStsChanged(mCachedEcallFailSts);
                    } catch (RemoteException e) {
                    }
                }
                mErrorCallBackList.finishBroadcast();
            }
        }
        /**
         * Sends callback notification of WiFi status change to all the subscriptors
         * @param status - EFailStatus
         */
        public void onWifiFailStsChanged(EFailStatus status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_WIFI_FAIL_STS_CHANGED);

                mCachedWifiFailSts = status == EFailStatus.FAIL_STATUS_PRESENT;

                int i = mErrorCallBackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mErrorCallBackList.getBroadcastItem(i).
                                onWiFiFailStsChanged(mCachedWifiFailSts);
                    } catch (RemoteException e) {
                    }
                }
                mErrorCallBackList.finishBroadcast();
            }
        }

        /**
         * Sends callback notification of System status change to all the subscriptors
         * @param status - EFailStatus
         */
        public void onSystemFailStsChanged(EFailStatus status) {
            synchronized(mNotificationBroadcastingMonitor) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_TBM_ON_SYSTEM_FAIL_STS_CHANGED);

                mCachedSystemFailSts = status == EFailStatus.FAIL_STATUS_PRESENT;

                int i = mErrorCallBackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mErrorCallBackList.getBroadcastItem(i).
                                onSystemFailStsChanged(mCachedSystemFailSts);
                    } catch (RemoteException e) {
                    }
                }
                mErrorCallBackList.finishBroadcast();
            }
        }

    };

    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            boolean res = false;
            if (iBinder == null) {
                MLog.e(FcaTbmControlServiceLog.FUNC_ID,
                       FcaTbmControlServiceLog.LOG_ID_TBM_CONNECTED_NULL);
                return;
            }

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TBM_CONNECTED);

            mService = ITbmService.Stub.asInterface(iBinder);

            try {
                mCallStateChangeCallbackRegistered =
                        mService.registerCallChange(mCallStateChangeCallback);
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                        FcaTbmControlServiceLog.LOG_ID_TBM_SUBSCRIBE_CALL,
                        mCallStateChangeCallbackRegistered ? 1 : 0);

                mSubscriptionChangeCallbackRegistered =
                        mService.registerSubscriptionChange(mSubscriptionChangeCallback);
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                        FcaTbmControlServiceLog.LOG_ID_TBM_SUBSCRIBE_SUBSCRIPTION,
                        mSubscriptionChangeCallbackRegistered ? 1 : 0);

                mWiFiStateChangeCallbackRegistered =
                        mService.registerWiFiStateChange(mWiFiStateChangeCallback);
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                        FcaTbmControlServiceLog.LOG_ID_TBM_SUBSCRIBE_WIFI,
                        mWiFiStateChangeCallbackRegistered ? 1 : 0);

                mDeviceListChangeCallbackRegistered =
                        mService.registerDeviceListChange(mDeviceListChangeCallback);
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                        FcaTbmControlServiceLog.LOG_ID_TBM_SUBSCRIBE_DEVICE_LIST,
                        mDeviceListChangeCallbackRegistered ? 1 : 0);

                mSignalStatusChangeCallbackRegistered =
                        mService.registerSignalStatusChange(mSignalStatusChangeCallback);
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                        FcaTbmControlServiceLog.LOG_ID_TBM_SUBSCRIBE_SIGNAL_STATUS,
                        mSignalStatusChangeCallbackRegistered ? 1 : 0);

                mErrorCallBackRegistered = mService.registerErrorChange(mErrorCallback);
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                       FcaTbmControlServiceLog.LOG_ID_TBM_SUBSCRIBE_ERROR,
                       mErrorCallBackRegistered ? 1 : 0);
            } catch (RemoteException e) {
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TBM_DISCONNECTED);

            mService = null;
        }
    };

    /**
     * Constructor
     */
    public TbmServiceAdapter() {
        mService = null;
    }

    /**
     * Establishes connection to TBM Service
     *
     * @param context context needed to bind
     */
    public void ConnectToTbmService(Context context) {
        ComponentName componentName = new ComponentName(Const.TBM_PACKAGE, Const.TBM_SERVICE);
        Intent intent = new Intent();
        intent.setComponent(componentName);

        if(!context.bindService(intent, mServiceConnection, context.BIND_AUTO_CREATE)) {
            MLog.e(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TBM_BIND_FAILED);
        }
    }

    /**
     * Terminates connection to TBM Service
     *
     */
    public void DisconnectFromTbmService() {
        // For further usage
    }

    public static int BubFailStsToInt(EBUBFailStatus status) {
        int bubFailSts;

        if(status == null) {
            return 0;
        }

        switch (status) {
            case BUB_FAIL_STATUS_NO_FAIL:
                bubFailSts = 0; // "No_Fail"
                break;
            case BUB_FAIL_STATUS_MAINTENANCE_FAIL:
                bubFailSts = 1; // "BUB_Maintainance_Fail"
                break;
            case BUB_FAIL_STATUS_DOWN_FAIL:
                bubFailSts = 2; // "BUB_Down_Fail"
                break;
            default:
                bubFailSts = 0; // "No_Fail"
                break;
        }
        return bubFailSts;
    }

    /**
     * Set WiFi on or off.
     *
     * @param wifi to turn wifi on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean setWiFiOnOff(boolean wifi) {
        if (mService == null) {
            return false;
        }

        try {
            return mService.setWiFiOnOff(wifi);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Set the SSID value for the WiFi in the TBM.
     *
     * @param SSID for the WiFi in the TBM.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public String getWiFiSSID() {
        if (mService == null){
            return "";
        }

        try {
            return mService.getWifiSSID();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
     * Set the SSID value for the WiFi in the TBM.
     *
     * @param SSID for the WiFi in the TBM.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean setWiFiSSID(String WiFiSSID) {
        if (mService == null){
          return false;
        }

        try {
            return mService.setWifiSSID(WiFiSSID);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the password for the WiFi in the TBM.
     *
     * @return TBM WiFi Password.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public String getWiFiPassword() {
        if (mService == null){
            return "";
        }

        try {
            return mService.getWifiPassword();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
     * Set the password for the WiFi in the TBM.
     *
     * @param Password for the TBM WiFi.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean setWiFiPassword(String Password) {
        if (mService == null){
          return false;
        }

        try {
            return mService.setWifiPassword(Password);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the current list of devices connected to the WiFi in the TBM.
     *
     * Usage:
     * String[] localDevices;
     * RegisterDeviceListListener
     *    (new connectedDevicesListener(
     *        onChange(String[] devices){localDevices = devices});
     * localDevices = GetWiFiConnectedDeviceList();
     *
     * @return an array of devices display names connected to the TBM WiFi.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public String[] getWiFiConnectedDeviceList() {
        if (mService == null){
          return new String[0];
        }

        try {
            return mService.getWifiConnectedDeviceList();
        } catch (RemoteException e) {
            return new String[0];
        }
    }

    /**
     * Trigger an Assist Call.
     *
     * The number of call centers is hard coded in the Assist app.
     *
     * @param Call_Type
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean makeAssistCall(int Call_Type) {
        ECallType type;

        if (mService == null) {
            return false;
        }

        type = callTypeMap.get(Call_Type);
        if(type == null) {
            return false;
        }

        try {
            return mService.makeAssistCall(type);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Trigger an E Call or SOS call.  As a side-effect, this will disconnect BT and Projection Devices,
     * as well as ongoing assist calls.  It is up to the app to verify User intention to continue with the
     * disconnect.
     *
     * @return true for success.
     *
     * Permissions:
     * COM.FCA.PERMISSION_TBM_CALL_SECURE_WRITE
     */
    public boolean makeEcall() {
        if (mService == null) {
          return false;
        }

        try {
            return mService.makeECall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Trigger an IVA, In Vehicle Activation call.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean makeIVAcall() {
        if (mService == null) {
          return false;
        }

        try {
            return mService.makeIVACall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Inform TBM to start dialing the Assist call. As a side-effect, this will disconnect BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     *
     * The makeAssistCall must be called prior to this API.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     */
    public boolean startAssistCall() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.startAssistCall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Inform TBM to start dialing the IVA call. As a side-effect, this will disconnect BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     *
     * The makeIVACall must be called prior to this API.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     */
    public boolean startIVACall() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.startIVACall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Cancels a pending Ecall (pre-dialing state only).
     *
     * After the call is ended, BT and projection will be re-enabled after receiving callState
     * idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean cancelECall() {
        if (mService == null) {
          return false;
        }

        try {
            return mService.cancelECall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Cancels an assist call (any state).
     *
     * After the call is ended, BT and projection will be re-enabled after receiving callState
     * idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean cancelAssistCall() {
      if (mService == null) {
        return false;
      }

      try {
          return mService.cancelAssistCall();
      } catch (RemoteException e) {
          return false;
      }
    }

    /**
     * Cancels an IVA call (any state).
     *
     * After the call is ended, BT and projection will be re-enabled after receiving callState
     * idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean cancelIVACall() {
      if (mService == null) {
        return false;
      }

      try {
          return mService.cancelIVACall();
      } catch (RemoteException e) {
          return false;
      }
    }

    /**
     * Terminates an Ecall after the call is ended.
     *
     * Terminate indicates to the TBM that there will not be a recall. Terminate
     * closes all call sessions when the customer enters declines to start another Ecall.
     *
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean terminateECall() {
        if (mService == null) {
          return false;
        }

        try {
            return mService.terminateECall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Terminates an Assist call after the call is ended.
     *
     * Terminate indicates to the TBM that there will not be a recall. Terminate
     * closes all call sessions when the customer enters declines to start another assist call.
     *
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean terminateAssistCall() {
      if (mService == null) {
        return false;
      }

      try {
          return mService.terminateAssistCall();
      } catch (RemoteException e) {
          return false;
      }
    }

    /**
     * Terminates an IVA call after the call is ended.
     *
     * Terminate indicates to the TBM that there will not be a recall. Terminate
     * closes all call sessions when the customer enters declines to start another IVA call.
     *
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean terminateIVACall() {
        if (mService == null){
          return false;
        }

        try {
            return mService.terminateIVACall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the current value of CallState.
     *
     * @return Int CallState.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getCallState() {
        ECallStatus status;
        int result = ITBMController.STATE_CALL_NOT_AVAILABLE;

        if (mService == null) {
          return ITBMController.STATE_CALL_NOT_AVAILABLE;
        }

        try {
            status = mService.getCallState();
        } catch (RemoteException e) {
            return ITBMController.STATE_CALL_NOT_AVAILABLE;
        }

        if(status == null) {
            return ITBMController.STATE_CALL_NOT_AVAILABLE;
        }

        for (Map.Entry<Integer, ECallStatus> pair : callStatusSet) {
            if (pair.getValue() == status) {
                result = pair.getKey();
                break;
            }
        }

        return result;
    }

    /**
     * Get the current value of CallType.
     *
     * @return Int CallType
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getCallType() {
        ECallType type;
        int result = ITBMController.TYPE_CALL_NoCall;

        if (mService == null) {
          return ITBMController.TYPE_CALL_NoCall;
        }

        try {
            type = mService.getCallType();
        } catch (RemoteException e) {
            return ITBMController.TYPE_CALL_NoCall;
        }

        if(type == null) {
            return ITBMController.TYPE_CALL_NoCall;
        }

        for (Map.Entry<Integer, ECallType> pair : callTypeSet) {
            if (pair.getValue() == type) {
                result = pair.getKey();
                break;
            }
        }

        return result;
    }

    /**
     * Get WiFi subscription status.
     *
     * @return WiFiSts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getWiFiSts() {
        EWifiStatus status;
        int result;

        if (mService == null) {
            return ITBMController.WIFI_STS_SNA;
        }

        try {
            status = mService.getWiFiSts();
        } catch (RemoteException e) {
            return ITBMController.WIFI_STS_SNA;
        }

        if(status == null) {
            return ITBMController.WIFI_STS_SNA;
        }

        switch(status) {
            case WIFI_STS_OFF:
              result = ITBMController.WIFI_STS_OFF;
              break;
            case WIFI_STS_ON:
              result = ITBMController.WIFI_STS_ON;
              break;
            case WIFI_STS_SNA:
              result = ITBMController.WIFI_STS_SNA;
              break;
            default:
              result = ITBMController.WIFI_STS_SNA;
              break;
        }

        return result;
    }

    public static int ELTEStatusToInt(ELTEStatus status){
        int result;

        if(status == null) {
            return ITBMController.WIFI_STS_SNA;
        }

        switch(status) {
            case STATE_LTE_NONE:
              result = ITBMController.STATE_LTE_NONE;
              break;
            case STATE_LTE_2G:
              result = ITBMController.STATE_LTE_2G;
              break;
            case STATE_LTE_3G:
              result = ITBMController.STATE_LTE_3G;
              break;
            case STATE_LTE_4G:
              result = ITBMController.STATE_LTE_4G;
              break;
            case STATE_LTE_E:
              result = ITBMController.STATE_LTE_E;
              break;
            case STATE_LTE_H_PLUS:
              result = ITBMController.STATE_LTE_H_PLUS;
              break;
            case STATE_LTE_UNKNOWN:
              result = ITBMController.STATE_LTE_UNKNOWN;
              break;
            //case STATE_LTE_DEFAULT:
            default:
              result = ITBMController.STATE_LTE_UNKNOWN;
            break;
        }

        return result;
    }

    /**
     * Get LTE status value.
     *
     * @return LTESts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getLTESts(){
        ELTEStatus status;

        if (mService == null) {
          return ITBMController.STATE_LTE_UNKNOWN;
        }

        try {
            status = mService.getLTESts();
        } catch (RemoteException e) {
            return ITBMController.STATE_LTE_UNKNOWN;
        }

        return ELTEStatusToInt(status);
    }

    public static int ESignalStrengthToInt(ESignalStrength strength){
        int result;

        if(strength == null) {
            return ITBMController.SIGNAL_STRENGTH_LEVEL_SNA;
        }

        switch(strength) {
            case SIGNAL_STRENGTH_LEVEL_0:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_0;
              break;
            case SIGNAL_STRENGTH_LEVEL_1:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_1;
              break;
            case SIGNAL_STRENGTH_LEVEL_2:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_2;
              break;
            case SIGNAL_STRENGTH_LEVEL_3:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_3;
              break;
            case SIGNAL_STRENGTH_LEVEL_4:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_4;
              break;
            case SIGNAL_STRENGTH_LEVEL_5:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_5;
              break;
            case SIGNAL_STRENGTH_LEVEL_SNA:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_SNA;
              break;
            default:
              result = ITBMController.SIGNAL_STRENGTH_LEVEL_SNA;
              break;
        }

        return result;
    }
    /**
     * Get Signal status value.
     *
     * @return SigStat
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getSigStat() {
        ESignalStrength strength;
        int result;

        if (mService == null) {
          return ITBMController.SIGNAL_STRENGTH_LEVEL_SNA;
        }

        try {
            strength = mService.getSigStat();
        } catch (RemoteException e) {
            return ITBMController.SIGNAL_STRENGTH_LEVEL_SNA;
        }

        return ESignalStrengthToInt(strength);
    }

    /**
     * Get whether concierge is enabled.
     *
     * @return true if conciergeEnabled
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean getConciergeEnabled() {
        return false;
    }

    /**
     * Get whether Call provisioning is enabled.
     *
     * @return true if CallProvisioningEnabled.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean getCallProvisioningEnabled(int Call_Type) {
        ECallType type;

        if (mService == null) {
          return false;
        }

        type = callTypeMap.get(Call_Type);
        if(type == null) {
            return false;
        }

        try {
            return mService.getCallProvisioningEnabled(type);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get WiFi fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return wifiFailSts, true for  WiFi failed and false if WiFi did has not failed.
     */
    public boolean getWiFiFailSts() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.getWiFiFailSts() == EFailStatus.FAIL_STATUS_PRESENT;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get BUB (Built In Battery) fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return bubFailSts, refer to DBC for actual return values.
     */
    public int getBUBFailSts() {
        if (mService == null) {
            return 0;
        }

        try {
            return BubFailStsToInt(mService.getBUBFailSts());
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get the GPs fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return gpsFailSts
     */
    public boolean getGPSFailSts() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.getGPSFailSts() == EFailStatus.FAIL_STATUS_PRESENT;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the ECall fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return sosFailSts
     */
    public boolean getEcallFailSts() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.getEcallFailSts()  == EFailStatus.FAIL_STATUS_PRESENT;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the system fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return systemFailSts
     */
    public boolean getSystemFailSts() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.getSystemFailSts() == EFailStatus.FAIL_STATUS_PRESENT;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a call back for WiFi state Changes.
     *
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange) {
        if (mWiFiStateChangeCallbackRegistered) {
            try {
                fcaWiFiStateChange.onWiFiStsChanged(mCachedWiFiSts);
                fcaWiFiStateChange.onWiFiPasswordChanged(mCachedWiFiPassword);
                fcaWiFiStateChange.onWiFiSSIDChanged(mCachedWiFiSSID);
            } catch (RemoteException ex) {

            }
        }

        return mWiFiStateChangeCallbackList.register(fcaWiFiStateChange);
    }

    /**
     * Unregisters a call back for WiFi state Changes.
     *
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange) {
        return mWiFiStateChangeCallbackList.unregister(fcaWiFiStateChange);
    }

    /**
     * Registers a listener for Signal Status Changes.
     *
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange) {
        if (mSignalStatusChangeCallbackRegistered) {
            try {
                fcaSignalStatusChange.onLTEStsChanged(mCachedLTEStatus);
                fcaSignalStatusChange.onSigStatChanged(mCachedSigStat);
            } catch (RemoteException ex) {

            }
        }

        return mSignalStatusChangeCallbackList.register(fcaSignalStatusChange);
    }

    /**
     * Unregisters a listener for Signal State Changes.
     *
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange) {
        return mSignalStatusChangeCallbackList.unregister(fcaSignalStatusChange);
    }

    /**
     * Register a listener to DeviceList changes.
     *
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange) {
        if (mDeviceListChangeCallbackRegistered) {
            try {
                fcaDeviceListChange.onDeviceListChanged(mCachedDeviceList);
            } catch (RemoteException ex) {

            }
        }

        return mIDeviceListChangeCallbackList.register(fcaDeviceListChange);
    }

    /**
     * Remove a listener to DeviceList changes.
     *
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange) {
        return mIDeviceListChangeCallbackList.unregister(fcaDeviceListChange);
    }

    /**
     * Registers a listener to Call State changes.
     *
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerCallChange(ICallStateChangeCallback callStateChange) {
        if (mCallStateChangeCallbackRegistered) {
            try {
                callStateChange.onCallStateChanged(mCachedCallType, mCachedCallStatus, 0);
            } catch (RemoteException ex) {

            }
        }

        return mCallStateChangeCallbackList.register(callStateChange);
    }

    /**
     * Unregisters a listener to Call State Changes.
     *
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterCallChange(ICallStateChangeCallback callStateChange) {
        return mCallStateChangeCallbackList.unregister(callStateChange);
    }

    /**
     * Registers a listener for Subscription Status Changes.
     *
     * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerSubscriptionChange(ISubscriptionChangeCallback subscriptionChange) {
        if (mSubscriptionChangeCallbackRegistered) {
            try {
                subscriptionChange.onCallProvisioningChanged(mCachedCallProvisioningStatus);
            } catch (RemoteException ex) {

            }
        }

        return mSubscriptionChangeCallbackList.register(subscriptionChange);
    }

    /**
     * Unregisters a listener for Subscription Status Changes.
     *
     * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterSubscriptionChange(ISubscriptionChangeCallback subscriptionChange) {
        return mSubscriptionChangeCallbackList.unregister(subscriptionChange);
    }

    /**
     * Registers a listener for TBM Errors.
     *
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerErrorChange(IErrorCallBack errorCallBack) {
        if (mErrorCallBackRegistered) {
            try {
                errorCallBack.onBUBFailStsChanged(mCachedBubFailSts);
                errorCallBack.onGPSFailStsChanged(mCachedGpsFailSts);
                errorCallBack.onEcallFailStsChanged(mCachedEcallFailSts);
                errorCallBack.onWiFiFailStsChanged(mCachedWifiFailSts);
                errorCallBack.onSystemFailStsChanged(mCachedSystemFailSts);
            } catch (RemoteException ex) {

            }
        }

        return mErrorCallBackList.register(errorCallBack);
    }

    /**
     * Unregisters a listener for TBM Errors.
     *
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterErrorChange(IErrorCallBack errorCallBack) {
        return mErrorCallBackList.unregister(errorCallBack);
    }

}
