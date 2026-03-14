/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * VehiclePowerServiceManager is wrapper class of VehiclePowerService
 */
public class VehiclePowerServiceManager {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    static int m_retmode = TST_RETMODE_TRUE;

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    public static void setBinder(IBinder iBinder) {
    }

    public static VehiclePowerServiceManager getInstance() throws RemoteException {
        if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return new VehiclePowerServiceManager();
    }

    public static boolean startComplete(String _name) throws RemoteException {
        if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return true;
    }

    public static boolean stopCompleteEfw(String _name) throws RemoteException {
        if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return true;
    }

    public static boolean restartCompleteEfw(String _name) throws RemoteException {
        if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return true;
    }

    public static boolean resumeCompleteEfw(String _name) throws RemoteException {
        if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return true;
    }

    public void subscribeFWService(IVehiclePowerServiceListener _listener, String _name)
            throws RemoteException {

        if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
    }
}
