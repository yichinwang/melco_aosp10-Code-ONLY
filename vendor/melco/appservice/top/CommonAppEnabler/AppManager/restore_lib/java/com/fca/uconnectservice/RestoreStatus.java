/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

public class RestoreStatus {

    private static boolean sRestoreComplete = false;

    public void startRestoreProccess() {
        sRestoreComplete = false;
    }

    public void suspendRestoreProccess() {
        sRestoreComplete = false;
        new RestoreStatusNotifier().notifyAllSubscribers();
    }

    public void finishRestoreProccess() {
        sRestoreComplete = true;
        new RestoreStatusNotifier().notifyAllSubscribers();
    }

    boolean getRestoreStatus() {
        return sRestoreComplete;
    }
}
