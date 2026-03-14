/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppRestartListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppResumeListener;

public final class PNetResumeWiFiStateController implements
        IAppRestartListener, IAppResumeListener {

    private final IWiFiStatusHandler mWiFiStatusHandler;

    public PNetResumeWiFiStateController(IWiFiStatusHandler wiFiStatusHandler) {
        mWiFiStatusHandler = wiFiStatusHandler;
    }

    @Override
    public void onAppRestart() {
        onAppResume();
    }

    @Override
    public void onAppResume() {
        if (WiFiReqStorage.getWiFiReq()) {
            mWiFiStatusHandler.setWiFiOnOff(true);
        }
    }
}
