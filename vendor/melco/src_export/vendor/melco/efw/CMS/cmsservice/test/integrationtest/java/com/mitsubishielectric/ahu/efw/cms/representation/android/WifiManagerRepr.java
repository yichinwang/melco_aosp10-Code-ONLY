/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.android;

import android.content.Intent;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiManager.SoftApVendorCallback;
import android.net.wifi.WifiManager.SoftApCallback;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;

import java.util.LinkedList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WifiManagerRepr implements IRepresentation<WifiManager> {

    private final List<SoftApCallback> mSoftApCallbacks = new LinkedList<>();
    private final List<SoftApVendorCallback> mSoftApVendorCallbacks = new LinkedList<>();
    private WifiConfiguration mApConfig = new WifiConfiguration();
    private int mWifiApState = WifiManager.WIFI_AP_STATE_DISABLED;
    private int mWifiState = WifiManager.WIFI_STATE_DISABLED;
    private final CmsContextIntegration mAppContext;
    private int mSetEnableResult = -1;
    private boolean mFailedApSequence = false;
    private boolean mFailedStaSequence = false;

    public WifiManagerRepr(CmsContextIntegration appContext) {
        mAppContext = appContext;
    }

    public void registerSoftApCallback(SoftApCallback callback, Handler handler) {
        mSoftApCallbacks.add(callback);
    }

    public void unregisterSoftApCallback(SoftApCallback callback) {
        mSoftApCallbacks.remove(callback);
    }

    public void registerSoftApVendorCallback(SoftApVendorCallback callback, Handler handler) {
        mSoftApVendorCallbacks.add(callback);
    }

    public void unregisterSoftApVendorCallback(SoftApVendorCallback callback) {
        mSoftApVendorCallbacks.remove(callback);
    }

    public void notifyDeviceConnected(String mac, String txMac) {
        mSoftApVendorCallbacks.forEach(cb -> cb.onConnect(mac, txMac));
    }

    public void notifyDeviceDisconnected(String mac, String txMac, int reason) {
        mSoftApVendorCallbacks.forEach(cb -> cb.onDisconnect(mac, txMac, reason));
    }

    public WifiConfiguration getWifiApConfig() {
        return mApConfig;
    }

    public boolean setWifiApConfig(WifiConfiguration config) {
        boolean result = false;
        if (config != null) {
            mApConfig = config;
            result = true;
        }
        return result;
    }

    public void setApSequenceFail(boolean status) {
        mFailedApSequence = status;
    }

    public void setStaSequenceFail(boolean status) {
        mFailedStaSequence = status;
    }

    public int getWifiApState() {
        return mWifiApState;
    }

    public void setWifiApState(int wifiApState) {
        mWifiApState = wifiApState;
    }

    public void setWifiState(int wifiState) {
        mWifiState = wifiState;
    }

    public int getWifiState() {
        return mWifiState;
    }

    public boolean startSoftAp(WifiConfiguration config) {
        boolean result = false;
        if (Boolean.parseBoolean(mAppContext.getSystemProperty("persist.vendor.ap_allowed"))) {
            if (mWifiApState != WifiManager.WIFI_AP_STATE_ENABLED) {
                if (mFailedApSequence) {
                    mWifiApState = WifiManager.WIFI_AP_STATE_FAILED;
                    notifyWifiApState(mWifiApState);
                    mWifiApState = WifiManager.WIFI_AP_STATE_DISABLED;
                } else {
                    // enabling
                    mWifiApState = WifiManager.WIFI_AP_STATE_ENABLING;
                    notifyWifiApState(mWifiApState);
                    // enabled
                    mWifiApState = WifiManager.WIFI_AP_STATE_ENABLED;
                    notifyWifiApState(mWifiApState);
                    result = true;
                }
            }
        }
        return result;
    }

    public boolean stopSoftAp() {
        boolean result = true;
        if (mWifiApState != WifiManager.WIFI_AP_STATE_DISABLED) {
            if (mFailedApSequence) {
                mWifiApState = WifiManager.WIFI_AP_STATE_FAILED;
                notifyWifiApState(mWifiApState);
                mWifiApState = WifiManager.WIFI_AP_STATE_DISABLED;
                result = false;
            } else {
                // disabling
                mWifiApState = WifiManager.WIFI_AP_STATE_DISABLING;
                notifyWifiApState(mWifiApState);
                // disabled
                mWifiApState = WifiManager.WIFI_AP_STATE_DISABLED;
                notifyWifiApState(mWifiApState);
            }
        }
        return result;
    }

    public void notifyWifiApState(int state) {
        Intent intent = mock(Intent.class);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_CHANGED_ACTION)
                .when(intent)
                .getAction();
        doAnswer(i -> state)
                .when(intent)
                .getIntExtra(eq(WifiManager.EXTRA_WIFI_AP_STATE), anyInt());
        mAppContext.notifyReceivers(intent);
        mSoftApCallbacks.forEach(softApCallback -> softApCallback.onStateChanged(state, 0));
    }

    public void notifyWifiState(int state) {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn(WifiManager.WIFI_STATE_CHANGED_ACTION);
        when(intent.getIntExtra(eq(WifiManager.EXTRA_WIFI_STATE), anyInt())).thenReturn(state);
        mAppContext.notifyReceivers(intent);
    }

    public void setWifiEnabledResult(int result) {
        mSetEnableResult = result;
    }

    public boolean setWifiEnabled(boolean action) {
        boolean result = false;
        if (!mFailedStaSequence) {
            if (mSetEnableResult == -1) {
                if (action) {
                    if (Boolean.parseBoolean(
                            mAppContext.getSystemProperty("persist.vendor.sta_allowed"))) {
                        mWifiState = WifiManager.WIFI_STATE_ENABLING;
                        notifyWifiState(mWifiState);
                        mWifiState = WifiManager.WIFI_STATE_ENABLED;
                        notifyWifiState(mWifiState);
                        result = true;
                    }
                } else {
                    mWifiState = WifiManager.WIFI_STATE_DISABLING;
                    notifyWifiState(mWifiState);
                    mWifiState = WifiManager.WIFI_STATE_DISABLED;
                    notifyWifiState(mWifiState);
                    result = true;
                }
            } else {
                notifyWifiState(mSetEnableResult);
                result = true;
            }
        }
        return result;
    }

    @Override
    public WifiManager initMock() {
        WifiManager wifiManager = mock(WifiManager.class);

        doAnswer(i -> {
            registerSoftApCallback(i.getArgument(0), i.getArgument(1));
            return null;
        }).when(wifiManager).registerSoftApCallback(any(), any());

        doAnswer(i -> {
            unregisterSoftApCallback(i.getArgument(0));
            return null;
        }).when(wifiManager).unregisterSoftApCallback(any());

        doAnswer(i -> {
            registerSoftApVendorCallback(i.getArgument(0), i.getArgument(1));
            return null;
        }).when(wifiManager).registerSoftApVendorCallback(any(), any());

        doAnswer(i -> {
            unregisterSoftApVendorCallback(i.getArgument(0));
            return null;
        }).when(wifiManager).unregisterSoftApVendorCallback(any());

        doAnswer(i -> getWifiApConfig())
                .when(wifiManager)
                .getWifiApConfiguration();

        doAnswer(i -> startSoftAp(i.getArgument(0)))
                .when(wifiManager)
                .startSoftAp(any());

        doAnswer(i -> stopSoftAp())
                .when(wifiManager)
                .stopSoftAp();

        doAnswer(i -> setWifiApConfig(i.getArgument(0)))
                .when(wifiManager)
                .setWifiApConfiguration(any());

        doAnswer(i -> setWifiEnabled(i.getArgument(0)))
                .when(wifiManager)
                .setWifiEnabled(anyBoolean());

        doAnswer(i -> getWifiState())
                .when(wifiManager)
                .getWifiState();

        doAnswer(i -> getWifiApState())
                .when(wifiManager)
                .getWifiApState();

        return wifiManager;
    }
}
