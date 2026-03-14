/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.net;

import android.net.wifi.WifiConfiguration;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.ConnectionCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;


import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class WiFiClientHelper {

    private ConnectionCounter mConnectionCounter;
    private String mLastConnectedWiFiNetworkSSID = "unknown";
    private int mLastConnectedWiFiNetworkID = -1;

    private ConnectionManagementServiceManager mConnectionManagementServiceManager;

    public WiFiClientHelper(ConnectionCounter connectionCounter) {
        mConnectionCounter = connectionCounter;

        IBinder cmsBinder = ExtSrvManager.getInstance().getService(CMS_SERVICE);

        if (cmsBinder != null) {
            ConnectionManagementServiceManager.setBinder(cmsBinder);
            mConnectionManagementServiceManager = ConnectionManagementServiceManager.getInstance();
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.CANT_CONNECT_TO_CMS);
        }
    }

    public boolean isWifiConfigNeeded() {
        return isSavedNetworkExist() == false
                || mConnectionCounter.getCount() >= ConnectionCounter.CONNECTION_MAX_VALUE;
    }

    public boolean isSavedNetworkExist() {
        boolean result = false;

        if (mConnectionManagementServiceManager != null) {
            List<WifiConfiguration> list = mConnectionManagementServiceManager.getConfiguredNetworks();
            if (list != null) {
                result = !list.isEmpty();
                printSavedNetworksList(list);
            }
        }

        OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper, "Saved network exists: " + result);

        return result;
    }

    public void saveLastConnectedWiFiNetwork() {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                "Save connected WiFi network ID");
        if (mConnectionManagementServiceManager == null) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                    "Save last connected WiFi network ID failed: wifi == null");
        } else {
            mLastConnectedWiFiNetworkID = mConnectionManagementServiceManager.getConnectionInfo().getNetworkId();
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                    "Connected WiFi network ID: " + mLastConnectedWiFiNetworkID);
            mLastConnectedWiFiNetworkSSID = findSSID(mLastConnectedWiFiNetworkID);
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                    "Connected WiFi network SSID: " + mLastConnectedWiFiNetworkSSID);
            printSavedNetworksList(mConnectionManagementServiceManager.getConfiguredNetworks());
        }
    }

    public String getLastConnectedWiFiNetworkSSID() {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                "Last connected WiFi network SSID: " + mLastConnectedWiFiNetworkSSID);
        return mLastConnectedWiFiNetworkSSID;
    }

    public void forgetLastConnectedWiFiNetwork() {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper, "Forget last connected WiFi network");
        if (mConnectionManagementServiceManager != null) {
            if (mLastConnectedWiFiNetworkID != -1) {
                OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper, "Forget WiFi network, " +
                        "netId: " + mLastConnectedWiFiNetworkID + " SSID: " + mLastConnectedWiFiNetworkSSID);
                mConnectionManagementServiceManager.forget(mLastConnectedWiFiNetworkID, null);
            }
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper, "Forget WiFi network failed wifi == null");
        }
    }

    private String findSSID(int networkID) {
        List<WifiConfiguration> listOfConfigurations = mConnectionManagementServiceManager.getConfiguredNetworks();
        for (WifiConfiguration configuration: listOfConfigurations) {
            if (configuration.networkId == networkID) {
                String ssid = configuration.SSID;
                if (MelcoPL.isProductEnabled()) {
                    ssid = md5sum(configuration.SSID);
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,"md5sum of SSID used for production SW");
                }
                OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                        "findSSID: networkID: " + networkID + " SSID: " + ssid);
                return ssid;
            }
        }
        return "unknown ssid";
    }

    private void printSavedNetworksList(List<WifiConfiguration> listOfConfigurations) {
        if (!MelcoPL.isProductEnabled()) {
            for (WifiConfiguration configuration: listOfConfigurations) {
                OtaLog.d(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                        "Saved network: " + configuration.toString());
            }
        }
    }

    private String md5sum(String str) {
        String hashString = "";
        try {
            MessageDigest digest = null;
            digest = MessageDigest.getInstance("MD5");
            digest.update(str.getBytes());
            BigInteger hash = new BigInteger(1, digest.digest());
            hashString = hash.toString(16);
        } catch (NoSuchAlgorithmException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WiFiClientHelper,
                    "Unable to compute md5sum for string" + e);
        }
        return hashString;
    }
}
