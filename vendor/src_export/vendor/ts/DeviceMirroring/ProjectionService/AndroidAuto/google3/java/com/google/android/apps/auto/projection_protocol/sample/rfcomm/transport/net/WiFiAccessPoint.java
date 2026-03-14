package com.google.android.embedded.projection.transport.net;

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
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.util.Log;
import com.google.android.embedded.projection.AndroidAutoHeadunitLog;
import com.google.android.embedded.projection.settings.Settings;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiSecurityMode;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.SettableFuture;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;

/**
 * Sets up a WiFi access point using the configuration specified in the app settings.
 *
 * Makes many calls into system APIs using reflection to bring up the AP.
 */
public class WiFiAccessPoint {
    private static final String TAG =
            AndroidAutoHeadunitLog.getTag(WiFiAccessPoint.class.getSimpleName());
    private static final String AP_STATE_CHANGED_ACTION = "android.net.wifi.WIFI_AP_STATE_CHANGED";
    private static final long BRING_UP_TIMEOUT_MILLIS = 5000;
    private static final int TETHERING_WIFI = 0;
    // Hardcode the channel for now.  It's needed to set the AP up on 5 GHz for Mojave.
    private static final int CHANNEL = 36;

    private final Context mContext;
    private final Settings mSettings;

    private ListenableFuture<?> mInitialized;

    @Inject
    public WiFiAccessPoint(Context context, Settings settings) {
        mContext = context;
        mSettings = settings;

        if (mSettings.isCarWifiExternal()) {
            // Assume WiFi is initialized if it's external
            mInitialized = Futures.immediateFuture(null);
        }
    }

    /**
     * Translates the configuration from the app settings to the Android framework's
     * WifiConfiguration.  Uses reflection to set the band and channel of the AP.
     */
    private WifiConfiguration createConfig() throws NoSuchFieldException, IllegalAccessException {
        WifiConfiguration config = new WifiConfiguration();
        config.getClass().getDeclaredField("apBand").setInt(config, 1); // AP_BAND_5GHZ
        config.getClass().getDeclaredField("apChannel").setInt(config, CHANNEL);
        //config.hiddenSSID = true;
        config.SSID = mSettings.getCarWifiSsid();
        int wifiSecurityMode = mSettings.getCarWifiSecurity();
        switch (wifiSecurityMode) {
            case WifiSecurityMode.OPEN_VALUE:
                config.allowedKeyManagement.set(KeyMgmt.NONE);
                config.allowedPairwiseCiphers.set(PairwiseCipher.NONE);
                return config; // Don't set PSK
            case WifiSecurityMode.WEP_64_VALUE:
                config.allowedKeyManagement.set(KeyMgmt.NONE);
                config.allowedPairwiseCiphers.set(PairwiseCipher.NONE);
                config.allowedGroupCiphers.set(GroupCipher.WEP40);
                break;
            case WifiSecurityMode.WEP_128_VALUE:
                config.allowedKeyManagement.set(KeyMgmt.NONE);
                config.allowedPairwiseCiphers.set(PairwiseCipher.NONE);
                config.allowedGroupCiphers.set(GroupCipher.WEP104);
                break;
            case WifiSecurityMode.WPA_WPA2_PERSONAL_VALUE:
                // Fall through
            case WifiSecurityMode.WPA_PERSONAL_VALUE:
                config.allowedKeyManagement.set(KeyMgmt.WPA_PSK);
                config.allowedPairwiseCiphers.set(PairwiseCipher.TKIP);
                config.allowedGroupCiphers.set(GroupCipher.TKIP);
                if (wifiSecurityMode == WifiSecurityMode.WPA_PERSONAL_VALUE) {
                    break;
                } // else fall through
            case WifiSecurityMode.WPA2_PERSONAL_VALUE:
                config.allowedKeyManagement.set(4); // KeyMgmt.WPA2_PSK
                config.allowedPairwiseCiphers.set(PairwiseCipher.CCMP);
                config.allowedGroupCiphers.set(GroupCipher.CCMP);
                break;
            // Don't support any enterprise
            case WifiSecurityMode.WPA_ENTERPRISE_VALUE:
            case WifiSecurityMode.WPA2_ENTERPRISE_VALUE:
            case WifiSecurityMode.WPA_WPA2_ENTERPRISE_VALUE:
                throw new IllegalArgumentException("Enterprise WPA security is not supported");
            default:
                throw new IllegalArgumentException(
                        "Unknown WiFi security setting " + wifiSecurityMode);
        }
        config.preSharedKey = mSettings.getCarWifiPassword();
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
        ConnectivityManager connectManager =
                (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        Field connectivityManagerBackingService =
            connectManager.getClass().getDeclaredField("mService");
        connectivityManagerBackingService.setAccessible(true);
        Object connectivityManager = connectivityManagerBackingService.get(connectManager);
        ResultReceiver resultReceiver = new ResultReceiver(new Handler(Looper.getMainLooper())) {
            @Override
            protected void onReceiveResult(int resultCode, Bundle resultData) {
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
                connectManager.getClass().getDeclaredMethod("stopTethering", Integer.TYPE)
                    .invoke(connectManager, TETHERING_WIFI);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "Failed to disable AP mode", e);
                return false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to disable AP mode", e);
            return false;
        }
    }

    /**
     * Switches the WiFi into access point mode.
     * @param config the configuration to use for the AP
     * @return whether enabling tethering is required
     * @throws Exception any reflection problems
     */
    private boolean setWifiApEnabled(WifiConfiguration config) throws Exception {
        boolean tetheringRequired;
        boolean success;
        WifiManager wifiManager = (WifiManager)
                mContext.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        try {
            success = (Boolean) wifiManager.getClass()
                .getDeclaredMethod("startSoftAp", config.getClass())
                .invoke(wifiManager, config);
            tetheringRequired = false;
        } catch (NoSuchMethodException e) {
            success = (Boolean) wifiManager.getClass()
                .getDeclaredMethod("setWifiApEnabled", config.getClass(), Boolean.TYPE)
                .invoke(wifiManager, config, true);
            tetheringRequired = true;
        }
        if (!success) {
            throw new UnknownError("Enabling WiFi returned false");
        }
        return tetheringRequired;
    }

    /**
     * Starts tethering via WiFi.  Normally, this would also switch the WiFi adapter into AP mode,
     * but we want to specify our own AP configuration.  In order to provide a temporary AP config,
     * we explicitly switch into AP mode before starting to tether.
     * @param executorService ExecutorService to run tethering call on
     * @return Future that will be set when AP and DHCP server is up
     */
    private ListenableFuture<?> tether(ListeningScheduledExecutorService executorService) {
        return Futures.submitAsync(() -> {
            final SettableFuture<?> tetheringStarted = SettableFuture.create();
            startTethering(new OnStartTetheringCallback() {
                @Override
                public void onTetheringStarted() {
                    Log.i(TAG, "DHCP server up!");
                    if (!tetheringStarted.set(null)) {
                        // Timed out or cancelled, so stop tethering and bring down AP
                        teardown();
                    }
                }

                @Override
                public void onTetheringFailed(int errorCode) {
                    String error = "Failed to bring up DHCP server: " + errorCode;
                    Log.e(TAG, error);
                    if (!tetheringStarted.setException(new RuntimeException(error))) {
                        // Bring down AP, just in case tethering code doesn't do so
                        teardown();
                    }
                }
            });
            return tetheringStarted;
        }, executorService);
    }

    /**
     * Brings up the WiFi AP.  Status is reported through the returned Future.  If the AP is not
     * initialized before a timeout, then the Future is cancelled.
     * @param executorService ExecutorService to perform the initialization on
     * @return ListenableFuture that reports the initialization status
     */
    public synchronized ListenableFuture<?> initialize(
            ListeningScheduledExecutorService executorService) {
        if (mInitialized != null) {
            // Already initialized or in the process of doing so
            return mInitialized;
        }

        SettableFuture<Object> accessPointUpFuture = SettableFuture.create();
        AtomicBoolean tetheringRequired = new AtomicBoolean();
        BroadcastReceiver apStateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || !AP_STATE_CHANGED_ACTION.equals(intent.getAction())) {
                    return;
                }
                int wifiState = intent.getIntExtra("wifi_state", 0);
                switch (wifiState) {
                    case 12: // WIFI_AP_STATE_ENABLING
                        Log.i(TAG, "AP is coming up");
                        break;
                    case 13: // WIFI_AP_STATE_ENABLED
                        Log.i(TAG, "AP up!");
                        boolean cancelled;
                        if (tetheringRequired.get()) {
                            cancelled = !accessPointUpFuture.setFuture(tether(executorService));
                        } else {
                            cancelled = !accessPointUpFuture.set(null);
                        }
                        if (cancelled) {
                            // Timed out or cancelled, so stop tethering and bring down AP
                            teardown();
                        }
                        break;
                    case 14: // WIFI_AP_STATE_FAILED
                        String error = "Failed to bring up AP: "
                                + intent.getIntExtra("wifi_ap_error_code", -1);
                        Log.e(TAG, error);
                        accessPointUpFuture.setException(new RuntimeException(error));
                        break;
                    default:
                        Log.d(TAG, "Got new AP state " + wifiState);
                }
            }
        };
        mContext.registerReceiver(apStateReceiver, new IntentFilter(AP_STATE_CHANGED_ACTION));

        mInitialized = Futures.submitAsync(() -> {
            tetheringRequired.set(setWifiApEnabled(createConfig()));
            return accessPointUpFuture;
        }, executorService);
        mInitialized = Futures.withTimeout(
                mInitialized,
                BRING_UP_TIMEOUT_MILLIS,
                TimeUnit.MILLISECONDS,
                executorService);

        mInitialized.addListener(() -> mContext.unregisterReceiver(apStateReceiver),
                MoreExecutors.directExecutor());

        return mInitialized;
    }

    /**
     * Brings down the WiFi AP if it is running.
     */
    public synchronized void teardown() {
        if (mInitialized != null && stopTethering()) {
            mInitialized.cancel(true); // Unregister the BroadcastReceiver if it hasn't already
            mInitialized = null;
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
}
