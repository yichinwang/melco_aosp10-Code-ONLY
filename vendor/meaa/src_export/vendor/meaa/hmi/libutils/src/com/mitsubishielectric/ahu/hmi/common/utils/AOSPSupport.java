package com.mitsubishielectric.ahu.hmi.common.utils;

import android.os.RemoteException;

/**
 * Created by Kostiantyn Luzan (kostiantyn.luzan@globallogic.com)
 */

/**
 * Set of interfaces to support cases where some methods
 * was removed from AOSP or added to AOSP, to support both variants
 */
public class AOSPSupport {

    public interface IProcessObserver {
        // Starting from Android O, IProcessObserver interface no more has onProcessStateChanged
        void onProcessStateChanged(int pid, int uid, int procState) throws RemoteException;
    }
}