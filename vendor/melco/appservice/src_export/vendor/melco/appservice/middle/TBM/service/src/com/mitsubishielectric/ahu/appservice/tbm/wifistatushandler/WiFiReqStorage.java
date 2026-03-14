/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

public final class WiFiReqStorage {

    private WiFiReqStorage() {
    }

    private static boolean sWiFiReq;

    public static boolean getWiFiReq() {
        return sWiFiReq;
    }

    public static void setWiFiReq(boolean wiFiReq) {
        sWiFiReq = wiFiReq;
    }
}
