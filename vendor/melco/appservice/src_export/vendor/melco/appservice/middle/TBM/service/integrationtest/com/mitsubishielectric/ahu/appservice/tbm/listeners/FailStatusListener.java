/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.listeners;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack;

public final class FailStatusListener extends IErrorCallBack.Stub {

    private EBUBFailStatus mBubFailSts;
    private EFailStatus mGpsFailSts;
    private EFailStatus mSosFailSts;
    private EFailStatus mWiFiFailSts;
    private EFailStatus mSystemFailSts;

    @Override
    public void onBubFailStsChanged(EBUBFailStatus status) {
        mBubFailSts = status;
    }

    @Override
    public void onGpsFailStsChanged(EFailStatus status) {
        mGpsFailSts = status;
    }

    @Override
    public void onEcallFailStsChanged(EFailStatus status) {
        mSosFailSts = status;
    }

    @Override
    public void onWifiFailStsChanged(EFailStatus status) {
        mWiFiFailSts = status;
    }

    @Override
    public void onSystemFailStsChanged(EFailStatus status) {
        mSystemFailSts = status;
    }

    public EBUBFailStatus getBubFailSts() {
        return mBubFailSts;
    }

    public EFailStatus getGpsFailSts() {
        return mGpsFailSts;
    }

    public EFailStatus getSosFailSts() {
        return mSosFailSts;
    }

    public EFailStatus getWiFiFailSts() {
        return mWiFiFailSts;
    }

    public EFailStatus getSystemFailSts() {
        return mSystemFailSts;
    }

    public void clear() {
        mBubFailSts = null;
        mGpsFailSts = null;
        mSosFailSts = null;
        mWiFiFailSts = null;
        mSystemFailSts = null;
    }
}
