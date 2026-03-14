/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ddcontrol;

import android.os.IBinder;
import android.os.RemoteException;

public final class DdControlServiceManager {
    private IDdControlService mService;
    private static IBinder sIBinder = null;
    private static DdControlServiceManager sInstance = null;

    private DdControlServiceManager() {
        if (sIBinder != null) {
            updateBinder();
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private void updateBinder() {
        mService = IDdControlService.Stub.asInterface(sIBinder);

        if (mService == null) {
            throw new IllegalStateException("Failed to find DdControlService");
        }
    }

    public static DdControlServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new DdControlServiceManager();
        }

        return sInstance;
    }

    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;

        if (sInstance != null) {
            sInstance.updateBinder();
        }
    }

    /*
     * @RemoteException could be thrown in the case of the service unavailiblity
     */
    public ERestrictionState getJudgmentState(EJudgmentType judgmentType) throws RemoteException {
        return mService.getJudgmentState(judgmentType);
    }

    /*
     * @RemoteException could be thrown in the case of the service unavailiblity
     */
    public int subscribe(EJudgmentType judgmentType, IJudgmentListener listener)
            throws RemoteException {
        return mService.subscribe(judgmentType, listener);
    }

    /*
     * @RemoteException could be thrown in the case of the service unavailiblity
     */
    public void unsubscribe(EJudgmentType judgmentType, IJudgmentListener listener)
            throws RemoteException {
        mService.unsubscribe(judgmentType, listener);
    }
}
