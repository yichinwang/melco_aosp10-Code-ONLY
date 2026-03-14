/* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.sam;

import android.os.IBinder;
import android.os.RemoteException;

/*
 * SamServiceManager wrapper class of SamService
 */
public final class SecurityNotificationReceiver {
    private static ISamService mService;
    private static IBinder mBinder = null;
    private static SecurityNotificationReceiver mInstance;
    private static boolean mStarted = false;

    private SecurityNotificationReceiver() {}

    /*
     * Get instance of SecurityNotificationReceiver
     * @throws IllegalStateException if mBinder is null or Service is not initialized
     */
    public static synchronized SecurityNotificationReceiver getInstance() {
        if (mInstance == null) {
            if (mBinder != null) {
                updateBinder(mBinder);
                mInstance = new SecurityNotificationReceiver();
            } else {
                throw new IllegalStateException("IBinder not set");
            }
        }
        return mInstance;
    }

    private static void updateBinder(IBinder iBinder) {
        mService = ISamService.Stub.asInterface(iBinder);
        if (mService == null) {
            throw new IllegalStateException(
                    "Failed to create instance of SamService, service"
                            + " is NULL, setBinder() has to be called");
        }
    }

    /*
     * This method set binder interface to SamServiceManager.
     *
     * @param iBinder This is binder interface to SamServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        mBinder = iBinder;
        if (mService != null) {
            updateBinder(iBinder);
        }
    }

    /*
     * Client Notification Start
     *
     * @param cb - Callback that will be called for notification
     *
     * @return operation result
     */
    public synchronized boolean start(ISecurityNotificationCallback cb)
            throws RemoteException, IllegalStateException {
        if (mStarted == false) {
            mStarted = true;
            return mService.start(cb);
        } else {
            throw new IllegalStateException(
                    "mService.start(); already started. "
                            + "Please run first mService.stop(); and after run start.");
        }
    }

    /*
     * Client Notification Stop
     *
     * @return operation result
     */
    public synchronized boolean stop() throws RemoteException, IllegalStateException {
        if (mStarted == true) {
            mStarted = false;
            return mService.stop();
        } else {
            throw new IllegalStateException(
                    "Please do not call mService.stop(); if start was not called.");
        }
    }
}
