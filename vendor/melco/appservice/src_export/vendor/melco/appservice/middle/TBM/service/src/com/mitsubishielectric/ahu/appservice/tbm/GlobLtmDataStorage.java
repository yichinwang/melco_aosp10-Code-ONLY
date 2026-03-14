/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants;

public final class GlobLtmDataStorage {

    private static byte sCallRequest = PNetCallRequestConstants.RequestType.NO_CALL_REQUEST;
    private static byte sEndCall = PNetCallRequestConstants.EndCallType.NO_END_REQUEST;
    private static byte sPhoneNumber = PNetCallRequestConstants.CallNumber.NO_CALL;
    private static byte sWifiReq = 0;

    private GlobLtmDataStorage() {
    }

    public static byte getCallRequest() {
        return sCallRequest;
    }

    public static byte getEndCall() {
        return sEndCall;
    }

    public static byte getPhoneNumber() {
        return sPhoneNumber;
    }

    public static byte getWifiReq() {
        return sWifiReq;
    }

    public static void setCallRequest(byte callRequest) {
        sCallRequest = callRequest;
    }

    public static void setEndCall(byte endCall) {
        sEndCall = endCall;
    }

    public static void setPhoneNumber(byte phoneNumber) {
        sPhoneNumber = phoneNumber;
    }

    public static void setWifiReq(byte wifiReq) {
        sWifiReq = wifiReq;
    }
}
