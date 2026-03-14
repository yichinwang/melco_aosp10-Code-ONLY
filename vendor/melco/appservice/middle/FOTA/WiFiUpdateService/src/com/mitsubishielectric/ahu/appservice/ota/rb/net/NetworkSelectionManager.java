/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.net;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;
import com.redbend.app.Event;
import com.redbend.app.EventVar;


public class NetworkSelectionManager {

    private final String TAG = getClass().getSimpleName();
    private ConnectivityManager mConnectivityManager;
    private EngModeDatabase mEngModeDatabase;
    private SmmAdapter mSmmAdapter;
    private FOTAStateMachine mFOTAStateMachine;
    private boolean isWiFiNetworkRequested;
    private boolean isTbmNetworkRequested;
    private Handler mHandler;
    private WiFiClientHelper mWiFiClientHelper;

    private final long WIFI_CONNECTION_ESTABLISHED_TIMEOUT_MSEC = 5000L; // 5 sec in milliseconds
    private final long TBM_CONNECTION_ESTABLISHED_TIMEOUT_MSEC = 3000L; // 3 sec in milliseconds

    public NetworkSelectionManager(FOTAStateMachine sm, OuterFacade facade) {
        mHandler = new Handler(sm.getContext().getMainLooper());
        mConnectivityManager = (ConnectivityManager) sm.getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        mEngModeDatabase = facade.getEngModeDatabase();
        mSmmAdapter = facade.getSmmAdapter();
        mFOTAStateMachine = sm;
        mWiFiClientHelper = facade.getWiFiClientHelper();
    }

    public void selectTBMConnection() {
        if (isTbmNetworkRequested) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "TBM network already requested wait for the bind");
            return;
        }
        if (mEngModeDatabase.getNetworkPath() == ENetPath.WIFI) {
            // Initialize WIFI network instead of TBM
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_MODE_SWITCHER_MSG, "Initialize WIFI network instead of TBM, ENetPath.WIFI");
            selectWiFiConnection();
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "TBM network has been requested");
            isTbmNetworkRequested = true;
            if (mConnectivityManager != null) {
                unregisterNetworkCallback(tbmNetworkCallback);
                NetworkRequest.Builder builder = new NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_TCU);

                NetworkRequest networkRequest = builder.build();
                mConnectivityManager.requestNetwork(networkRequest, tbmNetworkCallback);
            }
        }
    }

    public void selectWiFiConnection() {
        if (isWiFiNetworkRequested) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "WIFI network already requested wait for the bind");
            return;
        }
        OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "WIFI network has been requested");
        isWiFiNetworkRequested = true;
        if (mConnectivityManager != null) {
            unregisterNetworkCallback(wiFiNetworkCallback);
            NetworkRequest.Builder builder = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI);

            NetworkRequest networkRequest = builder.build();
            mConnectivityManager.requestNetwork(networkRequest, wiFiNetworkCallback);
        }
    }

    private final Runnable mWiFiAvailableTask = new Runnable() {
        @Override
        public void run() {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NSM_WiFiAvailTimeout, String.valueOf(WIFI_CONNECTION_ESTABLISHED_TIMEOUT_MSEC));
            mSmmAdapter.sendEventToSmm(wifiConnectionStatus(true));
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED);
            MelcoPL.setFOTAServerConnectionStatus(true);
        }
    };

    private final Runnable mTBMAvailableTask = new Runnable() {
        @Override
        public void run() {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NSM_TBMAvailTimeout, String.valueOf(TBM_CONNECTION_ESTABLISHED_TIMEOUT_MSEC));
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_TBM_CONNECTION_ESTABLISHED);
            mSmmAdapter.sendEventToSmm(mobileDataConnectionStatus(true));
        }
    };

    private final ConnectivityManager.NetworkCallback tbmNetworkCallback = new ConnectivityManager.NetworkCallback() {
        public void onAvailable(Network network) {
            isTbmNetworkRequested = false;
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "Bind process to TBM network");
            mConnectivityManager.bindProcessToNetwork(network);
            // Workaround. To often onAvailable callback may be received in STANDBY system state
            mHandler.postDelayed(mTBMAvailableTask, TBM_CONNECTION_ESTABLISHED_TIMEOUT_MSEC);
        }
        public void onLost(Network network) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "TBM network unavailable");
            mHandler.removeCallbacks(mTBMAvailableTask);
            mSmmAdapter.sendEventToSmm(mobileDataConnectionStatus(false));
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_TBM_CONNECTION_LOST);
        }
    };

    private final ConnectivityManager.NetworkCallback wiFiNetworkCallback = new ConnectivityManager.NetworkCallback() {
        public void onAvailable(Network network) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "Bind process to WIFI network");
            isWiFiNetworkRequested = false;
            mWiFiClientHelper.saveLastConnectedWiFiNetwork();
            mConnectivityManager.bindProcessToNetwork(network);
            mHandler.postDelayed(mWiFiAvailableTask, WIFI_CONNECTION_ESTABLISHED_TIMEOUT_MSEC);
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_WIFI_NETWORK_AVAILABLE);
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "WiFi network available");
        }
        public void onLost(Network network) {
            MelcoPL.setFOTAServerConnectionStatus(false);
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "WIFI network unavailable");
            mHandler.removeCallbacks(mWiFiAvailableTask);
            mSmmAdapter.sendEventToSmm(wifiConnectionStatus(false));
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_WIFI_CONNECTION_LOST);
        }
    };

    private void unregisterNetworkCallback(ConnectivityManager.NetworkCallback callback) {
        try {
            mConnectivityManager.unregisterNetworkCallback(callback);
        } catch (IllegalArgumentException e) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkSelectionManager, "Not possible unregister because of firs network selection");
        }
    }

    private Event wifiConnectionStatus(boolean isConnected) {
        Event event = new Event("D2B_STS_WIFI")
                .addVar(new EventVar("DMA_VAR_STS_IS_WIFI_CONNECTED", isConnected ? 1:0));

        return event;
    }

    private Event mobileDataConnectionStatus(boolean isConnected) {
        Event event = new Event("D2B_STS_MOBILE_DATA")
                .addVar(new EventVar("DMA_VAR_STS_IS_MOBILE_DATA_CONNECTED", isConnected ? 1:0));

        return event;
    }
}
