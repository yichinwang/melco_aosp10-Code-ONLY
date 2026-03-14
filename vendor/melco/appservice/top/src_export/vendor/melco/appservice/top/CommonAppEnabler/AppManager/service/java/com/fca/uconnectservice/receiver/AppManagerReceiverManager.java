/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import java.util.ArrayList;

import android.content.Context;

public class AppManagerReceiverManager {

    private static ArrayList<AppManagerReceiver> sReceivers;

    private static boolean sReceiversIsReady = false;

    static {
        sReceivers = new ArrayList<>();
        sReceivers.add(new InstallFromClipDataReceiver());
        sReceivers.add(new InstallFromUriReceiver());
        sReceivers.add(new UninstallReceiver());
        sReceivers.add(new AppRtnReceiver());
        sReceivers.add(new CheckLastResetReceiver());
        sReceivers.add(new ClearPersonalDataReceiver());
        sReceivers.add(new RtnFromHmiReceiver());
        sReceivers.add(new CheckAvailabilityReceiver());
        sReceivers.add(new StatePrepareSuspendReceiver());
        sReceivers.add(new NewDrmReceiver());
        sReceivers.add(new VerifyDrmReceiver());
        sReceivers.add(new GetDrmReceiver());
    }


    public void setDebugMode(Context context) {
        if (!sReceiversIsReady) {
            for (AppManagerReceiver receiver : sReceivers) {
                receiver.initDebugReceivers(context);
            }
            sReceiversIsReady = true;
        }
    }

    public void setSecureMode(Context context) {
        if (!sReceiversIsReady) {
            for (AppManagerReceiver receiver : sReceivers) {
                receiver.initReceivers(context);
            }
            sReceiversIsReady = true;
        }
    }

    public void resetMode(Context context) {
        if (sReceiversIsReady) {
            for (AppManagerReceiver receiver : sReceivers) {
                receiver.termReceivers(context);
            }
            sReceiversIsReady = false;
        }
    }

}
