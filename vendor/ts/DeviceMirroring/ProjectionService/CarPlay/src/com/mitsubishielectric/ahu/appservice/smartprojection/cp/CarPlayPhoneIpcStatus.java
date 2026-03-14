/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayPhoneIpcStatus.java
/// @brief    CarPlayPhoneIpcStatus.
/// @details  CarPlayPhoneIpcStatus.
/// @version 1.0
/// @author  shichuangkai
/// @date    2020-02-16
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-02-16           shichuangkai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp;

import android.content.Context;
import android.location.GpsStatus;
import android.location.GpsSatellite;
import android.location.Location;
import android.content.Intent;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.NetworkInfo;
import android.net.ConnectivityManager;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.util.Timer;
import java.util.TimerTask;
import java.util.Arrays;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * The Manager of CarPlayPhoneIpcStatus module, and be called by CarPlayIap2Manager.
 */
public class CarPlayPhoneIpcStatus {
    private static final String TAG = "CarPlayPhoneIpcStatus";

    /*
     * The context used to delivered to VehicleDataProvider when it initialize.
     */
    private static Context mContext;

    private CarPlayManager mCarPlayManager = null;

    // IPC CONNECT ID
    private static final int PHONE_IPC_CONNECTID = 1;

    private static final int FIXED_LEVEL_FOR_DISCONNECTED = 127;

    private int mBatteryLevel = 0;
    private int mSignalStrength = 0;
    private int mFavortieStatus = 0;
    private String mDeviceName = "";

    private PhoneStatus mPhoneStatus;
    private boolean mIsSessionEstablished = false;

    /**
     * The construct of the class.
     */
    public CarPlayPhoneIpcStatus(Context context, CarPlayManager manager) {
        mContext = context;
        mCarPlayManager = manager;

        mPhoneStatus = new PhoneStatus();
    }


    public void notifyPhoneBatteryLevel(int level) {
        LogUtil.info(TAG, "notifyPhoneBatteryLevel = " + level);
        mBatteryLevel = level;
        if (mIsSessionEstablished) {
            mPhoneStatus.setBatteryLevel(mBatteryLevel);
            mPhoneStatus.setPowerSignal(mSignalStrength);
            mPhoneStatus.setFavourite(mFavortieStatus);
            mPhoneStatus.setNetworkId(0);
            mPhoneStatus.setConnectedPhoneId(PHONE_IPC_CONNECTID);
            LogUtil.info(TAG, "notifyPhoneStatusInformation " + mFavortieStatus);
            mCarPlayManager.notifyPhoneStatusInformation(
                mPhoneStatus, IpcManagerConstants.PhoneInfoCode.PHONE_STATUS, null);
        }
    }

    public void notifyPhoneSignalStrength(int level) {
        LogUtil.info(TAG, "notifyPhoneSignalStrength " + level);
        mSignalStrength = level;
        if (mIsSessionEstablished) {
            mPhoneStatus.setBatteryLevel(mBatteryLevel);
            mPhoneStatus.setPowerSignal(mSignalStrength);
            mPhoneStatus.setFavourite(mFavortieStatus);
            mPhoneStatus.setNetworkId(0);
            mPhoneStatus.setConnectedPhoneId(PHONE_IPC_CONNECTID);
            LogUtil.info(TAG, "notifyPhoneStatusInformation " + mFavortieStatus);
            mCarPlayManager.notifyPhoneStatusInformation(
                mPhoneStatus, IpcManagerConstants.PhoneInfoCode.PHONE_STATUS, null);
        }
    }

    public void setPhoneDeviceName(String devName) {
        LogUtil.info(TAG, "setPhoneDeviceName " + devName);
        mDeviceName = devName;
    }

    /**
     * Notify session established.
     */
    public void onSessionEstablished() {
        mIsSessionEstablished = true;
        LogUtil.info(TAG, "onSessionEstablished");
        mFavortieStatus = mCarPlayManager.getCarplayFavortieStatus();
        mPhoneStatus.setBatteryLevel(mBatteryLevel);
        mPhoneStatus.setPowerSignal(mSignalStrength);
        mPhoneStatus.setFavourite(mFavortieStatus);
        mPhoneStatus.setNetworkId(0);
        mPhoneStatus.setConnectedPhoneId(PHONE_IPC_CONNECTID);
        LogUtil.info(TAG, "notifyPhoneStatusInformation " + mFavortieStatus);
        mCarPlayManager.notifyPhoneStatusInformation(
            mPhoneStatus, IpcManagerConstants.PhoneInfoCode.PHONE_READY, mDeviceName);
    }

    /**
     * Notify session destoryed.
     */
    public void onSessionDestoryed() {
        mIsSessionEstablished = false;
        LogUtil.info(TAG, "onSessionDestoryed");
        mPhoneStatus.setBatteryLevel(FIXED_LEVEL_FOR_DISCONNECTED);
        mPhoneStatus.setPowerSignal(FIXED_LEVEL_FOR_DISCONNECTED);
        mPhoneStatus.setFavourite(0);
        mPhoneStatus.setNetworkId(0);
        mPhoneStatus.setConnectedPhoneId(PHONE_IPC_CONNECTID);
        LogUtil.info(TAG, "notifyPhoneStatusInformation " + mFavortieStatus);
        mCarPlayManager.notifyPhoneStatusInformation(
            mPhoneStatus, IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED, mDeviceName);

        // send Clear Browsing to ipc
        List<CallListItem> ipcCallList = new ArrayList<CallListItem>();
        mCarPlayManager.notifyPhoneBrowsingStatusInformation(
            mPhoneStatus, IpcManagerConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING,
            ipcCallList);

        // clear phone status info.
        clearPhoneStatusInfo();
    }

    /**
     * Notify change Favorite.
     */
    public void changeFavorite() {
        LogUtil.info(TAG, "changeFavorite");
        mFavortieStatus = mCarPlayManager.getCarplayFavortieStatus();
        mPhoneStatus.setBatteryLevel(mBatteryLevel);
        mPhoneStatus.setPowerSignal(mSignalStrength);
        mPhoneStatus.setFavourite(mFavortieStatus);
        mPhoneStatus.setNetworkId(0);
        mPhoneStatus.setConnectedPhoneId(PHONE_IPC_CONNECTID);
        LogUtil.info(TAG, "notifyPhoneStatusInformation " + mFavortieStatus);
        mCarPlayManager.notifyPhoneStatusInformation(
            mPhoneStatus, IpcManagerConstants.PhoneInfoCode.PHONE_STATUS, null);
    }

    /**
     * clear phone status info when Ssession disconnect.
     */
    private void clearPhoneStatusInfo() {
        mBatteryLevel = 0;
        mSignalStrength = 0;
        mFavortieStatus = 0;
        mDeviceName = "";
    }

    /**
     * get phone status.
     */
    public PhoneStatus getCurPhoneStatus() {
        return mPhoneStatus;
    }

}
