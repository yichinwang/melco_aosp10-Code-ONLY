/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayIap2Manager.java
/// @brief    CarPlayIap2Manager.
/// @details  CarPlayIap2Manager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;

import android.os.Bundle;
import android.os.Message;
import android.os.SystemClock;
import android.content.Context;
import android.location.GpsStatus;
import android.location.Location;
import android.location.GpsSatellite;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiConfiguration;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionPhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGear;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGyroscopeData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleFuelData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAccessoryInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAppStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayPhoneIpcStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayPhoneInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.RouteGuidanceManeuverUpdate;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ManeuverConst;

import java.util.Timer;
import java.util.TimerTask;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Iap2Manager module of CarPlay.
 */

public class CarPlayIap2Manager implements CarPlayManager.EventListener, VehicleDataListener {

    private static final String TAG = "CarPlayIap2Manager";

    /*
     * The context used to delivered to VehicleDataProvider when it initialize.
     */
    private static Context mContext;

    /*
     * Local static point.
     */
    private static CarPlayIap2Manager sCarPlayIap2Manager = null;


    /*
     * External module.
     */

    /*
     * Status bar and Cluster display module.
     * Metadata and TBT need be delivered the module.
     */
    private SubDisplayManager mSubDisplayManager = null;

    /*
     * Communication(OOB, send location) with Apple through this module.
     */
    private IapController mIapController = null;

    /*
     * Get Location and other vehicle data from system through this module.
     */
    private VehicleDataProvider mVehicleDataProvider = null;


    /*
     * Internal module.
     */

    /*
     * Not used currently.
     */
    public LocationDataHandler mLocationDataHandler;

    /*
     * OOB process module.
     */
    private CarPlayOobManager mOobManager = null;

    /*
     * OOB process module.
     */
    private CarPlayLocationDataManager mLocationDataManager = null;

    private CarPlayManager mCarPlayManager;

    private CarPlayMediaDataManager mCarPlayMediaDataManager = null;

    private CarPlayVehicleConfigData mCarPlayVehicleConfigData = null;

    private CarPlayCallStateManager mCarPlayCallStateManager = null;

    private WifiConfiguration mWifiConfiguration = null;

    private CarPlayPhoneIpcStatus mCarPlayPhoneIpcStatus = null;
    private CarPlayPhoneInfo mCarPlayPhoneInfo;
    private RouteGuidanceManeuverUpdate mRouteGuidanceManeuverUpdate;

    /*
     * transmissionState.
     */
    private char mTransmissionState = 'U';

    // mSend is true, send wificonfigure info.
    private boolean mSend = false;

    // this handle should be initialized after iPhone request wifi info.
    private int mBtDeviceHandle = -1;

    private static final int IAPLIB_AP_SECURITY_TYPE_NONE = 0;
    private static final int IAPLIB_AP_SECURITY_TYPE_WEP = 1;
    private static final int IAPLIB_AP_SECURITY_TYPE_WPA = 2;

    private static final int INT_BITS_CNT = 32;

    private long mDeviceTime = 0;

    private boolean mCarPlayConnected;

    /**
     * The construct of the class.
     */
    public CarPlayIap2Manager(Context context, CarPlayManager manager) {
        if (sCarPlayIap2Manager != null) {
            throw new IllegalStateException(
                "sCarPlayIap2Manager was already created, use getInstance instead.");
        }

        /*
         * Storage local parameters.
         */
        sCarPlayIap2Manager = this;
        mContext = context;

        mCarPlayManager = manager;

        mCarPlayConnected = false;

        mDeviceTime = 0;

        mOobManager = new CarPlayOobManager(mCarPlayManager);
        mLocationDataManager = new CarPlayLocationDataManager(context);

        /*
         * Get External modules and register listener.
         */
        mSubDisplayManager = SubDisplayManager.getInstance();

        mVehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        mVehicleDataProvider.addVehicleDataListener(this);

        mIapController = IapController.getInstance();
        mIapController.setIapListener(TAG, mIapListener);
        mCarPlayMediaDataManager = new CarPlayMediaDataManager();
        mCarPlayVehicleConfigData = new CarPlayVehicleConfigData(context);

        mCarPlayCallStateManager = new CarPlayCallStateManager(context, manager);

        mCarPlayPhoneIpcStatus = new CarPlayPhoneIpcStatus(context, manager);
        mCarPlayPhoneInfo = new CarPlayPhoneInfo(manager);

        mRouteGuidanceManeuverUpdate = new RouteGuidanceManeuverUpdate();
    }


    /**
     * Used for other moduel to get CarPlayIap2Manager instance.
     */
    public static CarPlayIap2Manager getInstance() {
        if (sCarPlayIap2Manager == null) {
            throw new IllegalStateException(
                "Attempted to retrieve a CarPlayIap2Manager before constructor was called.");
        }

        return sCarPlayIap2Manager;
    }

    /**
     * setWifiConfiguration description.
     * @param wifiConnectInfo description.
     */
    public void setWifiConfiguration(WifiConfiguration wifiConnectInfo) {
        this.mWifiConfiguration = wifiConnectInfo;
        if (mSend == true) {
            sendWifiConfiguration();
            CarPlayConnect.getInstance().btSessionCompleted();
        }
        if (wifiConnectInfo == null) {
            mSend = false;
            mBtDeviceHandle = -1;
        }
    }

    public WifiConfiguration getWifiConfiguration() {
        return this.mWifiConfiguration;
    }

    /**
     * sendWifiConfiguration description.
     */
    public void sendWifiConfiguration() {
        WifiConfiguration wifiConfiguration
            = getWifiConfiguration();
        if (wifiConfiguration != null) {
            String apSsid = wifiConfiguration.SSID;
            String apPasswd = wifiConfiguration.preSharedKey;
            int apSecurity = wifiConfiguration.getAuthType();

            LogUtil.info(TAG, "sendWifiConfiguration apSecurity = " + apSecurity);
            if (apSecurity == WifiConfiguration.KeyMgmt.NONE) {
                apSecurity = IAPLIB_AP_SECURITY_TYPE_NONE;
            } else {
                apSecurity = IAPLIB_AP_SECURITY_TYPE_WPA;
            }

            int apChannel = wifiConfiguration.apChannel;
            LogUtil.info(TAG, "wifi ssid = " + apSsid
                + " apSecurity = " + apSecurity + " apChannel = " + apChannel);
            LogUtil.info(TAG, "apPasswd = " + apPasswd);

            ArrayList<String> spList = new ArrayList<>();
            spList.add(apSsid);
            spList.add(apPasswd);
            mIapController.iap_setAccWifiInfo(mBtDeviceHandle,
                spList, apSecurity, apChannel);// sent wifi info
            mSend = false;
        } else {
            LogUtil.info(TAG, "sendWifiConfiguration is null");
        }
    }

    @Override
    public void onConnected(DeviceMirrorDevice device) {
    }

    @Override
    public void onDisconnected(DeviceMirrorDevice device) {
    }

    @Override
    public void onSessionEstablished(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionEstablished");

        mCarPlayConnected = true;

        /*
         * Notify to related modules.
         */
        mLocationDataManager.onSessionEstablished();
        mOobManager.onSessionEstablished();

        mCarPlayCallStateManager.onSessionEstablished();
        mCarPlayPhoneIpcStatus.onSessionEstablished();
    }

    @Override
    public void onSessionDestoryed(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionDestoryed");

        mCarPlayConnected = false;

        /*
         * Notify to related modules.
         */
        mLocationDataManager.onSessionDestoryed();
        mOobManager.onSessionDestoryed();
        // CACDF-58712 cannot clear local wifi info when session destoryed.
        // setWifiConfiguration(null);

        mCarPlayCallStateManager.onSessionDestoryed();
        mCarPlayPhoneIpcStatus.onSessionDestoryed();
        mCarPlayPhoneInfo.onSessionDestoryed();
    }


    /*
     * When system night mode changed, this function will be called.
     */
    @Override
    public void onVehicleNightModeChanged(boolean nightMode) {
        LogUtil.info(TAG, "onVehicleNightModeChanged nightMode: " + nightMode);
        CarPlayAccessoryInfo.getInstance().setNightMode(nightMode);

        CarPlayStack.getInstance().setNightMode(nightMode);
    }

    @Override
    public void onMicMuteHwKeyChanged(boolean status) {
        // todo

    }

    @Override
    public void onVrHwKeyChanged(boolean status) {
    }

    @Override
    public void onPickUpHwKeyChanged(boolean status) {
    }

    @Override
    public void onReverseChanged(Boolean isReverse) {
        if (VehicleDataProvider.getInstance(mContext).checkIsUseReverseGearSts()) {
            LogUtil.info(TAG, " 250MCA should use ReverseGearSts ");
            if (isReverse) {
                setTransmissionState(VehicleGear.VEHICLE_GEAR_R);
            } else {
                setTransmissionState(VehicleGear.VEHICLE_GEAR_P);
            }
        }
    }

    public void onIpcPhoneRepetitionChanged(boolean status) {
        if (mCarPlayConnected) {
            mCarPlayPhoneInfo.onIpcPhoneRepetitionChanged(status,
                mCarPlayPhoneIpcStatus.getCurPhoneStatus());
        }
    }

    @Override
    public void onVehicleInfoReceived(boolean info, boolean serialNum) {
        // process in CarPlayManager, do nothing.
    }


    /*
     * When system vehicle gear(what means?) changed, this function will be called.
     */
    @Override
    public void onVehicleGearChanged(VehicleGear gear) {
        LogUtil.info(TAG, "onVehicleGearChanged gear: " + gear);
        setTransmissionState(gear);
    }


    /*
     * When system parking break status changed, this function will be called.
     */
    @Override
    public void onVehicleParkingBreakChanged(boolean parking) {
        LogUtil.info(TAG, "onVehicleParkingBreakChanged parking: " + parking);
        //todo
    }

    /*
     * When system driving status changed, this function will be called.
     */
    @Override
    public void onVehicleDrivingStatusChanged(VehicleDrivingStatus status) {
        LogUtil.info(TAG, "onVehicleDrivingStatusChanged status: " + status);

        if (status == VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE) {
            CarPlayAccessoryInfo.getInstance().setLimitedUi(true);
            CarPlayStack.getInstance().setLimitedUi(true);
        } else {
            CarPlayAccessoryInfo.getInstance().setLimitedUi(false);
            CarPlayStack.getInstance().setLimitedUi(false);
        }
    }

    /*
     * When system odo meter(what means?) status changed, this function will be called.
     */
    @Override
    public void onVehicleOdometerChanged(int meter) {
        LogUtil.info(TAG, "onVehicleOdometerChanged meter: " + meter);
        // todo
    }


    /*
     * When system fuel status(what means?) changed, this function will be called.
     */
    @Override
    public void onVehicleFuelStatusChanged(VehicleFuelData fuelData) {
        //LogUtil.info(TAG, "onVehicleFuelStatusChanged fuelData: " + fuelData);
        // todo
    }

    @Override
    public void onDoorStatusChanged(boolean[] doorStatus) {
        // todo
    }

    @Override
    public void onTyreStatusChanged(float[] tyreStatus) {
        // todo
    }

    /**
     * judge current music is playing or not.
     */
    public boolean isCarPlayMusicPlaying() {
        return mCarPlayMediaDataManager.isCarPlayMusicPlaying();
    }

    /**
     * get media metadata.
     */
    public ProjectionMediaMetadata getMediaMetadata() {
        return mCarPlayMediaDataManager.getMediaMetadata();
    }

    /**
     * clear local media status.
     */
    public void clearLocalMediaStatus() {
        mCarPlayMediaDataManager.clearLocalMediaStatus();

        mDeviceTime = 0;
    }

    /**
     * update Media meta data to external module.
     */
    public void updateMediaMetaData() {
        mCarPlayMediaDataManager.updateMediaMetaData();
    }

    /**
     * update phone data to external module.
     */
    public void updatePhoneDataInFull() {
        LogUtil.info(TAG, "resend phonedata to ipc ");
        mCarPlayCallStateManager.updatePhoneDataInFull();
    }

    /*
     * Listener of Iap Controller.
     * Used to monitor metadata, TBT, location start/stop request and OOB info from Apple device.
     */
    private IapListener mIapListener = new IapListener() {
        @Override
        public int onIapEvent(int mode, Object data) {
            if (data != null) {
                Message msg = (Message)data;
                Bundle bundle = msg.getData();
                int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
                // LogUtil.info(TAG, "mIapListener received message:" + msg.what);

                if ((msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_START_LOCATION_INFO)
                    || (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_STOP_LOCATION_INFO)) {
                    int data1 = (int)bundle.getLong(IpodIapConst.IAPDATA1);

                    mLocationDataManager.locationEventHandle(deviceHandle, msg.what, data1);

                } else if ((msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_START_OOB_PAIRING)
                    || (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_UPDATE_OOB_PAIRING_LINKKEY)
                    || (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_STOP_OOB_PAIRING)) {
                        mOobManager.oobEventHandle(msg);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_IPOD_INFO_TYPE_REQ_ACCWIFICONFIGINFO) {
                    LogUtil.info(TAG, "mIapListener received wifi info request from Apple:");
                    mBtDeviceHandle = deviceHandle;

                    if (getWifiConfiguration() == null) {
                        LogUtil.info(TAG, "getWifiConfiguration is null "
                            + "and wait for linkcontroll send WifiConfiguration");
                        mSend = true;
                    } else {
                        LogUtil.info(TAG, "getWifiConfiguration is not null");
                        sendWifiConfiguration();
                        CarPlayConnect.getInstance().btSessionCompleted();
                    }
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_INDEX) {
                    LogUtil.info(TAG, "send metadata to statusbar");
                    mCarPlayMediaDataManager.updateMediaMetadata(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_PLAY_STATUS) {
                    int playStatus = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "current play status is : " + playStatus);
                    mCarPlayMediaDataManager.changeMediaStatus(deviceHandle, playStatus);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_POSITION_MS) {
                    long playTime = bundle.getLong(IpodIapConst.IAPDATA1);
                    // LogUtil.info(TAG, "the current time of song is: " + playTime);
                    mCarPlayMediaDataManager.changeMediaProgress((int)playTime);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_USB_DEVICE_TRANSPORTIDENTIFIER) {
                    String serialNumber = bundle.getString(IpodIapConst.IAPDATA);
                    LogUtil.info(TAG, "deviceHandle:" + deviceHandle + " serialNumber: "
                         + serialNumber);
                    mCarPlayManager.updateSerialNumber(deviceHandle, serialNumber);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_BLUETOOTH_DEVICE_TRANSPORTIDENTIFIER) {
                    String btAddr = bundle.getString(IpodIapConst.IAPDATA);
                    CarPlayAppStateChange.getInstance().iphoneBtAddrUpdated(btAddr);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_DEVICE_WIRELESSCARPLAYSTATUS) {
                    int wifiCapability = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "deviceHandle " + deviceHandle + "wifiCapability: "
                        + wifiCapability);
                    CarPlayConnect.getInstance().notifyCarPlayCapabilityUpdated(
                        deviceHandle, wifiCapability);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_ARTWORK_COMPLETE) {
                    String path = bundle.getString(IpodIapConst.IAPDATA);
                    LogUtil.info(TAG, "send srtwork path");
                    mCarPlayMediaDataManager.updateArtworkStatus(deviceHandle, path);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_SHUFFLE) {
                    int shuffle = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    mCarPlayMediaDataManager.updateShuffleMode(deviceHandle, shuffle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_REPEAT) {
                    int repeat = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    mCarPlayMediaDataManager.updateRepeatMode(deviceHandle, repeat);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_INIT_STATUS) {
                    // CACDF-35463 block iap access before iap inited ok.
                    // get transport mode according to device handle.
                    int transportMode = mIapController.getTransportModeByHandle(deviceHandle);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_INIT_STATUS transportMode = " + transportMode);

                    CarPlayConnect.getInstance().notifyIapInitStatus(deviceHandle, transportMode);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_IAP_NAME) {
                    // CACDF-125481 Call merge device when Iap successfully
                    mCarPlayManager.mergeDevice(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_DEINIT_STATUS");
                    mLocationDataManager.locationEventHandle(deviceHandle, msg.what, 0);
                    CarPlayConnect.getInstance().notifyIapDeinitStatus(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IPOD_INFO_TYPE_BT_CONNECTIONUPDATE) {
                    // LogUtil.info(TAG, "IPOD_INFO_TYPE_BT_CONNECTIONUPDATE");
                    int profiles = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_REMOTEID) {
                    // 34 after received the notification.
                    // we can call iPod_Call_GetRemoteID to get phone number or email.
                    // not used, replaced by IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED.
                    // getCallRemoteId(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_DISPLAYNAME) {
                    // 35 after received the notification.
                    // we can call iPod_Call_GetDisplayName to get caller's name.
                    // not used, replaced by IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED.
                    // updateCallDisplayName(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_STATUS) {
                    // 36 CALL_STATUS.
                    int data1 = (int) bundle.getLong(IpodIapConst.IAPDATA1);
                    // sendCallStateToIpc(deviceHandle, data1);

                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_DIRECTION) {
                    // 37 CALL_DIRECTION.
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_CALLUUID) {
                    // 38 CALL_CALLUUID.
                    // not used, replaced by IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED.
                    // getCallUuid(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_LABEL) {
                    // 39 CALL_LABEL.
                    // not used, replaced by IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED
                    // getCallLabel(deviceHandle);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_SERVICE) {
                    // 40 Service, such as telephony, facetimeAudio/Video, data is CALL_SERVICE.

                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_ISCONFERENCED) {
                    // 41 call of conference or not, data is TRUE or FALSE.

                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_CONFERENCEGROUP) {
                    // 42 Conference group number. data is uint8.

                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_DISCONREASON) {
                    // 43 Disconnect reason, data is CALL_DISCONREASON.

                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_TELE_MUTE_STATUS) {
                    int data1 = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_TELE_MUTE_STATUS"
                        + " data1 = " + data1);
                    updateMuteStatus(data1);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CALL_STARTTIMESTAMP) {
                    /* not used, replaced by IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED.
                    long data1 = (long)bundle.getLong(IpodIapConst.IAPDATA1);
                    int data2 = (int)bundle.getLong(IpodIapConst.IAPDATA2);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CALL_STARTTIMESTAMP"
                        + " data1 = " + data1
                        + " data2 = " + data2);
                    long callStartTime = (data1 << INT_BITS_CNT) + data2;

                    if (mCallingStartTime == callStartTime) {
                        LogUtil.info(TAG, "ignore the IAP_INFO_TYPE_CALL_STARTTIMESTAMP");
                        return 0;
                    }
                    mCallingStartTime = callStartTime;

                    if (callStartTime >= mDeviceTime) {
                        mCallingTime = 0;
                    } else {
                        mCallingTime = mDeviceTime - callStartTime;
                    }

                    callingTimeUpdate(mCallingTime);*/
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_DEVICE_TIME_UPDATE) {
                    long data1 = (long)bundle.getLong(IpodIapConst.IAPDATA1);
                    int data2 = (int)bundle.getLong(IpodIapConst.IAPDATA2);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_DEVICE_TIME_UPDATE"
                        + " data1 = " + data1
                        + " data2 = " + data2);
                    mDeviceTime = (data1 << INT_BITS_CNT) + data2;

                    mCarPlayCallStateManager.onDeviceTimeUpdate(mDeviceTime);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED) {
                    int status            = bundle.getInt(IpodIapConst.CALL_STATUS);
                    String displayName    = bundle.getString(IpodIapConst.CALL_DISPLAYNAME);
                    String uuid           = bundle.getString(IpodIapConst.CALL_UUID);
                    long   startTimestamp = bundle.getLong(IpodIapConst.CALL_STARTTIMESTAMP);
                    boolean isConference  = bundle.getBoolean(IpodIapConst.CALL_ISCONFERENCE);

                    CarPlayCallInfo callInfo = new CarPlayCallInfo(status, displayName,
                        uuid, startTimestamp, isConference);
                    mCarPlayCallStateManager.callStateInnerUpdated(callInfo);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_TELE_SIGNALSTRENGTH) {
                    int data1 = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_TELE_SIGNALSTRENGTH"
                        + " data1 = " + data1);

                    updateSignalStrength(data1);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IPOD_INFO_TYPE_CHARGE_LEVEL) {
                    int data1 = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IPOD_INFO_TYPE_CHARGE_LEVEL"
                        + " data1 = " + data1);

                    updateBatteryLevel(data1);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_RECENT_LIST_UPDATED) {
                    int count = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_RECENT_LIST_UPDATED"
                        + " count = " + count);

                    mCarPlayPhoneInfo.recentListUpdated(deviceHandle, count,
                        mCarPlayPhoneIpcStatus.getCurPhoneStatus());
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_FAVORITE_LIST_UPDATED) {
                    int count = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_FAVORITE_LIST_UPDATED"
                        + " count = " + count);

                    mCarPlayPhoneInfo.favoriteListUpdated(deviceHandle, count,
                        mCarPlayPhoneIpcStatus.getCurPhoneStatus());
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_TRANSPORT_POLL_ERROR) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_TRANSPORT_POLL_ERROR");
                    mCarPlayManager.notifyWiredCpDisconnectFromPollError();
                } else if (msg.what == IpodIapConst
                            .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_ROUTE_GUIDANCE_INFO) {

                    String currentRoadName = bundle.getString(IpodIapConst.CURRENT_ROAD_NAME);
                    int routeGuidanceState = bundle.getInt(IpodIapConst.ROUTE_GUIDANCE_STATE);
                    mRouteGuidanceManeuverUpdate.sendDataToRouteGuidanceUpdate(
                                                routeGuidanceState, currentRoadName);

                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_ROUTE_GUIDANCE_MANEUVER_INFO) {

                    LogUtil.info(TAG, "RouteGuidanceManeuverUpdate");

                    int[] tempBuffer = bundle.getIntArray(IpodIapConst.MANEUVER_DATA_ARRAY);

                    String distanceBetweenManeuver = bundle.getString(
                                            IpodIapConst.DISTANCE_BETWEEN_MANEUVER_DISPLAY_STRING);

                    mRouteGuidanceManeuverUpdate.transDataToTurnByTurnInfo(
                                            distanceBetweenManeuver,
                                            mRouteGuidanceManeuverUpdate.mRouteGuidanceState,
                                            tempBuffer);

                    if (mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                    == ManeuverConst.NP_ROUTE_SET) {

                        mCarPlayManager.notifyNavigationTurnByTurn(
                                            IpcManagerConstants.NavigationInfoCode.CLEAR_NAVIGATION,
                                            mRouteGuidanceManeuverUpdate.mCurrentRoadName,
                                            mRouteGuidanceManeuverUpdate.mTurnByTurnInformation);

                    } else if (mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                        == ManeuverConst.ROUTE_SET
                                || mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                        == ManeuverConst.ARRIVED
                                || mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                        == ManeuverConst.LOADING
                                || mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                        == ManeuverConst.LOCATING
                                || mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                        == ManeuverConst.REROUTING
                                || mRouteGuidanceManeuverUpdate.mRouteGuidanceState
                                                == ManeuverConst.PROCEED_TO_ROUTE) {

                        mCarPlayManager.notifyNavigationTurnByTurn(
                                                IpcManagerConstants.NavigationInfoCode.NAVIGATION,
                                                mRouteGuidanceManeuverUpdate.mCurrentRoadName,
                                                mRouteGuidanceManeuverUpdate.mTurnByTurnInformation);
                    }
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_THREAD_EXIT_BLOCK) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_THREAD_EXIT_BLOCK");
                    mCarPlayManager.notifyIapDeinitBlock();
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED");
                    int capability = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED capability: " + capability);
                    CarPlayConnect.getInstance().notifyCarPlayAvailabiltyUpdated(
                        deviceHandle, capability, true);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_USB_TRANSPORT_IDENTIFIER) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_USB_TRANSPORT_IDENTIFIER");
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRELESS) {
                    int capability = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRELESS capability: " + capability);
                    CarPlayConnect.getInstance().notifyCarPlayAvailabiltyUpdated(
                        deviceHandle, capability, false);
                } else if (msg.what == IpodIapConst
                    .IpodIapNotifyInfoType.IAP_INFO_TYPE_BT_TRANSPORT_IDENTIFIER) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_BT_TRANSPORT_IDENTIFIER");
                } else if (msg.what == IpodIapConst
                        .IpodIapNotifyInfoType.IAP_INFO_TYPE_START_VEHICLE_STATUS) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_START_VEHICLE_STATUS");
                    int rangeWarningValid = (int)bundle.getLong(IpodIapConst.IAPDATA1);
                    int rangeTypeValid = (int)bundle.getLong(IpodIapConst.IAPDATA2);
                    LogUtil.info(TAG, "IAP_INFO_TYPE_START_VEHICLE_STATUS rangeWarningValid: " + rangeWarningValid
                        + " rangeTypeValid: " + rangeTypeValid);
                    mCarPlayManager.notifyStartVehicleStatus(rangeWarningValid, rangeTypeValid);
                } else if (msg.what == IpodIapConst
                        .IpodIapNotifyInfoType.IAP_INFO_TYPE_STOP_VEHICLE_STATUS) {
                    LogUtil.info(TAG, "IAP_INFO_TYPE_STOP_VEHICLE_STATUS");
                    mCarPlayManager.notifyStopVehicleStatus();
                }
            }
            return 0;
        }
    };

    public void appStateChangedTo(ResourceConst.AppType appType) {
        int deviceHandle = CarPlayConnect.getInstance().getConnectedIapHandle();

        if (deviceHandle != -1) {
            // clear cp artwork when audio source changed to ipod.
            mCarPlayMediaDataManager.appStateChangedTo(deviceHandle, appType);
        }
    }

    /**
     * satellitesdata change event.
     */
    public void satellitesDataChanged(GpsStatus status) {
        // store the satellitesData
        // the locate data will be used by LocationDataHandler
    }

    /**
     * speeddata change event.
     */
    public void gyroscopeDataChanged(VehicleGyroscopeData gyroscopeData) {
        // store the gyroscopeData
        // the locate data will be used by LocationDataHandler
    }

    /**
     * speeddata change event.
     */
    public void speedDataChanged(float speed) {
        // store the speedData
        // the locate data will be used by LocationDataHandler
    }

    /**
     * geardata change event.
     */
    public void gearDataChanged(VehicleGear gear) {
        // store the gearData
        // the locate data will be used by LocationDataHandler
    }

    /**
     * nightModeChanged event.
     *
     * @param mode is latest mode.
     */
    public void nightModeChanged(boolean mode) {
    }

    public void setOobAccessoryBtDevClass(int devClass) {
        mOobManager.setOobAccessoryBtDevClass(devClass);
    }

    public void setOobPairComplete(int status) {
        mOobManager.setOobPairComplete(status);
    }

    public void setOobPairName(String devName) {
        mOobManager.setOobPairName(devName);
        mCarPlayPhoneIpcStatus.setPhoneDeviceName(devName);
        mCarPlayCallStateManager.setPhoneDeviceName(devName);
    }

    public void sendContinueOobPairing(boolean continueOobPairing, int deviceId) {
        mOobManager.sendContinueOobPairing(continueOobPairing, deviceId);
    }

    public void changeFavorite() {
        mCarPlayPhoneIpcStatus.changeFavorite();
    }

    /**
     * Start CpPhoneCall From Ipc.
     */
    public void startCpPhoneCallFromIpc(int id, int type, int row) {
        DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mCarPlayPhoneInfo.startCpPhoneCallFromIpc(id, type, row, currentDeviceHandle);
    }

    /*
     * get recent list for phone widget.
     */
    public List<RecentListItem> getCpRecentList() {
        return mCarPlayPhoneInfo.getCpRecentList();
    }

    /*
     * get favorite list for phone widget.
     */
    public List<FavoriteListItem> getCpFavoriteList() {
        return mCarPlayPhoneInfo.getCpFavoriteList();
    }

    /**
     * start phone call when touched in widget.
     * @param type call type.
     * @param row touched row in widget.
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
        DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mCarPlayPhoneInfo.startCpPhoneCallFromWidget(type, row, currentDeviceHandle);
    }

    /**
     * start phone call when call DailTo API.
     * @param num phone num.
     */
    public void startCpPhoneCallFromDailTo(String num) {
        DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mCarPlayPhoneInfo.startCpPhoneCallFromDailTo(num, currentDeviceHandle);
    }

    /**
     * End phone call when touched in widget.
     *
     */
    public void endCpPhoneCallFromWidget(int acceptAction, byte[] callUuid) {
        LogUtil.info(TAG, "endCpPhoneCallFromWidget");
        DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_Call_EndCall(currentDeviceHandle, acceptAction, callUuid);
    }

    /**
     * swap phone call when touched in widget.
     *
     */
    public void swapCpPhoneCallFromWidget() {
        LogUtil.info(TAG, "swapCpPhoneCallFromWidget");
        DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_Call_SwapCalls(currentDeviceHandle);
    }

    /**
     * merge phone call when touched in widget.
     *
     */
    public void mergeCpPhoneCallFromWidget() {
        LogUtil.info(TAG, "swapCpPhoneCallFromWidget");
        DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_Call_MergeCalls(currentDeviceHandle);
    }

    /**
     * setTransmissionState.
     *
     * @param gear is latest gear.
     */
    public void setTransmissionState(VehicleGear gear) {
        switch (gear) {
            case VEHICLE_GEAR_P:
                mTransmissionState = 'P';
                break;
            case VEHICLE_GEAR_R:
                mTransmissionState = 'R';
                break;
            case VEHICLE_GEAR_N:
                mTransmissionState = 'N';
                break;
            case VEHICLE_GEAR_D:
                mTransmissionState = 'D';
                break;
            default:
                mTransmissionState = 'U';
                break;
        }
    }

    public char getTransmissionState() {
        return mTransmissionState;
    }

    // The timer may be not used.
    private class LocationDataHandler {

        /**
         * task status.
         */
        private static final int IDLE = 0;
        private static final int STARTED = 1;
        private static final int CANCELLED = 2;
        private static final int STOPPD = 3;

        /**
         * Updata location data periodically by 1HZ.
         */
        private static final int INTEVAL = 1000;

        private Timer mTimer;
        private TimerTask mTask;

        public LocationDataHandler() {
            mTimer = new Timer();
        }

        public void start() {
            onHandler();
            mTimer.schedule(mTask, 0, INTEVAL);
        }

        public void cancel() {
            mTask.cancel();
        }

        public void stop() {
            mTask.cancel();
            mTimer.cancel();
        }

        private void onHandler() {
            mTask = new TimerTask() {
                @Override
                public void run() {
                    System.out.println("onHandler");
                    // send locate data to iapcontroller
                    // mIapController.sendGPGGAInfo();
                }
            };
        }

    }

    /*
     * get call DisplayName.
     */
    private void updateMuteStatus(int status) {
        mCarPlayManager.notifyPhoneMuteStatus(status);
    }

    /**
     * check vehicel model.
     *
     */
    public void checkVehicleModel() {
        mCarPlayCallStateManager.checkVehicleModel();
    }


    public boolean isRingingCallState() {
        return mCarPlayCallStateManager.isRingingCallState();
    }

    /**
     * get isRingingCallState.
     *
     */
    public boolean isCallStateActived() {
        return mCarPlayCallStateManager.isCallStateActived();
    }

    /**
     * get isActiveCallState.
     *
     */
    public boolean isActiveCallState() {
        return mCarPlayCallStateManager.isActiveCallState();
    }

    /*
     * get call DisplayName.
     */
    private void updateBatteryLevel(int level) {
        mCarPlayPhoneIpcStatus.notifyPhoneBatteryLevel(level);
    }

    /*
     * get call DisplayName.
     */
    private void updateSignalStrength(int level) {
        mCarPlayPhoneIpcStatus.notifyPhoneSignalStrength(level);
    }

    /**
     * get CarPlayCallStateManager.
     */
    public int getCurrentPhoneStatus() {
        return mCarPlayCallStateManager.getCurrentPhoneStatus();
    }
}
