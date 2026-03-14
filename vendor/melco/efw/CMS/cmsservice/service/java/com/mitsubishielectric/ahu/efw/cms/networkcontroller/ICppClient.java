/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import android.support.annotation.NonNull;

public interface ICppClient {

    /** Wrapper for callConnect(long socketAddress) from extnetdclient library */
    boolean callConnect();

    /** Wrapper for callDisconnect(long socketAddress) from extnetdclient library */
    void callDisconnect();

    /** Wrapper for sendcommand(String buf) from extnetdclient library */
    int callSendCommand(@NonNull String buf);
}
