/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_CONTROLLER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_CONTROLLER_TIME_OUT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_CONTROLLER_WRONG_SSID_LENGTH;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_ALREADY_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_LOCK_FAILED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_REQUEST_INTERRUPTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_SEND_CMD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_TIMEOUT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_SSID_CTRL_GET_SSID_UNKNOWN;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

public final class WiFiSsidController implements IWiFiSsidControl, IWiFiSsidChangeListener {

    private final ICpuComSender mCpuComSender;
    private final EArchitectureType mArchitectureType;
    private String mCurrentSSID = "";
    private String mTentativeSSID = "";
    private static final int TIMEOUT_SECONDS_ON_SSID_REQUESTS = 5;
    private static final int MAX_SSID_LENGTH = 32; //according to CACDF-40173
    private final Lock mLock = new ReentrantLock();
    private final Condition mCondition = mLock.newCondition();
    private AtomicBoolean isSsidChanged = new AtomicBoolean(false);
    private AtomicBoolean mSsidWasNotified = new AtomicBoolean(false);

    public WiFiSsidController(ICpuComSender cpuComSender, EArchitectureType archType) {
        mCpuComSender = Objects.requireNonNull(cpuComSender, "TBM."
                + this.getClass().getSimpleName() + " "
                + ICpuComSender.class.getSimpleName() + " argument is null");
        mArchitectureType = Objects.requireNonNull(archType, "TBM."
                + this.getClass().getSimpleName() + " "
                + EArchitectureType.class.getSimpleName() + " argument is null");
    }

    @Override
    public String getWifiSSID() {
        String result = "";
        if (mSsidWasNotified.get()) {
            MLog.i(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_ALREADY_NOTIFIED);
            result = mCurrentSSID;
        } else {
            MLog.i(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_UNKNOWN);
            if (mLock.tryLock()) {
                result = getSsidByRequest();
                mLock.unlock();
            } else {
                MLog.w(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_LOCK_FAILED);
            }
        }
        return result;
    }

    @Override
    public boolean setWifiSSID(String ssid) {
        boolean result = false;

        if (mLock.tryLock()) {
            result = checkSsidLength(ssid);
            if (result) {
                result = settingWifiSsid(ssid);
            } else {
                MLog.w(TBM_FUNCTION_ID, WFSS_CONTROLLER_WRONG_SSID_LENGTH, ssid.length());
            }
            mLock.unlock();
        }

        return result;
    }

    private boolean settingWifiSsid(String ssid) {
        mTentativeSSID = ssid;
        mCpuComSender.sendCommand(WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                ssid, mArchitectureType));
        try {
            while (true) {
                if (!mCondition.await(TIMEOUT_SECONDS_ON_SSID_REQUESTS, TimeUnit.SECONDS)) {
                    MLog.w(TBM_FUNCTION_ID, WFSS_CONTROLLER_TIME_OUT);
                    break;
                }
                if (isSsidChanged.get()) {
                    isSsidChanged.set(false);
                    break;
                }
            }
        } catch (InterruptedException e) {
            logException(WFSS_CONTROLLER_EXCEPTION, e);
            Thread.currentThread().interrupt();
        }

        return mCurrentSSID.equals(mTentativeSSID);

    }

    private String getSsidByRequest() {
        String result = "";
        MLog.i(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_SEND_CMD);
        mCpuComSender.sendCommand(WiFiSsidGettingRequest.getWiFiSSIDGetCommand());
        try {
            while (!mSsidWasNotified.get()) {
                if (!mCondition.await(TIMEOUT_SECONDS_ON_SSID_REQUESTS, TimeUnit.SECONDS)) {
                    MLog.w(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_TIMEOUT);
                    break;
                }
                if (mSsidWasNotified.get()) {
                    MLog.i(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_NOTIFICATION);
                    result = mCurrentSSID;
                }
            }
        } catch (InterruptedException e) {
            MLog.w(TBM_FUNCTION_ID, WF_SSID_CTRL_GET_SSID_REQUEST_INTERRUPTED);
            Thread.currentThread().interrupt();
        }
        return result;
    }

    private boolean checkSsidLength(String ssid) {
        return (!ssid.isEmpty())
                && (ssid.getBytes(StandardCharsets.US_ASCII).length <= MAX_SSID_LENGTH);
    }

    @Override
    public void onSsidChanged(String ssid) {
        mLock.lock();
        if (!mCurrentSSID.equals(ssid)) {
            isSsidChanged.set(true);
            mCurrentSSID = ssid;
            mSsidWasNotified.set(true);
            mCondition.signalAll();
        }
        mLock.unlock();
    }
}
