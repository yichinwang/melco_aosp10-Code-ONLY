/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.INetworkBindingProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPH_PASSWORD_RESET;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPH_PASSWORD_SET_RESULT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WPH_WRONG_PASSWORD_LENGTH;

/**
 * This obtains current password on it's creation and stores it.
 * Also, this class updated stored password if request to set password
 * was successful.
 */
public final class WiFiPasswordHandler implements IWiFiPasswordHandler {
    private static final int MIN_PASSWORD_LENGTH = 8; //in bytes, according to CACAQ-9208
    private static final int MAX_PASSWORD_LENGTH = 63; //in bytes, according to CACAQ-9208
    private final IWiFiPasswordSocketClient mSocketClient;
    private final IWiFiPasswordChangeListener mChangeListener;
    private final INetworkBindingProcessor mNetworkBindingProcessor;
    private final Lock mLock = new ReentrantLock();

    private String mCurrentPassword;

    public WiFiPasswordHandler(IWiFiPasswordSocketClient socketClient,
            IWiFiPasswordChangeListener changeListener,
            INetworkBindingProcessor networkBindingProcessor) {
        mSocketClient = Objects.requireNonNull(socketClient, "IWiFiPasswordSocketClient " +
                "instance is null.");
        mChangeListener = Objects.requireNonNull(changeListener,
                "IWiFiPasswordChangeListener instance is null.");
        mNetworkBindingProcessor = networkBindingProcessor;
    }

    @Override
    public String getPassword() {
        mLock.lock();
        mNetworkBindingProcessor.updateBindingStatus(true);
        if (mCurrentPassword == null) {
            mCurrentPassword = mSocketClient.sendGetPasswordRequest();
        }
        mLock.unlock();
        return mCurrentPassword;
    }

    @Override
    public boolean setPassword(String password) {
        boolean setSuccessful = false;

        if (mLock.tryLock()) {
            mNetworkBindingProcessor.updateBindingStatus(true);
            if (checkPasswordLength(password)) {
                setSuccessful = mSocketClient.sendSetPasswordRequest(password);
            } else {
                MLog.w(TBM_FUNCTION_ID, WPH_WRONG_PASSWORD_LENGTH,
                       password.getBytes(StandardCharsets.US_ASCII).length);
            }

            if (setSuccessful) {
                mCurrentPassword = password;
                mChangeListener.onPasswordChanged(password);
            }

            mLock.unlock();
        }

        MLog.i(TBM_FUNCTION_ID, WPH_PASSWORD_SET_RESULT, Boolean.toString(setSuccessful));

        return setSuccessful;
    }

    @Override
    public void resetPassword() {
        mLock.lock();
        MLog.i(TBM_FUNCTION_ID, WPH_PASSWORD_RESET);
        mCurrentPassword = null;
        mLock.unlock();
    }

    private boolean checkPasswordLength(String password) {
        final int length = password.getBytes(StandardCharsets.US_ASCII).length;
        return (length <= MAX_PASSWORD_LENGTH) && (length >= MIN_PASSWORD_LENGTH);
    }
}
