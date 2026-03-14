/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;

public final class ServiceInfoDataStorage {

    private static ECallAction sCallAction = ECallAction.NO_ACTION;
    private static ECallRequest sCallRequest = ECallRequest.CALL_REQUEST_NO_CALL;
    private static byte sWifiReq = 0;

    private ServiceInfoDataStorage() {
    }

    public static ECallAction getCallAction() {
        return sCallAction;
    }

    public static ECallRequest getCallRequest() {
        return sCallRequest;
    }

    public static byte getWifiReq() {
        return sWifiReq;
    }

    public static void setCallAction(ECallAction callAction) {
        sCallAction = callAction;
    }

    public static void setCallRequest(ECallRequest callRequest) {
        sCallRequest = callRequest;
    }

    public static void setWifiReq(byte wifiReq) {
        sWifiReq = wifiReq;
    }
}
