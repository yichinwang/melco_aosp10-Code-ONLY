/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_REJECTED;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class LocalOffModeCallback extends IConnectionManagementServiceCallback.Stub {
    private static final int ADAPTERS_AMOUNT = 3;
    private final Semaphore mSemaphore = new Semaphore(ADAPTERS_AMOUNT);
    private final OffModeResult mOffModeResult;
    private int mResult = Constants.FAILURE_STATUS;

    public LocalOffModeCallback() {
        acquire();
        OffModeResult initOffModeResult = new OffModeResult(OFF_MODE_REJECTED);
        initOffModeResult.setAdapterState(ADAPTER_ID_WIFI_STA, ADAPTER_STATE_ERROR);
        initOffModeResult.setAdapterState(ADAPTER_ID_WIFI_AP, ADAPTER_STATE_ERROR);
        initOffModeResult.setAdapterState(ADAPTER_ID_BT, ADAPTER_STATE_ERROR);
        mOffModeResult = initOffModeResult;
    }

    @Override
    public void onFinish(int status) {
        updateAdapterState(status);
        mSemaphore.release(1);
    }

    public int waitResult(int timeout) {
        try {
            if (mSemaphore.tryAcquire(ADAPTERS_AMOUNT, timeout, TimeUnit.MILLISECONDS)) {
                mResult = Constants.SUCCESS_STATUS;
            }
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            Thread.currentThread().interrupt();
        }
        return mResult;
    }

    public OffModeResult getOffModeResult() {
        return mOffModeResult;
    }

    public void setOffModeState(int offMode) {
        mOffModeResult.setOffModeState(offMode);
    }

    private void acquire() {
        try {
            mSemaphore.acquire(ADAPTERS_AMOUNT);
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            Thread.currentThread().interrupt();
        }
    }

    private void updateAdapterState(int status) {
        switch (status) {
            case Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED:
                mOffModeResult.setAdapterState(ADAPTER_ID_WIFI_STA, ADAPTER_STATE_DISABLED);
                break;
            case Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED:
                mOffModeResult.setAdapterState(ADAPTER_ID_WIFI_STA, ADAPTER_STATE_ENABLED);
                break;
            case Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR:
            case Constants.WirelessSwitcherEvent.WIFI_ACTION_SKIPPED:
                mOffModeResult.setAdapterState(ADAPTER_ID_WIFI_STA, ADAPTER_STATE_ERROR);
                break;

            case Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED:
                mOffModeResult.setAdapterState(ADAPTER_ID_WIFI_AP, ADAPTER_STATE_DISABLED);
                break;
            case Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED:
                mOffModeResult.setAdapterState(ADAPTER_ID_WIFI_AP, ADAPTER_STATE_ENABLED);
                break;
            case Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR:
            case Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_SKIPPED:
                mOffModeResult.setAdapterState(ADAPTER_ID_WIFI_AP, ADAPTER_STATE_ERROR);
                break;

            case Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED:
                mOffModeResult.setAdapterState(ADAPTER_ID_BT, ADAPTER_STATE_ENABLED);
                break;
            case Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED:
                mOffModeResult.setAdapterState(ADAPTER_ID_BT, ADAPTER_STATE_DISABLED);
                break;
            case Constants.WirelessSwitcherEvent.BT_ACTION_ERROR:
            case Constants.WirelessSwitcherEvent.BT_ACTION_SKIPPED:
                mOffModeResult.setAdapterState(ADAPTER_ID_BT, ADAPTER_STATE_ERROR);
                break;
            default:
                break;
        }
    }
}
