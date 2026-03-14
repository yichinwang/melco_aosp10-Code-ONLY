/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIFI_PARAMETER_MANAGER;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiConnectedDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiParameter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

class WifiParameterManager {

    private static final String HW_ADDRESS_PATTERN = ".+HWaddr (1?[0-9a-f:]+).+";
    private static final String HW_ADDRESS_START = "HWaddr ";
    private static final int HW_ADDRESS_SIZE = 17;
    private static final int EXACT_AP_PARAMS_NUMBER = 16;
    private static final String RSSI_PATTERN = "^.[a-fA-F0-9:]{17}. .*[-+0-9].";
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(WIFI_PARAMETER_MANAGER);
    private static final LogCMS mLog = new LogCMS("WifiParameterManager", "CMSImpl");
    private final ConnectionManagementService mContext;

    WifiParameterManager(@NonNull ConnectionManagementService context) {
        mContext = context;
    }

    @Nullable
    WifiParameter collectParameters() {
        WifiManager wifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        WifiParameter result;
        if (wifiManager != null) {
            RxTxValues rxTxValue = retrieveWifiAPRxTx();
            result =
                    new WifiParameter(
                            retrieveWiFiSSID(wifiManager),
                            retrieveWiFiPass(wifiManager),
                            retrieveWiFiMACAddress(wifiManager),
                            rxTxValue.getRx(),
                            rxTxValue.getTx(),
                            getDevicesList());
        } else {
            result = null;
        }
        return result;
    }

    @NonNull
    private List<WifiConnectedDevice> getDevicesList() {
        List<WifiConnectedDevice> result = new ArrayList<>();
        try {
            String interfaceName = getApInterfaceName();
            Process proc = Runtime.getRuntime().exec("iwpriv " + interfaceName + " getRSSI");
            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(proc.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.matches(RSSI_PATTERN)) {
                    List<String> rssiRecord =
                            Arrays.asList(
                                    line.replaceAll("\\[", "")
                                            .replaceAll("\\]", "")
                                            .trim()
                                            .split(" "));
                    result.add(
                            new WifiConnectedDevice(
                                    rssiRecord.get(0),
                                    CmsUtils.getIntegerFromString(rssiRecord.get(1), 0)));
                }
            }
        } catch (IOException ex) {
            mLogdog.w(LogDogEnums.WifiParameterManagerEnum.GET_DEVICES_LIST, ex);
            mLog.d("getDevicesList ex " + ex.getMessage());
        }

        for (WifiConnectedDevice dev : result) {
            mLogdog.i(LogDogEnums.WifiParameterManagerEnum.GET_DEVICES_LIST, dev.toString());
            mLog.d("getDevicesList dev " + dev.toString());
        }
        return result;
    }

    @NonNull
    private String retrieveWiFiSSID(@Nullable WifiManager manager) {
        String ssid = "";
        if (manager != null) {
            ssid = manager.getWifiApConfiguration().SSID;
        }
        mLogdog.i(LogDogEnums.WifiParameterManagerEnum.RETRIEVE_WI_FI_SSID, ssid);
        return ssid;
    }

    @NonNull
    private String retrieveWiFiPass(@Nullable WifiManager manager) {
        String pass = "";
        if (manager != null) {
            pass = manager.getWifiApConfiguration().preSharedKey;
        }
        mLogdog.i(LogDogEnums.WifiParameterManagerEnum.RETRIEVE_WI_FI_PASS, pass);
        return pass;
    }

    @NonNull
    private RxTxValues retrieveWifiAPRxTx() {
        RxTxValues result = null;
        try {
            Process proc = Runtime.getRuntime().exec("cat /proc/net/dev");
            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(proc.getInputStream()));
            String line;
            String interfaceName = getApInterfaceName();

            while ((line = reader.readLine()) != null) {
                if (line.contains(interfaceName)) {
                    List<String> apValues =
                            Arrays.asList(
                                    line.replaceAll(interfaceName + ":", "")
                                            .replaceAll("\\s+", " ")
                                            .trim()
                                            .split(" "));
                    if (apValues.size() == EXACT_AP_PARAMS_NUMBER) {
                        result =
                                new RxTxValues(
                                        CmsUtils.getIntegerFromString(apValues.get(0), 0),
                                        CmsUtils.getIntegerFromString(apValues.get(8), 0));
                        break;
                    }
                }
            }
        } catch (IOException ex) {
            mLogdog.w(LogDogEnums.WifiParameterManagerEnum.RETRIEVE_WIFI_APRX_TX, ex);
        }
        if (result == null) {
            result = new RxTxValues(0, 0);
        }
        mLogdog.i(LogDogEnums.WifiParameterManagerEnum.RETRIEVE_WIFI_APRX_TX, result.toString());
        return result;
    }

    @NonNull
    private String retrieveWiFiMACAddress(@Nullable WifiManager manager) {
        String mWifiApMac = "";
        if (manager != null) {
            int state = manager.getWifiApState();
            if (state == WifiManager.WIFI_AP_STATE_ENABLED
                    || state == WifiManager.WIFI_AP_STATE_ENABLING) {
                try {
                    Process proc = Runtime.getRuntime().exec("ifconfig -a");
                    BufferedReader reader =
                            new BufferedReader(new InputStreamReader(proc.getInputStream()));
                    String line;
                    String interfaceName = getApInterfaceName();
                    while ((line = reader.readLine()) != null) {
                        if (Pattern.matches(interfaceName + HW_ADDRESS_PATTERN, line)) {
                            int startHwaddr =
                                    line.indexOf(HW_ADDRESS_START) + HW_ADDRESS_START.length();

                            mWifiApMac =
                                    line.substring(startHwaddr, startHwaddr + HW_ADDRESS_SIZE)
                                            .replace(":", "");
                        }
                    }
                } catch (IOException ex) {
                    mLogdog.w(LogDogEnums.WifiParameterManagerEnum.RETRIEVE_WI_FI_MACADDRESS, ex);
                }
            }
        }
        mLogdog.i(LogDogEnums.WifiParameterManagerEnum.RETRIEVE_WI_FI_MACADDRESS, mWifiApMac);
        return mWifiApMac;
    }

    @NonNull
    private String getApInterfaceName() {
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        return wifiManager.getApInterfaceName();
    }

    static class RxTxValues {
        private int mRx;
        private int mTx;

        public RxTxValues(int rx, int tx) {
            mRx = rx;
            mTx = tx;
        }

        public int getRx() {
            return mRx;
        }

        public int getTx() {
            return mTx;
        }

        @Override
        @NonNull
        public String toString() {
            return "rx=" + mRx + ", tx=" + mTx;
        }
    }
}
