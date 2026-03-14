///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    WifiAccessPoint.java
/// @brief   The class of Wifi Access Point.
/// @details Create or close Wifi Access Point.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-25                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.wifi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiConfiguration.GroupCipher;
import android.net.wifi.WifiConfiguration.KeyMgmt;
import android.net.wifi.WifiConfiguration.PairwiseCipher;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.ResultReceiver;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiSecurityMode;
import com.google.android.projection.protocol.CarWifi;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.SettableFuture;

import java.lang.reflect.Field;
import java.util.BitSet;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;


/**
 * Sets up a WiFi access point using the configuration specified in the app settings.
 * Makes many calls into system APIs using reflection to bring up the AP.
 */
public class WifiAccessPoint {
    private static final String TAG = "WifiAccessPoint";
    private static final String AP_STATE_CHANGED_ACTION = "android.net.wifi.WIFI_AP_STATE_CHANGED";
    private static final String FAILED_TO_FIND_HOST_IP = "Failed to find host IP";
    private static final String FAILED_TO_FIND_HOST_BSSID = "Failed to find host BSSID";
    private static final long BRING_UP_TIMEOUT_MILLIS = 5000;
    private static final int WIIFI_SETUP_SLEEP = 2000;
    private static final int BSSID_FORMAT_0 = 0;
    private static final int BSSID_FORMAT_1 = 1;
    private static final int BSSID_FORMAT_2 = 2;
    private static final int BSSID_FORMAT_3 = 3;
    private static final int BSSID_FORMAT_4 = 4;
    private static final int BSSID_FORMAT_5 = 5;
    private static final int TETHERING_WIFI = 0;
    private static final int GET_RETRY_COUNT = 3;
    private static final int GET_RETRY_SLEEP_50 = 100;
    // Hardcode the channel for now.  It's needed to set the AP up on 5 GHz for Mojave.
    private static final int CHANNEL = 36;

    private Context mContext = null;
    private WifiAccessPointListener mWifiAccessPointListener = null;
    private BroadcastReceiver mApStateReceiver;
    private WifiConfiguration mWifiConfig;
    private WifiApThread mThread;
    private NetworkInterface mHostInterface;
    private volatile Inet4Address mHostInet4Address;
    private volatile String mHostBssid;
    private volatile String mHostIp;

    /**
     * WifiAccessPoint.
     */
    public WifiAccessPoint(Context context) {
        mContext = context;
    }

    /**
     * Start wifi AP.
     */
    public void startWifiAp(WifiAccessPointListener wifiAccessPointListener) {
        LogUtil.info(TAG, "startWifiAp is invoke!");
        mWifiAccessPointListener = wifiAccessPointListener;
        //initialize(mContext);
        mThread = new WifiApThread();
        mThread.start();
    }

    /**
     * Translates the configuration from the app settings to the Android framework's
     * WifiConfiguration.  Uses reflection to set the band and channel of the AP.
     */
    private WifiConfiguration createConfig() throws NoSuchFieldException, IllegalAccessException {
        LogUtil.info(TAG, "createConfig is invoke!");
        WifiConfiguration config = new WifiConfiguration();
        config.getClass().getDeclaredField("apBand").setInt(config, 1); // AP_BAND_5GHZ
        config.getClass().getDeclaredField("apChannel").setInt(config, CHANNEL);
        //config.hiddenSSID = true;
        config.SSID = "AndroidAP_4261";
        config.allowedKeyManagement.set(KeyMgmt.WPA2_PSK);
        config.allowedPairwiseCiphers.set(PairwiseCipher.CCMP);
        config.allowedGroupCiphers.set(GroupCipher.CCMP);
        config.preSharedKey = "12345678";
        return config;
    }

    /**
     * Calls IConnectivityManager#startTethering() via reflection.
     * ConnectivityManager#startTethering() isn't used because it's impossible to call via
     * reflection - ConnectivityManager.OnStartTetheringCallback() can't be subclassed.
     * @param callback callback to receive status updates on
     * @throws Exception any reflection problem
     */
    private void startTethering(OnStartTetheringCallback callback) throws Exception {
        LogUtil.info(TAG, "startTethering is invoke");
        ConnectivityManager connectManager =
             (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        Field connectivityManagerBackingService =
            connectManager.getClass().getDeclaredField("mService");
        connectivityManagerBackingService.setAccessible(true);
        Object connectivityManager = connectivityManagerBackingService.get(connectManager);
        ResultReceiver resultReceiver = new ResultReceiver(new Handler(Looper.getMainLooper())) {
            @Override
            protected void onReceiveResult(int resultCode, Bundle resultData) {
                LogUtil.info(TAG, "startTethering onReceiveResult is " + resultCode);
                if (resultCode == 0) {
                    callback.onTetheringStarted();
                } else {
                    callback.onTetheringFailed(resultCode);
                }
            }
        };
        connectivityManager.getClass().getDeclaredMethod(
                "startTethering", Integer.TYPE, ResultReceiver.class, Boolean.TYPE)
                .invoke(connectivityManager, TETHERING_WIFI, resultReceiver, false);
    }

    /**
     * Stops tethering.  This also switches the WiFi back into station mode.
     * @return true if successful; false if there was a reflection error
     */
    private boolean stopTethering() {
        try {
            WifiManager wifiManager = (WifiManager)
                mContext.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            return (Boolean) wifiManager.getClass().getDeclaredMethod("stopSoftAp")
                .invoke(wifiManager);
        } catch (NoSuchMethodException nsme) {
            try {
                ConnectivityManager connectManager =
                    (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectManager != null) {
                    connectManager.getClass().getDeclaredMethod("stopTethering", Integer.TYPE)
                        .invoke(connectManager, TETHERING_WIFI);
                }
                return true;
            } catch (Exception exception) {
                LogUtil.error(TAG, "Failed to disable AP mode", exception);
                return false;
            }
        } catch (Exception exception) {
            LogUtil.error(TAG, "Failed to disable AP mode", exception);
            return false;
        }
    }

    /**
     * Android 8.0 WiFi Ap Settings
     * <uses-permission android:name="android.permission.TETHER_PRIVILEGED" />
     */
    public void controlTethering(Context context, boolean value) {
        LogUtil.debug(TAG, "controlTethering is invoke");
        ConnectivityManager connectivityManager = (ConnectivityManager)context
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (value) {
            if (connectivityManager != null) {
                connectivityManager.startTethering(ConnectivityManager.TETHERING_WIFI,
                false, new ConnectivityManager.OnStartTetheringCallback() {
                    @Override
                public void onTetheringStarted() {
                        LogUtil.debug(TAG, "setWiFiApEnable_O onTetheringStarted");
                        // Don't fire a callback here, instead wait for the next update from wifi.
                        onWifiApStarted();
                    }

                    @Override
                public void onTetheringFailed() {
                        LogUtil.debug(TAG, "setWiFiApEnable_O onTetheringFailed");
                        notifiTetherFailed();
                        // TODO: Show error.
                    }
                });
            }
        } else {
            connectivityManager.stopTethering(ConnectivityManager.TETHERING_WIFI);
        }
    }

    /**
     * Switches the WiFi into access point mode.
     * @param config the configuration to use for the AP
     * @return whether enabling tethering is required
     * @throws Exception any reflection problems
     */
    private boolean setWifiApEnabled(WifiConfiguration config) throws Exception {
        LogUtil.info(TAG, "setWifiApEnabled is invoke");
        boolean success;
        WifiManager wifiManager = (WifiManager)
                mContext.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        try {
            success = (Boolean) wifiManager.getClass()
                .getDeclaredMethod("startSoftAp", config.getClass())
                .invoke(wifiManager, config);
        } catch (NoSuchMethodException exception) {
            success = (Boolean) wifiManager.getClass()
                .getDeclaredMethod("setWifiApEnabled", config.getClass(), Boolean.TYPE)
                .invoke(wifiManager, config, true);
        }
        LogUtil.info(TAG, "setWifiApEnabled success is" + success);
        if (!success) {
            throw new UnknownError("Enabling WiFi returned false");
        }
        LogUtil.info(TAG, "setWifiApEnabled return is" + success);
        return success;
    }

    /**
     * Starts tethering via WiFi.  Normally, this would also switch the WiFi adapter into AP mode,
     * but we want to specify our own AP configuration.  In order to provide a temporary AP config,
     * we explicitly switch into AP mode before starting to tether.
     * @param executorService ExecutorService to run tethering call on
     * @return Future that will be set when AP and DHCP server is up
     */
    private SettableFuture<?> tether() {
        LogUtil.info(TAG, "tether is invoke");
        final SettableFuture<?> tetheringStarted = SettableFuture.create();
        try {
            startTethering(new OnStartTetheringCallback() {
                @Override
                public void onTetheringStarted() {
                    LogUtil.info(TAG, "DHCP server up!");
                    onWifiApStarted();
                    if (!tetheringStarted.set(null)) {
                        // Timed out or cancelled, so stop tethering and bring down AP
                        teardown();
                    }
                }

                @Override
                public void onTetheringFailed(int errorCode) {
                    String error = "Failed to bring up DHCP server: " + errorCode;
                    LogUtil.error(TAG, error);
                    notifiTetherFailed();
                    if (!tetheringStarted.setException(new RuntimeException(error))) {
                        // Bring down AP, just in case tethering code doesn't do so
                        teardown();
                    }
                }
            });
        } catch (Exception exception) {
            LogUtil.error(TAG, "tether exception: " + exception);
        }
        return tetheringStarted;
    }

    /**
     * Called when wifi ap started.
     */
    private void onWifiApStarted() {
        LogUtil.info(TAG, "onWifiApStarted is invoke");
        WifiConnectInfo wifiConnectInfo = null;
        WifiManager wifiManager = (WifiManager)
                mContext.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            mWifiConfig = wifiManager.getWifiApConfiguration();
            wifiConnectInfo = new WifiConnectInfo();
            if (mWifiConfig != null) {
                wifiConnectInfo.setWifiSsid(mWifiConfig.SSID);
                wifiConnectInfo.setWifiPassword(mWifiConfig.preSharedKey);
                //wifiConnectInfo.setPort(mWifiConfig.);
                wifiConnectInfo.setWifiSecurityType(CarWifi.WPA2_PERSONAL);
                wifiConnectInfo.setHostBssid(getHostBssid());
                LogUtil.info(TAG, "wifi info Ssid:" + mWifiConfig.SSID
                    + " Password:" + mWifiConfig.preSharedKey);
            }
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            if (wifiInfo != null) {
                wifiConnectInfo.setHostIp(getHostIp());
            }
        }

        LogUtil.info(TAG, "wifi info Bssid:" + getHostBssid() + " IP:" + getHostIp());

        notifiTetherSuccess(wifiConnectInfo);
    }

    /**
     * Format host bssid.
     */
    private String formatHostBssid(byte[] bssid) {
        String hostBssid = String.format("%02x:%02x:%02x:%02x:%02x:%02x",
                bssid[BSSID_FORMAT_0], bssid[BSSID_FORMAT_1],
                bssid[BSSID_FORMAT_2], bssid[BSSID_FORMAT_3],
                bssid[BSSID_FORMAT_4], bssid[BSSID_FORMAT_5]);
        return hostBssid;
    }

    /**
     * get host bssid.
     */
    private String getHostBssid() {
        String hostBssid = null;
        if (mHostInterface == null) {
            try {
                String apInterfaceName = LinkController.getInstance().getApInterfaceName();
                Enumeration<NetworkInterface> interfaces = NetworkInterface
                    .getNetworkInterfaces();
                if (interfaces != null) {
                    while (interfaces.hasMoreElements()) {
                        NetworkInterface iface = interfaces.nextElement();
                        LogUtil.info(TAG, "interfaces is " + iface.toString());
                        String interfaceName = iface.getDisplayName();
                        LogUtil.info(TAG, "interfaceName is " + interfaceName);
                        if (apInterfaceName != null
                            && (!TextUtils.isEmpty(interfaceName))
                            && interfaceName.indexOf(apInterfaceName) == -1) {
                            continue;
                        } else {
                            LogUtil.info(TAG, "mHostInterface is " + mHostInterface);
                            mHostInterface = iface;
                        }
                    }
                }
            } catch (SocketException exception) {
                LogUtil.error(TAG, "getHostBssid SocketException : " + exception);
            }
        }
        if (mHostInterface != null) {
            try {
                hostBssid = formatHostBssid(mHostInterface.getHardwareAddress());
                LogUtil.info(TAG, "getHostBssid mHostBssid : " + mHostBssid);
            } catch (SocketException exception) {
                LogUtil.error(TAG, "getHostBssid SocketException : " + exception);
            }
        }
        return hostBssid;
    }

    /**
     * get host ip.
     */
    private String getHostIp() {
        if (mHostInet4Address == null && mHostInterface != null) {
            for (Enumeration<InetAddress> addresses = mHostInterface.getInetAddresses();
                addresses.hasMoreElements(); ) {
                InetAddress address = addresses.nextElement();
                LogUtil.info(TAG, "address is " + address);
                if (!address.isLoopbackAddress() && address instanceof Inet4Address) {
                    mHostInet4Address = (Inet4Address) address;
                }
            }
        }
        if (mHostInet4Address != null) {
            LogUtil.info(TAG, "getHostIp mHostIp : " + mHostInet4Address.getHostAddress());
            return mHostInet4Address.getHostAddress();
        } else {
            return null;
        }
    }

    /**
     * Brings up the WiFi AP.  Status is reported through the returned Future.  If the AP is not
     * initialized before a timeout, then the Future is cancelled.
     * @param context.
     */
    public void initialize(Context context) {
        LogUtil.info(TAG, "initialize is invoke");
        SettableFuture<Object> accessPointUpFuture = SettableFuture.create();
        AtomicBoolean tetheringRequired = new AtomicBoolean();
        final IntentFilter filter = new IntentFilter();
        filter.addAction(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        filter.addAction(ConnectivityManager.ACTION_TETHER_STATE_CHANGED);
        context.registerReceiver(mApStateReceiver, filter);
        try {
            tetheringRequired.set(setWifiApEnabled(createConfig()));
        } catch (Exception exception) {
            LogUtil.error(TAG, "initialize exception:" + exception);
        }

        mApStateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                LogUtil.info(TAG, "mApStateReceiver onReceive:" + intent);
                int isWiFiApState = intent.getIntExtra(
                    WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
                // int wifiState = intent.getIntExtra("wifi_state", 0);
                // LogUtil.info(TAG, "mApStateReceiver wifiState:" + wifiState);
                LogUtil.info(TAG, "mApStateReceiver isWiFiApState:" + isWiFiApState);
                switch (isWiFiApState) {
                    case WifiManager.WIFI_AP_STATE_ENABLING: // WIFI_AP_STATE_ENABLING
                        LogUtil.info(TAG, "AP is coming up");
                        break;
                    case WifiManager.WIFI_AP_STATE_ENABLED: // WIFI_AP_STATE_ENABLED
                        LogUtil.info(TAG, "AP up!");
                        boolean cancelled = false;
                        if (tetheringRequired.get()) {
                            tether();
                            cancelled = false;
                        } else {
                            teardown();
                        }
                        break;
                    case WifiManager.WIFI_AP_STATE_FAILED: // WIFI_AP_STATE_FAILED
                        String error = "Failed to bring up AP: "
                                + intent.getIntExtra("wifi_ap_error_code", -1);
                        LogUtil.error(TAG, error);
                        break;
                    default:
                        LogUtil.debug(TAG, "Got new AP state " + isWiFiApState);
                }
            }
        };
    }

    /**
     * Brings down the WiFi AP if it is running.
     */
    public synchronized void teardown() {
        stopTethering();
        mContext.unregisterReceiver(mApStateReceiver);
    }

    /**
     * Wifi AP thread.
     */
    private class WifiApThread extends Thread {
        @Override
        public void run() {
            LogUtil.info(TAG, "WifiApThread is run!");
            boolean  enable = false;
            try {
                enable = setWifiApEnabled(createConfig());
            } catch (Exception exception) {
                LogUtil.error(TAG, "initialize exception:" + exception);
            }
            LogUtil.info(TAG, "WifiApThread sleep start!");
            SystemClock.sleep(WIIFI_SETUP_SLEEP);
            LogUtil.info(TAG, "WifiApThread sleep end enable: " + enable);
            if (enable) {
                //tether();
                controlTethering(mContext, true);
            }
        }
    }

    private interface OnStartTetheringCallback {
        /**
         * Called when tethering has been successfully started.
         */
        void onTetheringStarted();

        /**
         * Called when starting tethering failed.
         */
        void onTetheringFailed(int errorCode);
    }

    /**
     * notifiTetherSuccess.
     */
    private void notifiTetherSuccess(WifiConnectInfo wifiConnectInfo) {
        if (mWifiAccessPointListener != null) {
            mWifiAccessPointListener.onTetheringStarted(wifiConnectInfo);
        }
    }

    /**
     * notifiTetherFailed.
     */
    private void notifiTetherFailed() {
        if (mWifiAccessPointListener != null) {
            mWifiAccessPointListener.onTetheringFailed();
        }
    }

    /**
     * Create WifiConnectInfo and re-try.
     *
     * @param wifiAp
     *         wifiAp
     *
     * @return WifiConnectInfo
     */
    public WifiConnectInfo createWifiConnectInfo(WifiConfiguration wifiAp) {
        LogUtil.info(TAG, "createWifiConnectInfo mHostBssid: " + mHostBssid
            + " mHostIp:" + mHostIp);
        if (wifiAp != null) {
            String hostBssid = getHostBssid();
            if (hostBssid != null) {
                mHostBssid = hostBssid;
            }
            String hostIp = getHostIp();
            if (hostIp != null) {
                mHostIp = hostIp;
            }
            if (mHostBssid == null || mHostIp == null) {
                LogUtil.info(TAG, "createWifiConnectInfo start retry ");
                for (int count = 0; count < GET_RETRY_COUNT; count ++) {
                    LogUtil.info(TAG, "createWifiConnectInfo retry count:" + count);
                    SystemClock.sleep(GET_RETRY_SLEEP_50);
                    mHostIp = getHostIp();
                    mHostBssid = getHostBssid();
                    if (mHostBssid != null && mHostIp != null) {
                        LogUtil.info(TAG, "createWifiConnectInfo retry mHostBssid: "
                            + mHostBssid + " mHostIp:" + mHostIp);
                        break;
                    }
                }
            }
        }
        return newConnectInfo(wifiAp, mHostIp, mHostBssid);
    }

    /**
     * new WifiConnectInfo by wifiAp.
     *
     * @param wifiAp
     *         wifiAp
     *
     * @return WifiConnectInfo
     */
    public WifiConnectInfo newConnectInfo(WifiConfiguration wifiAp,
            String hostIp, String hostBssid) {
        LogUtil.info(TAG, "newConnectInfo hostBssid: " + hostBssid
            + " hostIp:" + hostIp);
        if (wifiAp != null) {
            WifiConnectInfo wifiConnectInfo = new WifiConnectInfo();
            wifiConnectInfo.setWifiSsid(wifiAp.SSID);
            wifiConnectInfo.setWifiPassword(wifiAp.preSharedKey);
            wifiConnectInfo.setWifiSecurityType(CarWifi.WPA2_PERSONAL);
            /*
            BitSet securityBit = wifiAp.allowedKeyManagement;
            if (securityBit.get(WifiConfiguration.KeyMgmt.WPA2_PSK)) {
                wifiConnectInfo.setWifiSecurityType(CarWifi.WPA2_PERSONAL);
            } else {
                wifiConnectInfo.setWifiSecurityType(CarWifi.OPEN);
            }
            */
            if (hostBssid != null) {
                wifiConnectInfo.setHostBssid(hostBssid);
            } else {
                wifiConnectInfo.setHostBssid("00:11:22:33:44:55");
            }
            if (hostIp != null) {
                wifiConnectInfo.setHostIp(hostIp);
            } else {
                wifiConnectInfo.setHostIp("192.168.49.1");
            }
            wifiConnectInfo.setApChannel(wifiAp.apChannel);
            return wifiConnectInfo;
        }
        return null;
    }

}
